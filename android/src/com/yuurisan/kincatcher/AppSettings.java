package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.SharedPreferences;

final class AppSettings {
    static final String THEME_LIGHT = "light";
    static final String THEME_DARK = "dark";
    static final String LANGUAGE_ENGLISH = "en";
    static final String LANGUAGE_INDONESIAN = "id";

    private static final String PREFS = "mykin_catcher_settings";
    private static final String KEY_THEME = "theme";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_LAST_UPDATE_CHECK = "last_update_check";
    private static final String KEY_LAST_COMMIT_SHA = "last_commit_sha";
    private static final String KEY_LAST_RELEASE_TAG = "last_release_tag";
    private static final String KEY_COMMIT_ETAG = "commit_etag";
    private static final String KEY_RELEASE_ETAG = "release_etag";
    private static final String KEY_UPDATE_BASELINE = "update_baseline";
    private static final String KEY_LAST_UPDATE_RESULT = "last_update_result";

    private final SharedPreferences preferences;

    AppSettings(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    String theme() {
        String value = preferences.getString(KEY_THEME, THEME_LIGHT);
        return THEME_DARK.equals(value) ? THEME_DARK : THEME_LIGHT;
    }

    boolean darkTheme() {
        return THEME_DARK.equals(theme());
    }

    void setTheme(String theme) {
        preferences.edit()
                .putString(KEY_THEME, THEME_DARK.equals(theme) ? THEME_DARK : THEME_LIGHT)
                .apply();
    }

    String language() {
        String value = preferences.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH);
        return LANGUAGE_INDONESIAN.equals(value)
                ? LANGUAGE_INDONESIAN : LANGUAGE_ENGLISH;
    }

    boolean indonesian() {
        return LANGUAGE_INDONESIAN.equals(language());
    }

    void setLanguage(String language) {
        preferences.edit()
                .putString(KEY_LANGUAGE,
                        LANGUAGE_INDONESIAN.equals(language)
                                ? LANGUAGE_INDONESIAN : LANGUAGE_ENGLISH)
                .apply();
    }

    boolean notificationsEnabled() {
        return preferences.getBoolean(KEY_NOTIFICATIONS, true);
    }

    void setNotificationsEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    long lastUpdateCheck() {
        return preferences.getLong(KEY_LAST_UPDATE_CHECK, 0L);
    }

    void setLastUpdateCheck(long time) {
        preferences.edit().putLong(KEY_LAST_UPDATE_CHECK, Math.max(0L, time)).apply();
    }

    String lastCommitSha() {
        return safe(preferences.getString(KEY_LAST_COMMIT_SHA, ""));
    }

    void setLastCommitSha(String sha) {
        preferences.edit().putString(KEY_LAST_COMMIT_SHA, safe(sha)).apply();
    }

    String lastReleaseTag() {
        return safe(preferences.getString(KEY_LAST_RELEASE_TAG, ""));
    }

    void setLastReleaseTag(String tag) {
        preferences.edit().putString(KEY_LAST_RELEASE_TAG, safe(tag)).apply();
    }

    String commitEtag() {
        return safe(preferences.getString(KEY_COMMIT_ETAG, ""));
    }

    void setCommitEtag(String etag) {
        preferences.edit().putString(KEY_COMMIT_ETAG, safe(etag)).apply();
    }

    String releaseEtag() {
        return safe(preferences.getString(KEY_RELEASE_ETAG, ""));
    }

    void setReleaseEtag(String etag) {
        preferences.edit().putString(KEY_RELEASE_ETAG, safe(etag)).apply();
    }

    boolean updateBaselineReady() {
        return preferences.getBoolean(KEY_UPDATE_BASELINE, false);
    }

    void setUpdateBaselineReady(boolean ready) {
        preferences.edit().putBoolean(KEY_UPDATE_BASELINE, ready).apply();
    }

    String lastUpdateResult() {
        return safe(preferences.getString(KEY_LAST_UPDATE_RESULT, ""));
    }

    void setLastUpdateResult(String result) {
        preferences.edit().putString(KEY_LAST_UPDATE_RESULT, safe(result)).apply();
    }

    ThemePalette palette() {
        return darkTheme() ? ThemePalette.dark() : ThemePalette.light();
    }

    AppStrings strings() {
        return indonesian() ? AppStrings.indonesian() : AppStrings.english();
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
