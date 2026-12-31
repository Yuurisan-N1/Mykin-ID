use thiserror::Error;

#[derive(Debug, Error)]
pub enum AppError {
    #[error("{0}")]
    Settings(String),
    #[error("{0}")]
    Link(String),
    #[error("{0}")]
    Refused(String),
    #[error("{0}")]
    Vault(String),
}

impl AppError {
    pub fn settings(message: impl Into<String>) -> AppError {
        AppError::Settings(message.into())
    }

    pub fn link(message: impl Into<String>) -> AppError {
        AppError::Link(message.into())
    }

    pub fn refused(message: impl Into<String>) -> AppError {
        AppError::Refused(message.into())
    }

    pub fn vault(message: impl Into<String>) -> AppError {
        AppError::Vault(message.into())
    }
}

impl From<reqwest::Error> for AppError {
    fn from(err: reqwest::Error) -> AppError {
        if err.is_timeout() {
            return AppError::Link("The request timed out before an answer arrived".to_string());
        }
        if err.is_connect() {
            return AppError::Link("The connection could not reach the server".to_string());
        }
        AppError::Link("The request stopped before it finished fully".to_string())
    }
}

pub type AppResult<T> = Result<T, AppError>;

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_settings_fault_reads_like_a_sentence() {
        let fault = AppError::settings("config.json could not be read");
        assert_eq!(fault.to_string(), "config.json could not be read");
    }

    #[test]
    fn a_link_fault_keeps_its_words() {
        let fault = AppError::link("The request timed out before an answer arrived");
        assert!(fault.to_string().split(' ').count() >= 5);
    }
}
