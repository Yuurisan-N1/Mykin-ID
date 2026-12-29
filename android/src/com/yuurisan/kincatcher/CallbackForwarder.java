package com.yuurisan.kincatcher;

import android.net.Uri;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class CallbackForwarder {
    private CallbackForwarder() {
    }

    static String forwardUrl(Uri callback) {
        if (callback == null
                || !"kinapp".equals(lower(callback.getScheme()))
                || !"callback".equals(lower(callback.getHost()))) {
            return null;
        }
        String code;
        String target;
        try {
            code = callback.getQueryParameter("code");
            target = callback.getQueryParameter("state");
        } catch (Throwable ignored) {
            return null;
        }
        if (code == null || code.trim().isEmpty()
                || target == null || target.trim().isEmpty()) {
            return null;
        }
        Uri destination;
        try {
            destination = Uri.parse(target.trim());
        } catch (Throwable ignored) {
            return null;
        }
        if (!"https".equals(lower(destination.getScheme()))
                || !"wtaniago.my.id".equals(lower(destination.getHost()))
                || destination.getUserInfo() != null
                || destination.getPort() != -1
                || destination.getFragment() != null
                || !"/cb".equals(destination.getPath())) {
            return null;
        }
        String state = destination.getQueryParameter("state");
        if (state == null || state.trim().isEmpty()) {
            return null;
        }
        return destination.buildUpon()
                .clearQuery()
                .appendQueryParameter("state", state)
                .appendQueryParameter("code", code)
                .build()
                .toString();
    }

    static void forward(final MainActivity host, final String forward) {
        try {
            MainActivity.WORKER.execute(new Runnable() {
                @Override
                public void run() {
                    int code = -1;
                    try {
                        HttpURLConnection connection =
                                (HttpURLConnection) new URL(forward).openConnection();
                        connection.setConnectTimeout(15000);
                        connection.setReadTimeout(30000);
                        connection.setInstanceFollowRedirects(false);
                        connection.setRequestProperty("User-Agent", "MykinCatcher/2.16");
                        code = connection.getResponseCode();
                        readBody(code >= 400
                                ? connection.getErrorStream()
                                : connection.getInputStream());
                        connection.disconnect();
                    } catch (Throwable ignored) {
                        code = -1;
                    }
                    final int result = code;
                    final boolean ok = result >= 200 && result < 300;
                    host.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            AppStrings strings = host.strings();
                            try {
                                if (ok) {
                                    host.setPendingForward(null);
                                    host.hideContinue();
                                    host.setStatus(strings.callbackSent, false);
                                    host.history().add(
                                            HistoryStore.TYPE_CALLBACK,
                                            strings.callbackHistoryTitle,
                                            strings.callbackSent,
                                            false);
                                    Toast.makeText(host, strings.callbackSent,
                                            Toast.LENGTH_LONG).show();
                                } else {
                                    String detail = String.format(
                                            Locale.ROOT,
                                            strings.callbackFailed,
                                            result < 0
                                                    ? strings.network
                                                    : String.valueOf(result));
                                    host.setStatus(detail, true);
                                    host.history().add(
                                            HistoryStore.TYPE_CALLBACK,
                                            strings.callbackHistoryTitle,
                                            detail,
                                            true);
                                    host.showRetry();
                                }
                            } catch (Throwable error) {
                                host.showError(strings.callbackError, error);
                            }
                        }
                    });
                }
            });
        } catch (Throwable error) {
            host.showError(host.strings().callbackError, error);
        }
    }

    static String readBody(InputStream stream) {
        if (stream == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            char[] buffer = new char[1024];
            int count;
            while ((count = reader.read(buffer)) != -1 && out.length() < 4096) {
                out.append(buffer, 0, Math.min(count, 4096 - out.length()));
            }
            reader.close();
        } catch (Throwable ignored) {
            return out.toString();
        }
        return out.toString();
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
