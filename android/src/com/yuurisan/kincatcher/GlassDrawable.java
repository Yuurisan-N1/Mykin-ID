package com.yuurisan.kincatcher;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public final class GlassDrawable extends Drawable {

    public static final int STYLE_PANEL = 0;
    public static final int STYLE_RAISED = 1;
    public static final int STYLE_INSET = 2;
    public static final int STYLE_PRIMARY = 3;
    public static final int STYLE_TINTED = 4;
    public static final int STYLE_QUIET = 5;
    public static final int STYLE_GHOST = 6;
    public static final int STYLE_DANGER = 7;
    public static final int STYLE_POP = 8;
    public static final int STYLE_TRACK = 9;
    public static final int STYLE_THUMB = 10;

    public static final int PART_FILL = 1;
    public static final int PART_EDGE = 2;
    public static final int PART_BOTH = 3;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final float density;
    private final ThemePalette palette;
    private float radiusDp;
    private int style;
    private int parts = PART_BOTH;
    private float alpha = 1f;
    private ColorFilter colorFilter;

    public GlassDrawable(float density, int style, float radiusDp, ThemePalette palette) {
        this.density = density;
        this.style = style;
        this.radiusDp = radiusDp;
        this.palette = palette == null ? ThemePalette.light() : palette;
        fillPaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        edgePaint.setStyle(Paint.Style.STROKE);
    }

    public GlassDrawable setParts(int parts) {
        this.parts = parts;
        invalidateSelf();
        return this;
    }

    public void setStyle(int style) {
        if (this.style != style) {
            this.style = style;
            invalidateSelf();
        }
    }

    public void setRadiusDp(float radiusDp) {
        if (this.radiusDp != radiusDp) {
            this.radiusDp = radiusDp;
            invalidateSelf();
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        fillPaint.setColorFilter(colorFilter);
        sheenPaint.setColorFilter(colorFilter);
        edgePaint.setColorFilter(colorFilter);

        float border = Math.max(1f, density);
        rect.set(bounds.left + border / 2f, bounds.top + border / 2f,
                bounds.right - border / 2f, bounds.bottom - border / 2f);
        float radius = Math.min(radiusDp * density,
                Math.min(rect.width(), rect.height()) / 2f);

        int fillTop;
        int fillBottom;
        int edgeTop;
        int edgeBottom;
        int sheen;
        int shade = 0;

        switch (style) {
            case STYLE_RAISED:
                fillTop = palette.surface2;
                fillBottom = palette.surface2;
                edgeTop = palette.hairline;
                edgeBottom = palette.hairline;
                sheen = palette.dark ? 0x1AFFFFFF : 0xB3FFFFFF;
                break;
            case STYLE_INSET:
                fillTop = palette.fill;
                fillBottom = palette.fill;
                edgeTop = palette.hairline;
                edgeBottom = palette.hairline;
                sheen = 0;
                shade = palette.dark ? 0x3D000000 : 0x140B2A5B;
                break;
            case STYLE_PRIMARY:
                fillTop = palette.primary1;
                fillBottom = palette.primary2;
                edgeTop = palette.primaryEdge;
                edgeBottom = palette.primaryEdge;
                sheen = 0x59FFFFFF;
                break;
            case STYLE_TINTED:
                fillTop = palette.accentSoft;
                fillBottom = palette.accentSoft;
                edgeTop = palette.accentLine;
                edgeBottom = palette.accentLine;
                sheen = palette.dark ? 0x14FFFFFF : 0x66FFFFFF;
                break;
            case STYLE_QUIET:
                fillTop = palette.surface2;
                fillBottom = palette.surface2;
                edgeTop = palette.hairline;
                edgeBottom = palette.hairline;
                sheen = palette.dark ? 0x14FFFFFF : 0x80FFFFFF;
                break;
            case STYLE_GHOST:
                fillTop = 0x00000000;
                fillBottom = 0x00000000;
                edgeTop = 0x00000000;
                edgeBottom = 0x00000000;
                sheen = 0;
                break;
            case STYLE_DANGER:
                fillTop = palette.redSoft;
                fillBottom = palette.redSoft;
                edgeTop = palette.redLine;
                edgeBottom = palette.redLine;
                sheen = 0x14FFFFFF;
                break;
            case STYLE_POP:
                fillTop = palette.surfacePop;
                fillBottom = palette.surfacePop;
                edgeTop = palette.hairline2;
                edgeBottom = palette.hairline2;
                sheen = palette.dark ? 0x14FFFFFF : 0xB3FFFFFF;
                break;
            case STYLE_TRACK:
                fillTop = palette.fill;
                fillBottom = palette.fill;
                edgeTop = 0x00000000;
                edgeBottom = 0x00000000;
                sheen = 0;
                break;
            case STYLE_THUMB:
                fillTop = palette.surface4;
                fillBottom = palette.surface4;
                edgeTop = palette.hairline;
                edgeBottom = palette.hairline;
                sheen = palette.dark ? 0x14FFFFFF : 0x99FFFFFF;
                break;
            case STYLE_PANEL:
            default:
                fillTop = palette.surface1;
                fillBottom = palette.surface1;
                edgeTop = palette.hairline;
                edgeBottom = palette.hairline;
                sheen = palette.dark ? 0x12FFFFFF : 0x99FFFFFF;
                break;
        }

        if ((parts & PART_FILL) != 0) {
            fillPaint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                    applyAlpha(fillTop), applyAlpha(fillBottom), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, fillPaint);

            if (shade != 0) {
                float shadeBottom = rect.top + density * 12f;
                sheenPaint.setShader(new LinearGradient(0, rect.top, 0, shadeBottom,
                        applyAlpha(shade), applyAlpha(shade & 0x00FFFFFF), Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, radius, radius, sheenPaint);
            }
            if (sheen != 0) {
                float sheenBottom = rect.top + rect.height() * 0.56f;
                sheenPaint.setShader(new LinearGradient(0, rect.top, 0, sheenBottom,
                        applyAlpha(sheen), applyAlpha(sheen & 0x00FFFFFF), Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, radius, radius, sheenPaint);
            }
        }

        if ((parts & PART_EDGE) != 0 && (edgeTop != 0 || edgeBottom != 0)) {
            edgePaint.setStrokeWidth(border);
            edgePaint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                    applyAlpha(edgeTop), applyAlpha(edgeBottom), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, edgePaint);
        }
    }

    private int applyAlpha(int color) {
        if (alpha >= 0.999f) {
            return color;
        }
        int a = Math.round(Color.alpha(color) * alpha);
        return (a << 24) | (color & 0x00FFFFFF);
    }

    @Override
    public void getOutline(Outline outline) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        float radius = Math.min(radiusDp * density,
                Math.min(bounds.width(), bounds.height()) / 2f);
        outline.setRoundRect(bounds, radius);
    }

    @Override
    public void setAlpha(int alpha) {
        float next = Math.max(0f, Math.min(1f, alpha / 255f));
        if (this.alpha != next) {
            this.alpha = next;
            invalidateSelf();
        }
    }

    @Override
    public int getAlpha() {
        return Math.round(alpha * 255f);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.colorFilter = colorFilter;
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
