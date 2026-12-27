use crate::config::endpoints::{CLIENT_ID, REDIRECT_URI};
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::lg;
use crate::vault::cipher;

pub async fn execute() -> AppResult<()> {
    let sample = cipher::seal("selftest body")?;
    if cipher::open(&sample)? != "selftest body" {
        return Err(AppError::vault("the vault did not open its own sample"));
    }
    lg("Vault sealed and opened its sample");

    let pair = crate::auth::link::pair();
    let url = crate::auth::link::authorize_url(&pair);
    if !url.contains(CLIENT_ID) || !url.contains("kinapp%3A%2F%2Fcallback") {
        return Err(AppError::settings(
            "the authorize address is missing the client or the scheme",
        ));
    }
    lg(&format!(
        "The authorize address carries {} and {}",
        CLIENT_ID, REDIRECT_URI
    ));

    lg("The selftest finished without any failure");
    Ok(())
}
