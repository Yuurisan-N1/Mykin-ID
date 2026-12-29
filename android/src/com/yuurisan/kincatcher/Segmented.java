package com.yuurisan.kincatcher;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Segmented extends FrameLayout {

    interface Listener {
        void onSelect(int index);
    }

    private final ThemePalette palette;
    private final TextView[] items;
    private final View thumb;
    private final LinearLayout row;
    private final int pad;
    private final Listener listener;
    private int selected;

    Segmented(Context context, ThemePalette palette, String[] labels, int selected, Listener listener) {
        super(context);
        this.palette = palette;
        this.listener = listener;
        this.selected = Math.max(0, Math.min(labels.length - 1, selected));
        pad = Ui.dp(context, 3);
        float density = Ui.density(context);

        setBackground(new GlassDrawable(density, GlassDrawable.STYLE_TRACK, 12f, palette));

        thumb = new View(context);
        thumb.setBackground(new GlassDrawable(density, GlassDrawable.STYLE_THUMB, 9f, palette));
        addView(thumb, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        items = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView item = Ui.text(context, labels[i], 12.5f, palette.label2, true);
            item.setGravity(Gravity.CENTER);
            item.setSingleLine(true);
            item.setEllipsize(TextUtils.TruncateAt.END);
            item.setClickable(true);
            item.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View view) {
                    select(index);
                }
            });
            items[i] = item;
            row.addView(item, new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f));
        }
        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        updateColors();
    }

    private void select(int index) {
        if (index == selected) {
            return;
        }
        selected = index;
        updateColors();
        positionThumb(true);
        if (listener != null) {
            listener.onSelect(index);
        }
    }

    private void updateColors() {
        for (int i = 0; i < items.length; i++) {
            items[i].setTextColor(i == selected ? palette.label : palette.label2);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = Ui.dp(getContext(), 42);
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        positionThumb(false);
    }

    private void positionThumb(boolean animate) {
        if (selected < 0 || selected >= items.length) {
            return;
        }
        TextView item = items[selected];
        int targetLeft = item.getLeft();
        int oldLeft = thumb.getLeft();
        int oldRight = thumb.getRight();
        thumb.layout(targetLeft, pad, item.getRight(), getHeight() - pad);
        if (animate && oldRight - oldLeft != item.getWidth()) {
            thumb.setTranslationX(0f);
        } else if (animate && oldLeft != targetLeft) {
            thumb.setTranslationX(oldLeft - targetLeft);
            thumb.animate().translationX(0f)
                    .setDuration(240L)
                    .setInterpolator(new DecelerateInterpolator(1.4f))
                    .start();
        } else {
            thumb.setTranslationX(0f);
        }
    }
}
