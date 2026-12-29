package com.yuurisan.kincatcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

final class IconButton extends FrameLayout {

    private final ImageView icon;

    IconButton(Context context, ThemePalette palette, int iconRes, float sizeDp,
               float iconDp, String description) {
        super(context);
        float density = Ui.density(context);
        setClickable(true);
        setFocusable(true);
        setContentDescription(description);
        setBackground(new GlassDrawable(density, GlassDrawable.STYLE_QUIET, 13f, palette));
        setElevation(1.5f * density);
        setStateListAnimator(null);

        icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(palette.label));
        addView(icon, new LayoutParams(Ui.dp(context, iconDp), Ui.dp(context, iconDp), Gravity.CENTER));

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(13f * density);
        mask.setColor(Color.WHITE);
        int ripple = palette.dark ? 0x26FFFFFF : 0x1F0A1E3C;
        setForeground(new RippleDrawable(ColorStateList.valueOf(ripple), null, mask));

        setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        animate().cancel();
                        animate().scaleX(0.94f).scaleY(0.94f)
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
        setMinimumWidth(Ui.dp(context, sizeDp));
        setMinimumHeight(Ui.dp(context, sizeDp));
    }

    void setTint(int color) {
        icon.setImageTintList(ColorStateList.valueOf(color));
    }
}
