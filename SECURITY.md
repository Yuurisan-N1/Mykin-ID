# Security Policy

## Supported Versions

Security fixes are provided for the latest release of Mykin ID. Older releases may not receive security updates, so please update to the latest version before reporting an issue.

| Version | Supported |
| --- | --- |
| Latest release | Yes |
| Older releases | No |

## Reporting a Vulnerability

Please do not open a public issue for a security vulnerability.

Report security issues privately to the repository owner through GitHub. Include enough detail for the issue to be reproduced and assessed, such as:

- The affected component, such as the Rust bot, Android catcher, or browser extension
- The Mykin ID version and operating system
- Clear steps to reproduce the issue
- The expected behavior and the actual behavior
- The possible security impact
- Any relevant logs with secrets removed

Never include real session files, access tokens, refresh tokens, passwords, private keys, proxy credentials, signing seeds, or other secrets in a report. Redact account email addresses and other personal information unless they are essential to explain the issue.

## Scope

Reports are welcome for security issues in the code published in this repository, including:

- The Rust automation client
- The Android callback catcher
- The browser extension callback catcher
- Build and release workflows published in this repository

Issues in third party services, accounts, websites, or infrastructure outside this repository should be reported to the responsible provider.

## Response Process

After a report is received, the maintainer will review the issue, confirm whether it affects a supported version, and prepare a fix when needed. Please allow reasonable time for investigation and remediation before publishing details about the vulnerability.

Thank you for helping keep Mykin ID and its users safe.
