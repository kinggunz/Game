package com.zaygan.app;
import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.view.View;

class Snake extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Runnable done;
    private float t;
    Snake(Context c, Runnable r) { super(c); done = r; }
    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(2600);
        a.addUpdateListener(v -> { t = (float) v.getAnimatedValue(); invalidate(); });
        a.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator x) { postDelayed(done, 400); }
        });
        a.start();
    }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), x = w / 2, y = h / 2, r = w * .3f;
        c.drawColor(0xFF020B2A);
        Path g = new Path();
        g.arcTo(x - r, y - r, x + r, y + r, -45, -315, true);
        g.lineTo(x, y);
        float sx = x + r * .707f, sy = y - r * .707f;
        Path all = new Path();
        all.moveTo(-r, h);
        all.cubicTo(w, h, 0, h * .75f, w * .8f, h * .7f);
        all.cubicTo(w * 1.3f, h * .6f, -w * .4f, h * .25f, w * .3f, h * .12f);
        all.quadTo(w * .8f, 0, sx, sy);
        float len = new PathMeasure(g, false).getLength();
        all.addPath(g);
        PathMeasure m = new PathMeasure(all, false);
        float total = 0;
        do total += m.getLength(); while (m.nextContour());
        m.setPath(all, false);
        float head = t * total, tail = Math.max(0, head - len), at = 0;
        Path body = new Path();
        float[] pos = {x, y};
        do {
            float l = m.getLength();
            if (head > at && tail < at + l) m.getSegment(tail - at, Math.min(l, head - at), body, true);
            if (head >= at && head <= at + l) m.getPosTan(head - at, pos, null);
            at += l;
        } while (m.nextContour());
        p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(0xFF1E90FF); p.setStrokeWidth(r * .24f); p.setShadowLayer(30, 0, 0, 0xFF35C2FF);
        c.drawPath(body, p);
        p.clearShadowLayer(); p.setColor(Color.WHITE); p.setStrokeWidth(r * .08f); c.drawPath(body, p);
        p.setStyle(Paint.Style.FILL); c.drawCircle(pos[0], pos[1], r * .16f, p);
        p.setColor(0xFF020B2A);
        c.drawCircle(pos[0] - r * .06f, pos[1] - r * .04f, r * .03f, p);
        c.drawCircle(pos[0] + r * .06f, pos[1] - r * .04f, r * .03f, p);
    }
}
