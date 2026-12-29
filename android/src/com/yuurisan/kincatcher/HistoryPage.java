package com.yuurisan.kincatcher;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

final class HistoryPage extends FrameLayout {

    interface Host {
        AppStrings strings();

        HistoryStore history();

        ThemePalette palette();

        void toast(String message);

        void confirmClearHistory();
    }

    private final Activity activity;
    private final Host host;
    private final ThemePalette palette;
    private final AppStrings strings;
    private final HistoryStore history;

    private LinearLayout listColumn;
    private TextView countText;
    private EditText search;
    private String selectedType = HistoryStore.TYPE_ALL;
    private final GlassButton[] filterButtons = new GlassButton[5];
    private final String[] filterTypes = new String[]{
            HistoryStore.TYPE_ALL,
            HistoryStore.TYPE_CALLBACK,
            HistoryStore.TYPE_BROWSER,
            HistoryStore.TYPE_UPDATE,
            HistoryStore.TYPE_SYSTEM};

    HistoryPage(Activity activity, Host host) {
        super(activity);
        this.activity = activity;
        this.host = host;
        this.palette = host.palette();
        this.strings = host.strings();
        this.history = host.history();
        build();
        refresh();
    }

    private void build() {
        ScrollView scroll = Ui.scroll(activity);
        LinearLayout column = Ui.column(activity);
        scroll.addView(column, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        IconButton copy = Ui.iconButton(activity, palette, R.drawable.ic_copy, strings.copyHistory);
        copy.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                copyText(history.exportText(strings, selectedType, query()),
                        strings.historyCopied);
            }
        });
        IconButton clear = Ui.iconButton(activity, palette, R.drawable.ic_trash, strings.clearHistory);
        clear.setTint(palette.dangerFg);
        clear.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                host.confirmClearHistory();
            }
        });
        column.addView(Ui.topbar(activity, palette, strings.historyTitle,
                strings.historySubtitle, copy, clear), Ui.matchWrap(activity, 0));

        column.addView(buildSearch(), Ui.matchWrap(activity, 16));
        column.addView(buildFilters(), Ui.matchWrap(activity, 12));

        countText = Ui.text(activity, "", 12f, palette.label3, false);
        column.addView(countText, Ui.matchWrap(activity, 14));

        TextView hint = Ui.text(activity,
                strings.tapToCopy + " " + strings.longPressDelete,
                11.5f, palette.label3, false);
        hint.setLineSpacing(Ui.dp(activity, 2), 1f);
        column.addView(hint, Ui.matchWrap(activity, 4));

        listColumn = Ui.column(activity);
        column.addView(listColumn, Ui.matchWrap(activity, 8));
    }

    private View buildSearch() {
        FrostedPanel field = new FrostedPanel(activity, palette, 14f, GlassDrawable.STYLE_INSET, 0f);
        field.setPadding(Ui.dp(activity, 12), 0, Ui.dp(activity, 12), 0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(activity, 46));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        row.addView(Ui.icon(activity, R.drawable.ic_search, 18f, palette.label3));

        search = new EditText(activity);
        search.setHint(strings.searchHistory);
        search.setHintTextColor(palette.label3);
        search.setTextColor(palette.label);
        search.setTextSize(14f);
        search.setSingleLine(true);
        search.setBackgroundColor(0x00000000);
        search.setPadding(Ui.dp(activity, 10), 0, 0, 0);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                refresh();
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        row.addView(search, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        field.addView(row);
        field.setLayoutParams(params);
        return field;
    }

    private HorizontalScrollView buildFilters() {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = new String[]{
                strings.all, strings.callbacks, strings.browser,
                strings.updates, strings.system};
        for (int i = 0; i < filterTypes.length; i++) {
            final String type = filterTypes[i];
            GlassButton button = Ui.chip(activity, labels[i], palette, type.equals(selectedType));
            button.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectedType = type;
                    updateFilterStyles();
                    refresh();
                }
            });
            filterButtons[i] = button;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(activity, 34));
            if (i > 0) {
                params.leftMargin = Ui.dp(activity, 7);
            }
            row.addView(button, params);
        }
        scroll.addView(row, new HorizontalScrollView.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void updateFilterStyles() {
        for (int i = 0; i < filterButtons.length; i++) {
            boolean selected = filterTypes[i].equals(selectedType);
            filterButtons[i].setStyle(selected
                    ? GlassDrawable.STYLE_TINTED : GlassDrawable.STYLE_QUIET);
        }
    }

    private String query() {
        return search == null || search.getText() == null
                ? "" : search.getText().toString();
    }

    void refresh() {
        if (listColumn == null) {
            return;
        }
        List<HistoryStore.Entry> entries = history.filtered(selectedType, query());
        listColumn.removeAllViews();
        countText.setText(entries.size() + " " + strings.entries);
        if (entries.isEmpty()) {
            FrostedPanel empty = Ui.panel(activity, palette);
            int pad = Ui.dp(activity, 18);
            empty.setPadding(pad, pad, pad, pad);
            TextView text = Ui.desc(activity,
                    query().trim().isEmpty() ? strings.emptyHistory : strings.noHistoryResults,
                    palette);
            text.setGravity(Gravity.CENTER);
            empty.addView(text);
            listColumn.addView(empty, Ui.matchWrap(activity, 4));
            return;
        }
        String currentDay = "";
        for (HistoryStore.Entry entry : entries) {
            String day = HistoryStore.formatDay(entry.time, strings);
            if (!day.equals(currentDay)) {
                currentDay = day;
                TextView heading = Ui.label(activity, day, palette);
                LinearLayout.LayoutParams headingParams = Ui.matchWrap(activity, 14);
                headingParams.leftMargin = Ui.dp(activity, 4);
                listColumn.addView(heading, headingParams);
            }
            listColumn.addView(entryCard(entry), Ui.matchWrap(activity, 8));
        }
    }

    private View entryCard(final HistoryStore.Entry entry) {
        FrostedPanel card = new FrostedPanel(activity, palette, 14f,
                GlassDrawable.STYLE_RAISED, 4f);
        int pad = Ui.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);

        LinearLayout meta = new LinearLayout(activity);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(activity);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setColor(entry.error ? palette.red : typeColor(entry.type));
        dot.setBackground(dotDrawable);
        meta.addView(dot, new LinearLayout.LayoutParams(
                Ui.dp(activity, 7), Ui.dp(activity, 7)));

        TextView type = Ui.label(activity, HistoryStore.typeLabel(entry.type, strings), palette);
        type.setTextSize(10.5f);
        LinearLayout.LayoutParams typeParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        typeParams.leftMargin = Ui.dp(activity, 8);
        meta.addView(type, typeParams);

        meta.addView(Ui.text(activity,
                HistoryStore.formatClock(entry.time, strings), 11.5f, palette.label3, false));
        card.addView(meta);

        TextView title = Ui.text(activity, entry.title, 14.5f, palette.label, true);
        title.setLineSpacing(Ui.dp(activity, 2), 1f);
        card.addView(title, Ui.matchWrap(activity, 8));

        if (!entry.detail.isEmpty()) {
            card.addView(Ui.desc(activity, entry.detail, palette), Ui.matchWrap(activity, 4));
        }

        Ui.press(card, new OnClickListener() {
            @Override
            public void onClick(View view) {
                copyText(entry.exportText(strings), strings.entryCopied);
            }
        });
        card.setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (history.delete(entry.id)) {
                    host.toast(strings.entryDeleted);
                    refresh();
                }
                return true;
            }
        });
        return card;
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

    private void copyText(String text, String message) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                activity.getSystemService(Activity.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                "Mykin Catcher history", text));
        host.toast(message);
    }
}
