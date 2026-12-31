use crate::config::egress::Proxy;
use crate::entry::args::Command;
use crate::shared::faults::AppResult;
use crate::shared::log::ly;

#[derive(Debug, Clone, Copy, PartialEq)]
pub enum Guard {
    Login,
    Country,
    None,
}

pub fn guard_of(command: &Command) -> Guard {
    match command {
        Command::Login => Guard::Login,
        Command::Run(_) | Command::Once(_) | Command::Probe(_) | Command::Onboard(_, _, _) => Guard::Country,
        _ => Guard::None,
    }
}

pub async fn run(root: &std::path::Path, proxies: &[Proxy], command: Command) -> AppResult<()> {
    let refused = match guard_of(&command) {
        Guard::Login => crate::shared::geo::blocked().await,
        Guard::Country => crate::shared::geo::blocked_country().await,
        Guard::None => false,
    };
    if refused {
        return Ok(());
    }
    match command {
        Command::Login => {
            let client = crate::runner::cycle::build_client(proxies.first())?;
            crate::cli::login::execute(root, &client).await
        }
        Command::Once(pick) => crate::cli::once::execute(root, proxies, pick.as_deref()).await,
        Command::Session => crate::cli::session::execute(root),
        Command::Accounts => crate::cli::session::execute(root),
        Command::Probe(pick) => crate::cli::probe::execute(root, proxies, pick.as_deref()).await,
        Command::Onboard(pick, username, inviter) => {
            match (pick, username, inviter) {
                (Some(pick), Some(username), Some(inviter)) => {
                    crate::cli::onboard::execute(root, proxies, &pick, &username, &inviter).await
                }
                _ => {
                    ly("onboard needs selector username and inviter names");
                    Ok(())
                }
            }
        }
        Command::Selftest => crate::cli::selftest::execute().await,
        Command::Run(pick) => {
            let settings = crate::config::Settings::read(&root.join("config.json"))?;
            crate::runner::cycle::run(root.to_path_buf(), &settings, proxies, pick.as_deref()).await
        }
        Command::Help => {
            ly("Mykin ID commands available for this bot today");
            ly("login adds one more account into session.json");
            ly("accounts lists every stored account with its expiry");
            ly("run runs every stored account in turn repeatedly");
            ly("run 2 runs one chosen account only");
            ly("once runs every stored account one pass");
            ly("once 2 runs only account 2 one pass");
            ly("session shows every stored account with expiry");
            ly("probe reads mining and tasks for every account");
            ly("probe 2 reads mining for account 2 only");
            ly("onboard 2 name inviter sets username referral");
            ly("selftest checks the vault and the OAuth link");
            Ok(())
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn login_is_fully_guarded_and_mining_is_country_only() {
        assert_eq!(guard_of(&Command::Login), Guard::Login);
        assert_eq!(guard_of(&Command::Run(None)), Guard::Country);
        assert_eq!(
            guard_of(&Command::Run(Some("2".to_string()))),
            Guard::Country
        );
        assert_eq!(guard_of(&Command::Once(None)), Guard::Country);
        assert_eq!(guard_of(&Command::Probe(None)), Guard::Country);
        assert_eq!(guard_of(&Command::Session), Guard::None);
        assert_eq!(guard_of(&Command::Accounts), Guard::None);
    }
}
