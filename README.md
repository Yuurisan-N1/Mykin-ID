<div align="center">

<img width="100%" alt="header" src="https://capsule-render.vercel.app/api?type=waving&height=210&text=Mykin%20ID%20Bot&fontAlign=50&fontAlignY=36&fontSize=56&desc=OAuth%20Login%20%7C%20Mining%20and%20Task%20Automation%20for%20Mykin%20ID&descAlign=50&descAlignY=58"/>

<img alt="typing" src="https://readme-typing-svg.demolab.com?font=Inter&size=18&duration=3000&pause=650&center=true&vCenter=true&width=900&lines=Google+OAuth+Login+%7C+Android+and+Extension+Catcher;Auto+Mining+%7C+Share+Claim+%7C+Task+Board;Multi+Account+%7C+Select+by+Index+or+Email;Geo+Guard+%7C+Proxy+Support"/>

<p>
  <img alt="rust" src="https://img.shields.io/badge/Rust-2021-f74c00?logo=rust&logoColor=white"/>
  <img alt="java" src="https://img.shields.io/badge/Java-Android%20App-f89820?logo=openjdk&logoColor=white"/>
  <img alt="android" src="https://img.shields.io/badge/Android-Mykin%20Catcher-3ddc84?logo=android&logoColor=white"/>
  <img alt="extension" src="https://img.shields.io/badge/Extension-Chrome-4285f4?logo=googlechrome&logoColor=white"/>
  <img alt="platform" src="https://img.shields.io/badge/Platform-Mykin%20ID-111111"/>
  <img alt="build" src="https://github.com/Yuurisan-N1/Mykin-ID/actions/workflows/build-apk.yml/badge.svg"/>
  <img alt="proxy" src="https://img.shields.io/badge/Proxy-Supported-111111"/>
  <img alt="author" src="https://img.shields.io/badge/by-Yuurisandesu-111111"/>
</p>

<p>
  <b>Mykin ID Bot</b> is a multi-account automation client for Mykin ID.<br/>
  It signs accounts in through KinID, then on every cycle starts or continues the mining session, claims the finished share, and works through the task board, all across multiple accounts with proxy support.<br/>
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
- A supported platform: Linux x86_64, Linux aarch64, Windows x86_64, Windows aarch64, macOS Apple Silicon, or macOS Intel
- A desktop browser with the Mykin Catcher extension loaded, or an Android phone with the Mykin Catcher app installed, to finish the OAuth sign in step
- `screen` only when the `bg`, `screen`, and `stop` wrapper commands are used

