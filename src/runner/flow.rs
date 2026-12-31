use crate::auth::refresh;
use crate::kind::mining::start;
use crate::kind::tasks::{board, claim};
use crate::shared::faults::AppError;
use crate::shared::faults::AppResult;
use crate::shared::log::{lg, lr, ly, now, short_time};
use crate::vault::{Grant, Vault};

pub async fn cycle_account(
    client: &reqwest::Client,
    root: &std::path::Path,
    mut vault: Vault,
) -> AppResult<()> {
    ly(&format!(
        "The current cycle now starts for {}",
        vault.masked()
    ));
    renew_and_save(client, root, &mut vault).await?;
    let settings = crate::config::Settings::read(&root.join("config.json"))?;
    crate::cli::onboard::auto(
        client,
        &vault.record.access_token,
        &vault.gmail,
        settings.referral(),
    )
    .await?;

    let state = match start::read(client, &vault.record.access_token).await {
        Ok(state) => state,
        Err(err) if refused_read(&err) && worth_renewing(&vault) => {
            ly("Mining refused this session, renewing it once");
            renew_and_save(client, root, &mut vault).await?;
            start::read(client, &vault.record.access_token).await?
        }
        Err(err) => return Err(err),
    };
    let token = vault.record.access_token.clone();
    if state.share_ready {
        crate::kind::mining::collect::settle(client, &token).await?;
    }

    let ends_at = if state.session_active && state.ends_at > now() {
        ly(&format!(
            "The running round still ends at {}",
            short_time(state.ends_at)
        ));
        state.ends_at
    } else {
        start::run(client, &token).await?.ends_at
    };

    let tasks_done = tasks(client, &token).await?;
    lg(&format!(
        "Cycle handled {}, next round {}",
        crate::shared::log::plural(tasks_done, "task", "tasks"),
        short_time(ends_at)
    ));
    Ok(())
}

pub(crate) async fn renew_and_save(
    client: &reqwest::Client,
    root: &std::path::Path,
    vault: &mut Vault,
) -> AppResult<()> {
    let adopted = adopt_newer_saved(root, vault)?;
    vault.refresh_grant();
    let legacy = vault.grant == Grant::Unsigned && crate::vault::grant::is_legacy(&vault.record);
    if vault.grant == Grant::Unsigned && !legacy {
        return Err(AppError::refused(format!(
            "Stored session for {} needs fresh login",
            vault.masked()
        )));
    }
    if legacy && access_still_valid(vault) {
        return sign_pending(client, root, vault).await;
    }
    if vault.grant == Grant::Pending {
        sign_pending(client, root, vault).await?;
    }
    if !worth_renewing(vault) && access_still_valid(vault) {
        let _ = adopted;
        return Ok(());
    }
    ly("Refreshing the stored session for this cycle");
    let prev_payload = if legacy {
        String::new()
    } else if vault.grant == Grant::Pending {
        vault.record.grant_prev_payload.clone()
    } else {
        crate::vault::grant::payload(&vault.gmail, &vault.record)
    };
    let prev_signature = if legacy {
        String::new()
    } else if vault.grant == Grant::Pending {
        vault.record.grant_prev_signature.clone()
    } else {
        vault.record.grant_signature.clone()
    };
    let renewed = match refresh::renew(client, &vault.record.refresh_token).await {
        Ok(renewed) => renewed,
        Err(err) if access_still_valid(vault) => {
            ly("Session renewal refused using current access token");
            let _ = err;
            return Ok(());
        }
        Err(err) => return Err(err),
    };
    vault.record.access_token = renewed.access_token;
    vault.record.refresh_token = renewed.refresh_token;
    vault.record.expires_at = renewed.expires_at;
    vault.record.saved_at = now();
    vault.record.grant_signature.clear();
    vault.record.grant_prev_payload = prev_payload;
    vault.record.grant_prev_signature = prev_signature;
    vault.refresh_grant();
    vault.write(root)?;
    sign_pending(client, root, vault).await
}

