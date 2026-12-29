package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

final class HistoryStore {
    static final String TYPE_CALLBACK = "callback";
    static final String TYPE_BROWSER = "browser";
    static final String TYPE_UPDATE = "update";
    static final String TYPE_SYSTEM = "system";
    static final String TYPE_ALL = "all";

    private static final String PREFS = "mykin_catcher_history";
    private static final String KEY_ENTRIES = "entries";
    private static final int MAX_ENTRIES = 300;
    private static final int MAX_TITLE = 140;
    private static final int MAX_DETAIL = 420;

    static final class Entry {
        final long id;
        final long time;
        final String type;
        final String title;
        final String detail;
        final boolean error;

        Entry(long id, long time, String type, String title, String detail, boolean error) {
            this.id = id;
            this.time = time;
            this.type = normalizeType(type);
            this.title = clean(title, MAX_TITLE);
            this.detail = clean(detail, MAX_DETAIL);
            this.error = error;
        }

        JSONObject toJson() {
            JSONObject object = new JSONObject();
            try {
                object.put("id", id);
                object.put("time", time);
                object.put("type", type);
                object.put("title", title);
                object.put("detail", detail);
                object.put("error", error);
            } catch (Throwable ignored) {
            }
            return object;
        }

        static Entry fromJson(JSONObject object) {
            if (object == null) {
                return null;
            }
            long time = object.optLong("time", 0L);
            String title = object.optString("title", "");
            if (time <= 0L || title.trim().isEmpty()) {
                return null;
            }
            long id = object.optLong("id", time);
            return new Entry(
                    id,
                    time,
                    object.optString("type", TYPE_SYSTEM),
                    title,
                    object.optString("detail", ""),
                    object.optBoolean("error", false));
        }

        String searchableText() {
            return (type + " " + title + " " + detail).toLowerCase(Locale.ROOT);
        }

        String exportText(AppStrings strings) {
            StringBuilder out = new StringBuilder();
            out.append(formatDateTime(time, strings)).append("  ");
            out.append(typeLabel(type, strings));
            if (error) {
                out.append("  !");
            }
            out.append('\n').append(title);
            if (!detail.isEmpty()) {
                out.append('\n').append(detail);
            }
            return out.toString();
        }
    }

    private final SharedPreferences preferences;

    HistoryStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    synchronized Entry add(String type, String title, String detail, boolean error) {
        long now = System.currentTimeMillis();
        Entry entry = new Entry(now * 1000L + (System.nanoTime() & 0x3FFL),
                now, type, title, detail, error);
        List<Entry> entries = readEntries();
        entries.add(0, entry);
        trim(entries);
        writeEntries(entries);
        return entry;
    }

    synchronized List<Entry> entries() {
        List<Entry> entries = readEntries();
        sort(entries);
        return entries;
    }

    synchronized List<Entry> filtered(String type, String query) {
        String wantedType = normalizeFilter(type);
        String wantedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Entry> result = new ArrayList<Entry>();
        for (Entry entry : entries()) {
            if (!TYPE_ALL.equals(wantedType) && !wantedType.equals(entry.type)) {
                continue;
            }
            if (!wantedQuery.isEmpty() && !entry.searchableText().contains(wantedQuery)) {
                continue;
            }
            result.add(entry);
        }
        return result;
    }

