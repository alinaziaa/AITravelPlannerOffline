package com.example.aitravelplanneroffline;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

/**
 * Custom Donut Chart View for Screen 19 (Expense Tracker).
 */
public class DonutChartView extends View {

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float travelAmount = 450f;
    private float foodAmount = 200f;
    private float othersAmount = 200f;

    public DonutChartView(Context context) {
        super(context);
        init();
    }

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DonutChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.BUTT);

        centerTextPaint.setColor(0xFF0F172A);
        centerTextPaint.setTextAlign(Paint.Align.CENTER);
        centerTextPaint.setFakeBoldText(true);

        subTextPaint.setColor(0xFF64748B);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setValues(float travel, float food, float others) {
        this.travelAmount = Math.max(0f, travel);
        this.foodAmount = Math.max(0f, food);
        this.othersAmount = Math.max(0f, others);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        float strokeWidth = size * 0.16f;
        arcPaint.setStrokeWidth(strokeWidth);

        float pad = strokeWidth / 2f + 12f;
        float left = (w - size) / 2f + pad;
        float top = (h - size) / 2f + pad;
        float right = left + size - 2f * pad;
        float bottom = top + size - 2f * pad;
        oval.set(left, top, right, bottom);

        float total = travelAmount + foodAmount + othersAmount;
        if (total <= 0f) {
            arcPaint.setColor(0xFFE2E8F0);
            canvas.drawArc(oval, 0f, 360f, false, arcPaint);
        } else {
            float start = -90f;
            float sweepTravel = (travelAmount / total) * 360f;
            float sweepFood = (foodAmount / total) * 360f;
            float sweepOthers = 360f - sweepTravel - sweepFood;

            arcPaint.setColor(0xFF2F6BFF); // Travel blue
            canvas.drawArc(oval, start, sweepTravel, false, arcPaint);

            start += sweepTravel;
            arcPaint.setColor(0xFFF59E0B); // Food amber
            canvas.drawArc(oval, start, sweepFood, false, arcPaint);

            start += sweepFood;
            arcPaint.setColor(0xFF10B981); // Others green
            canvas.drawArc(oval, start, sweepOthers, false, arcPaint);
        }

        centerTextPaint.setTextSize(size * 0.17f);
        subTextPaint.setTextSize(size * 0.085f);
        float cx = w / 2f;
        float cy = h / 2f;

        String totalLabel = String.format(Locale.getDefault(), "$%.0f", total);
        canvas.drawText(totalLabel, cx, cy, centerTextPaint);
        canvas.drawText("Total Spent", cx, cy + size * 0.11f, subTextPaint);
    }
}
