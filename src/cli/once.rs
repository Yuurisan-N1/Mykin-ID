use crate::config::egress::Proxy;
use crate::runner::{cycle, flow};
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{gap, lg, ly, short_time};
use crate::vault::Vault;

pub async fn execute(
    root: &std::path::Path,
    proxies: &[Proxy],
    selector: Option<&str>,
) -> AppResult<()> {
    let accounts = Vault::pick(Vault::read_all(root)?, selector)?;
    if accounts.is_empty() {
        return Err(AppError::vault(
            "no stored session was found so the login step has to run first",
        ));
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
            ly(&format!("Using proxy {}", route.masked()));
        }
        let client = cycle::build_client(route)?;
        match flow::cycle_account(&client, root, vault).await {
            Ok(done) => lg(&format!(
                "Cycle ended with next round at {}",
                short_time(done.next_ends_at)
            )),
            Err(err) => crate::shared::log::lr(&format!(
                "The cycle for account {} stopped because {}",
                index + 1,
                err
            )),
        }
    }
    Ok(())
}
