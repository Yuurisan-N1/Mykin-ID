# Mykin Catcher

A Mykin ID login callback catcher with the liquid glass design.
The Rust bot starts a login session on the callback server and
prints a single use short link like
`https://mykin.wtaniago.my.id/<id>`. Open that short link in a
browser and finish sign in. When Kin ID redirects to
`kinapp://callback`, choose Mykin Catcher and the app captures
the callback and forwards it to the callback server, which
delivers the session to the bot.

There is no paste link field, account sheet, direct token
connect, dashboard, or stored account session.

## Locked repository browser

The built in browser is locked to
`https://github.com/Yuurisan-N1/Mykin-ID` and its subpaths, so
the repository, releases, source code, and Actions can be opened
inside the app. Navigation to another owner, repository, domain,
external app, download, popup, file chooser, or web permission is
blocked. Subresources are limited to GitHub asset hosts needed to
render the repository pages.

## Appearance, language, history, and updates

- Light and dark liquid glass themes.
- English and Indonesian interface.
- Local history for callback results, repository browser
  activity, update checks, and preference changes. Callback
  codes, state values, tokens, and account sessions are never
  written to history.
- Optional notifications when the Mykin-ID main branch or latest
  release changes. Checks use the public GitHub API without a
  token and run about every six hours while notifications are on.

Package: com.yuurisan.kincatcher, minSdk 23, targetSdk 33.
No third party dependencies.

## Build

Gradle build with the Android Gradle Plugin:

```bash
gradle assembleRelease
```
