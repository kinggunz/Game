package com.zaygan.app;
import android.graphics.*;
import android.graphics.drawable.Drawable;

class Icon extends Drawable {
    static final int[] COLORS = {0xFF00FF66, 0xFFFF3355, 0xFF00E5FF, 0xFFFFE600, 0xFFFFFFFF};
    private final String n; private final int color;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Icon(String name) { this(name, Color.WHITE); }
    Icon(String name, int c) { n = name; color = c; }

    static void cross(Canvas c, Paint p, int shape, float m, float r) {
        p.setStyle(Paint.Style.STROKE);
        float g = r * .3f;
        if (shape == 0 || shape == 3) {
            c.drawLine(m - r, m, m - g, m, p); c.drawLine(m + g, m, m + r, m, p);
            c.drawLine(m, m - r, m, m - g, p); c.drawLine(m, m + g, m, m + r, p);
        }
        if (shape == 2 || shape == 3) c.drawCircle(m, m, r * .65f, p);
        if (shape == 1 || shape == 2) { p.setStyle(Paint.Style.FILL); c.drawCircle(m, m, r * .15f, p); }
    }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        float s = Math.min(b.width(), b.height()) / 24f;
        c.save();
        c.translate(b.exactCenterX() - 12 * s, b.exactCenterY() - 12 * s);
        c.scale(s, s);
        p.setColor(color); p.setStrokeWidth(2); p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND); p.setStyle(Paint.Style.STROKE);
        Path q = new Path();
        if (n.startsWith("shape")) cross(c, p, n.charAt(5) - '0', 12, 9);
        else if (n.equals("cross")) cross(c, p, 3, 12, 10);
        else if (n.equals("boost")) line(c, q, 13,2, 5,13, 11,13, 10,22, 19,10, 13,10, 13,2);
        else if (n.equals("gear")) {
            c.drawCircle(12, 12, 3, p); c.drawCircle(12, 12, 7, p);
            for (int i = 0; i < 8; i++) { c.drawLine(12, 2, 12, 5, p); c.rotate(45, 12, 12); }
        } else if (n.equals("dev")) { line(c, q, 8,6, 2,12, 8,18); line(c, new Path(), 16,6, 22,12, 16,18); }
        else if (n.equals("plus")) { c.drawLine(12, 4, 12, 20, p); c.drawLine(4, 12, 20, 12, p); }
        else if (n.equals("close")) { c.drawLine(5, 5, 19, 19, p); c.drawLine(19, 5, 5, 19, p); }
        else if (n.equals("moon")) { q.moveTo(15, 3); q.cubicTo(0, 3, 2, 24, 20, 17); q.cubicTo(11, 18, 8, 9, 15, 3); c.drawPath(q, p); }
        else if (n.equals("fps")) {
            p.setStyle(Paint.Style.FILL); p.setColor(Color.BLACK); c.drawRoundRect(1, 5, 23, 19, 4, 4, p);
            p.setColor(Color.WHITE); p.setTextSize(9); p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true);
            c.drawText("FPS", 12, 15, p);
        } else if (n.equals("layer")) { c.drawRect(3, 3, 15, 15, p); c.drawRect(9, 9, 21, 21, p); }
        else if (n.equals("bell")) { line(c, q, 4,18, 6,15, 6,9, 9,5, 15,5, 18,9, 18,15, 20,18, 4,18); c.drawLine(10, 21, 14, 21, p); }
        else if (n.equals("power")) { c.drawArc(4, 5, 20, 21, -60, 300, false, p); c.drawLine(12, 2, 12, 11, p); }
        else if (n.equals("reset")) { c.drawCircle(12, 12, 8, p); c.drawCircle(12, 12, 1, p); }
        else {
            float a = n.equals("right") ? 90 : n.equals("down") ? 180 : n.equals("left") ? 270 : 0;
            c.rotate(a, 12, 12); line(c, q, 5,15, 12,8, 19,15);
        }
        c.restore();
    }
    private void line(Canvas c, Path q, float... v) {
        q.moveTo(v[0], v[1]);
        for (int i = 2; i < v.length; i += 2) q.lineTo(v[i], v[i + 1]);
        c.drawPath(q, p);
    }
    @Override public void setAlpha(int a) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