    synchronized boolean delete(long id) {
        List<Entry> entries = readEntries();
        boolean removed = false;
        for (int i = entries.size() - 1; i >= 0; i--) {
            if (entries.get(i).id == id) {
                entries.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writeEntries(entries);
        }
        return removed;
    }

    synchronized void clear() {
        preferences.edit().remove(KEY_ENTRIES).apply();
    }

    synchronized int count() {
        return readEntries().size();
    }

    synchronized int count(String type) {
        String wanted = normalizeFilter(type);
        if (TYPE_ALL.equals(wanted)) {
            return count();
        }
        int total = 0;
        for (Entry entry : readEntries()) {
            if (wanted.equals(entry.type)) {
                total++;
            }
        }
        return total;
    }

    synchronized String exportText(AppStrings strings, String type, String query) {
        List<Entry> entries = filtered(type, query);
        StringBuilder out = new StringBuilder();
        out.append(strings.historyTitle).append(" - Mykin Catcher\n");
        out.append(entries.size()).append(' ').append(strings.entries).append("\n\n");
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                out.append("\n\n");
            }
            out.append(entries.get(i).exportText(strings));
        }
        return out.toString().trim();
    }

    static String typeLabel(String type, AppStrings strings) {
        String normalized = normalizeType(type);
        if (TYPE_CALLBACK.equals(normalized)) {
            return strings.callbacks;
        }
        if (TYPE_BROWSER.equals(normalized)) {
            return strings.browser;
        }
        if (TYPE_UPDATE.equals(normalized)) {
            return strings.updates;
        }
        return strings.system;
    }

    static String formatDateTime(long time, AppStrings strings) {
        Locale locale = strings.indonesian
                ? new Locale("id", "ID") : Locale.US;
        DateFormat date = DateFormat.getDateInstance(DateFormat.MEDIUM, locale);
        DateFormat clock = DateFormat.getTimeInstance(DateFormat.SHORT, locale);
        Date value = new Date(time);
        return date.format(value) + " " + clock.format(value);
    }

    static String formatDay(long time, AppStrings strings) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(time);
        Calendar today = Calendar.getInstance();
        if (sameDay(then, today)) {
            return strings.today;
        }
        today.add(Calendar.DAY_OF_YEAR, -1);
        if (sameDay(then, today)) {
            return strings.yesterday;
        }
        Locale locale = strings.indonesian
                ? new Locale("id", "ID") : Locale.US;
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
                .format(new Date(time));
    }

    static String formatClock(long time, AppStrings strings) {
        Locale locale = strings.indonesian
                ? new Locale("id", "ID") : Locale.US;
        return DateFormat.getTimeInstance(DateFormat.SHORT, locale)
                .format(new Date(time));
    }

    private static boolean sameDay(Calendar first, Calendar second) {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
                && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR);
    }

    private List<Entry> readEntries() {
        List<Entry> entries = new ArrayList<Entry>();
        String raw = preferences.getString(KEY_ENTRIES, "[]");
        try {
            JSONArray array = new JSONArray(raw == null ? "[]" : raw);
            for (int i = 0; i < array.length(); i++) {
                Entry entry = Entry.fromJson(array.optJSONObject(i));
                if (entry != null) {
                    entries.add(entry);
                }
            }
        } catch (Throwable ignored) {
            return new ArrayList<Entry>();
        }
        sort(entries);
        trim(entries);
        return entries;
    }

    private void writeEntries(List<Entry> entries) {
        sort(entries);
        trim(entries);
        JSONArray array = new JSONArray();
        for (Entry entry : entries) {
            array.put(entry.toJson());
        }
        preferences.edit().putString(KEY_ENTRIES, array.toString()).apply();
    }

    private static void sort(List<Entry> entries) {
        Collections.sort(entries, new Comparator<Entry>() {
            @Override
            public int compare(Entry first, Entry second) {
                if (first.time == second.time) {
                    return Long.compare(second.id, first.id);
                }
                return Long.compare(second.time, first.time);
            }
        });
    }

    private static void trim(List<Entry> entries) {
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

    private static String normalizeType(String type) {
        if (TYPE_CALLBACK.equals(type)
                || TYPE_BROWSER.equals(type)
                || TYPE_UPDATE.equals(type)) {
            return type;
        }
        return TYPE_SYSTEM;
    }

    private static String normalizeFilter(String type) {
        if (TYPE_CALLBACK.equals(type)
                || TYPE_BROWSER.equals(type)
                || TYPE_UPDATE.equals(type)
                || TYPE_SYSTEM.equals(type)) {
            return type;
        }
        return TYPE_ALL;
    }

    private static String clean(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replace('\u0000', ' ')
                .replaceAll("[\\r\\n\\t]+", " ")
                .replaceAll(" {2,}", " ")
                .trim();
        if (cleaned.length() > maxLength) {
            cleaned = cleaned.substring(0, maxLength).trim();
        }
        return cleaned;
    }
}
