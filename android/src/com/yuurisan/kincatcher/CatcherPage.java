package com.yuurisan.kincatcher;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

final class CatcherPage extends FrameLayout {

    interface Actions {
        void retrySending();

        void openRepository(String section);

        void openHistory();

        void checkUpdates();
    }

    private final Activity activity;
    private final Actions actions;
    private final AppSettings settings;
    private final ThemePalette palette;
    private final AppStrings strings;
    private final HistoryStore history;

    private TextView status;
    private View statusPill;
    private View statusDot;
    private GlassButton retryButton;
    private TextView updateStatus;
    private GlassButton checkButton;
    private LinearLayout recentList;
    private boolean checkingUpdates;

    CatcherPage(Activity activity, Actions actions, AppSettings settings,
                ThemePalette palette, AppStrings strings, HistoryStore history) {
        super(activity);
        this.activity = activity;
        this.actions = actions;
        this.settings = settings;
        this.palette = palette;
        this.strings = strings;
        this.history = history;
        build();
    }

    void setStatus(String text, boolean error) {
        if (status == null) {
            return;
        }
        status.setText(text == null ? strings.appError : text);
        status.setTextColor(error ? palette.dangerFg : palette.label2);
        if (statusDot != null && statusDot.getBackground() != null) {
            statusDot.getBackground().mutate().setTint(error ? palette.red : palette.green);
        }
        boolean wasHidden = statusPill.getVisibility() != View.VISIBLE;
        statusPill.setVisibility(View.VISIBLE);
        if (wasHidden) {
            statusPill.setAlpha(0f);
            statusPill.setTranslationY(Ui.dp(activity, 8));
            statusPill.animate().alpha(1f).translationY(0f).setDuration(260L)
                    .setInterpolator(new DecelerateInterpolator(1.6f)).start();
        }
    }

    void showRetry() {
        retryButton.setText(strings.retrySending);
        retryButton.setVisibility(View.VISIBLE);
    }

    void hideRetry() {
        retryButton.setVisibility(View.GONE);
    }

    void setUpdateStatus(String text, boolean checking) {
        checkingUpdates = checking;
        if (updateStatus != null) {
            updateStatus.setText(text);
        }
        if (checkButton != null) {
            checkButton.setText(strings.checkUpdates);
            checkButton.setEnabled(!checking);
            checkButton.setAlpha(checking ? 0.55f : 1f);
        }
    }

    boolean isCheckingUpdates() {
        return checkingUpdates;
    }

