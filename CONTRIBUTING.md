# Contributing to Mykin ID

Thanks for your interest in improving Mykin ID. Contributions are welcome for the Rust bot, the Android catcher app, the Chrome extension, and the documentation.

## Before You Start

- Search the existing issues and pull requests first so the same work is not duplicated.
- For a large change, open an issue first and describe the problem, the proposed change, and how it will be tested.
- Keep each pull request focused on one topic. Small and clear changes are easier to review and merge.
- Never commit account data, session files, proxy lists, API keys, signing keys, passwords, or other secrets.

## Project Areas

| Area | Location | Notes |
| --- | --- | --- |
| Rust bot | `src/` | Main automation, account handling, mining cycles, and task claims |
| Android catcher | `android/` | Java app that catches the login callback on a phone |
| Chrome extension | `extension/` | Browser catcher for desktop login |
| Documentation | `README.md`, `HOWTO.txt`, folder README files | Setup, usage, and troubleshooting guides |
| Assets | `assets/` | Project icons and shared images |

## Development Guidelines

### Rust

- Format Rust code with `cargo fmt` before committing.
- Run the available checks for the area you changed and mention the result in the pull request.
- Keep user facing log messages in clear English.
- Do not change the banner layout, spacing, or project name presentation unless the change is specifically about the banner.

### Android

- Keep the app written in Java and follow the existing package structure under `android/src/com/yuurisan/kincatcher`.
- Preserve the liquid glass design language, dark and light themes, and English and Indonesian language support.
- Test callback handling after changing navigation, browser, history, settings, or notification code.
- Do not add a paste link field to the home screen. The app is a callback catcher.

### Chrome Extension

- Keep the extension focused on catching the login callback and forwarding it safely.
- Show the real server response when forwarding fails instead of reporting a false success.
- Test both the automatic callback flow and the manual fallback after changing extension scripts.

### Documentation

- Follow the existing README structure and heading order.
- Keep the file structure complete and update it whenever files are added, moved, or removed.
- Write a unique and accurate description for every file listed in the file structure.
- Describe user visible behavior only. Do not document private implementation details, credentials, or internal server configuration.

## Commit Messages

Use a short prefix and a clear summary:

```text
feat: add update receiver for automatic background checks
fix: restore blue launcher icon version bump
docs: update android app readme with setup guide
chore: add gradle properties for android build settings
```

Good commit messages explain what changed without needing a long description.

## Pull Request Checklist

Before opening a pull request, confirm that:

- [ ] The change is focused and does not include unrelated edits.
- [ ] No secrets, session data, proxy data, or personal account information are included.
- [ ] Documentation and file structure entries are updated when needed.
- [ ] The affected area was tested and the test result is written in the pull request.
- [ ] Screenshots are included for visible Android or extension changes.
- [ ] The pull request description explains the problem, the change, and how it was verified.

## Reporting Bugs

When reporting a bug, include:

- The Mykin ID version or commit you used
- Your operating system or Android version
- The exact steps that reproduce the problem
- The expected result and the actual result
- Relevant log lines with account names, tokens, and proxy details removed

Clear reports help fixes land faster. Thanks for contributing.
