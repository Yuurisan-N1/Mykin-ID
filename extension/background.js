import { parseCallback, isCallbackUrl } from "./lib.js";

chrome.sidePanel
  .setPanelBehavior({ openPanelOnActionClick: true })
  .catch(() => {});

const handled = new Set();

async function forwardCallback(rawUrl, tabId) {
  const parsed = parseCallback(rawUrl);
  if (!parsed) return false;
  const key = parsed.target;
  if (handled.has(key)) return true;
  handled.add(key);
  setTimeout(() => handled.delete(key), 60000);

  let ok = false;
  try {
    const url = parsed.error
      ? parsed.target + (parsed.target.includes("?") ? "&" : "?") + "error=" + encodeURIComponent(parsed.error)
      : parsed.target;
    const res = await fetch(url, { method: "GET" });
    ok = res.ok;
  } catch {
    ok = false;
  }
  await chrome.storage.session.set({
    lastCallback: { ok, error: parsed.error || "", at: Date.now() },
  });
  if (typeof tabId === "number" && tabId >= 0) {
    chrome.tabs.remove(tabId).catch(() => {});
  }
  return ok;
}

chrome.webRequest.onHeadersReceived.addListener(
  (details) => {
    if (details.type !== "main_frame") return;
    for (const header of details.responseHeaders || []) {
      if (header.name.toLowerCase() === "location" && isCallbackUrl(header.value || "")) {
        forwardCallback(header.value, details.tabId);
      }
    }
  },
  { urls: ["https://auth.kinidentity.com/*"] },
  ["responseHeaders"]
);

chrome.webNavigation.onBeforeNavigate.addListener((details) => {
  if (details.frameId === 0 && isCallbackUrl(details.url)) {
    forwardCallback(details.url, details.tabId);
  }
});
chrome.webNavigation.onErrorOccurred.addListener((details) => {
  if (details.frameId === 0 && isCallbackUrl(details.url)) {
    forwardCallback(details.url, details.tabId);
  }
});

chrome.tabs.onUpdated.addListener((tabId, changeInfo) => {
  if (changeInfo.url && isCallbackUrl(changeInfo.url)) {
    forwardCallback(changeInfo.url, tabId);
  }
});

chrome.runtime.onMessage.addListener((message, sender, sendResponse) => {
  if (message && message.type === "manualCallback" && typeof message.url === "string") {
    const parsed = parseCallback(message.url.trim());
    if (!parsed) {
      sendResponse({ ok: false, error: "That is not a valid kinapp callback for our server" });
      return false;
    }
    forwardCallback(message.url.trim(), -1).then((ok) =>
      sendResponse(ok ? { ok: true } : { ok: false, error: "The callback could not be forwarded" })
    );
    return true;
  }
  return false;
});