pub(crate) async fn sign_pending(
    client: &reqwest::Client,
    root: &std::path::Path,
    vault: &mut Vault,
) -> AppResult<()> {
    vault.refresh_grant();
    if vault.grant == Grant::Signed {
        return Ok(());
    }
    if vault.grant == Grant::Unsigned && crate::vault::grant::is_legacy(&vault.record) {
        let (signature, subject) =
            match crate::auth::broker::sign_legacy(client, &vault.gmail, &vault.record).await {
                Ok(signed) => signed,
                Err(_) if access_still_valid(vault) => {
                    ly("Server signing refused, continuing this cycle unsigned");
                    return Ok(());
                }
                Err(err) => return Err(err),
            };
        vault.record.subject = subject;
        vault.record.grant_signature = signature;
        vault.record.grant_prev_payload.clear();
        vault.record.grant_prev_signature.clear();
        vault.refresh_grant();
        vault.write(root)?;
        return Ok(());
    }
    if vault.grant == Grant::Unsigned {
        return Err(AppError::refused(format!(
            "Stored session for {} needs fresh login",
            vault.masked()
        )));
    }
    let signature =
        match crate::auth::broker::sign_renewal(client, &vault.gmail, &vault.record).await {
            Ok(signature) => signature,
            Err(_) if access_still_valid(vault) => {
                ly("Server signing refused, continuing this cycle unsigned");
                return Ok(());
            }
            Err(err) => return Err(err),
        };
    vault.record.grant_signature = signature;
    vault.record.grant_prev_payload.clear();
    vault.record.grant_prev_signature.clear();
    vault.refresh_grant();
    vault.write(root)?;
    Ok(())
}

fn refused_read(err: &crate::shared::faults::AppError) -> bool {
    err.to_string().contains("refused while reading mining")
}

async fn tasks(client: &reqwest::Client, token: &str) -> AppResult<usize> {
    let list = match board::read(client, token).await {
        Ok(list) => list,
        Err(err) => {
            lr(&err.to_string());
            return Ok(0);
        }
    };
    let mut handled = 0usize;
    for task in &list {
        let mut opened = false;
        if claim::worth_opening(task) {
            if let Err(err) = claim::open(client, token, task).await {
                lr(&err.to_string());
                continue;
            }
            opened = true;
        }
        if claim::worth_claiming_now(task, opened) {
            match claim::claim(client, token, task).await {
                Ok(Some(_)) => handled += 1,
                Ok(None) => {}
                Err(err) => lr(&err.to_string()),
            }
        }
    }
    Ok(handled)
}

fn worth_renewing(vault: &Vault) -> bool {
    refresh::due(vault.record.expires_at) || !vault.record.access_token.contains('.')
}

fn access_still_valid(vault: &Vault) -> bool {
    vault.record.access_token.contains('.') && vault.record.expires_at > now()
}

fn adopt_newer_saved(root: &std::path::Path, vault: &mut Vault) -> AppResult<bool> {
    let saved = Vault::read_all(root)?;
    if let Some(newer) = saved
        .into_iter()
        .filter(|other| other.same_account(vault))
        .max_by_key(|other| other.record.saved_at)
    {
        if newer.record.saved_at > vault.record.saved_at
            && newer.record.refresh_token != vault.record.refresh_token
            && (newer.grant != Grant::Unsigned || crate::vault::grant::is_legacy(&newer.record))
        {
            ly("A newer saved session replaces the stale one");
            *vault = newer;
            return Ok(true);
        }
    }
    Ok(false)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::vault::Record;

    fn vault_with(access_token: &str, expires_at: i64) -> Vault {
        Vault {
            gmail: "someone@gmail.com".to_string(),
            record: Record {
                access_token: access_token.to_string(),
                expires_at,
                ..Record::default()
            },
            grant: Grant::Unsigned,
        }
    }

    #[test]
    fn a_fresh_api_token_is_not_renewed_on_refusal() {
        assert!(!worth_renewing(&vault_with("a.b.c", now() + 3600)));
    }

    #[test]
    fn an_opaque_token_is_renewed_on_refusal() {
        assert!(worth_renewing(&vault_with("opaque", now() + 3600)));
    }

    #[test]
    fn an_expiring_token_is_renewed_on_refusal() {
        assert!(worth_renewing(&vault_with("a.b.c", now())));
    }

    #[test]
    fn a_valid_legacy_token_migrates_before_renewal() {
        assert!(access_still_valid(&vault_with("a.b.c", now() + 60)));
        assert!(!access_still_valid(&vault_with("a.b.c", now() - 60)));
        assert!(!access_still_valid(&vault_with("opaque", now() + 3600)));
    }
}
