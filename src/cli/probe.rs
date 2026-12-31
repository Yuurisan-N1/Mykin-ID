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
        return Err(AppError::vault("No stored session exists for this probe"));
    }
    for (slot, (index, mut vault)) in accounts.into_iter().enumerate() {
        if slot > 0 {
            gap();
        }
        let route = crate::runner::cycle::proxy_for(proxies, index);
        if let Some(route) = route {
            ly(&format!(
                "This account is using proxy {} now",
                route.masked()
            ));
        }
        let client = crate::runner::cycle::build_client(route)?;
        ly(&format!(
            "Probe now reads the stored session of {}",
            vault.masked()
        ));
        if let Err(err) = crate::runner::flow::renew_and_save(&client, root, &mut vault).await {
            crate::shared::log::lr(&err.to_string());
            continue;
        }
        let token = vault.record.access_token.clone();
        let state = start::read(&client, &token).await?;
        lg(&format!(
            "Mining reads day {} at {:.2} per hour",
            state.mining_days, state.rate
        ));
        let list = board::read(&client, &token).await?;
        let open = list.iter().filter(|task| task.open()).count();
        let ready = list.iter().filter(|task| task.claimable()).count();
        lg(&format!(
            "Tasks: {} total, {} open, {} ready now",
            list.len(),
            open,
            ready
        ));
    }
    Ok(())
}
