import { GITHUB_URL } from "./lib.js";

const statusEl = document.getElementById("status");

function setStatus(text, cls) {
  statusEl.textContent = text;
  statusEl.className = cls || "";
}

function showLastCallback(last) {
  if (!last || !last.at) {
    setStatus("No callback caught yet. Run the bot login, open its short link in this browser, and finish the KinID sign in. The callback is caught here and forwarded to the server.");
    return;
  }
  const when = new Date(last.at).toLocaleTimeString();
  if (last.ok) {
    setStatus("Last callback forwarded at " + when + ". The bot reads the result itself.", "ok");
  } else if (last.reason === "mismatch") {
    setStatus(
      "Account mismatch at " + when + ". " + (last.detail || "Nothing was saved."),
      "bad"
    );
  } else if (last.detail) {
    setStatus("Last callback at " + when + " was refused. " + last.detail, "bad");
  } else if (last.error) {
    setStatus("Last callback at " + when + " carried an error: " + last.error, "bad");
  } else {
    setStatus("Last callback at " + when + " could not be forwarded.", "bad");
  }
}

chrome.storage.session.get("lastCallback").then((data) => showLastCallback(data.lastCallback));
chrome.storage.session.onChanged.addListener((changes) => {
  if (changes.lastCallback) showLastCallback(changes.lastCallback.newValue);
});

document.getElementById("github").addEventListener("click", () => {
  chrome.tabs.create({ url: GITHUB_URL });
});

document.getElementById("manual").addEventListener("click", async () => {
  const url = document.getElementById("paste").value;
  const reply = await chrome.runtime.sendMessage({ type: "manualCallback", url });
  if (reply && reply.ok) {
    document.getElementById("paste").value = "";
    setStatus("Callback forwarded. The bot reads the result itself.", "ok");
  } else {
    setStatus((reply && reply.error) || "The callback could not be forwarded", "bad");
  }
});
