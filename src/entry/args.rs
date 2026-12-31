#[derive(Debug, Clone, PartialEq)]
pub enum Command {
    Login,
    Run(Option<String>),
    Once(Option<String>),
    Session,
    Accounts,
    Probe(Option<String>),
    Onboard(Option<String>, Option<String>, Option<String>),
    Selftest,
    Help,
}

pub fn parse(raw: &[String]) -> Command {
    let head = raw.first().map(|value| value.as_str()).unwrap_or("run");
    let pick = raw.get(1).cloned();
    match head {
        "login" => Command::Login,
        "run" => Command::Run(pick),
        "once" => Command::Once(pick),
        "session" => Command::Session,
        "accounts" => Command::Accounts,
        "probe" => Command::Probe(pick),
        "onboard" => Command::Onboard(pick, raw.get(2).cloned(), raw.get(3).cloned()),
        "selftest" => Command::Selftest,
        "help" => Command::Help,
        _ => Command::Help,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn words(items: &[&str]) -> Vec<String> {
        items.iter().map(|value| value.to_string()).collect()
    }

    #[test]
    fn no_argument_means_run() {
        assert_eq!(parse(&[]), Command::Run(None));
    }

    #[test]
    fn login_is_its_own_command() {
        assert_eq!(parse(&words(&["login"])), Command::Login);
    }

    #[test]
    fn once_and_probe_are_known() {
        assert_eq!(parse(&words(&["once"])), Command::Once(None));
        assert_eq!(parse(&words(&["probe"])), Command::Probe(None));
        assert_eq!(parse(&words(&["session"])), Command::Session);
        assert_eq!(parse(&words(&["accounts"])), Command::Accounts);
    }

    #[test]
    fn a_selector_rides_with_run_once_and_probe() {
        assert_eq!(
            parse(&words(&["run", "2"])),
            Command::Run(Some("2".to_string()))
        );
        assert_eq!(
            parse(&words(&["once", "a@b.c"])),
            Command::Once(Some("a@b.c".to_string()))
        );
        assert_eq!(
            parse(&words(&["probe", "user-1"])),
            Command::Probe(Some("user-1".to_string()))
        );
    }

    #[test]
    fn onboard_carries_selector_username_and_inviter() {
        assert_eq!(
            parse(&words(&["onboard", "2", "newname", "inviter"])),
            Command::Onboard(
                Some("2".to_string()),
                Some("newname".to_string()),
                Some("inviter".to_string())
            )
        );
    }

    #[test]
    fn an_unknown_word_asks_for_help() {
        assert_eq!(parse(&words(&["wat"])), Command::Help);
    }
}
