package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class Ui {

    private Ui() {
    }

    static int dp(Context context, float value) {
        return Math.round(value * density(context));
    }

    static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    static TextView text(Context context, String value, float sp, int color, boolean medium) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setTypeface(Typeface.create(
                medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return view;
    }

    static TextView label(Context context, String value, ThemePalette palette) {
        TextView view = text(context,
                value == null ? "" : value.toUpperCase(java.util.Locale.ROOT),
                11f, palette.label2, true);
        view.setLetterSpacing(0.11f);
        return view;
    }

    static TextView pageTitle(Context context, String value, ThemePalette palette) {
        TextView view = text(context, value, 23f, palette.label, true);
        view.setLetterSpacing(-0.022f);
        return view;
    }

    static TextView pageSub(Context context, String value, ThemePalette palette) {
        TextView view = text(context, value, 12.5f, palette.label2, false);
        view.setLineSpacing(dp(context, 2), 1f);
        return view;
    }

    static TextView key(Context context, String value, ThemePalette palette) {
        return text(context, value, 13.5f, palette.label, true);
    }

    static TextView desc(Context context, String value, ThemePalette palette) {
        TextView view = text(context, value, 12.5f, palette.label2, false);
        view.setLineSpacing(dp(context, 2.5f), 1f);
        return view;
    }

    static TextView body(Context context, String value, ThemePalette palette) {
        TextView view = text(context, value, 13.5f, palette.label2, false);
        view.setLineSpacing(dp(context, 3), 1f);
        return view;
    }

    static ImageView icon(Context context, int res, float sizeDp, int tint) {
        ImageView view = new ImageView(context);
        view.setImageResource(res);
        view.setImageTintList(ColorStateList.valueOf(tint));
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp)));
        return view;
    }

    static IconButton iconButton(Context context, ThemePalette palette, int res, String description) {
        return new IconButton(context, palette, res, 40f, 19f, description);
    }

    static FrostedPanel panel(Context context, ThemePalette palette) {
        return new FrostedPanel(context, palette, 18f, GlassDrawable.STYLE_PANEL, 8f);
    }

    static LinearLayout panelHead(Context context, ThemePalette palette, String title) {
        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(context, 16), dp(context, 13), dp(context, 16), dp(context, 13));
        TextView label = label(context, title, palette);
        head.addView(label, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return head;
    }

    static LinearLayout panelHeadWithAction(Context context, ThemePalette palette,
                                            String title, View action) {
        LinearLayout head = panelHead(context, palette, title);
        head.addView(action);
        return head;
    }

    static View divider(Context context, ThemePalette palette) {
        View view = new View(context);
        view.setBackgroundColor(palette.sep);
        view.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1))));
        return view;
    }

    static LinearLayout.LayoutParams matchWrap(Context context, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, topDp);
        return params;
    }

    static LinearLayout.LayoutParams matchHeight(Context context, int heightDp, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, heightDp));
        params.topMargin = dp(context, topDp);
        return params;
    }

    static LinearLayout.LayoutParams wrapWidth(Context context, int leftDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(context, leftDp);
        return params;
    }

    static GlassButton button(Context context, String value, ThemePalette palette, int style) {
        GlassButton button = new GlassButton(context, style, 11f, 13f, palette);
        button.setText(value);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        button.setMinHeight(dp(context, 42));
        button.setSingleLine(true);
        button.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return button;
    }

    static GlassButton chip(Context context, String value, ThemePalette palette, boolean selected) {
        GlassButton button = new GlassButton(
                context,
                selected ? GlassDrawable.STYLE_TINTED : GlassDrawable.STYLE_QUIET,
                999f,
                12.5f,
                palette);
        button.setText(value);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 14), 0, dp(context, 14), 0);
        button.setMinHeight(dp(context, 34));
        button.setSingleLine(true);
        return button;
    }

    static ScrollView scroll(Context context) {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        int side = dp(context, 18);
        scroll.setPadding(side, dp(context, 10), side, dp(context, 22));
        return scroll;
    }

    static LinearLayout column(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    static LinearLayout topbar(Context context, ThemePalette palette, String title,
                               String sub, View... actions) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView heading = pageTitle(context, title, palette);
        titles.addView(heading);
        if (sub != null && !sub.isEmpty()) {
            TextView caption = pageSub(context, sub, palette);
            LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            captionParams.topMargin = dp(context, 4);
            titles.addView(caption, captionParams);
        }
        LinearLayout.LayoutParams titlesParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(titles, titlesParams);

        if (actions != null && actions.length > 0) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int i = 0; i < actions.length; i++) {
                View action = actions[i];
                if (action == null) {
                    continue;
                }
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        dp(context, 40), dp(context, 40));
                if (i > 0) {
                    params.leftMargin = dp(context, 8);
                }
                row.addView(action, params);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.leftMargin = dp(context, 12);
            bar.addView(row, rowParams);
        }
        return bar;
    }

    static LinearLayout rowBlock(Context context, ThemePalette palette, String key,
                                 String desc, View control) {
        LinearLayout block = new LinearLayout(context);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        block.addView(key(context, key, palette));
        if (desc != null && !desc.isEmpty()) {
            TextView caption = desc(context, desc, palette);
            block.addView(caption, matchWrap(context, 3));
        }
        if (control != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = dp(context, 11);
            block.addView(control, params);
        }
        return block;
    }

    static LinearLayout block(Context context, ThemePalette palette, String desc, View control) {
        LinearLayout block = new LinearLayout(context);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        if (desc != null && !desc.isEmpty()) {
            block.addView(desc(context, desc, palette));
        }
        if (control != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = dp(context, 11);
            block.addView(control, params);
        }
        return block;
    }

    static void press(View view, final View.OnClickListener listener) {
        view.setOnClickListener(listener);
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().cancel();
                        v.animate().scaleX(0.985f).scaleY(0.985f)
                                .setDuration(100L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().cancel();
                        v.animate().scaleX(1f).scaleY(1f)
                                .setDuration(220L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                        break;
                    default:
                        break;
                }
                return false;
            }
        });
    }

    static void stagger(View[] views) {
        for (int i = 0; i < views.length; i++) {
            View view = views[i];
            if (view == null) {
                continue;
            }
            view.setAlpha(0f);
            view.setTranslationY(Ui.dp(view.getContext(), 14));
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(45L * i)
                    .setDuration(380L)
                    .setInterpolator(new DecelerateInterpolator(1.6f))
                    .start();
        }
    }

}
