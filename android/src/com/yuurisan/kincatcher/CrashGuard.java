package com.yuurisan.kincatcher;

import android.app.Activity;

final class CrashGuard {
    interface ErrorHandler {
        void onError(Throwable error);
    }

    private static boolean installed;
    private static Activity currentActivity;
    private static ErrorHandler currentHandler;
    private static Thread.UncaughtExceptionHandler previousHandler;

    private CrashGuard() {
    }

    static synchronized void install(Activity activity, ErrorHandler handler) {
        currentActivity = activity;
        currentHandler = handler;
        if (installed) {
            return;
        }
        installed = true;
        try {
            previousHandler = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(
                    new Thread.UncaughtExceptionHandler() {
                        @Override
                        public void uncaughtException(Thread thread, Throwable error) {
                            report(error);
                            if (previousHandler != null) {
                                previousHandler.uncaughtException(thread, error);
                            }
                        }
                    });
        } catch (Throwable ignored) {
        }
    }

    private static void report(final Throwable error) {
        final Activity activity;
        final ErrorHandler handler;
        synchronized (CrashGuard.class) {
            activity = currentActivity;
            handler = currentHandler;
        }
        if (activity == null || handler == null) {
            return;
        }
        try {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        handler.onError(error);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
