package com.yuurisan.kincatcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

public final class BrandMarkView extends View {

    private final ThemePalette palette;
    private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path bolt = new Path();

    public BrandMarkView(Context context) {
        this(context, ThemePalette.light());
    }

    public BrandMarkView(Context context, ThemePalette palette) {
        super(context);
        this.palette = palette == null ? ThemePalette.light() : palette;
        float density = context.getResources().getDisplayMetrics().density;

        GradientDrawable tile = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{this.palette.brand1, this.palette.brand2, this.palette.brand3});
        tile.setCornerRadius(12f * density);
        tile.setStroke(Math.max(1, Math.round(density)), this.palette.brandEdge);
        setBackground(tile);
        setElevation(6f * density);

        glyphPaint.setStyle(Paint.Style.FILL);
        glyphPaint.setColor(this.palette.brandFg);
        sparkPaint.setStyle(Paint.Style.STROKE);
        sparkPaint.setStrokeCap(Paint.Cap.ROUND);
        sparkPaint.setColor(this.palette.brandFg);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float scale = Math.min(w, h) / 24f;
        float dx = (w - 24f * scale) / 2f;
        float dy = (h - 24f * scale) / 2f;

        bolt.reset();
        bolt.moveTo(dx + 13.2f * scale, dy + 3f * scale);
        bolt.lineTo(dx + 5.5f * scale, dy + 13.8f * scale);
        bolt.lineTo(dx + 10.4f * scale, dy + 13.8f * scale);
        bolt.lineTo(dx + 10f * scale, dy + 21f * scale);
        bolt.lineTo(dx + 17.6f * scale, dy + 10.1f * scale);
        bolt.lineTo(dx + 12.8f * scale, dy + 10.1f * scale);
        bolt.close();
        canvas.drawPath(bolt, glyphPaint);

        sparkPaint.setStrokeWidth(1.5f * scale);
        canvas.drawLine(dx + 18.5f * scale, dy + 3.5f * scale,
                dx + 18.5f * scale, dy + 6.5f * scale, sparkPaint);
        canvas.drawLine(dx + 17f * scale, dy + 5f * scale,
                dx + 20f * scale, dy + 5f * scale, sparkPaint);
    }
}
