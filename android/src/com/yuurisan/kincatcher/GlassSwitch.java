package com.yuurisan.kincatcher;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

final class GlassSwitch extends View {

    interface Listener {
        void onToggle(boolean on);
    }

    private final ThemePalette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArgbEvaluator evaluator = new ArgbEvaluator();
    private boolean on;
    private float fraction;
    private ValueAnimator animator;
    private Listener listener;

    GlassSwitch(Context context, ThemePalette palette, boolean on) {
        super(context);
        this.palette = palette;
        this.on = on;
        this.fraction = on ? 1f : 0f;
        setClickable(true);
        setFocusable(true);
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle();
            }
        });
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setChecked(boolean checked, boolean animate) {
        if (on == checked) {
            return;
        }
        on = checked;
        if (animator != null) {
            animator.cancel();
        }
        if (!animate) {
            fraction = on ? 1f : 0f;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(fraction, on ? 1f : 0f);
        animator.setDuration(200L);
        animator.setInterpolator(new DecelerateInterpolator(1.5f));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                fraction = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    private void toggle() {
        boolean next = !on;
        setChecked(next, true);
        if (listener != null) {
            listener.onToggle(next);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(Ui.dp(getContext(), 50), Ui.dp(getContext(), 30));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float density = Ui.density(getContext());
        float inset = 2f * density;
        float radius = (h - inset * 2f) / 2f;

        int offTrack = palette.dark ? 0x3D7C8098 : 0x2E383E5A;
        int track = (Integer) evaluator.evaluate(fraction, offTrack, palette.accent);
        paint.setColor(track);
        canvas.drawRoundRect(inset, inset, w - inset, h - inset, radius, radius, paint);

        float thumbRadius = radius - 2.5f * density;
        float minX = inset + 2.5f * density + thumbRadius;
        float maxX = w - inset - 2.5f * density - thumbRadius;
        float cx = minX + (maxX - minX) * fraction;
        float cy = h / 2f;

        int offThumb = palette.dark ? 0xFF9AA0AE : 0xFFFFFFFF;
        int onThumb = palette.dark ? 0xFF0B0B0F : 0xFFFFFFFF;
        int thumbColor = (Integer) evaluator.evaluate(fraction, offThumb, onThumb);
        paint.setColor(thumbColor);
        canvas.drawCircle(cx, cy, thumbRadius, paint);
    }
}
