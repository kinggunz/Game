package com.zaygan.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Collections;
import static com.zaygan.app.Ui.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private View handle, panel, cross;
    private TextView fps;
    private int frames; private long start;
    private final Choreographer.FrameCallback tick = new Choreographer.FrameCallback() {
        @Override public void doFrame(long now) {
            if (fps == null) return;
            if (start == 0) start = now;
            frames++;
            if (now - start >= 1_000_000_000L) {
                fps.setText("FPS " + Math.round(frames * 1e9 / (now - start)));
                frames = 0; start = now;
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager n = getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("z", "ZAYGAN", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "z").setSmallIcon(R.drawable.logo).setContentTitle("ZAYGAN aktif").build());
        wm = getSystemService(WindowManager.class);
        View h = new View(this);
        h.setBackground(glass(this));
        final float[] y = new float[1];
        h.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) y[0] = e.getRawY();
            if (e.getAction() == MotionEvent.ACTION_UP && y[0] - e.getRawY() > dp(this, 20)) openPanel();
            return true;
        });
        h.addOnLayoutChangeListener((v, a, b, c, d, e, f, g, i) -> {
            if (Build.VERSION.SDK_INT >= 29) v.setSystemGestureExclusionRects(Collections.singletonList(new Rect(0, 0, v.getWidth(), v.getHeight())));
        });
        wm.addView(h, params(dp(this, 140), dp(this, 24), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, true));
        handle = h;
    }

    private WindowManager.LayoutParams params(int w, int h, int gravity, boolean touch) {
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        if (!touch) flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        if (!touch) p.alpha = .8f;
        return p;
    }

    private void openPanel() {
        if (panel != null) return;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(this, 16), dp(this, 12), dp(this, 16), dp(this, 24));
        l.setBackgroundColor(0xE60A2A6B);
        l.addView(button(this, "Crosshair", this::toggleCross), gap(this));
        l.addView(button(this, "Mode Senyap", this::toggleSilent), gap(this));
        l.addView(button(this, "FPS", this::toggleFps), gap(this));
        l.addView(button(this, "Pengaturan", () -> {
            closePanel();
            startActivity(new Intent(this, MainActivity.class).putExtra("tab", 1).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }), gap(this));
        l.addView(button(this, "Tutup", this::closePanel), gap(this));
        ScrollView s = new ScrollView(this);
        s.addView(l);
        panel = s;
        wm.addView(s, params(dp(this, 320), -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, true));
        l.setTranslationY(dp(this, 400));
        l.animate().translationY(0).setDuration(300);
    }
    private void closePanel() { if (panel != null) { wm.removeView(panel); panel = null; } }

    private void toggleCross() {
        if (cross != null) { wm.removeView(cross); cross = null; return; }
        cross = new View(this) {
            @Override protected void onDraw(Canvas c) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(Color.GREEN); p.setStrokeWidth(dp(getContext(), 2));
                float m = getWidth() / 2f, g = m / 4;
                c.drawLine(0, m, m - g, m, p); c.drawLine(m + g, m, m * 2, m, p);
                c.drawLine(m, 0, m, m - g, p); c.drawLine(m, m + g, m, m * 2, p);
            }
        };
        wm.addView(cross, params(dp(this, 32), dp(this, 32), Gravity.CENTER, false));
    }

    private void toggleSilent() {
        NotificationManager n = getSystemService(NotificationManager.class);
        if (!n.isNotificationPolicyAccessGranted()) { toast("Beri izin mode senyap di Pengaturan"); return; }
        boolean off = n.getCurrentInterruptionFilter() == NotificationManager.INTERRUPTION_FILTER_ALL;
        n.setInterruptionFilter(off ? NotificationManager.INTERRUPTION_FILTER_PRIORITY : NotificationManager.INTERRUPTION_FILTER_ALL);
        toast(off ? "Mode senyap aktif" : "Mode senyap mati");
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    private void toggleFps() {
        if (fps != null) { wm.removeView(fps); fps = null; Choreographer.getInstance().removeFrameCallback(tick); return; }
        fps = text(this, "FPS --", 14);
        fps.setTextColor(Color.GREEN);
        frames = 0; start = 0;
        wm.addView(fps, params(-2, -2, Gravity.BOTTOM | Gravity.START, false));
        Choreographer.getInstance().postFrameCallback(tick);
    }

    @Override public void onDestroy() {
        closePanel();
        if (cross != null) wm.removeView(cross);
        if (fps != null) { wm.removeView(fps); fps = null; }
        if (handle != null) wm.removeView(handle);
        Choreographer.getInstance().removeFrameCallback(tick);
        super.onDestroy();
    }
}
