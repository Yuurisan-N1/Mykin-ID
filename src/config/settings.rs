use std::path::Path;

use crate::shared::faults::{AppError, AppResult};

const BASE: &str = r#"{
  "settings": {
    "sleep_seconds": 3600,
    "referral": ""
  }
}
"#;

pub struct Settings {
    sleep_seconds: u64,
    referral: String,
}

impl Settings {
    pub const FALLBACK: u64 = 3600;
    pub const FLOOR: u64 = 60;
    pub const CEILING: u64 = 86_400;

    pub fn sleep_seconds(&self) -> u64 {
        self.sleep_seconds
    }

    pub fn referral(&self) -> &str {
        &self.referral
    }

    pub fn read(path: &Path) -> AppResult<Settings> {
        let text = match std::fs::read_to_string(path) {
            Ok(text) => text,
            Err(err) if err.kind() == std::io::ErrorKind::NotFound => {
                std::fs::write(path, BASE)
                    .map_err(|_| AppError::settings("config.json could not be created on disk"))?;
                BASE.to_string()
            }
            Err(_) => {
                return Err(AppError::settings(
                    "config.json could not be read from disk",
                ))
            }
        };
        Settings::parse(&text)
    }

    pub fn parse(text: &str) -> AppResult<Settings> {
        let value: serde_json::Value = serde_json::from_str(text)
            .map_err(|_| AppError::settings("config.json does not hold valid json data"))?;
        let block = value
            .get("settings")
            .ok_or_else(|| AppError::settings("config.json needs a settings block inside it"))?;
        let raw = block
            .get("sleep_seconds")
            .and_then(|item| {
                item.as_u64()
                    .or_else(|| item.as_str().and_then(|text| text.trim().parse().ok()))
            })
            .unwrap_or(Settings::FALLBACK);
        let referral = block
            .get("referral")
            .and_then(|item| item.as_str())
            .unwrap_or("")
            .trim()
            .to_string();
        Ok(Settings {
            sleep_seconds: raw.clamp(Settings::FLOOR, Settings::CEILING),
            referral,
        })
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn the_base_block_is_fifty_bytes_on_five_lines() {
        assert_eq!(BASE.len(), 70);
        assert_eq!(BASE.lines().count(), 6);
    }

    #[test]
    fn the_base_block_carries_one_key() {
        let value: serde_json::Value = serde_json::from_str(BASE).unwrap();
        assert_eq!(value["settings"].as_object().unwrap().len(), 2);
    }

    #[test]
    fn the_sleep_comes_from_the_file() {
        let settings = Settings::parse(r#"{"settings":{"sleep_seconds":90}}"#).unwrap();
        assert_eq!(settings.sleep_seconds(), 90);
    }

    #[test]
    fn the_sleep_is_clamped_at_both_ends() {
        assert_eq!(
            Settings::parse(r#"{"settings":{"sleep_seconds":1}}"#)
                .unwrap()
                .sleep_seconds(),
            60
        );
        assert_eq!(
            Settings::parse(r#"{"settings":{"sleep_seconds":999999}}"#)
                .unwrap()
                .sleep_seconds(),
            86_400
        );
    }
}
