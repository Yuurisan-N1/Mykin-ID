<div align="center">

<img width="100%" alt="header" src="https://capsule-render.vercel.app/api?type=waving&height=210&text=Mykin%20Catcher&fontAlign=50&fontAlignY=36&fontSize=56&desc=OAuth%20Callback%20Catcher%20for%20Mykin%20ID%20Login%2C%20Chrome%20Extension&descAlign=50&descAlignY=58"/>

<p>
  <img alt="manifest" src="https://img.shields.io/badge/Manifest-V3-4285F4?logo=googlechrome&logoColor=white"/>
  <img alt="sidepanel" src="https://img.shields.io/badge/Chrome-Side%20Panel-111111"/>
  <img alt="author" src="https://img.shields.io/badge/by-Yuurisandesu-111111"/>
</p>

<p>
  <b>Mykin Catcher</b> is a Chrome extension that catches an OAuth callback for Mykin ID login on desktop, the same job the Android app in this repository does on a phone.<br/>
  When a Mykin bot prints a short login link for its KinID sign in flow, finishing that sign in redirects to a <code>kinapp://callback</code> address that no browser can open on its own. This extension watches for that exact redirect, reads the authorization code from it, and forwards it straight to the bot's own callback server, with a manual paste box as a fallback if the automatic catch is ever missed.<br/>
  Built and distributed by <b>Yuurisandesu</b>.
</p>

</div>

---

## Table of Contents

- [Why This Extension Exists](#why-this-extension-exists)
- [Installing the Extension](#installing-the-extension)
- [Using the Extension](#using-the-extension)
- [Manual Fallback](#manual-fallback)
- [Permissions](#permissions)
- [How It Works](#how-it-works)
- [File Structure](#file-structure)
- [Disclaimer](#disclaimer)

---

## Why This Extension Exists

Several bots in this account use a Google OAuth style login flow through KinID to add an account. The flow ends on a `kinapp://callback` link once sign in is approved, and a desktop browser has no app registered for that scheme, so the page would just show an error with nowhere for the code to go.

This extension is what catches that link on desktop. It watches the one sign in domain the flow redirects through, recognizes the `kinapp://callback` address the moment it appears, and forwards the code to the bot's callback server on its own, without a human needing to copy anything out of a broken page.

---

## Installing the Extension

Chrome does not list this extension on the Web Store, so it is loaded directly from the source folder.

**Clone the repository:**

```bash
git clone https://github.com/Yuurisan-N1/Mykin-ID.git
```

**Load it into Chrome:**

1. Open `chrome://extensions` in the address bar
2. Turn on **Developer mode** with the toggle in the top right corner
3. Click **Load unpacked**
4. Select the `Mykin-ID/extension` folder from the clone
5. The Mykin Catcher icon appears in the toolbar

The same steps work in any Chromium based browser that supports Manifest V3 extensions and the side panel API, such as Edge or Brave.

---

## Using the Extension

Click the Mykin Catcher icon in the toolbar to open its side panel. Then run the bot's login command as usual and open the short KinID sign in link it prints, in this same browser. Finish the sign in normally.

The extension catches the redirect in the background the moment it happens, no further action is needed in the side panel. The panel updates on its own to show whether the last callback was forwarded successfully, carried an error from the provider, or could not be forwarded at all.

---

## Manual Fallback

If a callback is somehow not caught automatically, for example because the tab was closed too quickly, the side panel has a **Callback not caught** section that can be expanded. Paste the full `kinapp://callback?code=...&state=...` link into the box and click **Forward callback** to send it to the server by hand.

A pasted link is checked the same way an automatic one is: it has to actually be a `kinapp://callback` address whose `state` points at the expected callback server, or the extension refuses it and explains why.

---

## Permissions

| Permission | Why it is needed |
|---|---|
| `sidePanel` | Shows the status panel when the toolbar icon is clicked |
| `storage` | Remembers the result of the last callback so the panel can show it after being reopened |
| `webNavigation` | Notices a `kinapp://callback` navigation the instant it starts, even though it never finishes loading |
| `webRequest` | Reads the redirect header from the KinID sign in page, since some redirects happen at the server level before any navigation event fires |
| `tabs` | Closes the leftover browser tab once a callback has been forwarded |
| `host_permissions` | Limited to the KinID sign in domain and the bot's own callback server, nothing else is ever contacted |

---

## How It Works

A `kinapp://callback` address can reach the extension in three different ways depending on how the redirect actually happens, so it listens for all three:

1. A `Location` response header pointing at `kinapp://callback` on the KinID sign in domain
2. A browser navigation attempt that starts going to a `kinapp://callback` address
3. A tab whose URL updates to a `kinapp://callback` address

Whichever one fires first, the extension reads the `code` and `state` query parameters from the link. The `state` value is checked to make sure it is an address on the expected callback server before anything is sent; a link that fails this check, or one with neither a code nor an error in it, is ignored entirely. A valid link has its code appended to the `state` address and is fetched once, and the browser tab that triggered it is closed. The same callback is never forwarded twice within one minute, so a redirect caught by more than one listener at once still only reaches the server a single time.

---

## File Structure

```text
extension/
├── icons/
│   ├── icon16.png                       # Toolbar icon, 16px
│   ├── icon32.png                       # Toolbar icon, 32px
│   ├── icon48.png                       # Extension management page icon, 48px
│   └── icon128.png                      # Chrome Web Store and side panel icon, 128px
├── background.js                        # Service worker: redirect listeners, callback forwarding
├── lib.js                                # Shared callback URL parser and validator
├── manifest.json                         # Extension manifest, permissions, and side panel registration
├── sidepanel.html                        # Side panel markup and inline styles
├── sidepanel.js                          # Side panel status display and manual fallback handler
└── README.md                             # This file
```

---

## Disclaimer

This extension is built for educational and technical exploration purposes. Use it wisely and at your own responsibility.