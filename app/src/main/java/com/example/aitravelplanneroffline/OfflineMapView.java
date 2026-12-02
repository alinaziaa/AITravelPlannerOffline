package com.example.aitravelplanneroffline;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.List;

/**
 * Interactive 100% Offline Map View (Screen 13) showing stylized continents,
 * dashed AI travel route, and clickable destination pins without needing network map tiles.
 */
public class OfflineMapView extends View {

    public interface OnDestinationPinClickListener {
        void onPinClicked(OfflineDataCatalog.Destination destination);
    }

    private final Paint landPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<OfflineDataCatalog.Destination> destinations;
    private int selectedIndex = 0;
    private OnDestinationPinClickListener listener;

    public OfflineMapView(Context context) {
        super(context);
        init();
    }

    public OfflineMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OfflineMapView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        destinations = OfflineDataCatalog.getAllDestinations();

        landPaint.setColor(0xFFE6F0EC);
        landPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(0xFFDCE7F2);
        gridPaint.setStrokeWidth(2f);

        routePaint.setColor(0xFF2F6BFF);
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(6f);
        routePaint.setPathEffect(new DashPathEffect(new float[]{16f, 12f}, 0f));

        pinHaloPaint.setStyle(Paint.Style.FILL);
        pinPaint.setStyle(Paint.Style.FILL);

        labelBgPaint.setColor(0xFFFFFFFF);
        labelBgPaint.setStyle(Paint.Style.FILL);

        labelTextPaint.setColor(0xFF0F172A);
        labelTextPaint.setTextSize(28f);
        labelTextPaint.setFakeBoldText(true);
        labelTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setOnDestinationPinClickListener(OnDestinationPinClickListener listener) {
        this.listener = listener;
    }

    public void setSelectedDestination(String name) {
        if (destinations == null || name == null) return;
        for (int i = 0; i < destinations.size(); i++) {
            if (destinations.get(i).name.equalsIgnoreCase(name)) {
                selectedIndex = i;
                invalidate();
                return;
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();

        // Ocean background
        canvas.drawColor(0xFFEAF2FA);

        // Subtle offline map grid
        for (int i = 1; i < 6; i++) {
            float x = w * i / 6f;
            canvas.drawLine(x, 0, x, h, gridPaint);
            float y = h * i / 6f;
            canvas.drawLine(0, y, w, y, gridPaint);
        }

        // Stylized landmasses
        canvas.drawRoundRect(w * 0.08f, h * 0.22f, w * 0.30f, h * 0.56f, 40f, 40f, landPaint);
        canvas.drawRoundRect(w * 0.35f, h * 0.16f, w * 0.92f, h * 0.58f, 48f, 48f, landPaint);
        canvas.drawRoundRect(w * 0.42f, h * 0.52f, w * 0.60f, h * 0.80f, 36f, 36f, landPaint);
        canvas.drawRoundRect(w * 0.72f, h * 0.60f, w * 0.90f, h * 0.78f, 32f, 32f, landPaint);

        if (destinations == null || destinations.isEmpty()) return;

        // Dashed AI route connecting top destinations
        Path routePath = new Path();
        for (int i = 0; i < Math.min(5, destinations.size()); i++) {
            OfflineDataCatalog.Destination d = destinations.get(i);
            float px = d.mapX * w;
            float py = d.mapY * h;
            if (i == 0) routePath.moveTo(px, py);
            else routePath.lineTo(px, py);
        }
        canvas.drawPath(routePath, routePaint);

        // Draw destination pins
        for (int i = 0; i < destinations.size(); i++) {
            OfflineDataCatalog.Destination d = destinations.get(i);
            float px = d.mapX * w;
            float py = d.mapY * h;
            boolean isSelected = (i == selectedIndex);

            pinHaloPaint.setColor(isSelected ? 0x442F6BFF : 0x33EF4444);
            canvas.drawCircle(px, py, isSelected ? 34f : 22f, pinHaloPaint);

            pinPaint.setColor(isSelected ? 0xFF2F6BFF : 0xFFEF4444);
            canvas.drawCircle(px, py, isSelected ? 16f : 11f, pinPaint);

            pinPaint.setColor(0xFFFFFFFF);
            canvas.drawCircle(px, py, isSelected ? 6f : 4f, pinPaint);

            if (isSelected || i < 4) {
                float labelW = Math.max(110f, labelTextPaint.measureText(d.name) + 26f);
                canvas.drawRoundRect(px - labelW / 2f, py - 68f, px + labelW / 2f, py - 28f, 14f, 14f, labelBgPaint);
                canvas.drawText(d.name, px, py - 40f, labelTextPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && destinations != null) {
            float tx = event.getX();
            float ty = event.getY();
            float w = getWidth();
            float h = getHeight();

            int bestIdx = -1;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < destinations.size(); i++) {
                float px = destinations.get(i).mapX * w;
                float py = destinations.get(i).mapY * h;
                float dist = (float) Math.hypot(tx - px, ty - py);
                if (dist < 90f && dist < bestDist) {
                    bestDist = dist;
                    bestIdx = i;
                }
            }
            if (bestIdx != -1) {
                selectedIndex = bestIdx;
                invalidate();
                if (listener != null) {
                    listener.onPinClicked(destinations.get(bestIdx));
                }
                return true;
            }
        }
        return true;
    }
}
