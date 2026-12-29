package com.yuurisan.kincatcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import java.lang.ref.WeakReference;

final class BackdropPainter {
    static final int SCALE = 8;
    private static final float BLUR_DP = 20f;
    private static final float SNAPSHOT_PHASE = 0.85f;

    static final ColorMatrixColorFilter SATURATE = new ColorMatrixColorFilter(
            new ColorMatrix(new float[]{
                    1.22f, 0f, 0f, 0f, 0f,
                    0f, 1.22f, 0f, 0f, 0f,
                    0f, 0f, 1.22f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f}));

    static final class Snapshot {
        Bitmap bitmap;
        int x;
        int y;
        int width;
        int height;
        boolean dark;
    }

    private static WeakReference<View> anchor;
    private static Snapshot cache;

    private BackdropPainter() {
    }

    static void attach(View view) {
        View current = anchor == null ? null : anchor.get();
        if (current != view) {
            anchor = new WeakReference<View>(view);
            cache = null;
        }
    }

    static void invalidate() {
        cache = null;
    }

    static void draw(Canvas canvas, int width, int height, ThemePalette palette, float phase) {
        if (width <= 0 || height <= 0) {
            return;
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, height,
                palette.bg, palette.bgSoft, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, paint);

        float s = (float) Math.sin(phase);
        float c = (float) Math.cos(phase);
        float s2 = (float) Math.sin(phase * 0.73f + 1.1f);
        float c2 = (float) Math.cos(phase * 0.61f + 0.4f);

        glow(canvas, paint, width * 0.42f, -height * 0.08f, width * 0.82f, palette.backdrop1);
        glow(canvas, paint, width * 0.98f, height * 1.04f, width * 0.66f, palette.backdrop2);

        int a1 = palette.dark ? 0x52 : 0x40;
        int a2 = palette.dark ? 0x40 : 0x33;
        int a3 = palette.dark ? 0x40 : 0x30;

        blob(canvas, paint, width * (0.10f + 0.05f * s), height * (0.20f + 0.03f * c),
                width * 0.62f, palette.blob1, a1);
        blob(canvas, paint, width * (0.94f + 0.04f * c2), height * (0.46f + 0.05f * s2),
                width * 0.58f, palette.blob2, a2);
        blob(canvas, paint, width * (0.42f + 0.06f * s2), height * (0.92f + 0.04f * c),
                width * 0.66f, palette.blob3, a3);
    }

    static Snapshot snapshot(Context context, ThemePalette palette) {
        View view = anchor == null ? null : anchor.get();
        int width;
        int height;
        int baseX = 0;
        int baseY = 0;
        if (view != null && view.getWidth() > 0 && view.getHeight() > 0) {
            width = view.getWidth();
            height = view.getHeight();
            int[] location = new int[2];
            view.getLocationInWindow(location);
            baseX = location[0];
            baseY = location[1];
        } else {
            width = context.getResources().getDisplayMetrics().widthPixels;
            height = context.getResources().getDisplayMetrics().heightPixels;
        }
        if (cache != null && cache.width == width && cache.height == height
                && cache.bitmap != null && !cache.bitmap.isRecycled()
                && cacheMatches(palette)) {
            return cache;
        }
        try {
            int sw = Math.max(2, width / SCALE);
            int sh = Math.max(2, height / SCALE);
            Bitmap small = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(small);
            canvas.scale(sw / (float) width, sh / (float) height);
            draw(canvas, width, height, palette, SNAPSHOT_PHASE);

            int[] pixels = new int[sw * sh];
            small.getPixels(pixels, 0, sw, 0, 0, sw, sh);
            int radius = Math.max(1, Math.round(BLUR_DP
                    * context.getResources().getDisplayMetrics().density / SCALE));
            int[] temp = new int[sw * sh];
            blurPass(pixels, temp, sw, sh, radius, true);
            blurPass(temp, pixels, sw, sh, radius, false);
            small.setPixels(pixels, 0, sw, 0, 0, sw, sh);

            Snapshot snapshot = new Snapshot();
            snapshot.bitmap = small;
            snapshot.x = baseX;
            snapshot.y = baseY;
            snapshot.width = width;
            snapshot.height = height;
            snapshot.dark = palette.dark;
            cache = snapshot;
            return cache;
        } catch (Throwable error) {
            return null;
        }
    }

    private static boolean cacheMatches(ThemePalette palette) {
        return cache.dark == palette.dark;
    }

    static void blurPass(int[] src, int[] dst, int w, int h, int radius, boolean horizontal) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                int count = 0;
                for (int k = -radius; k <= radius; k++) {
                    int sx;
                    int sy;
                    if (horizontal) {
                        sx = Math.min(w - 1, Math.max(0, x + k));
                        sy = y;
                    } else {
                        sx = x;
                        sy = Math.min(h - 1, Math.max(0, y + k));
                    }
                    int pixel = src[sy * w + sx];
                    a += (pixel >>> 24);
                    r += (pixel >> 16) & 0xFF;
                    g += (pixel >> 8) & 0xFF;
                    b += pixel & 0xFF;
                    count++;
                }
                dst[y * w + x] = ((a / count) << 24)
                        | ((r / count) << 16)
                        | ((g / count) << 8)
                        | (b / count);
            }
        }
    }

    private static void glow(Canvas canvas, Paint paint, float cx, float cy, float radius, int color) {
        int alpha = (color >>> 24);
        int mid = ((int) (alpha * 0.45f) << 24) | (color & 0x00FFFFFF);
        int clear = color & 0x00FFFFFF;
        paint.setShader(new RadialGradient(cx, cy, radius,
                new int[]{color, mid, clear},
                new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
    }

    private static void blob(Canvas canvas, Paint paint, float cx, float cy, float radius,
                             int color, int alpha) {
        int solid = (alpha << 24) | (color & 0x00FFFFFF);
        int mid = ((int) (alpha * 0.44f) << 24) | (color & 0x00FFFFFF);
        int clear = color & 0x00FFFFFF;
        paint.setShader(new RadialGradient(cx, cy, radius,
                new int[]{solid, mid, clear},
                new float[]{0f, 0.56f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
    }
}
