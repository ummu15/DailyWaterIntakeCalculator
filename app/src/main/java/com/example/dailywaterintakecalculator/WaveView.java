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
 * A circle filled with animated water.
 * - The water rises from empty to the target level when the screen opens.
 * - Two waves keep moving gently left and right.
 */
public class WaveView extends View {

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frontWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path circlePath = new Path();
    private final Path wavePath = new Path();

    private float phase = 0f;        // moves the waves sideways
    private float level = 0f;        // current water level, 0 = empty, 1 = full
    private float targetLevel = 0.6f;

    private ValueAnimator waveAnimator;
    private ValueAnimator fillAnimator;

    public WaveView(Context context) { this(context, null); }

    public WaveView(Context context, AttributeSet attrs) {
        super(context, attrs);
        bgPaint.setColor(0xFFFFFFFF);
        backWavePaint.setColor(0xFFE8F6FB);
        frontWavePaint.setColor(0xFFBFE6F3);
        borderPaint.setColor(0xFFCFE9F3);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3f * getResources().getDisplayMetrics().density);
    }

    /** Set how full the circle should be (0 to 1) and play the fill animation. */
    public void setWaterLevel(float target) {
        targetLevel = Math.max(0f, Math.min(1f, target));
        startFill();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        waveAnimator = ValueAnimator.ofFloat(0f, (float) (2 * Math.PI));
        waveAnimator.setDuration(2200);
        waveAnimator.setRepeatCount(ValueAnimator.INFINITE);
        waveAnimator.setInterpolator(new LinearInterpolator());
        waveAnimator.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
        waveAnimator.start();
        startFill();
    }

    private void startFill() {
        if (fillAnimator != null) fillAnimator.cancel();
        fillAnimator = ValueAnimator.ofFloat(0f, targetLevel);
        fillAnimator.setDuration(1400);
        fillAnimator.setInterpolator(new DecelerateInterpolator());
        fillAnimator.addUpdateListener(a -> {
            level = (float) a.getAnimatedValue();
            invalidate();
        });
        fillAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        // Stop animations when the screen closes to save battery
        if (waveAnimator != null) waveAnimator.cancel();
        if (fillAnimator != null) fillAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float r = Math.min(w, h) / 2f - borderPaint.getStrokeWidth();

        circlePath.reset();
        circlePath.addCircle(cx, cy, r, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(circlePath);
        canvas.drawPaint(bgPaint);

        float amplitude = h * 0.035f;
        float baseY = h * (1f - level);
        // Back wave sits a bit higher and moves the other way
        drawWave(canvas, backWavePaint, baseY - amplitude * 1.2f, amplitude, -phase + 1.2f, w, h);
        drawWave(canvas, frontWavePaint, baseY, amplitude, phase, w, h);
        canvas.restore();

        canvas.drawCircle(cx, cy, r, borderPaint);
    }

    private void drawWave(Canvas canvas, Paint paint, float baseY, float amp,
                          float shift, float w, float h) {
        wavePath.reset();
        wavePath.moveTo(0, h);
        float step = w / 40f;
        for (float x = 0; x <= w + step; x += step) {
            float y = baseY + amp * (float) Math.sin((x / w) * 2 * Math.PI * 1.3 + shift);
            wavePath.lineTo(x, y);
        }
        wavePath.lineTo(w, h);
        wavePath.close();
        canvas.drawPath(wavePath, paint);
    }
}
