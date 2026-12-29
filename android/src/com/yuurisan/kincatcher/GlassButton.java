package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

public final class GlassButton extends TextView {

    private final ThemePalette palette;
    private final float radiusDp;
    private int style;

    public GlassButton(Context context, int style, float radiusDp, float textSizeSp) {
        this(context, style, radiusDp, textSizeSp, ThemePalette.light());
    }

    public GlassButton(Context context,
                       int style,
                       float radiusDp,
                       float textSizeSp,
                       ThemePalette palette) {
        super(context);
        this.palette = palette == null ? ThemePalette.light() : palette;
        this.style = style;
        this.radiusDp = radiusDp;
        float density = context.getResources().getDisplayMetrics().density;

        setClickable(true);
        setFocusable(true);
        setGravity(Gravity.CENTER);
        setIncludeFontPadding(false);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setLetterSpacing(-0.005f);
        applyStyle();

        setStateListAnimator(null);
        setElevation((style == GlassDrawable.STYLE_PRIMARY ? 5f : 1.5f) * density);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(radiusDp * density);
        mask.setColor(Color.WHITE);
        int ripple = style == GlassDrawable.STYLE_PRIMARY
                ? 0x40FFFFFF
                : (this.palette.dark ? 0x26FFFFFF : 0x1F0A1E3C);
        setForeground(new RippleDrawable(ColorStateList.valueOf(ripple), null, mask));

        setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        animate().cancel();
                        animate().scaleX(0.97f).scaleY(0.97f)
                                .setDuration(90L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        animate().cancel();
                        animate().scaleX(1f).scaleY(1f)
                                .setDuration(240L)
                                .setInterpolator(new OvershootInterpolator(1.5f))
                                .start();
                        break;
                    default:
                        break;
                }
                return false;
            }
        });
    }

    public void setStyle(int style) {
        if (this.style != style) {
            this.style = style;
            applyStyle();
        }
    }

    private void applyStyle() {
        float density = getResources().getDisplayMetrics().density;
        setBackground(new GlassDrawable(density, style, radiusDp, palette));
        setTextColor(textColorFor(style));
        setElevation((style == GlassDrawable.STYLE_PRIMARY ? 5f : 1.5f) * density);
    }

    private int textColorFor(int style) {
        switch (style) {
            case GlassDrawable.STYLE_PRIMARY:
                return palette.primaryFg;
            case GlassDrawable.STYLE_TINTED:
                return palette.dark ? palette.label : palette.accentFg;
            case GlassDrawable.STYLE_DANGER:
                return palette.dangerFg;
            case GlassDrawable.STYLE_GHOST:
                return palette.label2;
            default:
                return palette.label;
        }
    }
}