No compiler or runtime is needed to run the prebuilt binary.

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
| `kinid-bot-linux-x86_64` | Linux x86_64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `kinid-bot-linux-aarch64` | Linux aarch64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `kinid-bot-macos-aarch64` | macOS Apple Silicon | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `kinid-bot-macos-x86_64` | macOS Intel | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `kinid-bot-windows-x86_64.exe` | Windows x86_64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `kinid-bot-windows-aarch64.exe` | Windows aarch64 | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |
| `MykinCatcher.apk` | Android catcher | [Download](https://github.com/Yuurisan-N1/Mykin-ID/releases/latest) |

Place the downloaded binary in the same folder as `config.json`.

**Linux / macOS, mark executable:**

```bash
chmod +x kinid-bot-linux-x86_64
```

> Use the prebuilt binary from the latest release.

---

## Logging In

Every account needs one Google OAuth sign in through KinID before it can run, and this bot cannot finish that sign in by itself. The Android app or the Chrome extension in this same repository is required every time `login` is used, there is no way around installing one of them first.

**Why an app or an extension is required:**

The sign in finishes through a callback link that a plain browser cannot open on its own. The Android app and the Chrome extension catch that callback and complete the login for the bot, so nothing needs to be copied by hand.

**Step one, install a catcher:**

Install the Android app from [android/README.md](android/README.md) on the phone that will do the sign in, or load the Chrome extension from [extension/README.md](extension/README.md) into the desktop browser that will do the sign in. Either one works, a login attempt with neither installed cannot finish.

**Step two, start the login:**

```bash
./run.sh login
```

The bot prints a short sign in link and asks you to open it. The link is single use: opening it only shows a Continue page, so a chat preview cannot burn it, and tapping Continue is what consumes it and starts the KinID sign in.

**Step three, open the link:**

Open the printed link on the phone with the app installed, or in the desktop browser with the extension loaded and its side panel open. Tap Continue, then finish the sign in normally; Google and X are offered by KinID. On Android, when asked which app should open the callback, choose Mykin Catcher. The app or the extension finishes the login in the background, nothing needs to be copied by hand.

**Step four, wait for confirmation:**

The terminal where `login` is still running prints the stored account once sign in completes. The account is saved in `session.json`; keep that file private and never share it.

Run `login` again for every additional account. Existing accounts in `session.json` stay untouched, the new one is simply added alongside them, and signing in again with the same account only updates that account instead of adding a duplicate. If a different account signs in than the one a link selected, the login is refused and nothing is saved.

---

## Configuration

### 1. Bot Settings (config.json)

`sleep_seconds` controls how many seconds the bot waits between cycles. The value is read at runtime and clamped between 60 and 86400 seconds. The default is 3600 (one hour). If `config.json` is missing it is created automatically. No other keys are read.

```json
{
  "settings": {
    "sleep_seconds": 3600
  }
}
```

### 2. Proxy (proxy.txt)

Fill `proxy.txt` with proxies, one per line (optional, leave empty to connect directly):

```
http://user:pass@host:port
socks5://user:pass@host:port
```

Proxies are paired to accounts by index, cycling when there are more accounts than proxies. Proxy credentials are never shown in the log.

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
./run.sh accounts        # same as session
./run.sh probe           # read mining state and task counts for every account, nothing is claimed
./run.sh selftest        # offline checks, no network
./run.sh bg              # run in background inside a screen session, logs to kinid-bot.log
./run.sh screen          # attach to the running background session
./run.sh stop            # stop the background session
```

For background mode, tail the log anytime:

```bash
tail -f kinid-bot.log
```

Press `Ctrl+C` once to stop the bot cleanly when running in foreground. It prints a red `Script stopped by user` line and exits with no traceback. Sensitive account data and proxy passwords never reach the log.

### Manual run

```bash
# Linux / macOS
./kinid-bot-linux-x86_64 run

# Windows
.\kinid-bot-windows-x86_64.exe run
```

---

## Run Modes

| Mode | Command | Description |
|---|---|---|
| login | `kinid-bot login` | Start the OAuth login flow and add one account to session.json |
| run | `kinid-bot run [selector]` | Repeating cycles with sleep between them, across every account or the one matched by selector |
| once | `kinid-bot once [selector]` | A single pass across every account or the one matched by selector, then exit |
| session | `kinid-bot session` | List every stored account and its session timing |
| accounts | `kinid-bot accounts` | Same as session |
| probe | `kinid-bot probe [selector]` | Read mining state and task counts without claiming anything |
| selftest | `kinid-bot selftest` | Offline checks, no network |
| help | `kinid-bot help` | List every command |

A selector can be a one based account number, such as `2`, or an email address. Leaving it out always means every stored account.

The wrapper adds three background helpers on top of the binary: `./run.sh bg` starts `run` inside a detached `screen` session logging to `kinid-bot.log`; `./run.sh screen` attaches to that session; `./run.sh stop` stops it.

---

## Features

### Google OAuth Login
Accounts sign in through KinID using the link printed by the `login` command. Opening the link shows a Continue page first, so a chat preview cannot use it up. After Continue, finish sign in normally with Google or X, and the Android app or Chrome extension completes the login automatically.

### Geo Guard
Sign in is not available from Vietnam or through a VPN or hosting connection. Mining is not available from Vietnam. Sign in on a normal local connection first, then the bot can keep running from another country, including a VPS outside Vietnam.

### Stored Accounts
Accounts are stored locally as an accounts list in `session.json`. Keep the file private and never share it. Signing in with a new account adds it to the list, signing in again with the same account updates that account instead of adding a duplicate, and an older single account file is carried into the list on the next save.

### Multi Account Selection
Any run, once, or probe call can target every stored account or a single one, chosen either by its one based position in `session.json` or by its email address directly. One `session.json` holds every account, signing in again with the same account updates that account instead of adding a duplicate, every account is handled in turn with exactly one blank line between account log blocks, and one account failing never stops the others.

### Auto Mining
On every cycle the bot checks mining for each account in turn. If no round is running, a new six hour round is started; if one is already running, the bot waits for it instead of starting a second one, and a running round never blocks the other accounts.

### Share Claim
When a finished round has a ready share, the bot claims it before moving on to the task board.

### Task Board
The bot reads every task on the account's board. Every open task is opened silently and claimed right away in the same cycle, finished tasks are claimed too, and a `too_soon` refusal is retried a few times with a short gap. Only the claim result is logged.

### Session Timing Report
The `session` and `probe` commands show when each stored account was saved and when it is set to expire. The bot refreshes each stored account during its cycles and saves the updated account back to `session.json`; if an account can no longer be renewed, sign in again with `login` and that account is updated in place.

### Proxy Support
Proxies are loaded from `proxy.txt` and assigned to accounts by position, cycling when there are more accounts than proxies. Running without proxies is fully supported, and proxy credentials are never shown in the log.

### Auto Countdown
Between cycles in run mode the bot shows a live countdown on one rewritten line until the next cycle starts, then prints the banner again and the next pass begins.

### Android App and Chrome Extension
This repository also ships a small Android app and a Chrome extension, both named Mykin Catcher, that complete the sign in callback a plain browser cannot open. The Android app adds a liquid glass home, a repository browser locked to this repository, dark and light themes, English and Indonesian, a local history log, and repository update notifications; the extension adds a side panel status view and a manual paste fallback. See their own README files for details.

---

## File Structure

```text
Mykin-ID/
├── .github/
│   └── workflows/
│       ├── build-apk.yml                               # CI: builds the Mykin Catcher Android APK
│       └── build.yml                                   # CI: builds release binaries for every platform
├── android/
│   ├── res/
│   │   ├── drawable/
│   │   │   ├── ic_bolt.xml                             # Bolt icon for the catcher tab
│   │   │   ├── ic_check.xml                            # Check icon for success toasts
│   │   │   ├── ic_chevron_right.xml                    # Chevron icon for settings rows
│   │   │   ├── ic_clock.xml                            # Clock icon for the history tab
│   │   │   ├── ic_code.xml                             # Code icon for the repository tab
│   │   │   ├── ic_copy.xml                             # Copy icon for history entries
│   │   │   ├── ic_refresh.xml                          # Reload icon for the repository browser
│   │   │   ├── ic_search.xml                           # Search icon for history filtering
│   │   │   ├── ic_sliders.xml                          # Sliders icon for the settings tab
│   │   │   └── ic_trash.xml                            # Trash icon for clearing history
│   │   ├── mipmap-hdpi/
│   │   │   └── ic_launcher.png                         # Launcher icon, hdpi density
│   │   ├── mipmap-mdpi/
│   │   │   └── ic_launcher.png                         # Launcher icon, mdpi density
│   │   ├── mipmap-xhdpi/
│   │   │   └── ic_launcher.png                         # Launcher icon, xhdpi density
│   │   ├── mipmap-xxhdpi/
│   │   │   └── ic_launcher.png                         # Launcher icon, xxhdpi density
│   │   ├── mipmap-xxxhdpi/
│   │   │   └── ic_launcher.png                         # Launcher icon, xxxhdpi density
│   │   └── values/
│   │       └── styles.xml                              # Base app theme and window styling
│   ├── src/
│   │   └── com/
│   │       └── yuurisan/
│   │           └── kincatcher/
│   │               ├── AppSettings.java                # Saved theme, language, and notification choices
│   │               ├── AppStrings.java                 # English and Indonesian interface text
│   │               ├── BackdropPainter.java            # Paints the liquid glass backdrop gradients
│   │               ├── BackdropView.java               # Full screen liquid glass backdrop view
│   │               ├── BootReceiver.java               # Restores repository update checks after reboot
│   │               ├── BottomNav.java                  # Four tab bottom navigation bar
│   │               ├── BrandMarkView.java              # Draws the Mykin Catcher brand mark
│   │               ├── CallbackForwarder.java          # Forwards the captured callback to the bot
│   │               ├── CatcherPage.java                # Catcher status and retry page
│   │               ├── ConfirmDialog.java              # Glass confirmation dialog for destructive actions
│   │               ├── CrashGuard.java                 # Shows errors on screen instead of force closing
│   │               ├── FrostedFrame.java               # Frosted glass frame container
│   │               ├── FrostedLayer.java               # Shared frosted glass layer drawing
│   │               ├── FrostedPanel.java               # Frosted glass panel container
│   │               ├── GlassButton.java                # Rounded glass action button
│   │               ├── GlassDrawable.java              # Glass fill, border, and highlight drawable
│   │               ├── GlassSwitch.java                # Animated glass on and off switch
│   │               ├── HistoryPage.java                # Searchable history log page
│   │               ├── HistoryStore.java               # Local history entries, search, and retention
│   │               ├── IconButton.java                 # Round glass icon button
│   │               ├── MainActivity.java               # App entry, page host, and callback receiver
│   │               ├── RepositoryPage.java             # Repository browser locked to Mykin-ID
│   │               ├── RepoUpdateChecker.java          # Repository commit and release update checks
│   │               ├── RepoUrlPolicy.java              # Allowed repository browser address rules
│   │               ├── Segmented.java                  # Segmented option picker control
│   │               ├── SettingsPage.java               # Theme, language, and notification settings page
│   │               ├── ThemePalette.java               # Light and dark liquid glass color palettes
│   │               ├── Ui.java                         # Shared sizing, icon, and layout helpers
│   │               └── UpdateReceiver.java             # Runs scheduled repository update checks
│   ├── AndroidManifest.xml                             # App identity, permissions, and kinapp intent filters
│   ├── build.gradle                                    # Android SDK, version, and source set settings
│   ├── gradle.properties                               # Gradle daemon and AndroidX properties
│   ├── icon-512.png                                    # Full resolution source app icon
│   ├── README.md                                       # Mykin Catcher Android documentation
│   └── settings.gradle                                 # Gradle repositories and project name
├── assets/
│   ├── icon.ico                                        # Windows binary icon
│   └── icon.png                                        # Project app icon artwork
├── extension/
│   ├── icons/
│   │   ├── icon128.png                                 # Extension icon, 128 pixel size
│   │   ├── icon16.png                                  # Extension icon, 16 pixel size
│   │   ├── icon32.png                                  # Extension icon, 32 pixel size
│   │   └── icon48.png                                  # Extension icon, 48 pixel size
│   ├── background.js                                   # Service worker: callback listener and forwarding
│   ├── lib.js                                          # Callback URL parser and result classifier
│   ├── manifest.json                                   # Extension manifest, permissions, and side panel
│   ├── README.md                                       # Mykin Catcher extension documentation
│   ├── sidepanel.html                                  # Side panel markup and inline styles
│   └── sidepanel.js                                    # Side panel status and manual fallback handler
├── src/
│   ├── auth/
│   │   ├── broker.rs                                   # Login ticket open and wait flow
│   │   ├── link.rs                                     # Sign in link builder
│   │   ├── mod.rs                                      # Login submodule exports
│   │   ├── poll.rs                                     # Login result token reader
│   │   └── refresh.rs                                  # Stored login renewal request
│   ├── cli/
│   │   ├── dispatch.rs                                 # Command router and access guard selector
│   │   ├── login.rs                                    # Login command and account save flow
│   │   ├── mod.rs                                      # Command submodule exports
│   │   ├── once.rs                                     # Once mode: one pass across selected accounts
│   │   ├── probe.rs                                    # Probe mode: reads mining and task state only
│   │   ├── selftest.rs                                 # Offline self-test checks
│   │   └── session.rs                                  # Session command: lists every stored account
│   ├── config/
│   │   ├── egress.rs                                   # Proxy entry parsing and masked display
│   │   ├── endpoints.rs                                # Service address and route constants
│   │   ├── mod.rs                                      # Configuration exports and settings re-export
│   │   └── settings.rs                                 # config.json schema, sleep setting, and validation
│   ├── entry/
│   │   ├── args.rs                                     # Command line argument parser
│   │   ├── banner.rs                                   # Startup banner and terminal title
│   │   └── mod.rs                                      # Entry submodule exports
│   ├── kind/
│   │   ├── mining/
│   │   │   ├── collect.rs                              # Finished share claim request
│   │   │   ├── mod.rs                                  # Mining state model and response parser
│   │   │   └── start.rs                                # Mining state read and session start
│   │   ├── tasks/
│   │   │   ├── board.rs                                # Task board fetch and state parser
│   │   │   ├── claim.rs                                # Task open, claim, and retry flow
│   │   │   └── mod.rs                                  # Task board submodule exports
│   │   └── mod.rs                                      # Mining and task submodule exports
│   ├── runner/
│   │   ├── cycle.rs                                    # Account cycle loop, HTTP client, and proxy rotation
│   │   ├── flow.rs                                     # Per-account mining, share, and task pipeline
│   │   └── mod.rs                                      # Runner submodule exports
│   ├── shared/
│   │   ├── faults/
│   │   │   ├── kind.rs                                 # Application error types and conversions
│   │   │   └── mod.rs                                  # Error type re-exports
│   │   ├── log/
│   │   │   ├── mod.rs                                  # Log helper re-exports
│   │   │   ├── report.rs                               # Colored log lines, masking, and time formatting
│   │   │   └── text.rs                                 # Terminal color setup and live status line
│   │   ├── geo.rs                                      # Country and VPN access guard
│   │   └── mod.rs                                      # Shared submodule exports
│   ├── vault/
│   │   ├── cipher.rs                                   # Stored account record protection
│   │   ├── mod.rs                                      # Account storage submodule exports
│   │   └── store.rs                                    # session.json account list read, write, and selection
│   └── main.rs                                         # Program entry point and startup dispatch
├── .gitignore                                          # Local files kept out of Git
├── build.rs                                            # Build script: embeds the Windows binary icon
├── Cargo.lock                                          # Locked Rust dependency versions
├── Cargo.toml                                          # Rust package manifest and dependencies
├── config.json                                         # Cycle sleep duration setting
├── HOWTO.txt                                           # Quick start and command guide
├── LICENSE                                             # Project license text
├── Makefile                                            # Make targets for build and run helpers
├── README.md                                           # Main project documentation
└── run.sh                                              # Run helper for login, cycles, and background modes
```

---

## Disclaimer

This tool is built for educational and technical exploration purposes. Use it wisely and at your own responsibility.

---

<div align="center">
<img width="100%" alt="footer" src="https://capsule-render.vercel.app/api?type=waving&height=120&section=footer"/>
</div>
