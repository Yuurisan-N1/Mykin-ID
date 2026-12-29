package com.yuurisan.kincatcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity implements
        CatcherPage.Actions,
        SettingsPage.Actions,
        RepositoryPage.Host,
        HistoryPage.Host,
        BottomNav.Listener {

    static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final int REQUEST_NOTIFICATIONS = 4109;
    private static final int PAGE_CATCHER = 0;
    private static final int PAGE_REPOSITORY = 1;
    private static final int PAGE_HISTORY = 2;
    private static final int PAGE_SETTINGS = 3;

    static String savedStatus;
    static boolean savedStatusError;
    static boolean savedRetry;
    static String savedPendingForward;
    static int savedPage = PAGE_CATCHER;

    private AppSettings settings;
    private ThemePalette palette;
    private AppStrings strings;
    private HistoryStore history;

    private FrameLayout root;
    private FrameLayout pageHost;
    private BottomNav nav;
    private CatcherPage catcherPage;
    private RepositoryPage repoPage;
    private HistoryPage historyPage;
    private SettingsPage settingsPage;

    private View toastView;
    private ImageView toastIcon;
    private TextView toastText;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideToast = new Runnable() {
        @Override
        public void run() {
            if (toastView != null) {
                toastView.animate().alpha(0f).translationY(Ui.dp(MainActivity.this, 8))
                        .setDuration(180L).start();
            }
        }
    };

    private int currentPage = -1;
    private int bottomInsetCache;
    private String pendingForward;
    private String pendingRepoSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = new AppSettings(this);
        palette = settings.palette();
        strings = settings.strings();
        history = new HistoryStore(this);
        pendingForward = savedPendingForward;

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(palette.bg));
        }

        CrashGuard.install(this, new CrashGuard.ErrorHandler() {
            @Override
            public void onError(Throwable error) {
                showError(strings.appError, error);
            }
        });
        try {
            setContentView(buildShell());
            int page = savedInstanceState != null
                    ? savedInstanceState.getInt("page", savedPage) : savedPage;
            showPage(page, false);
            String section = getIntent() == null
                    ? null : getIntent().getStringExtra("section");
            if (section != null) {
                openRepository(section);
            }
            restoreStatus();
            RepoUpdateChecker.schedule(this);
            boolean handled = handleCallback(getIntent());
            if (!handled) {
                maybeCheckUpdates();
            }
        } catch (Throwable error) {
            showFatal(error);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("page", currentPage < 0 ? PAGE_CATCHER : currentPage);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        try {
            setIntent(intent);
            boolean handled = handleCallback(intent);
            String section = intent == null ? null : intent.getStringExtra("section");
            if (!handled && section != null) {
                openRepository(section);
            }
        } catch (Throwable error) {
            showError(strings.callbackError, error);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentPage == PAGE_REPOSITORY && repoPage != null) {
            repoPage.onShown();
        }
    }

    @Override
    protected void onPause() {
        if (repoPage != null) {
            repoPage.onHidden();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (repoPage != null) {
            repoPage.onDestroy();
            repoPage = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (currentPage == PAGE_REPOSITORY && repoPage != null && repoPage.canGoBack()) {
            repoPage.goBack();
            return;
        }
        if (currentPage != PAGE_CATCHER) {
            showPage(PAGE_CATCHER, true);
            return;
        }
        super.onBackPressed();
    }

    private View buildShell() {
        root = new FrameLayout(this);
        BackdropView backdrop = new BackdropView(this, palette);
        root.addView(backdrop, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        BackdropPainter.attach(backdrop);

        pageHost = new FrameLayout(this);
        pageHost.setFocusable(true);
        pageHost.setFocusableInTouchMode(true);
        root.addView(pageHost, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        int[] icons = new int[]{
                R.drawable.ic_bolt,
                R.drawable.ic_code,
                R.drawable.ic_clock,
                R.drawable.ic_sliders};
        String[] labels = new String[]{
                strings.navCatcher,
                strings.navRepository,
                strings.navHistory,
                strings.navSettings};
        nav = new BottomNav(this, palette, icons, labels, PAGE_CATCHER, this);
        FrameLayout.LayoutParams navParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        navParams.leftMargin = Ui.dp(this, 14);
        navParams.rightMargin = Ui.dp(this, 14);
        navParams.bottomMargin = Ui.dp(this, 12);
        root.addView(nav, navParams);

        applyWindow();
        return root;
    }

    private int navSpace() {
        return Ui.dp(this, 88);
    }

    private void applyWindow() {
        final Window window = getWindow();
        if (window == null) {
            return;
        }
        final int baseBottom = Ui.dp(this, 12);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setNavigationBarContrastEnforced(false);
            try {
                View decor = window.getDecorView();
                WindowInsetsController controller = decor == null
                        ? null : decor.getWindowInsetsController();
                if (controller != null) {
                    int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(palette.dark ? 0 : light, light);
                }
            } catch (Throwable ignored) {
            }
            root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                    int top = insets.getInsets(
                            WindowInsets.Type.systemBars()
                                    | WindowInsets.Type.displayCutout()).top;
                    int bars = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
                    int ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
                    applyInsets(top, bars, Math.max(bars, ime), baseBottom);
                    return WindowInsets.CONSUMED;
                }
            });
            root.requestApplyInsets();
        } else {
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(palette.bgSoft);
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            if (!palette.dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            View decor = window.getDecorView();
            if (decor != null) {
                decor.setSystemUiVisibility(flags);
            }
            int statusBar = 0;
            int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) {
                statusBar = getResources().getDimensionPixelSize(id);
            }
            applyInsets(statusBar, 0, 0, baseBottom);
        }
    }

    private void applyInsets(int topInset, int barsBottom, int contentBottom, int navBottomBase) {
        bottomInsetCache = barsBottom;
        pageHost.setPadding(0, topInset, 0, Math.max(barsBottom + navSpace(), contentBottom));
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) nav.getLayoutParams();
        if (params != null) {
            params.bottomMargin = barsBottom + navBottomBase;
            nav.setLayoutParams(params);
        }
    }

    private View pageAt(int index) {
        if (index == PAGE_CATCHER) {
            if (catcherPage == null) {
                catcherPage = new CatcherPage(this, this, settings, palette, strings, history);
            }
            return catcherPage;
        }
        if (index == PAGE_REPOSITORY) {
            if (repoPage == null) {
                String section = pendingRepoSection != null
                        ? pendingRepoSection : RepositoryPage.savedSection;
                repoPage = new RepositoryPage(this, this, section);
            }
            return repoPage;
        }
        if (index == PAGE_HISTORY) {
            if (historyPage == null) {
                historyPage = new HistoryPage(this, this);
            }
            return historyPage;
        }
        if (settingsPage == null) {
            settingsPage = new SettingsPage(this, this, settings, palette, strings);
        }
        return settingsPage;
    }

    private void showPage(int index, boolean animate) {
        index = Math.max(PAGE_CATCHER, Math.min(PAGE_SETTINGS, index));
        if (currentPage == index && pageHost.getChildCount() > 0) {
            return;
        }
        View target = pageAt(index);
        pageHost.removeAllViews();
        pageHost.addView(target, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        currentPage = index;
        savedPage = index;
        if (nav != null) {
            nav.setActive(index, animate);
        }
        if (index == PAGE_REPOSITORY && repoPage != null) {
            repoPage.onShown();
        } else if (repoPage != null) {
            repoPage.onHidden();
        }
        if (index == PAGE_HISTORY && historyPage != null) {
            historyPage.refresh();
        }
        if (index == PAGE_CATCHER && catcherPage != null) {
            catcherPage.refreshRecent();
            if (savedStatus != null && !savedStatus.isEmpty()) {
                catcherPage.setStatus(savedStatus, savedStatusError);
                if (savedRetry && pendingForward != null) {
                    catcherPage.showRetry();
                }
            }
        }
        pageHost.requestFocus();
        if (animate) {
            target.setAlpha(0f);
            target.setTranslationY(Ui.dp(this, 10));
            target.animate().alpha(1f).translationY(0f).setDuration(220L).start();
        }
    }

    @Override
    public void onSelect(int index) {
        showPage(index, true);
    }

    private void restoreStatus() {
        if (savedStatus != null && !savedStatus.isEmpty()) {
            setStatus(savedStatus, savedStatusError);
            if (savedRetry && pendingForward != null && catcherPage != null) {
                catcherPage.showRetry();
            }
        }
    }

    private void maybeCheckUpdates() {
        long last = settings.lastUpdateCheck();
        long age = System.currentTimeMillis() - last;
        if (last <= 0L || age >= 6L * 60L * 60L * 1000L) {
            checkUpdatesInternal(false);
        }
    }

    private void showFatal(Throwable error) {
        try {
            ScrollView scroll = new ScrollView(this);
            scroll.setBackgroundColor(palette == null ? 0xFFEEF1F7 : palette.bg);
            TextView view = new TextView(this);
            view.setText("Mykin Catcher error: " + describe(error));
            view.setTextColor(palette == null ? 0xFFD92D24 : palette.dangerFg);
            view.setTextSize(16);
            view.setPadding(Ui.dp(this, 24), Ui.dp(this, 48),
                    Ui.dp(this, 24), Ui.dp(this, 24));
            scroll.addView(view);
            setContentView(scroll);
        } catch (Throwable ignored) {
        }
    }

    static String describe(Throwable error) {
        if (error == null) {
            return "unknown error";
        }
        String message = error.getMessage();
        String name = error.getClass().getSimpleName();
        return message == null || message.isEmpty() ? name : name + ": " + message;
    }

    void showError(String step, Throwable error) {
        try {
            if (pageHost == null) {
                showFatal(error);
            } else {
                setStatus(step + ": " + describe(error), true);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean handleCallback(Intent launch) {
        Uri callback;
        try {
            callback = launch == null ? null : launch.getData();
        } catch (Throwable error) {
            showError(strings.callbackError, error);
            return true;
        }
        if (callback == null || !"kinapp".equals(callback.getScheme())) {
            return false;
        }
        String forward = CallbackForwarder.forwardUrl(callback);
        if (forward == null) {
            setStatus(strings.invalidCallback, true);
            history.add(HistoryStore.TYPE_CALLBACK,
                    strings.callbackHistoryTitle, strings.invalidCallback, true);
            showPage(PAGE_CATCHER, true);
            return true;
        }
        pendingForward = forward;
        savedPendingForward = forward;
        savedRetry = false;
        setStatus(strings.callbackCaptured, false);
        history.add(HistoryStore.TYPE_CALLBACK,
                strings.callbackHistoryTitle, strings.callbackCaptured, false);
        showPage(PAGE_CATCHER, true);
        forwardCallback(forward);
        return true;
    }

    void setStatus(String text, boolean error) {
        savedStatus = text;
        savedStatusError = error;
        try {
            if (catcherPage != null) {
                catcherPage.setStatus(text, error);
            }
        } catch (Throwable ignored) {
        }
    }

    void forwardCallback(String forward) {
        CallbackForwarder.forward(this, forward);
    }

    void setPendingForward(String forward) {
        pendingForward = forward;
        savedPendingForward = forward;
        if (forward == null) {
            savedRetry = false;
        }
    }

    void hideContinue() {
        savedRetry = false;
        if (catcherPage != null) {
            catcherPage.hideRetry();
        }
    }

    void showRetry() {
        savedRetry = true;
        if (catcherPage != null) {
            catcherPage.showRetry();
        }
    }

    @Override
    public void retrySending() {
        try {
            if (pendingForward != null && catcherPage != null) {
                catcherPage.hideRetry();
                savedRetry = false;
                setStatus(strings.callbackCaptured, false);
                forwardCallback(pendingForward);
            }
        } catch (Throwable error) {
            showError(strings.callbackError, error);
        }
    }

    @Override
    public void openRepositoryPage() {
        openRepository("repository");
    }

    @Override
    public void openRepository(String section) {
        boolean existed = repoPage != null;
        pendingRepoSection = section;
        showPage(PAGE_REPOSITORY, true);
        pendingRepoSection = null;
        if (existed && repoPage != null && section != null) {
            repoPage.loadSection(section);
        }
    }

    @Override
    public void openHistory() {
        showPage(PAGE_HISTORY, true);
    }

    @Override
    public void checkUpdates() {
        checkUpdatesInternal(true);
    }

    private void checkUpdatesInternal(final boolean manual) {
        if (catcherPage != null && catcherPage.isCheckingUpdates()) {
            return;
        }
        if (catcherPage != null) {
            catcherPage.setUpdateStatus(strings.checkingUpdates, true);
        }
        RepoUpdateChecker.checkAsync(this, manual, new RepoUpdateChecker.Callback() {
            @Override
            public void onResult(final RepoUpdateChecker.Result result) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (catcherPage != null) {
                            String checked = strings.lastCheckedPrefix
                                    + HistoryStore.formatDateTime(
                                            System.currentTimeMillis(), strings)
                                    + ". " + result.message;
                            catcherPage.setUpdateStatus(checked, false);
                        }
                        if (manual) {
                            toast(result.message);
                        }
                    }
                });
            }
        });
    }

    @Override
    public void setTheme(String theme) {
        if (settings.theme().equals(theme)) {
            return;
        }
        settings.setTheme(theme);
        history.add(HistoryStore.TYPE_SYSTEM, strings.systemHistoryTitle,
                strings.theme + ": " + (settings.darkTheme()
                        ? strings.dark : strings.light), false);
        recreate();
    }

    @Override
    public void setLanguage(String language) {
        if (settings.language().equals(language)) {
            return;
        }
        settings.setLanguage(language);
        AppStrings next = settings.strings();
        history.add(HistoryStore.TYPE_SYSTEM, next.systemHistoryTitle,
                next.language + ": " + (settings.indonesian()
                        ? next.indonesianName : next.english), false);
        recreate();
    }

    @Override
    public void setNotifications(boolean enabled) {
        if (settings.notificationsEnabled() == enabled) {
            if (enabled) {
                requestNotificationPermissionIfNeeded();
            }
            return;
        }
        settings.setNotificationsEnabled(enabled);
        if (enabled) {
            RepoUpdateChecker.schedule(this);
            requestNotificationPermissionIfNeeded();
            checkUpdatesInternal(false);
        } else {
            RepoUpdateChecker.cancel(this);
        }
        history.add(HistoryStore.TYPE_SYSTEM, strings.systemHistoryTitle,
                strings.notifications + ": " + (enabled ? strings.on : strings.off),
                false);
        recreate();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{"android.permission.POST_NOTIFICATIONS"},
                    REQUEST_NOTIFICATIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_NOTIFICATIONS) {
            return;
        }
        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (!granted) {
            toast(strings.permissionNeeded);
        }
    }

    @Override
    public AppStrings strings() {
        return strings;
    }

    @Override
    public HistoryStore history() {
        return history;
    }

    @Override
    public ThemePalette palette() {
        return palette;
    }

    @Override
    public void toast(String message) {
        showToast(message, R.drawable.ic_check, palette.green);
    }

    @Override
    public void confirmClearHistory() {
        ConfirmDialog.show(this, palette,
                strings.clearConfirmTitle, strings.clearConfirmBody,
                strings.cancel, strings.clear,
                new Runnable() {
                    @Override
                    public void run() {
                        history.clear();
                        showToast(strings.historyCleared, R.drawable.ic_check, palette.green);
                        if (historyPage != null) {
                            historyPage.refresh();
                        }
                        if (catcherPage != null) {
                            catcherPage.refreshRecent();
                        }
                    }
                });
    }

    private void showToast(String message, int iconRes, int tint) {
        if (root == null) {
            return;
        }
        if (toastView == null) {
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setBackground(new GlassDrawable(
                    Ui.density(this), GlassDrawable.STYLE_POP, 999f, palette));
            pill.setPadding(Ui.dp(this, 14), Ui.dp(this, 10),
                    Ui.dp(this, 16), Ui.dp(this, 10));
            pill.setElevation(18f * Ui.density(this));

            toastIcon = new ImageView(this);
            toastIcon.setImageTintList(ColorStateList.valueOf(palette.green));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    Ui.dp(this, 16), Ui.dp(this, 16));
            pill.addView(toastIcon, iconParams);

            toastText = Ui.text(this, "", 12.5f, palette.label, true);
            toastText.setSingleLine(true);
            toastText.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            textParams.leftMargin = Ui.dp(this, 8);
            pill.addView(toastText, textParams);

            toastView = pill;
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            params.bottomMargin = navSpace() + Ui.dp(this, 6) + bottomInsetCache;
            params.leftMargin = Ui.dp(this, 20);
            params.rightMargin = Ui.dp(this, 20);
            root.addView(toastView, params);
        }
        toastIcon.setImageResource(iconRes);
        toastIcon.setImageTintList(ColorStateList.valueOf(tint));
        toastText.setText(message);
        handler.removeCallbacks(hideToast);
        toastView.animate().cancel();
        toastView.setVisibility(View.VISIBLE);
        toastView.setAlpha(0f);
        toastView.setTranslationY(Ui.dp(this, 10));
        toastView.animate().alpha(1f).translationY(0f).setDuration(200L).start();
        handler.postDelayed(hideToast, 2400L);
    }
}
