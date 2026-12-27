use serde_json::Value;

use crate::shared::faults::{AppError, AppResult};

pub struct Tokens {
    pub access_token: String,
    pub refresh_token: String,
    pub id_token: String,
    pub expires_at: i64,
}

pub fn read_tokens(text: &str) -> AppResult<Tokens> {
    let value: Value = serde_json::from_str(text)
        .map_err(|_| AppError::refused("the token reply could not be read"))?;
    let access_token = value
        .get("access_token")
        .and_then(|item| item.as_str())
        .unwrap_or("")
        .to_string();
    if access_token.is_empty() {
        return Err(AppError::refused("the token reply carried no access token"));
    }
    let refresh_token = value
        .get("refresh_token")
        .and_then(|item| item.as_str())
        .unwrap_or("")
        .to_string();
    let id_token = value
        .get("id_token")
        .and_then(|item| item.as_str())
        .unwrap_or("")
        .to_string();
    let expires_in = value
        .get("expires_in")
        .and_then(|item| item.as_u64())
        .unwrap_or(3600) as i64;
    let now = crate::shared::log::now();
    Ok(Tokens {
        access_token,
        refresh_token,
        id_token,
        expires_at: now + expires_in,
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_token_reply_keeps_the_expiry() {
        let tokens = read_tokens(
            r#"{"access_token":"a","refresh_token":"r","id_token":"i","expires_in":120}"#,
        )
        .unwrap();
        assert_eq!(tokens.access_token, "a");
        assert_eq!(tokens.refresh_token, "r");
        assert_eq!(tokens.id_token, "i");
        assert!(tokens.expires_at > crate::shared::log::now());
    }

    #[test]
    fn a_token_reply_without_a_token_is_refused() {
        assert!(read_tokens(r#"{"error":"invalid_grant"}"#).is_err());
        assert!(read_tokens("nope").is_err());
    }
}
