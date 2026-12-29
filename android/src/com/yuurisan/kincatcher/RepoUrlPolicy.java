package com.yuurisan.kincatcher;

import android.net.Uri;

import java.util.Locale;

final class RepoUrlPolicy {
    static final String OWNER = "Yuurisan-N1";
    static final String REPOSITORY = "Mykin-ID";
    static final String REPOSITORY_PATH = "/" + OWNER + "/" + REPOSITORY;
    static final String REPOSITORY_URL = "https://github.com" + REPOSITORY_PATH;
    static final String RELEASES_URL = REPOSITORY_URL + "/releases";
    static final String SOURCE_URL = REPOSITORY_URL + "/tree/main";
    static final String ACTIONS_URL = REPOSITORY_URL + "/actions";
    static final String API_REPOSITORY =
            "https://api.github.com/repos/" + OWNER + "/" + REPOSITORY;

    private RepoUrlPolicy() {
    }

    static boolean isAllowed(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return false;
        }
        try {
            return isAllowed(Uri.parse(rawUrl.trim()));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isAllowed(Uri uri) {
        if (uri == null || !uri.isAbsolute() || uri.isOpaque()) {
            return false;
        }
        String scheme = lower(uri.getScheme());
        if (!"https".equals(scheme)) {
            return false;
        }
        String host = lower(uri.getHost());
        if (!"github.com".equals(host)) {
            return false;
        }
        if (uri.getUserInfo() != null || uri.getPort() != -1) {
            return false;
        }
        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            return false;
        }
        String decodedPath;
        try {
            decodedPath = Uri.decode(path);
        } catch (Throwable ignored) {
            return false;
        }
        if (decodedPath.contains("\\")
                || decodedPath.contains("/../")
                || decodedPath.endsWith("/..")
                || decodedPath.contains("/./")
                || decodedPath.contains("//")) {
            return false;
        }
        if (REPOSITORY_PATH.equals(decodedPath)) {
            return true;
        }
        if (!decodedPath.startsWith(REPOSITORY_PATH + "/")) {
            return false;
        }
        String rest = decodedPath.substring(REPOSITORY_PATH.length() + 1);
        return !rest.isEmpty() && !rest.startsWith("/");
    }

    static String sectionUrl(String section) {
        if ("releases".equals(section)) {
            return RELEASES_URL;
        }
        if ("source".equals(section)) {
            return SOURCE_URL;
        }
        if ("actions".equals(section)) {
            return ACTIONS_URL;
        }
        return REPOSITORY_URL;
    }

    static String sectionForUrl(String rawUrl) {
        if (!isAllowed(rawUrl)) {
            return "repository";
        }
        String path = Uri.parse(rawUrl).getPath();
        if (path == null) {
            return "repository";
        }
        String rest = path.length() > REPOSITORY_PATH.length()
                ? path.substring(REPOSITORY_PATH.length()) : "";
        if (rest.startsWith("/releases") || rest.startsWith("/tags")) {
            return "releases";
        }
        if (rest.startsWith("/actions")
                || rest.startsWith("/commit/")
                || rest.startsWith("/commits")) {
            return "actions";
        }
        if (rest.startsWith("/tree/")
                || rest.startsWith("/blob/")
                || rest.startsWith("/find/")
                || rest.startsWith("/archive/")) {
            return "source";
        }
        return "repository";
    }

    static String displayPath(String rawUrl) {
        if (!isAllowed(rawUrl)) {
            return REPOSITORY_PATH;
        }
        Uri uri = Uri.parse(rawUrl);
        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            return REPOSITORY_PATH;
        }
        String display = "github.com" + path;
        if (display.length() > 76) {
            display = display.substring(0, 73) + "...";
        }
        return display;
    }

    static String historyPath(String rawUrl) {
        if (!isAllowed(rawUrl)) {
            return "outside repository";
        }
        String path = Uri.parse(rawUrl).getPath();
        return path == null || path.isEmpty() ? REPOSITORY_PATH : path;
    }

    static boolean isDownload(String rawUrl, String mimeType, String contentDisposition) {
        String type = lower(mimeType);
        String disposition = lower(contentDisposition);
        if (disposition.contains("attachment")) {
            return true;
        }
        if (type.contains("application/octet-stream")
                || type.contains("application/zip")
                || type.contains("application/x-tar")
                || type.contains("application/gzip")
                || type.contains("application/vnd.android.package-archive")) {
            return true;
        }
        if (!isAllowed(rawUrl)) {
            return true;
        }
        String path = lower(Uri.parse(rawUrl).getPath());
        return path.endsWith(".apk")
                || path.endsWith(".zip")
                || path.endsWith(".tar")
                || path.endsWith(".tar.gz")
                || path.endsWith(".tgz")
                || path.endsWith(".exe")
                || path.endsWith(".msi")
                || path.endsWith(".dmg")
                || path.endsWith(".deb")
                || path.endsWith(".rpm");
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
