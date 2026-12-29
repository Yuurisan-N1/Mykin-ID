package com.yuurisan.kincatcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.ViewOutlineProvider;

final class FrostedLayer {
    private final ThemePalette palette;
    private final float radiusDp;
    private final GlassDrawable fill;
    private final GlassDrawable edge;
    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF rect = new RectF();
    private BitmapShader shader;
    private Bitmap shaderBitmap;

    FrostedLayer(Context context, ThemePalette palette, float radiusDp, int style, float elevationDp) {
        this.palette = palette;
        this.radiusDp = radiusDp;
        float density = Ui.density(context);
        fill = new GlassDrawable(density, style, radiusDp, palette).setParts(GlassDrawable.PART_FILL);
        edge = new GlassDrawable(density, style, radiusDp, palette).setParts(GlassDrawable.PART_EDGE);
        slicePaint.setColorFilter(BackdropPainter.SATURATE);
    }

    static void attach(View host, final FrostedLayer layer, float radiusDp, float elevationDp) {
        float density = Ui.density(host.getContext());
        host.setClipToOutline(true);
        host.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        layer.cornerRadius(view.getWidth(), view.getHeight(), Ui.density(view.getContext())));
            }
        });
        if (elevationDp > 0f) {
            host.setElevation(elevationDp * density);
        }
    }

    float cornerRadius(float width, float height, float density) {
        return Math.min(radiusDp * density, Math.min(width, height) / 2f);
    }

    void onSizeChanged(int w, int h) {
        fill.setBounds(0, 0, w, h);
        edge.setBounds(0, 0, w, h);
        rect.set(0, 0, w, h);
    }

    void drawBackdrop(Canvas canvas, View host) {
        BackdropPainter.Snapshot snapshot = BackdropPainter.snapshot(host.getContext(), palette);
        if (snapshot == null || snapshot.bitmap == null) {
            return;
        }
        if (shader == null || shaderBitmap != snapshot.bitmap) {
            shaderBitmap = snapshot.bitmap;
            shader = new BitmapShader(snapshot.bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            slicePaint.setShader(shader);
        }
        int[] location = new int[2];
        host.getLocationInWindow(location);
        matrix.reset();
        matrix.setScale(BackdropPainter.SCALE, BackdropPainter.SCALE);
        matrix.postTranslate(-(location[0] - snapshot.x), -(location[1] - snapshot.y));
        shader.setLocalMatrix(matrix);
        float radius = cornerRadius(host.getWidth(), host.getHeight(), Ui.density(host.getContext()));
        canvas.drawRoundRect(rect, radius, radius, slicePaint);
    }

    void drawFill(Canvas canvas) {
        fill.draw(canvas);
    }

    void drawEdge(Canvas canvas) {
        edge.draw(canvas);
    }
}
