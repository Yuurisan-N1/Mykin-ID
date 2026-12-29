export const GITHUB_URL = "https://github.com/Yuurisan-N1";

export function parseCallback(rawUrl) {
  let url;
  try {
    url = new URL(rawUrl);
  } catch {
    return null;
  }
  if (url.protocol !== "kinapp:" || url.hostname !== "callback") return null;
  const state = url.searchParams.get("state") || "";
  let target;
  try {
    target = new URL(state);
  } catch {
    return null;
  }
  if (target.protocol !== "https:" || target.host !== "wtaniago.my.id" || target.pathname !== "/cb") {
    return null;
  }
  const code = url.searchParams.get("code") || "";
  const error = url.searchParams.get("error") || "";
  if (error) return { error, target: target.toString() };
  if (!code) return null;
  target.searchParams.set("code", code);
  return { code, target: target.toString() };
}

export function isCallbackUrl(rawUrl) {
  return typeof rawUrl === "string" && rawUrl.startsWith("kinapp://callback");
}

function pageText(source) {
  return String(source || "")
    .replace(/<script[\s\S]*?<\/script>/gi, " ")
    .replace(/<style[\s\S]*?<\/style>/gi, " ")
    .replace(/<[^>]+>/g, " ")
    .replace(/&amp;/g, "&")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/\s+/g, " ")
    .trim();
}

export function classifyCallback(status, body) {
  const raw = String(body || "");
  const paragraph = raw.match(/<p[^>]*>([\s\S]*?)<\/p>/i);
  const title = raw.match(/<title[^>]*>([\s\S]*?)<\/title>/i);
  const text = pageText(raw);
  const detail = pageText(paragraph ? paragraph[1] : raw)
    .replace(title ? new RegExp("^" + pageText(title[1]) + "\\s+") : /^$/, "")
    .slice(0, 300);
  if (status >= 200 && status < 300) {
    return { ok: true, reason: "captured", status, detail };
  }
  if (text.includes("Account Mismatch")) {
    return { ok: false, reason: "mismatch", status, detail };
  }
  if (text.includes("being exchanged")) {
    return { ok: true, reason: "processing", status, detail };
  }
  return { ok: false, reason: "refused", status, detail };
}
