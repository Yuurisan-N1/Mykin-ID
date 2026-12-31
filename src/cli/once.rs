use crate::config::egress::Proxy;
use crate::runner::{cycle, flow};
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{gap, ly};
use crate::vault::Vault;

pub async fn execute(
    root: &std::path::Path,
    proxies: &[Proxy],
    selector: Option<&str>,
) -> AppResult<()> {
    let accounts = Vault::pick(Vault::read_all(root)?, selector)?;
    if accounts.is_empty() {
        return Err(AppError::vault("No stored session exists, run login first"));
    }
    for (slot, (index, vault)) in accounts.into_iter().enumerate() {
        if slot > 0 {
            gap();
        }
        let route = cycle::proxy_for(proxies, index);
        ly(&format!(
            "Starting one pass for account {} {}",
            index + 1,
            vault.masked()
        ));
        if let Some(route) = route {
            ly(&format!(
                "This account is using proxy {} now",
                route.masked()
            ));
        }
        let client = cycle::build_client(route)?;
        if let Err(err) = flow::cycle_account(&client, root, vault).await {
            crate::shared::log::lr(&err.to_string());
        }
    }
    Ok(())
}
