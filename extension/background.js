import { parseCallback, isCallbackUrl, classifyCallback } from "./lib.js";

chrome.sidePanel
  .setPanelBehavior({ openPanelOnActionClick: true })
  .catch(() => {});

const handled = new Map();

async function forwardCallback(rawUrl, tabId) {
  const parsed = parseCallback(rawUrl);
  if (!parsed) {
    return { ok: false, reason: "invalid", status: 0, detail: "" };
  }
  const key = parsed.target;
  if (handled.has(key)) return handled.get(key);

  const work = (async () => {
    let result;
    try {
      const url = parsed.error
        ? parsed.target + (parsed.target.includes("?") ? "&" : "?") + "error=" + encodeURIComponent(parsed.error)
        : parsed.target;
      const res = await fetch(url, { method: "GET" });
      result = classifyCallback(res.status, await res.text());
    } catch {
      result = { ok: false, reason: "network", status: 0, detail: "" };
    }
    if (result.reason === "network" || result.status >= 500) {
      handled.delete(key);
    }
    await chrome.storage.session.set({
      lastCallback: {
        ok: result.ok,
        reason: result.reason,
        status: result.status,
        detail: result.detail,
        error: parsed.error || "",
        at: Date.now(),
      },
    });
    if (typeof tabId === "number" && tabId >= 0) {
      chrome.tabs.remove(tabId).catch(() => {});
    }
    return result;
  })();
  handled.set(key, work);
  setTimeout(() => {
    if (handled.get(key) === work) handled.delete(key);
  }, 60000);
  return work;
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
    forwardCallback(message.url.trim(), -1).then((result) =>
      sendResponse(
        result.ok
          ? { ok: true }
          : {
              ok: false,
              error:
                result.detail ||
                "The callback could not be forwarded" +
                  (result.status ? ", status " + result.status : ""),
            }
      )
    );
    return true;
  }
  return false;
});
