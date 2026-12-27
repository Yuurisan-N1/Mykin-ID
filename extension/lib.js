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
