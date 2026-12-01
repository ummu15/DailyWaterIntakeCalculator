package com.example.dailywaterintakecalculator;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

/**
 * Animated glass of water for the splash screen.
 * - Water pours in from empty when the screen opens.
 * - Two waves move gently on the surface.
 * - Small bubbles keep rising to the top.
 * Drawn on an 80 x 110 grid, then scaled to fit the view.
 */
public class GlassWaterView extends View {

    private static final float VW = 80f, VH = 110f;     // drawing grid size
    private static final float TOP = 6f, BOTTOM = 104f; // glass top and bottom
    private static final float TARGET_LEVEL = 0.6f;     // glass is 60% full

    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frontWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path glassPath = new Path();
    private final Path wavePath = new Path();

    // Bubble start x, size and timing offset
    private final float[] bubbleX = {30f, 46f, 39f, 52f};
    private final float[] bubbleR = {2.6f, 1.8f, 2.2f, 1.5f};
    private final float[] bubbleOffset = {0f, 0.35f, 0.6f, 0.8f};

    private float time = 0f;   // 0..1, loops forever
    private float level = 0f;  // 0 = empty, 1 = full

    private ValueAnimator loopAnimator;
    private ValueAnimator pourAnimator;

    public GlassWaterView(Context context) { this(context, null); }

    public GlassWaterView(Context context, AttributeSet attrs) {
        super(context, attrs);
        glassPaint.setColor(0xFF1C6E8E);
        glassPaint.setStyle(Paint.Style.STROKE);
        glassPaint.setStrokeWidth(3f);
        glassPaint.setStrokeJoin(Paint.Join.ROUND);
        backWavePaint.setColor(0xFFBFE6F3);
        frontWavePaint.setColor(0xFF8FD0E8);
        bubblePaint.setColor(0xFFFFFFFF);

        // Glass shape: wide at the top, narrow at the bottom
        glassPath.moveTo(10f, TOP);
        glassPath.lineTo(70f, TOP);
        glassPath.lineTo(62f, BOTTOM);
        glassPath.lineTo(18f, BOTTOM);
        glassPath.close();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        loopAnimator = ValueAnimator.ofFloat(0f, 1f);
        loopAnimator.setDuration(2400);
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.setInterpolator(new LinearInterpolator());
        loopAnimator.addUpdateListener(a -> {
            time = (float) a.getAnimatedValue();
            invalidate();
        });
        loopAnimator.start();

        pourAnimator = ValueAnimator.ofFloat(0f, TARGET_LEVEL);
        pourAnimator.setStartDelay(250);
        pourAnimator.setDuration(1600);
        pourAnimator.setInterpolator(new DecelerateInterpolator());
        pourAnimator.addUpdateListener(a -> level = (float) a.getAnimatedValue());
        pourAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        // Stop animations when the screen closes to save battery
        if (loopAnimator != null) loopAnimator.cancel();
        if (pourAnimator != null) pourAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float scale = Math.min(getWidth() / VW, getHeight() / VH);
        canvas.save();
        canvas.translate((getWidth() - VW * scale) / 2f, (getHeight() - VH * scale) / 2f);
        canvas.scale(scale, scale);

        float phase = (float) (time * 2 * Math.PI);
        float surfaceY = BOTTOM - (BOTTOM - TOP) * level;
        float amp = 2.4f * Math.min(1f, level * 4f);  // small waves while pouring starts

        // Water and bubbles stay inside the glass
        canvas.save();
        canvas.clipPath(glassPath);
        drawWave(canvas, backWavePaint, surfaceY - 2.5f, amp, -phase + 1.4f);
        drawWave(canvas, frontWavePaint, surfaceY, amp, phase);

        if (level > 0.1f) {
            for (int i = 0; i < bubbleX.length; i++) {
                float p = (time + bubbleOffset[i]) % 1f;              // 0 bottom, 1 top
                float y = BOTTOM - 4f - p * (BOTTOM - 4f - (surfaceY + 5f));
                float x = bubbleX[i] + 1.5f * (float) Math.sin(p * 2 * Math.PI * 2);
                bubblePaint.setAlpha((int) (230 * (1f - p * p)));      // fade near the top
                canvas.drawCircle(x, y, bubbleR[i], bubblePaint);
            }
        }
        canvas.restore();

        canvas.drawPath(glassPath, glassPaint);
        canvas.restore();
    }

    private void drawWave(Canvas canvas, Paint paint, float baseY, float amp, float shift) {
        wavePath.reset();
        wavePath.moveTo(0f, VH);
        for (float x = 0f; x <= VW + 2f; x += 2f) {
            float y = baseY + amp * (float) Math.sin((x / VW) * 2 * Math.PI * 1.2 + shift);
            wavePath.lineTo(x, y);
        }
        wavePath.lineTo(VW, VH);
        wavePath.close();
        canvas.drawPath(wavePath, paint);
    }
}
