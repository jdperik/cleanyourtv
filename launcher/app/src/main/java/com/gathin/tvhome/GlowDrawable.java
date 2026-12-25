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
    /** The moving light's bright heart and the wide halo around it, both of radius 1 around 0,0 (glow_drift). */
    private final Paint heart = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private boolean moving;
    private float lightX, lightY, lightScale;

    GlowDrawable() {
        heart.setShader(new RadialGradient(0, 0, 1,
                new int[]{0x4DFFFFFF, 0x1FFFFFFF, 0x00FFFFFF}, new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
        halo.setShader(new RadialGradient(0, 0, 1,
                new int[]{0x66FFFFFF, 0x2AFFFFFF, 0x00FFFFFF}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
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
        heart.setColorFilter(tint);
        halo.setColorFilter(tint);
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
        // Nearer is brighter: from half strength at the farthest to full at the nearest.
        int alpha = Math.round(255 * Math.min(1f, 0.15f + 0.51f * lightScale));
        halo.setAlpha(alpha);
        heart.setAlpha(alpha);
        // The halo trails the heart towards the vanishing point, as if it lay a little deeper.
        float haloX = GlowMotion.CENTRE_X + (lightX - GlowMotion.CENTRE_X) * 0.75f;
        float haloY = GlowMotion.CENTRE_Y + (lightY - GlowMotion.CENTRE_Y) * 0.75f;
        drawLight(canvas, b, haloX, haloY, 0.56f * lightScale, halo);
        drawLight(canvas, b, lightX, lightY, 0.2f * lightScale, heart);
    }

    /** One round light. The canvas moves and scales, not the gradient: a new shader every frame would be garbage. */
    private static void drawLight(Canvas canvas, Rect b, float x, float y, float radius, Paint paint) {
        canvas.save();
        canvas.translate(b.left + x * b.width(), b.top + y * b.height());
        canvas.scale(radius * b.width(), radius * b.width());
        canvas.drawRect(-1, -1, 1, 1, paint);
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
