use crate::auth::link::encode;
use crate::config::endpoints::{API, AUTH, CLIENT_ID, TOKEN};
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{lg, now};

pub struct Renewed {
    pub access_token: String,
    pub refresh_token: String,
    pub expires_at: i64,
}

pub async fn renew(client: &reqwest::Client, refresh_token: &str) -> AppResult<Renewed> {
    let body = renew_body(refresh_token);
    let response = client
        .post(format!("{}{}", AUTH, TOKEN))
        .header("content-type", "application/x-www-form-urlencoded")
        .header("user-agent", crate::config::endpoints::AGENT)
        .body(body)
        .send()
        .await
        .map_err(|_| AppError::link("The renewal request could not reach the server"))?;
    let status_code = response.status().as_u16();
    let text = response.text().await.unwrap_or_default();
    if status_code != 200 {
        return Err(AppError::refused(format!(
            "Session renewal was refused, status {}{}",
            status_code,
            error_code(&text)
        )));
    }
    let tokens = crate::auth::poll::read_tokens(&text)?;
    lg("The stored session has been renewed again");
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

fn renew_body(refresh_token: &str) -> String {
    format!(
        "grant_type=refresh_token&client_id={}&refresh_token={}&resource={}",
        CLIENT_ID,
        encode(refresh_token),
        encode(API)
    )
}

fn error_code(text: &str) -> String {
    let code = serde_json::from_str::<serde_json::Value>(text)
        .ok()
        .and_then(|value| {
            value
                .get("error")
                .and_then(|item| item.as_str())
                .map(str::to_string)
        })
        .unwrap_or_default();
    if code.is_empty() {
        ", unknown_error".to_string()
    } else {
        format!(", {}", code)
    }
}

pub fn due(expires_at: i64) -> bool {
    expires_at < now() + 120
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn the_renewal_asks_for_the_api_resource() {
        let body = renew_body("a+b/c=");
        assert!(body.contains("resource=https%3A%2F%2Fapi.kinidentity.com"));
        assert!(body.contains("refresh_token=a%2Bb%2Fc%3D"));
    }

    #[test]
    fn a_refusal_names_its_error_code() {
        assert_eq!(
            error_code(r#"{"error":"invalid_grant"}"#),
            ", invalid_grant"
        );
        assert_eq!(error_code("nope"), ", unknown_error");
    }

    #[test]
    fn a_session_inside_the_margin_is_due() {
        assert!(due(now()));
        assert!(due(now() + 30));
        assert!(!due(now() + 3600));
    }
}
