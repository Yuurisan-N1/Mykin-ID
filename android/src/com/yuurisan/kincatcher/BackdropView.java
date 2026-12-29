package com.yuurisan.kincatcher;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

public final class BackdropView extends View {

    private ThemePalette palette = ThemePalette.light();

    public BackdropView(Context context) {
        this(context, ThemePalette.light());
    }

    public BackdropView(Context context, ThemePalette palette) {
        super(context);
        this.palette = palette == null ? ThemePalette.light() : palette;
        setWillNotDraw(false);
    }

    void setPalette(ThemePalette palette) {
        this.palette = palette == null ? ThemePalette.light() : palette;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        BackdropPainter.draw(canvas, getWidth(), getHeight(), palette, 0.85f);
    }
}
