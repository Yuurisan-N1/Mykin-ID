package com.yuurisan.kincatcher;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

final class ConfirmDialog {

    private ConfirmDialog() {
    }

    static void show(final Activity activity, final ThemePalette palette,
                     String title, String body, String cancelText, String confirmText,
                     final Runnable onConfirm) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(palette.scrim);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.cancel();
            }
        });

        FrostedPanel card = new FrostedPanel(activity, palette, 22f, GlassDrawable.STYLE_POP, 26f);
        int pad = Ui.dp(activity, 22);
        card.setPadding(pad, pad, pad, Ui.dp(activity, 18));
        card.setClickable(true);

        TextView heading = Ui.text(activity, title, 18f, palette.label, true);
        heading.setLetterSpacing(-0.01f);
        card.addView(heading);

        TextView text = Ui.body(activity, body, palette);
        card.addView(text, Ui.matchWrap(activity, 8));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        GlassButton cancel = Ui.button(activity, cancelText, palette, GlassDrawable.STYLE_QUIET);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.cancel();
            }
        });
        GlassButton confirm = Ui.button(activity, confirmText, palette, GlassDrawable.STYLE_DANGER);
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                if (onConfirm != null) {
                    onConfirm.run();
                }
            }
        });
        actions.addView(cancel, new LinearLayout.LayoutParams(0, Ui.dp(activity, 44), 1f));
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(
                0, Ui.dp(activity, 44), 1f);
        confirmParams.leftMargin = Ui.dp(activity, 10);
        actions.addView(confirm, confirmParams);
        card.addView(actions, Ui.matchWrap(activity, 20));

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int side = Ui.dp(activity, 24);
        cardParams.leftMargin = side;
        cardParams.rightMargin = side;
        root.addView(card, cardParams);

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
        }
        dialog.show();
        card.setAlpha(0f);
        card.setScaleX(0.94f);
        card.setScaleY(0.94f);
        card.setTranslationY(Ui.dp(activity, 14));
        card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(240L)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
    }
}
