package com.yuurisan.kincatcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class UpdateReceiver extends BroadcastReceiver {
    static final String ACTION_CHECK_UPDATES =
            "com.yuurisan.kincatcher.CHECK_REPOSITORY_UPDATES";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String action = intent.getAction();
        if (!ACTION_CHECK_UPDATES.equals(action)) {
            return;
        }
        AppSettings settings = new AppSettings(context);
        if (!settings.notificationsEnabled()) {
            RepoUpdateChecker.cancel(context);
            return;
        }
        final PendingResult pending = goAsync();
        RepoUpdateChecker.checkAsync(context, false, new RepoUpdateChecker.Callback() {
            @Override
            public void onResult(RepoUpdateChecker.Result result) {
                try {
                    pending.finish();
                } catch (Throwable ignored) {
                }
            }
        });
    }
}
