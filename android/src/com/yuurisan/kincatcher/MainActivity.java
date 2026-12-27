package com.yuurisan.kincatcher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent launch = getIntent();
        Uri callback = launch.getData();
        if (callback != null) {
            String code = callback.getQueryParameter("code");
            String target = callback.getQueryParameter("state");
            if (code == null || target == null || !target.startsWith("http")) {
                finish();
                return;
            }
            Intent forward = new Intent(Intent.ACTION_VIEW, Uri.parse(target + "&code=" + Uri.encode(code)));
            startActivity(forward);
            finish();
            return;
        }
        showHome();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(32), dp(32), dp(32), dp(32));
        root.setBackgroundColor(Color.rgb(13, 17, 23));

        TextView title = new TextView(this);
        title.setText("Mykin Catcher");
        title.setTextColor(Color.WHITE);
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("by Yuurisan-N1\nOpen the short login link from the bot in the phone browser. This app catches the callback.");
        subtitle.setTextColor(Color.rgb(139, 148, 158));
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = dp(8);
        subParams.bottomMargin = dp(36);
        root.addView(subtitle, subParams);

        Button github = new Button(this);
        github.setText("GitHub");
        github.setTextColor(Color.WHITE);
        github.setTextSize(17);
        github.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(35, 134, 54));
        bg.setCornerRadius(dp(12));
        github.setBackground(bg);
        github.setPadding(dp(24), dp(14), dp(24), dp(14));
        github.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Yuurisan-N1")));
            }
        });
        root.addView(github, new LinearLayout.LayoutParams(dp(220), LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }
}
