mod auth;
mod cli;
mod config;
mod entry;
mod kind;
mod runner;
mod shared;
mod vault;

use entry::args::{parse, Command};
use shared::faults::AppResult;

#[tokio::main]
async fn main() {
    shared::log::arm();
    entry::banner::print_banner();

    let root = std::env::current_dir().unwrap_or_else(|_| ".".into());
    let raw: Vec<String> = std::env::args().skip(1).collect();
    let code = match launch(&root, &raw).await {
        Ok(()) => 0,
        Err(err) => {
            shared::log::lr(&format!(
                "The whole run stopped because {}",
                shared::log::clean_text(&err.to_string(), "of an unknown fault")
            ));
            1
        }
    };
    std::process::exit(code);
}

async fn launch(root: &std::path::Path, raw: &[String]) -> AppResult<()> {
    let proxies = runner::cycle::read_proxies(root)?;
    let command = parse(raw);
    if command == Command::Help {
        return cli::dispatch::run(root, &[], command).await;
    }
    cli::dispatch::run(root, &proxies, command).await
}
