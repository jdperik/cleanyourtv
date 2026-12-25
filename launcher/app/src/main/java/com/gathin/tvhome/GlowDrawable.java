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
    /** The moving light, of radius 1 around 0,0 (glow_drift). */
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    /** The same colour, faint and even over the whole screen, so the dark side is not black (glow_drift). */
    private final Paint wash = new Paint();
    private static final int WASH_ALPHA = 0x24;
    private boolean moving;
    private float lightX, lightY, lightScale;

    GlowDrawable() {
        // One curve in many short steps. Two or three straight ramps bend visibly where they meet, and the eye
        // reads each bend as a ring around the light, the more so the smaller it is.
        int steps = 48;
        int[] colors = new int[steps + 1];
        float[] stops = new float[steps + 1];
        for (int i = 0; i <= steps; i++) {
            stops[i] = i / (float) steps;
            colors[i] = Math.round(255 * falloff(stops[i])) << 24 | 0xFFFFFF;
        }
        light.setShader(new RadialGradient(0, 0, 1, colors, stops, Shader.TileMode.CLAMP));
    }

    /** The moving light's strength this far out, 0 its middle and 1 its rim: a soft
     * middle and a long, thin tail. A bell curve bends as smoothly but drops too fast halfway and reads as a ball. */
    static float falloff(float r) {
        double rim = (1 - r * r) * (1 - r * r);
        return (float) (0.5 * rim / (1 + r * r / 0.0625));
    }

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
        PorterDuffColorFilter tint = new PorterDuffColorFilter(0xFF000000 | color, PorterDuff.Mode.SRC_IN);
        paint.setColorFilter(tint);
        light.setColorFilter(tint);
        wash.setColor(WASH_ALPHA << 24 | (color & 0xFFFFFF));
        invalidateSelf();
    }

    /** Puts the light where the motion has it now; from then on it is drawn as a moving light. */
    void setLight(GlowMotion motion) {
        moving = true;
        lightX = motion.x();
        lightY = motion.y();
        lightScale = motion.scale();
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        if (!moving) {
            canvas.drawRect(b, paint);
            return;
        }
        // Nearer is a little brighter.
        int alpha = Math.round(255 * Math.min(1f, 0.15f + 0.51f * lightScale));
        canvas.drawRect(b, wash);
        light.setAlpha(alpha);
        // The canvas moves and scales, not the gradient: a new shader every frame would be garbage every frame.
        float radius = lightScale * b.width();
        canvas.save();
        canvas.translate(b.left + lightX * b.width(), b.top + lightY * b.height());
        canvas.scale(radius, radius);
        canvas.drawRect(-1, -1, 1, 1, light);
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
