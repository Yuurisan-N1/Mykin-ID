use crate::auth::link::encode;
use crate::config::endpoints::{AUTH, CLIENT_ID, TOKEN};
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{lg, now};

pub struct Renewed {
    pub access_token: String,
    pub refresh_token: String,
    pub expires_at: i64,
}

pub async fn renew(client: &reqwest::Client, refresh_token: &str) -> AppResult<Renewed> {
    let body = format!(
        "grant_type=refresh_token&client_id={}&refresh_token={}",
        CLIENT_ID,
        encode(refresh_token)
    );
    let response = client
        .post(format!("{}{}", AUTH, TOKEN))
        .header("content-type", "application/x-www-form-urlencoded")
        .header("user-agent", crate::config::endpoints::AGENT)
        .body(body)
        .send()
        .await
        .map_err(|_| AppError::link("the renewal request could not reach the server"))?;
    let status_code = response.status().as_u16();
    let text = response.text().await.unwrap_or_default();
    if status_code != 200 {
        return Err(AppError::refused(format!(
            "the stored session could not be renewed, status {}",
            status_code
        )));
    }
    let tokens = crate::auth::poll::read_tokens(&text)?;
    lg("The stored session was renewed again");
    Ok(Renewed {
        access_token: tokens.access_token,
        refresh_token: if tokens.refresh_token.is_empty() {
            refresh_token.to_string()
        } else {
            tokens.refresh_token
        },
        expires_at: tokens.expires_at,
    })
}

pub fn due(expires_at: i64) -> bool {
    expires_at < now() + 120
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_session_inside_the_margin_is_due() {
        assert!(due(now()));
        assert!(due(now() + 30));
        assert!(!due(now() + 3600));
    }
}
