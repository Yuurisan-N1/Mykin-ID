use crate::shared::faults::AppResult;
use crate::shared::log::{gap, lg, ly, plural, short_time};
use crate::vault::{Grant, Vault};

pub fn execute(root: &std::path::Path) -> AppResult<()> {
    let accounts = Vault::read_all(root)?;
    if accounts.is_empty() {
        ly("No session file exists before login yet");
        return Ok(());
    }
    lg(&format!(
        "session.json currently holds {} in total",
        plural(accounts.len(), "account", "accounts")
    ));
    for (index, vault) in accounts.iter().enumerate() {
        if index > 0 {
            gap();
        }
        lg(&format!(
            "Stored account {} uses the address {}",
            index + 1,
            vault.masked()
        ));
        lg(&format!(
            "Expiry {} and saved at {}",
            short_time(vault.record.expires_at),
            short_time(vault.record.saved_at)
        ));
        if vault.grant == Grant::Unsigned {
            ly("Stored legacy session will migrate next cycle");
        } else if vault.grant == Grant::Pending {
            ly("Stored session still waits for server signature");
        } else if vault.fresh(crate::shared::log::now()) {
            lg("Stored session remains inside its useful life");
        } else {
            ly("Stored session nears its end and renews");
        }
    }
    Ok(())
}
