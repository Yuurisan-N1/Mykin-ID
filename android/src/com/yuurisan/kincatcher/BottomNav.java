package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class BottomNav extends FrostedFrame {

    interface Listener {
        void onSelect(int index);
    }

    private final ThemePalette palette;
    private final LinearLayout row;
    private final View pill;
    private final ImageView[] icons;
    private final TextView[] labels;
    private final Listener listener;
    private int active;

    BottomNav(Context context, ThemePalette palette, int[] iconRes, String[] labels,
              int active, Listener listener) {
        super(context, palette, 24f, GlassDrawable.STYLE_POP, 14f);
        this.palette = palette;
        this.listener = listener;
        this.active = Math.max(0, Math.min(iconRes.length - 1, active));
        float density = Ui.density(context);
        int pad = Ui.dp(context, 6);
        setPadding(pad, pad, pad, pad);

        pill = new View(context);
        pill.setBackground(new GlassDrawable(density, GlassDrawable.STYLE_TINTED, 16f, palette));
        addView(pill, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        this.icons = new ImageView[iconRes.length];
        this.labels = new TextView[iconRes.length];
        for (int i = 0; i < iconRes.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(labels[i]);
            item.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    select(index);
                }
            });

            ImageView icon = new ImageView(context);
            icon.setImageResource(iconRes[i]);
            item.addView(icon, new LinearLayout.LayoutParams(
                    Ui.dp(context, 22), Ui.dp(context, 22)));

            TextView label = Ui.text(context, labels[i], 10.5f, palette.label3, true);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            labelParams.topMargin = Ui.dp(context, 4);
            item.addView(label, labelParams);

            this.icons[i] = icon;
            this.labels[i] = label;
            row.addView(item, new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f));
        }
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        updateColors();
    }

    private void select(int index) {
        if (index == active) {
            return;
        }
        setActive(index, true);
        if (listener != null) {
            listener.onSelect(index);
        }
    }

    void setActive(int index, boolean animate) {
        if (index < 0 || index >= icons.length) {
            return;
        }
        active = index;
        updateColors();
        positionPill(animate);
    }

    private void updateColors() {
        for (int i = 0; i < icons.length; i++) {
            boolean selected = i == active;
            icons[i].setImageTintList(ColorStateList.valueOf(
                    selected ? (palette.dark ? palette.label : palette.accent) : palette.label3));
            labels[i].setTextColor(selected ? palette.label : palette.label3);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = Ui.dp(getContext(), 66);
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        positionPill(false);
    }

    private void positionPill(boolean animate) {
        if (active < 0 || active >= row.getChildCount()) {
            return;
        }
        View item = row.getChildAt(active);
        int targetLeft = row.getLeft() + item.getLeft();
        int targetRight = row.getLeft() + item.getRight();
        int targetTop = row.getTop() + item.getTop();
        int targetBottom = row.getTop() + item.getBottom();
        int oldLeft = pill.getLeft();
        pill.layout(targetLeft, targetTop, targetRight, targetBottom);
        if (animate && oldLeft != targetLeft) {
            pill.setTranslationX(oldLeft - targetLeft);
            pill.animate().translationX(0f)
                    .setDuration(260L)
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .start();
        } else {
            pill.setTranslationX(0f);
        }
    }
}
