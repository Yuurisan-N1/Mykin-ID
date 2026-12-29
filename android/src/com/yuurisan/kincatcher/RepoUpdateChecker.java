package com.yuurisan.kincatcher;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class RepoUpdateChecker {
    interface Callback {
        void onResult(Result result);
    }

    static final class Result {
        final boolean success;
        final boolean changed;
        final boolean baseline;
        final boolean rateLimited;
        final String message;
        final String commitSha;
        final String releaseTag;

        Result(boolean success,
               boolean changed,
               boolean baseline,
               boolean rateLimited,
               String message,
               String commitSha,
               String releaseTag) {
            this.success = success;
            this.changed = changed;
            this.baseline = baseline;
            this.rateLimited = rateLimited;
            this.message = message == null ? "" : message;
            this.commitSha = commitSha == null ? "" : commitSha;
            this.releaseTag = releaseTag == null ? "" : releaseTag;
        }
    }

    private static final String CHANNEL_ID = "mykin_repository_updates";
    private static final int NOTIFICATION_ID = 4107;
    private static final int REQUEST_CODE = 4108;
    private static final long INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private RepoUpdateChecker() {
    }

    static void checkAsync(final Context context,
                           final boolean manual,
                           final Callback callback) {
        final Context app = context.getApplicationContext();
        WORKER.execute(new Runnable() {
            @Override
            public void run() {
                Result result = checkNow(app, manual);
                if (callback != null) {
                    callback.onResult(result);
                }
            }
        });
    }

    static Result checkNow(Context context, boolean manual) {
        Context app = context.getApplicationContext();
        AppSettings settings = new AppSettings(app);
        AppStrings strings = settings.strings();
        HistoryStore history = new HistoryStore(app);
        long now = System.currentTimeMillis();
        try {
            ApiResponse commit = request(
                    RepoUrlPolicy.API_REPOSITORY + "/commits/main",
                    settings.commitEtag());
            if (commit.rateLimited) {
                return finishFailure(settings, history, strings, now, true, manual);
            }
            if (commit.status != 200 && commit.status != 304) {
                return finishFailure(settings, history, strings, now, false, manual);
            }

            ApiResponse release = request(
                    RepoUrlPolicy.API_REPOSITORY + "/releases/latest",
                    settings.releaseEtag());
            if (release.rateLimited) {
                return finishFailure(settings, history, strings, now, true, manual);
            }
            if (release.status != 200 && release.status != 304 && release.status != 404) {
                return finishFailure(settings, history, strings, now, false, manual);
            }

            String previousSha = settings.lastCommitSha();
            String previousTag = settings.lastReleaseTag();
            String currentSha = previousSha;
            String currentTag = previousTag;
            String commitTitle = "";

            if (commit.status == 200) {
                JSONObject object = new JSONObject(commit.body);
                currentSha = object.optString("sha", previousSha).trim();
                JSONObject commitObject = object.optJSONObject("commit");
                if (commitObject != null) {
                    commitTitle = firstLine(commitObject.optString("message", ""));
                }
                if (!commit.etag.isEmpty()) {
                    settings.setCommitEtag(commit.etag);
                }
            }
            if (release.status == 200) {
                JSONObject object = new JSONObject(release.body);
                currentTag = object.optString("tag_name", previousTag).trim();
                if (!release.etag.isEmpty()) {
                    settings.setReleaseEtag(release.etag);
                }
            } else if (release.status == 404) {
                currentTag = "";
                settings.setReleaseEtag("");
            }

            boolean baseline = !settings.updateBaselineReady();
            boolean commitChanged = !baseline
                    && !previousSha.isEmpty()
                    && !currentSha.isEmpty()
                    && !previousSha.equals(currentSha);
            boolean releaseChanged = !baseline
                    && !currentTag.isEmpty()
                    && !previousTag.equals(currentTag);
            boolean changed = commitChanged || releaseChanged;

            settings.setLastCommitSha(currentSha);
            settings.setLastReleaseTag(currentTag);
            settings.setUpdateBaselineReady(true);
            settings.setLastUpdateCheck(now);

            String message;
            if (baseline) {
                message = strings.updateBaseline;
                history.add(HistoryStore.TYPE_UPDATE,
                        strings.updateHistoryTitle, message, false);
            } else if (releaseChanged) {
                message = strings.updateReleaseBody + " " + currentTag + ".";
                history.add(HistoryStore.TYPE_UPDATE,
                        strings.updateAvailableTitle, message, false);
                notifyUpdate(app, settings, strings, message, "releases");
            } else if (commitChanged) {
                message = strings.updateCommitBody;
                if (!commitTitle.isEmpty()) {
                    message += " " + commitTitle;
                }
                history.add(HistoryStore.TYPE_UPDATE,
                        strings.updateAvailableTitle, message, false);
                notifyUpdate(app, settings, strings, message, "repository");
            } else {
                message = strings.updateNone;
                if (manual) {
                    history.add(HistoryStore.TYPE_UPDATE,
                            strings.updateHistoryTitle, message, false);
                }
            }
            settings.setLastUpdateResult(message);
            return new Result(true, changed, baseline, false,
                    message, currentSha, currentTag);
        } catch (Throwable ignored) {
            return finishFailure(settings, history, strings, now, false, manual);
        }
    }

    private static Result finishFailure(AppSettings settings,
                                        HistoryStore history,
                                        AppStrings strings,
                                        long now,
                                        boolean rateLimited,
                                        boolean manual) {
        String message = rateLimited ? strings.updateRateLimited : strings.updateFailed;
        settings.setLastUpdateCheck(now);
        settings.setLastUpdateResult(message);
        if (manual) {
            history.add(HistoryStore.TYPE_UPDATE,
                    strings.updateHistoryTitle, message, true);
        }
        return new Result(false, false, false, rateLimited, message,
                settings.lastCommitSha(), settings.lastReleaseTag());
    }

    static void schedule(Context context) {
        Context app = context.getApplicationContext();
        AppSettings settings = new AppSettings(app);
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) {
            return;
        }
        PendingIntent pending = pendingIntent(app);
        try {
            alarms.cancel(pending);
            if (!settings.notificationsEnabled()) {
                return;
            }
            long first = System.currentTimeMillis() + INTERVAL_MS;
            alarms.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP, first, INTERVAL_MS, pending);
        } catch (Throwable ignored) {
        }
    }

    static void cancel(Context context) {
        Context app = context.getApplicationContext();
        AlarmManager alarms = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) {
            try {
                alarms.cancel(pendingIntent(app));
            } catch (Throwable ignored) {
            }
        }
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, UpdateReceiver.class);
        intent.setAction(UpdateReceiver.ACTION_CHECK_UPDATES);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags);
    }

    static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT < 33) {
            return true;
        }
        return context.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                == PackageManager.PERMISSION_GRANTED;
    }

    private static void notifyUpdate(Context context,
                                     AppSettings settings,
                                     AppStrings strings,
                                     String message,
                                     String section) {
        if (!settings.notificationsEnabled() || !canNotify(context)) {
            return;
        }
        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    strings.notificationChannel,
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(strings.notificationChannelBody);
            channel.enableVibration(false);
            manager.createNotificationChannel(channel);
        }
        Intent open = new Intent(context, MainActivity.class);
        open.putExtra("section", section);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent content = PendingIntent.getActivity(
                context, NOTIFICATION_ID, open, flags);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle(strings.updateAvailableTitle)
                .setContentText(message)
                .setStyle(new Notification.BigTextStyle().bigText(message))
                .setContentIntent(content)
                .setAutoCancel(true)
                .setShowWhen(true);
        try {
            manager.notify(NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
        }
    }

    private static ApiResponse request(String url, String etag) throws Exception {
        HttpURLConnection connection =
                (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(20000);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("User-Agent", "MykinCatcher/2.16");
        connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        if (etag != null && !etag.isEmpty()) {
            connection.setRequestProperty("If-None-Match", etag);
        }
        int status = connection.getResponseCode();
        String remaining = connection.getHeaderField("X-RateLimit-Remaining");
        boolean rateLimited = status == 403 && "0".equals(remaining);
        String responseEtag = connection.getHeaderField("ETag");
        String body = "";
        if (status == 200) {
            body = readBody(connection.getInputStream());
        } else if (status >= 400) {
            readBody(connection.getErrorStream());
        }
        connection.disconnect();
        return new ApiResponse(status, body,
                responseEtag == null ? "" : responseEtag, rateLimited);
    }

    private static String readBody(InputStream stream) {
        if (stream == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1 && out.length() < 262144) {
                out.append(buffer, 0, Math.min(count, 262144 - out.length()));
            }
            reader.close();
        } catch (Throwable ignored) {
            return out.toString();
        }
        return out.toString();
    }

    private static String firstLine(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replace('\r', '\n').split("\n")[0].trim();
        return cleaned.length() > 120 ? cleaned.substring(0, 120).trim() : cleaned;
    }

    private static final class ApiResponse {
        final int status;
        final String body;
        final String etag;
        final boolean rateLimited;

        ApiResponse(int status, String body, String etag, boolean rateLimited) {
            this.status = status;
            this.body = body == null ? "" : body;
            this.etag = etag == null ? "" : etag;
            this.rateLimited = rateLimited;
        }
    }
}
