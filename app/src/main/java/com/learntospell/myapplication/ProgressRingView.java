package com.learntospell.myapplication;


import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
public class ProgressRingView extends View {
    private Paint trackPaint;
    private Paint progressPaint;
    private Paint textPaint;

    private RectF rectF = new RectF();
    private float currentProgress = 0f; // 0 - 100
    private ValueAnimator animator;

    public ProgressRingView(Context context) {
        super(context);
        init();
    }

    public ProgressRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ProgressRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // 1. Track Paint
        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setColor(0xFFE0E0E0);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(24f);

        // 2. Progress Paint
        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setColor(0xFF20A36B);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(24f);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        // 3. Text Paint
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(0xFF212121);
        textPaint.setTextSize(52f);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    // Metode untuk menganimasikan ring dengan ValueAnimator + invalidate()
    public void setProgress(float targetProgress) {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }

        animator = ValueAnimator.ofFloat(0f, targetProgress);
        animator.setDuration(1200);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            currentProgress = (float) animation.getAnimatedValue();
            invalidate(); // Memanggil ulang onDraw(Canvas) secara dinamis
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float padding = 30f;
        //kiri atas kanan bawah
        rectF.set(padding, padding, getWidth() - padding, getHeight() - padding);

        // Gambar Track Arc (oval/batas lingkaran, startAngle, sweepAngle, useCenter, paint)
        canvas.drawArc(rectF, 0, 360, false, trackPaint);

        // Gambar Progress Arc
        float sweepAngle = (currentProgress / 100f) * 360f;
        canvas.drawArc(rectF, -90, sweepAngle, false, progressPaint);

        // Gambar Teks Persentase di Tengah Lingkaran
        String textProgress = Math.round(currentProgress) + "%";
        float textY = (getHeight() / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f);
        canvas.drawText(textProgress, getWidth() / 2f, textY, textPaint);
    }
}
