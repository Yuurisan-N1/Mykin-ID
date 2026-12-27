use crate::shared::faults::AppResult;
use crate::shared::log::{gap, lg, ly, plural, short_time};
use crate::vault::Vault;

pub fn execute(root: &std::path::Path) -> AppResult<()> {
    let accounts = Vault::read_all(root)?;
    if accounts.is_empty() {
        ly("No session file exists before login");
        return Ok(());
    }
    lg(&format!(
        "session.json holds {}",
        plural(accounts.len(), "account", "accounts")
    ));
    for (index, vault) in accounts.iter().enumerate() {
        if index > 0 {
            gap();
        }
        lg(&format!("Account {}: {}", index + 1, vault.masked()));
        lg(&format!(
            "It ends at {} and was saved at {}",
            short_time(vault.record.expires_at),
            short_time(vault.record.saved_at)
        ));
        if vault.fresh(crate::shared::log::now()) {
            lg("Stored session remains inside its life");
        } else {
            ly("Stored session nears its end and renews");
        }
    }
    Ok(())
}
