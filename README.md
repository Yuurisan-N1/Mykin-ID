<div align="center">

<img width="100%" alt="header" src="https://capsule-render.vercel.app/api?type=waving&height=210&text=Mykin%20ID%20Bot&fontAlign=50&fontAlignY=36&fontSize=56&desc=OAuth%20Login%20%7C%20Mining%20and%20Task%20Automation%20for%20Mykin%20ID&descAlign=50&descAlignY=58"/>

<img alt="typing" src="https://readme-typing-svg.demolab.com?font=Inter&size=18&duration=3000&pause=650&center=true&vCenter=true&width=900&lines=Google+OAuth+Login+%7C+Android+and+Extension+Catcher;Auto+Mining+%7C+Share+Claim+%7C+Task+Board;Multi+Account+%7C+Select+by+Index+or+Email;Geo+Guard+%7C+Proxy+Support"/>

<p>
  <img alt="rust" src="https://img.shields.io/badge/Rust-2021-f74c00?logo=rust&logoColor=white"/>
  <img alt="platform" src="https://img.shields.io/badge/Platform-Mykin%20ID-111111"/>
  <img alt="build" src="https://github.com/Yuurisan-N1/Mykin-ID/actions/workflows/build.yml/badge.svg"/>
  <img alt="proxy" src="https://img.shields.io/badge/Proxy-Supported-111111"/>
  <img alt="author" src="https://img.shields.io/badge/by-Yuurisandesu-111111"/>
</p>

<p>
  <b>Mykin ID Bot</b> is a multi-account automation client for Mykin ID.<br/>
  It signs accounts in through KinID's Google OAuth flow, keeps every session refreshed in a local vault, then on every cycle starts or continues the mining session, claims the finished share, and works through the task board, all across multiple accounts with proxy support and a country guard before anything is attempted.<br/>
  Built and distributed by <b>Yuurisandesu</b>.
</p>

</div>

---

## Table of Contents

