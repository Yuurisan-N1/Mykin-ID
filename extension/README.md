# Mykin Catcher (Chrome Extension)

The PC version of the Android Mykin Catcher app. It only catches the
callback. It does not start a sign in, generate a login link, poll the
result, or touch the token.

## Install (load unpacked)

1. Extract the zip anywhere.
2. Open `chrome://extensions` and turn on **Developer mode**.
3. Click **Load unpacked** and pick the extracted folder.
4. Click the Mykin Catcher icon in the toolbar to open the side panel.

## How it works

1. The Rust bot runs the login. It starts a session on the callback
   server and prints a single use short link like
   `https://mykin.wtaniago.my.id/<id>`.
2. Open that short link in this browser and tap **Continue**. Only
   then does the server consume the link and redirect to the long
   KinID OAuth address it built and holds, with
   `redirect_uri=kinapp://callback`. The same short link cannot be
   used again.
3. Finish the KinID sign in. KinID redirects to
   `kinapp://callback?code=...&state=...`. Chrome cannot open that
   scheme, so the extension catches it before the navigation dies:
   - `webRequest.onHeadersReceived` reads the `Location` header on the
     302 response from auth.kinidentity.com (the main path),
   - `webNavigation` and `tabs.onUpdated` as backups,
   - pasting the kinapp URL in the side panel as the last fallback.
4. The code is forwarded to `https://wtaniago.my.id/cb?state=...&code=...`
   and the login tab is closed. The Rust bot polls the result and
   receives the token itself.
5. The side panel only shows the last callback status, a GitHub button,
   and the manual paste fallback.

A callback is only forwarded when its state target is exactly
`https://wtaniago.my.id/cb`, so a foreign kinapp URL is never
forwarded anywhere.

Session signing and the account mismatch check live between the bot
and the callback server, so server updates there do not change this
extension. If a login link carried a selected account and a
different account signed in, the server refuses the callback with
an account mismatch and the side panel shows that refusal. Nothing
is saved for a mismatched account.

## Permissions

- `sidePanel`: the side panel UI.
- `storage`: the last callback status in session storage.
- `tabs`: opening the GitHub tab, closing the login tab after the
  callback, reading tab URLs for the backup catch layer.
- `webNavigation`: catching navigation to kinapp://callback.
- `webRequest` plus the `auth.kinidentity.com` host: reading the
  callback redirect `Location` header. Observe only, requests are
  never modified.
- The `wtaniago.my.id` host: forwarding the callback.

No access to all sites, no content script.
