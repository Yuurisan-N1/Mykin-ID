use crate::config::egress::Proxy;
use crate::kind::mining::start;
use crate::kind::tasks::board;
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{gap, lg, ly};
use crate::vault::Vault;

pub async fn execute(
    root: &std::path::Path,
    proxies: &[Proxy],
    selector: Option<&str>,
) -> AppResult<()> {
    let accounts = Vault::pick(Vault::read_all(root)?, selector)?;
    if accounts.is_empty() {
        return Err(AppError::vault(
            "no stored session was found so the probe has nothing to read",
        ));
    }
    for (slot, (index, vault)) in accounts.iter().enumerate() {
        if slot > 0 {
            gap();
        }
        let route = crate::runner::cycle::proxy_for(proxies, *index);
        if let Some(route) = route {
            ly(&format!("Using proxy {}", route.masked()));
        }
        let client = crate::runner::cycle::build_client(route)?;
        let token = vault.record.access_token.clone();
        ly(&format!(
            "Probe reads the stored session of {}",
            vault.masked()
        ));
        let state = start::read(&client, &token).await?;
        lg(&format!(
            "Mining reads day {} at {:.2} per hour",
            state.mining_days, state.rate
        ));
        let list = board::read(&client, &token).await?;
        let open = list.iter().filter(|task| task.open()).count();
        let ready = list.iter().filter(|task| task.claimable()).count();
        lg(&format!(
            "Task list has {} with {} open {} ready",
            crate::shared::log::plural(list.len(), "task", "tasks"),
            open,
            ready
        ));
    }
    Ok(())
}