- [Requirements](#requirements)
- [Installation](#installation)
- [Logging In](#logging-in)
- [Configuration](#configuration)
- [Running the Bot](#running-the-bot)
- [Run Modes](#run-modes)
- [Features](#features)
- [File Structure](#file-structure)
- [Disclaimer](#disclaimer)

---

## Requirements

- Git
- A supported platform: Linux x86_64, Windows x86_64, or macOS Apple Silicon
- A desktop browser with the Mykin Catcher extension loaded, or an Android phone with the Mykin Catcher app installed, to finish the OAuth sign in step

No compiler or runtime is needed to run the prebuilt binary. Building from source needs a full Rust toolchain.

---

## Installation

**Clone the repository:**

```bash
git clone https://github.com/Yuurisan-N1/Mykin-ID.git
cd Mykin-ID
```

**Download the binary for your platform from the latest release:**

https://github.com/Yuurisan-N1/Mykin-ID/releases/latest

| File | Platform | Link |
|---|---|---|
| `mykin-id-linux-x86_64` | Linux x86_64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest/download/mykin-id-linux-x86_64) |
| `mykin-id-macos-aarch64` | macOS Apple Silicon | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest/download/mykin-id-macos-aarch64) |
| `mykin-id-windows-x86_64.exe` | Windows x86_64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest/download/mykin-id-windows-x86_64.exe) |

Place the downloaded binary in the same folder as `config.json`.

**Linux / macOS, mark executable:**

```bash
chmod +x mykin-id-linux-x86_64
```

> Building from source with `./run.sh build` will not succeed as is. Several source files that the OAuth login, the mining and task modules, and the API endpoints depend on are listed in `.gitignore` and are not part of this repository. The prebuilt binaries above are built from the complete source and are the supported way to run this bot.

---

## Logging In

Every account needs one Google OAuth sign in through KinID before it can run, and this bot cannot finish that sign in by itself. The Android app or the Chrome extension in this same repository is required every time `login` is used, there is no way around installing one of them first.

**Why an app or an extension is required:**

The bot runs a local Rust process with no browser of its own, but Google's OAuth consent screen can only redirect back to something a browser can open. KinID solves this by redirecting to a `kinapp://callback?code=...&state=...` address once sign in is approved, a custom link with no real page behind it. A plain browser has nothing registered for that address and just shows an error, with the authorization code sitting uselessly in a dead link.

The Android app and the Chrome extension both exist only to solve this one problem: they register themselves as the handler for `kinapp://callback` links. The moment that address appears, either of them reads the code and the state out of it and sends them straight to the callback server the Rust bot is waiting on, which is what actually exchanges the code for the real access token, refresh token, and ID token before handing them back to `login`. Nothing about the token exchange itself happens inside the app or the extension, they are purely the piece that catches a link neither the browser nor the Rust process can catch on their own and relays it onward.

**Step one, install a catcher:**

Install the Android app from [android/README.md](android/README.md) on the phone that will do the sign in, or load the Chrome extension from [extension/README.md](extension/README.md) into the desktop browser that will do the sign in. Either one works, a login attempt with neither installed will simply fail once the OAuth flow redirects.

**Step two, start the login:**

```bash
./run.sh login
```

The bot prints a short sign in link and asks you to open it.

**Step three, open the link:**

Open the printed link on the phone with the app installed, or in the desktop browser with the extension loaded and its side panel open. Finish the Google sign in normally. The app or the extension catches the `kinapp://callback` redirect in the background and forwards it on its own, nothing needs to be copied by hand.

**Step four, wait for confirmation:**

The terminal where `login` is still running prints the stored account once the callback has been forwarded and the callback server has exchanged the code for tokens. The session is saved to `session.json`, which holds owner only file permission.

Run `login` again for every additional account. Existing accounts in `session.json` stay untouched, the new one is simply added alongside them.

---

## Configuration

### 1. Bot Settings (config.json)

`sleep_seconds` controls how many seconds the bot waits between cycles. The value is clamped between 60 and 86400 seconds. The default is 3600 (one hour). If `config.json` is missing it is created automatically.

### 2. Proxy (proxy.txt)

Fill `proxy.txt` with proxies, one per line (optional, leave empty to connect directly):

```
http://user:pass@host:port
socks5://user:pass@host:port
```

Proxies are paired to accounts by index. Credentials are masked before logging.

---

## Running the Bot

Make `run.sh` executable first (Linux / macOS):

```bash
chmod +x run.sh
```

Then choose a mode:

```bash
./run.sh login           # start the OAuth login flow for one more account
./run.sh run             # repeating cycles across every stored account, foreground
./run.sh run 2           # repeating cycles for account number 2 only
./run.sh once            # a single pass across every stored account, then exit
./run.sh once a@b.c      # a single pass for the account with that email only
./run.sh session         # list every stored account and when its session ends
./run.sh probe           # read mining state and task counts for every account, nothing is claimed
./run.sh selftest        # offline checks of the vault and the OAuth link, no network
./run.sh bg              # run in background inside a screen session, logs to mykin-id.log
./run.sh screen          # attach to the running background session
./run.sh stop            # stop the background session
```

For background mode, tail the log anytime:

```bash
tail -f mykin-id.log
```

Press `Ctrl+C` once to stop the bot cleanly when running in foreground.

### Manual run

```bash
# Linux / macOS
./mykin-id-linux-x86_64 run

# Windows
.\mykin-id-windows-x86_64.exe run
```

---

## Run Modes

| Mode | Command | Description |
|---|---|---|
| login | `mykin-id login` | Start the OAuth login flow and add one account to session.json |
| run | `mykin-id run [selector]` | Repeating cycles with sleep between them, across every account or the one matched by selector |
| once | `mykin-id once [selector]` | A single pass across every account or the one matched by selector, then exit |
| session | `mykin-id session` | List every stored account and its session timing |
| accounts | `mykin-id accounts` | Same as session |
| probe | `mykin-id probe [selector]` | Read mining state and task counts without claiming anything |
| selftest | `mykin-id selftest` | Offline checks of the vault and the OAuth link, no network |
| help | `mykin-id help` | List every command |

A selector can be a one based account number, such as `2`, or an email address. Leaving it out always means every stored account.

---

## Features

### Google OAuth Login
Accounts sign in through KinID's own Google OAuth flow with PKCE. The bot opens the authorization request, prints the short sign in link, and waits for the callback to be forwarded by the Android app or the Chrome extension before it is considered complete.

### Geo Guard
Before a login attempt and before any run, once, or probe cycle, the bot checks the current exit IP against three different lookup services in turn and refuses to continue from a blocked country or a detected VPN or hosting provider. This check runs per proxy, so switching the active proxy can change the outcome.

### Encrypted Session Vault
Every stored account's access token, refresh token, ID token, and device id are kept in `session.json`, written with owner only file permission. A session nearing its end is renewed automatically before it is used.

### Multi Account Selection
Any run, once, or probe call can target every stored account or a single one, chosen either by its one based position in `session.json` or by its email address directly.

### Auto Mining
On every cycle the bot reads the current mining state. If no session is running, a new one is started; if one is already running, the bot waits for it instead of starting a second one.

### Share Claim
When the running mining session reports a ready, unclaimed share, the bot claims it before moving on to the task board.

### Task Board
The bot reads every task on the account's board. Tasks already in a claimable state are claimed directly; tasks still open are worked through first using the ticket the server provides, then claimed once they report completion. A task that still requires a manual action, such as joining a channel, is skipped rather than retried forever.

### Session Timing Report
Both `session` and `probe` report exactly when a stored session was saved and when it is set to expire, so a session nearing renewal can be spotted at a glance.

### Proxy Support
Proxies are loaded from `proxy.txt` and assigned to accounts by position. Running without proxies is fully supported.

### Auto Countdown
Between cycles in run mode the bot shows a live countdown until the next cycle starts.

### Android App and Chrome Extension
This repository also ships a small Android app and a Chrome extension, both named Mykin Catcher, whose only job is to catch the `kinapp://callback` OAuth redirect that a plain browser cannot open, and forward it back to this bot automatically. See their own README files for details.

---

## File Structure

```text
Mykin-ID/
├── .github/
│   └── workflows/
│       ├── build.yml                    # CI (not triggered, several gitignored source files break the build)
│       └── build-apk.yml                # CI: builds the Mykin Catcher Android APK when android/ changes
├── android/
│   ├── res/                             # App icon at every density
│   ├── src/com/yuurisan/kincatcher/
│   │   └── MainActivity.java            # Callback catcher and plain home screen (distributed separately)
│   ├── AndroidManifest.xml              # App identity, intent filters, kinapp scheme registration
│   ├── icon-512.png                     # Source icon at full resolution
│   └── README.md                        # Android app documentation
├── extension/
│   ├── icons/                           # Toolbar and panel icons
│   ├── background.js                    # Service worker: redirect listeners, callback forwarding (distributed separately)
│   ├── lib.js                           # Shared callback URL parser and validator (distributed separately)
│   ├── manifest.json                    # Extension manifest, permissions, side panel registration
│   ├── sidepanel.html                   # Side panel markup and inline styles
│   ├── sidepanel.js                     # Side panel status display and manual fallback handler
│   └── README.md                        # Chrome extension documentation
├── assets/
│   ├── icon.ico                         # Windows binary icon
│   └── icon.png                         # App icon
├── src/
│   ├── auth/
│   │   ├── broker.rs                    # OAuth ticket open and wait against the callback server (distributed separately)
│   │   ├── link.rs                      # PKCE pair and authorization URL builder (distributed separately)
│   │   ├── mod.rs
│   │   ├── poll.rs                      # Callback delivery poller
│   │   └── refresh.rs                   # Access token refresh against the refresh token
│   ├── cli/
│   │   ├── dispatch.rs                  # Command router, geo guard selector
│   │   ├── login.rs                     # Login command: OAuth flow and vault save (distributed separately)
│   │   ├── mod.rs
│   │   ├── once.rs                      # Once mode: a single pass across selected accounts
│   │   ├── probe.rs                     # Probe mode: mining and task state read, nothing claimed
│   │   ├── selftest.rs                  # Offline self-test checks
│   │   └── session.rs                   # Session and accounts command: list every stored account
│   ├── config/
│   │   ├── egress.rs                    # Proxy loader, picker, and masked display
│   │   ├── endpoints.rs                 # Base URLs and API path constants (distributed separately)
│   │   ├── mod.rs
│   │   └── settings.rs                  # Config schema, sleep setting, and validation
│   ├── entry/
│   │   ├── args.rs                      # CLI command parser
│   │   ├── banner.rs                    # ASCII banner and terminal title
│   │   └── mod.rs
│   ├── kind/
│   │   ├── mining/
│   │   │   ├── collect.rs               # Share claim request (distributed separately)
│   │   │   ├── mod.rs                   # Mining state parser (distributed separately)
│   │   │   └── start.rs                 # Mining session start and read (distributed separately)
│   │   ├── tasks/
│   │   │   ├── board.rs                 # Task list fetch and state parser (distributed separately)
│   │   │   ├── claim.rs                 # Task open and claim requests (distributed separately)
│   │   │   └── mod.rs
│   │   └── mod.rs
│   ├── runner/
│   │   ├── cycle.rs                     # Run loop, client builder, proxy selector
│   │   ├── flow.rs                      # Per-account pipeline: mining, share claim, task board
│   │   └── mod.rs
│   ├── shared/
│   │   ├── faults/
│   │   │   ├── kind.rs                  # Error types
│   │   │   └── mod.rs
│   │   ├── log/
│   │   │   ├── mod.rs
│   │   │   ├── report.rs                # Colored log helpers and masking
│   │   │   └── text.rs                  # Text cleaning helpers
│   │   ├── geo.rs                       # Country and VPN guard against three lookup services
│   │   └── mod.rs
│   ├── vault/
│   │   ├── cipher.rs                    # Session file encryption at rest
│   │   ├── mod.rs
│   │   └── store.rs                     # session.json row model, read, write, and account selection (distributed separately)
│   └── main.rs                          # Entry point and mode dispatch
├── .gitignore
├── build.rs                             # Build script: embeds icon into Windows binary
├── Cargo.lock
├── Cargo.toml                           # Project manifest and dependencies
├── config.json                          # Sleep duration setting
├── HOWTO.txt                            # Quick start guide
├── LICENSE                              # License file
├── Makefile                             # make targets: build, release, run, start, clean, size
├── README.md                            # This file
├── run.sh                               # Run helper: login, run, once, session, probe, selftest, bg, screen, stop, build
├── proxy.txt                            # Proxy list (optional)
└── session.json                         # Encrypted account vault (auto-generated)
```

---

## Disclaimer

This tool is built for educational and technical exploration purposes. Use it wisely and at your own responsibility.

---

<div align="center">
<img width="100%" alt="footer" src="https://capsule-render.vercel.app/api?type=waving&height=120&section=footer"/>
</div>