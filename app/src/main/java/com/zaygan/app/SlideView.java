package com.zaygan.app;
import android.content.Context;
import android.graphics.*;
import android.view.*;

class SlideView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Runnable done;
    private float x; private boolean drag;
    SlideView(Context c, Runnable r) { super(c); done = r; }
    @Override protected void onDraw(Canvas c) {
        float h = getHeight(), w = getWidth(), r = h / 2;
        p.setColor(0x55FFFFFF); c.drawRoundRect(0, 0, w, h, r, r, p);
        p.setColor(Color.WHITE); p.setStrokeWidth(h * .06f);
        for (int i = -1; i <= 1; i++) { float a = w / 2 + i * h * .4f, k = h * .15f; c.drawLine(a - k, r - k, a, r, p); c.drawLine(a, r, a - k, r + k, p); }
        p.setColor(0xFF1E90FF); c.drawCircle(r + x, r, r - 6, p);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        float h = getHeight(), max = getWidth() - h;
        if (e.getAction() == MotionEvent.ACTION_DOWN) drag = e.getX() < h * 1.3f;
        else if (e.getAction() == MotionEvent.ACTION_MOVE && drag) x = Math.max(0, Math.min(max, e.getX() - h / 2));
        else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
            boolean ok = drag && x >= max * .9f && e.getAction() == MotionEvent.ACTION_UP;
            x = 0; drag = false;
            if (ok) done.run();
        }
        invalidate();
        return true;
    }
}