    void refreshRecent() {
        if (recentList == null) {
            return;
        }
        recentList.removeAllViews();
        List<HistoryStore.Entry> entries = history.entries();
        if (entries.isEmpty()) {
            TextView empty = Ui.desc(activity, strings.noActivity, palette);
            empty.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 14),
                    Ui.dp(activity, 16), Ui.dp(activity, 14));
            recentList.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            return;
        }
        int count = Math.min(3, entries.size());
        for (int i = 0; i < count; i++) {
            HistoryStore.Entry entry = entries.get(i);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 12),
                    Ui.dp(activity, 16), Ui.dp(activity, 12));
            row.setClickable(true);

            View dot = new View(activity);
            GradientDrawable dotDrawable = new GradientDrawable();
            dotDrawable.setShape(GradientDrawable.OVAL);
            dotDrawable.setColor(entry.error ? palette.red : typeColor(entry.type));
            dot.setBackground(dotDrawable);
            row.addView(dot, new LinearLayout.LayoutParams(
                    Ui.dp(activity, 7), Ui.dp(activity, 7)));

            TextView title = Ui.text(activity, entry.title, 13f, palette.label, true);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            titleParams.leftMargin = Ui.dp(activity, 10);
            row.addView(title, titleParams);

            TextView time = Ui.text(activity,
                    HistoryStore.formatClock(entry.time, strings), 11.5f, palette.label3, false);
            LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            timeParams.leftMargin = Ui.dp(activity, 10);
            row.addView(time, timeParams);

            row.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    actions.openHistory();
                }
            });
            recentList.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            if (i < count - 1) {
                recentList.addView(Ui.divider(activity, palette));
            }
        }
    }

    private int typeColor(String type) {
        if (HistoryStore.TYPE_CALLBACK.equals(type)) {
            return palette.green;
        }
        if (HistoryStore.TYPE_UPDATE.equals(type)) {
            return palette.orange;
        }
        if (HistoryStore.TYPE_BROWSER.equals(type)) {
            return palette.accent;
        }
        return palette.label3;
    }

    private String versionName() {
        try {
            PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            if (info.versionName != null && !info.versionName.isEmpty()) {
                return info.versionName;
            }
        } catch (Throwable ignored) {
        }
        return "2.18";
    }

    private void build() {
        ScrollView scroll = Ui.scroll(activity);
        LinearLayout column = Ui.column(activity);
        scroll.addView(column, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        addView(scroll, new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout header = buildHeader();
        column.addView(header, Ui.matchWrap(activity, 0));

        View hero = buildHero();
        column.addView(hero, Ui.matchWrap(activity, 18));

        View steps = buildSteps();
        column.addView(steps, Ui.matchWrap(activity, 14));

        View repository = buildRepository();
        column.addView(repository, Ui.matchWrap(activity, 14));

        View activityCard = buildActivity();
        column.addView(activityCard, Ui.matchWrap(activity, 14));

        Ui.stagger(new View[]{header, hero, steps, repository, activityCard});
    }

    private LinearLayout buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(new BrandMarkView(activity, palette),
                new LinearLayout.LayoutParams(Ui.dp(activity, 42), Ui.dp(activity, 42)));

        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView appName = Ui.text(activity, strings.appName, 20f, palette.label, true);
        appName.setLetterSpacing(-0.014f);
        titles.addView(appName);
        TextView byline = Ui.text(activity, strings.byline, 12.5f, palette.label3, false);
        LinearLayout.LayoutParams bylineParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        bylineParams.topMargin = Ui.dp(activity, 3);
        titles.addView(byline, bylineParams);
        LinearLayout.LayoutParams titlesParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titlesParams.leftMargin = Ui.dp(activity, 12);
        header.addView(titles, titlesParams);

        TextView version = Ui.text(activity, "v" + versionName(), 11.5f, palette.label2, true);
        version.setGravity(Gravity.CENTER);
        version.setBackground(new GlassDrawable(
                Ui.density(activity), GlassDrawable.STYLE_QUIET, 999f, palette));
        version.setPadding(Ui.dp(activity, 11), Ui.dp(activity, 6),
                Ui.dp(activity, 11), Ui.dp(activity, 6));
        header.addView(version, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return header;
    }

    private View buildHero() {
        FrostedPanel panel = Ui.panel(activity, palette);
        int pad = Ui.dp(activity, 18);
        panel.setPadding(pad, pad, pad, pad);

        panel.addView(Ui.label(activity, strings.catcherLabel, palette));

        TextView title = Ui.text(activity, strings.catcherTitle, 20f, palette.label, true);
        title.setLetterSpacing(-0.016f);
        title.setLineSpacing(Ui.dp(activity, 2), 1f);
        panel.addView(title, Ui.matchWrap(activity, 8));

        panel.addView(Ui.body(activity, strings.catcherBody, palette), Ui.matchWrap(activity, 8));

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setBackground(new GlassDrawable(
                Ui.density(activity), GlassDrawable.STYLE_INSET, 14f, palette));
        pill.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 11),
                Ui.dp(activity, 14), Ui.dp(activity, 11));

        View dot = new View(activity);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setColor(palette.green);
        dot.setBackground(dotDrawable);
        pill.addView(dot, new LinearLayout.LayoutParams(
                Ui.dp(activity, 8), Ui.dp(activity, 8)));

        status = Ui.text(activity, strings.catcherReady, 13f, palette.label2, false);
        status.setLineSpacing(Ui.dp(activity, 2), 1f);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        statusParams.leftMargin = Ui.dp(activity, 10);
        pill.addView(status, statusParams);
        statusPill = pill;
        statusDot = dot;
        panel.addView(pill, Ui.matchWrap(activity, 14));

        retryButton = Ui.button(activity, strings.retrySending, palette, GlassDrawable.STYLE_PRIMARY);
        retryButton.setVisibility(View.GONE);
        retryButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                actions.retrySending();
            }
        });
        panel.addView(retryButton, Ui.matchHeight(activity, 44, 12));
        return panel;
    }

    private View buildSteps() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.stepsTitle));
        panel.addView(Ui.divider(activity, palette));
        String[] steps = new String[]{strings.step1, strings.step2, strings.step3};
        for (int i = 0; i < steps.length; i++) {
            panel.addView(stepRow(i + 1, steps[i]));
            if (i < steps.length - 1) {
                panel.addView(Ui.divider(activity, palette));
            }
        }
        return panel;
    }

    private LinearLayout stepRow(int number, String text) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 13),
                Ui.dp(activity, 16), Ui.dp(activity, 13));

        TextView badge = Ui.text(activity, String.valueOf(number), 11.5f, palette.accentFg, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(new GlassDrawable(
                Ui.density(activity), GlassDrawable.STYLE_TINTED, 999f, palette));
        row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(activity, 24), Ui.dp(activity, 24)));

        TextView body = Ui.body(activity, text, palette);
        body.setTextSize(13f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bodyParams.leftMargin = Ui.dp(activity, 12);
        row.addView(body, bodyParams);
        return row;
    }

    private View buildRepository() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.repositoryLabel));
        panel.addView(Ui.divider(activity, palette));

        LinearLayout body = Ui.column(activity);
        int pad = Ui.dp(activity, 16);
        body.setPadding(pad, pad, pad, pad);

        TextView title = Ui.text(activity, strings.repositoryTitle, 15f, palette.label, true);
        body.addView(title);
        body.addView(Ui.desc(activity, strings.repositoryBody, palette), Ui.matchWrap(activity, 6));

        GlassButton repository = repositoryButton(
                strings.repository, "repository", GlassDrawable.STYLE_PRIMARY);
        GlassButton releases = repositoryButton(
                strings.releases, "releases", GlassDrawable.STYLE_QUIET);
        body.addView(buttonRow(repository, releases), Ui.matchWrap(activity, 14));

        GlassButton source = repositoryButton(
                strings.source, "source", GlassDrawable.STYLE_QUIET);
        GlassButton actions = repositoryButton(
                strings.actions, "actions", GlassDrawable.STYLE_QUIET);
        body.addView(buttonRow(source, actions), Ui.matchWrap(activity, 8));

        TextView note = Ui.text(activity, strings.secureBrowserNote, 11.5f, palette.label3, false);
        note.setLineSpacing(Ui.dp(activity, 2), 1f);
        body.addView(note, Ui.matchWrap(activity, 12));

        panel.addView(body);
        return panel;
    }

    private GlassButton repositoryButton(String text, final String section, int style) {
        GlassButton button = Ui.button(activity, text, palette, style);
        button.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                actions.openRepository(section);
            }
        });
        return button;
    }

    private LinearLayout buttonRow(GlassButton first, GlassButton second) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(first, new LinearLayout.LayoutParams(0, Ui.dp(activity, 44), 1f));
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(
                0, Ui.dp(activity, 44), 1f);
        secondParams.leftMargin = Ui.dp(activity, 8);
        row.addView(second, secondParams);
        return row;
    }

    private View buildActivity() {
        FrostedPanel panel = Ui.panel(activity, palette);
        GlassButton viewAll = new GlassButton(activity, GlassDrawable.STYLE_GHOST, 9f, 12f, palette);
        viewAll.setText(strings.viewAll);
        viewAll.setGravity(Gravity.CENTER);
        viewAll.setPadding(Ui.dp(activity, 8), 0, Ui.dp(activity, 8), 0);
        viewAll.setMinHeight(Ui.dp(activity, 28));
        viewAll.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                actions.openHistory();
            }
        });
        panel.addView(Ui.panelHeadWithAction(activity, palette, strings.recentTitle, viewAll));
        panel.addView(Ui.divider(activity, palette));

        recentList = Ui.column(activity);
        panel.addView(recentList);
        panel.addView(Ui.divider(activity, palette));

        LinearLayout foot = Ui.column(activity);
        int pad = Ui.dp(activity, 16);
        foot.setPadding(pad, pad, pad, pad);

        GlassButton historyButton = Ui.button(
                activity, strings.history, palette, GlassDrawable.STYLE_QUIET);
        historyButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                actions.openHistory();
            }
        });
        checkButton = Ui.button(activity, strings.checkUpdates, palette, GlassDrawable.STYLE_PRIMARY);
        checkButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!checkingUpdates) {
                    actions.checkUpdates();
                }
            }
        });
        foot.addView(buttonRow(historyButton, checkButton));

        updateStatus = Ui.text(activity, initialUpdateStatus(), 12f, palette.label3, false);
        updateStatus.setLineSpacing(Ui.dp(activity, 2), 1f);
        foot.addView(updateStatus, Ui.matchWrap(activity, 10));

        panel.addView(foot);
        return panel;
    }

    private String initialUpdateStatus() {
        long checked = settings.lastUpdateCheck();
        if (checked <= 0L) {
            return strings.lastCheckedNever;
        }
        String result = settings.lastUpdateResult();
        String time = HistoryStore.formatDateTime(checked, strings);
        if (result.isEmpty()) {
            return strings.lastCheckedPrefix + time + ".";
        }
        return strings.lastCheckedPrefix + time + ". " + result;
    }
}
