package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * The ambient glow: a soft radial light in the focused app's colour. Drawn at the view's own size with
 * dithering, so the faint gradient does not band into rings the way an upscaled low-resolution mask does.
 */
class GlowDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    /** How far the light has drifted from its resting place, as fractions of the width and height. */
    private float driftX, driftY;

    @Override
    protected void onBoundsChange(@NonNull Rect b) {
        float w = b.width(), h = b.height();
        // Same falloff as the earlier 480x270 mask, scaled to the view.
        paint.setShader(new RadialGradient(
                b.left + w * 0.32f, b.top + h * 0.42f, Math.max(1f, w * 0.62f),
                new int[]{0x5CFFFFFF, 0x26FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP));
    }

    /** The glow's colour; the gradient supplies the alpha. */
    void setColor(int color) {
        paint.setColorFilter(new PorterDuffColorFilter(0xFF000000 | color, PorterDuff.Mode.SRC_IN));
        invalidateSelf();
    }

    /**
     * Moves the light to where it is after this many loops (glow_drift). It starts at its resting place, sweeps to
     * the other side and back once a loop, and rises and sinks at a rate that does not divide into it, so the path
     * keeps changing instead of tracing one line.
     */
    void setDrift(double loops) {
        driftX = driftX(loops);
        driftY = driftY(loops);
        invalidateSelf();
    }

    /** From 0 (the resting place, 32% across) to 0.36 (68% across) and back, once a loop. */
    static float driftX(double loops) {
        return (float) (0.18 * (1 - Math.cos(2 * Math.PI * loops)));
    }

    /** Up and down by 0.2 of the height, 1.37 times a loop. */
    static float driftY(double loops) {
        return (float) (0.2 * Math.sin(2 * Math.PI * 1.37 * loops));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        // The canvas moves, not the gradient: a new shader every frame would be garbage every frame.
        float dx = driftX * b.width(), dy = driftY * b.height();
        canvas.save();
        canvas.translate(dx, dy);
        canvas.drawRect(b.left - dx, b.top - dy, b.right - dx, b.bottom - dy, paint);
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
