use crate::auth::refresh;
use crate::kind::mining::start;
use crate::kind::tasks::{board, claim};
use crate::shared::faults::AppResult;
use crate::shared::log::{lg, lr, ly, now, short_time};
use crate::vault::Vault;

pub struct Done {
    pub next_ends_at: i64,
}

pub async fn cycle_account(
    client: &reqwest::Client,
    root: &std::path::Path,
    mut vault: Vault,
) -> AppResult<Done> {
    if refresh::due(vault.record.expires_at) {
        ly(&format!(
            "Stored {} session nears renewal now",
            vault.masked()
        ));
        let renewed = refresh::renew(client, &vault.record.refresh_token).await?;
        vault.record.access_token = renewed.access_token;
        vault.record.refresh_token = renewed.refresh_token;
        vault.record.expires_at = renewed.expires_at;
        vault.record.saved_at = now();
        vault.write(root)?;
    }

    let token = vault.record.access_token.clone();
    ly(&format!("The current cycle starts for {}", vault.masked()));

    let state = start::read(client, &token).await?;
    if state.share_ready {
        crate::kind::mining::collect::settle(client, &token).await?;
    }

    let ends_at = if state.session_active && state.ends_at > now() {
        ly(&format!(
            "Running round ends at {} and this pass keeps it",
            short_time(state.ends_at)
        ));
        state.ends_at
    } else {
        start::run(client, &token).await?.ends_at
    };

    let tasks_done = tasks(client, &token).await?;
    lg(&format!(
        "Cycle handled {} with next round at {}",
        crate::shared::log::plural(tasks_done, "task", "tasks"),
        short_time(ends_at)
    ));
    Ok(Done {
        next_ends_at: ends_at,
    })
}

async fn tasks(client: &reqwest::Client, token: &str) -> AppResult<usize> {
    let list = match board::read(client, token).await {
        Ok(list) => list,
        Err(err) => {
            lr(&format!("Task list failed, {}", err));
            return Ok(0);
        }
    };
    let mut handled = 0usize;
    for task in &list {
        let mut opened = false;
        if claim::worth_opening(task) {
            if let Err(err) = claim::open(client, token, task).await {
                lr(&format!("Task open failed, {}", err));
                continue;
            }
            opened = true;
        }
        if claim::worth_claiming_now(task, opened) {
            match claim::claim(client, token, task).await {
                Ok(Some(_)) => handled += 1,
                Ok(None) => {}
                Err(err) => lr(&format!("Task claim failed, {}", err)),
            }
        }
    }
    Ok(handled)
}
