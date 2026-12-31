use std::sync::atomic::{AtomicBool, Ordering};
use std::sync::Arc;

use crate::config::egress::Proxy;
use crate::config::settings::Settings;
use crate::runner::flow;
use crate::shared::faults::{AppError, AppResult};
use crate::shared::log::{countdown, gap, lr, ly};
use crate::vault::Vault;

pub fn build_client(route: Option<&Proxy>) -> AppResult<reqwest::Client> {
    let mut builder = reqwest::Client::builder()
        .timeout(std::time::Duration::from_secs(60))
        .connect_timeout(std::time::Duration::from_secs(20))
        .user_agent(crate::config::endpoints::AGENT);
    if let Some(proxy) = route {
        let wrapped = reqwest::Proxy::all(proxy.url())
            .map_err(|_| AppError::settings("The proxy address could not be wrapped"))?;
        builder = builder.proxy(wrapped);
    }
    builder
        .build()
        .map_err(|_| AppError::link("The http client could not be built"))
}

pub fn proxy_for(proxies: &[Proxy], index: usize) -> Option<&Proxy> {
    if proxies.is_empty() {
        None
    } else {
        proxies.get(index % proxies.len())
    }
}

pub async fn run(
    root: std::path::PathBuf,
    settings: &Settings,
    proxies: &[Proxy],
    selector: Option<&str>,
) -> AppResult<()> {
    let stop = Arc::new(AtomicBool::new(false));
    let flag = stop.clone();
    if ctrlc::set_handler(move || {
        flag.store(true, Ordering::SeqCst);
        lr("Script stopped by user");
        std::process::exit(0);
    })
    .is_err()
    {
        lr("The interrupt handler could not be installed");
    }

    let mut round = 0usize;
    let mut first_block = true;
    loop {
        if stop.load(Ordering::SeqCst) {
            lr("Script stopped by user");
            return Ok(());
        }
        let accounts = Vault::pick(Vault::read_all(&root)?, selector)?;
        if accounts.is_empty() {
            return Err(AppError::vault("No stored session exists, run login first"));
        }
        round += 1;
        for (index, vault) in accounts {
            if stop.load(Ordering::SeqCst) {
                lr("Script stopped by user");
                return Ok(());
            }
            if !first_block {
                gap();
            }
            first_block = false;
            ly(&format!("Starting automation cycle number {}", round));
            let route = proxy_for(proxies, index);
            if let Some(route) = route {
                ly(&format!(
                    "This account is using proxy {} now",
                    route.masked()
                ));
            }
            let client = build_client(route)?;
            if let Err(err) = flow::cycle_account(&client, &root, vault).await {
                lr(&err.to_string());
            }
        }
        if countdown(settings.sleep_seconds(), &stop).await {
            lr("Script stopped by user");
            return Ok(());
        }
        crate::entry::banner::print_banner();
        first_block = true;
    }
}

pub fn read_proxies(root: &std::path::Path) -> AppResult<Vec<Proxy>> {
    let path = root.join("proxy.txt");
    match std::fs::read_to_string(&path) {
        Ok(text) => Proxy::read_file(&text),
        Err(err) if err.kind() == std::io::ErrorKind::NotFound => Ok(Vec::new()),
        Err(_) => Err(AppError::settings("proxy.txt could not be read from disk")),
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn proxies_follow_the_account_order() {
        let list = Proxy::read_file("http://1.2.3.4:8080\nhttp://5.6.7.8:8080\n").unwrap();
        assert_eq!(proxy_for(&list, 0).unwrap().host, "1.2.3.4");
        assert_eq!(proxy_for(&list, 1).unwrap().host, "5.6.7.8");
        assert_eq!(proxy_for(&list, 2).unwrap().host, "1.2.3.4");
        assert!(proxy_for(&[], 0).is_none());
    }
}
