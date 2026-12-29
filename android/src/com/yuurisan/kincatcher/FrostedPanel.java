package com.yuurisan.kincatcher;

import android.content.Context;
import android.graphics.Canvas;
import android.widget.LinearLayout;

final class FrostedPanel extends LinearLayout {
    private final FrostedLayer layer;

    FrostedPanel(Context context, ThemePalette palette, float radiusDp, int style, float elevationDp) {
        super(context);
        setOrientation(VERTICAL);
        layer = new FrostedLayer(context, palette, radiusDp, style, elevationDp);
        FrostedLayer.attach(this, layer, radiusDp, elevationDp);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layer.onSizeChanged(w, h);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w > 0 && h > 0) {
            layer.drawBackdrop(canvas, this);
            layer.drawFill(canvas);
        }
        super.dispatchDraw(canvas);
        if (w > 0 && h > 0) {
            layer.drawEdge(canvas);
        }
    }
}
