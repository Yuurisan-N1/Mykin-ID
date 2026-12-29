package com.yuurisan.kincatcher;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class SettingsPage extends FrameLayout {

    interface Actions {
        void setTheme(String theme);

        void setLanguage(String language);

        void setNotifications(boolean enabled);

        void openRepositoryPage();
    }

    private final Activity activity;
    private final Actions actions;
    private final AppSettings settings;
    private final ThemePalette palette;
    private final AppStrings strings;

    SettingsPage(Activity activity, Actions actions, AppSettings settings,
                 ThemePalette palette, AppStrings strings) {
        super(activity);
        this.activity = activity;
        this.actions = actions;
        this.settings = settings;
        this.palette = palette;
        this.strings = strings;
        build();
    }

    private void build() {
        ScrollView scroll = Ui.scroll(activity);
        LinearLayout column = Ui.column(activity);
        scroll.addView(column, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout top = Ui.topbar(activity, palette,
                strings.navSettings, strings.settingsSubtitle);
        column.addView(top, Ui.matchWrap(activity, 0));

        column.addView(buildAppearance(), Ui.matchWrap(activity, 18));
        column.addView(buildLanguage(), Ui.matchWrap(activity, 14));
        column.addView(buildNotifications(), Ui.matchWrap(activity, 14));
        column.addView(buildAbout(), Ui.matchWrap(activity, 14));
    }

    private View buildAppearance() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.appearanceTitle));
        panel.addView(Ui.divider(activity, palette));

        Segmented seg = new Segmented(activity, palette,
                new String[]{strings.light, strings.dark},
                settings.darkTheme() ? 1 : 0,
                new Segmented.Listener() {
                    @Override
                    public void onSelect(int index) {
                        actions.setTheme(index == 0
                                ? AppSettings.THEME_LIGHT : AppSettings.THEME_DARK);
                    }
                });
        panel.addView(Ui.rowBlock(activity, palette,
                strings.theme, strings.themeDesc, seg));
        return panel;
    }

    private View buildLanguage() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.language));
        panel.addView(Ui.divider(activity, palette));

        Segmented seg = new Segmented(activity, palette,
                new String[]{strings.english, strings.indonesianName},
                settings.indonesian() ? 1 : 0,
                new Segmented.Listener() {
                    @Override
                    public void onSelect(int index) {
                        actions.setLanguage(index == 0
                                ? AppSettings.LANGUAGE_ENGLISH : AppSettings.LANGUAGE_INDONESIAN);
                    }
                });
        panel.addView(Ui.block(activity, palette, strings.languageDesc, seg));
        return panel;
    }

    private View buildNotifications() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.notifications));
        panel.addView(Ui.divider(activity, palette));

        final GlassSwitch toggle = new GlassSwitch(activity, palette,
                settings.notificationsEnabled());
        final TextView state = Ui.text(activity,
                settings.notificationsEnabled() ? strings.on : strings.off,
                13f, palette.label2, true);
        LinearLayout control = new LinearLayout(activity);
        control.setOrientation(LinearLayout.HORIZONTAL);
        control.setGravity(Gravity.CENTER_VERTICAL);
        control.addView(toggle, new LinearLayout.LayoutParams(
                Ui.dp(activity, 50), Ui.dp(activity, 30)));
        LinearLayout.LayoutParams stateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        stateParams.leftMargin = Ui.dp(activity, 12);
        control.addView(state, stateParams);

        toggle.setListener(new GlassSwitch.Listener() {
            @Override
            public void onToggle(boolean on) {
                state.setText(on ? strings.on : strings.off);
                actions.setNotifications(on);
            }
        });
        panel.addView(Ui.block(activity, palette, strings.notificationsBody, control));
        return panel;
    }

    private View buildAbout() {
        FrostedPanel panel = Ui.panel(activity, palette);
        panel.addView(Ui.panelHead(activity, palette, strings.aboutTitle));
        panel.addView(Ui.divider(activity, palette));

        panel.addView(kvRow(strings.aboutApp, strings.appName, false));
        panel.addView(Ui.divider(activity, palette));
        panel.addView(kvRow(strings.aboutVersion, versionName(), false));
        panel.addView(Ui.divider(activity, palette));
        panel.addView(kvRow(strings.aboutAuthor, "Yuurisan-N1", false));
        panel.addView(Ui.divider(activity, palette));
        panel.addView(kvRow(strings.aboutRepo, strings.repositoryTitle, true));

        TextView note = Ui.text(activity, strings.noSessionNote, 11.5f, palette.label3, false);
        note.setLineSpacing(Ui.dp(activity, 2), 1f);
        note.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 13),
                Ui.dp(activity, 16), Ui.dp(activity, 15));
        panel.addView(note);
        return panel;
    }

    private LinearLayout kvRow(String key, String value, boolean arrow) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 14),
                Ui.dp(activity, 16), Ui.dp(activity, 14));

        row.addView(Ui.key(activity, key, palette), new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView text = Ui.text(activity, value, 12f, palette.label2, false);
        text.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        text.setGravity(Gravity.END);
        text.setSingleLine(true);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.leftMargin = Ui.dp(activity, 14);
        row.addView(text, textParams);

        if (arrow) {
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(
                    Ui.dp(activity, 16), Ui.dp(activity, 16));
            chevronParams.leftMargin = Ui.dp(activity, 4);
            row.addView(Ui.icon(activity, R.drawable.ic_chevron_right, 16f, palette.label3),
                    chevronParams);
            row.setClickable(true);
            Ui.press(row, new OnClickListener() {
                @Override
                public void onClick(View view) {
                    actions.openRepositoryPage();
                }
            });
        }
        return row;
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
}
