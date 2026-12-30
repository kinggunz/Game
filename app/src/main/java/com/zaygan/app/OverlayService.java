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
    static OverlayService live;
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
                fps.setText("" + Math.round(frames * 1e9 / (now - start)));
                frames = 0; start = now;
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        live = this;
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
        LinearLayout row = new LinearLayout(this);
        LinearLayout editor = Editor.build(this, this::refresh);
        editor.setVisibility(View.GONE);
        tool(row, "cross", () -> {
            if (cross == null) { toggleCross(); editor.setVisibility(View.VISIBLE); }
            else if (editor.getVisibility() == View.GONE) editor.setVisibility(View.VISIBLE);
            else { toggleCross(); editor.setVisibility(View.GONE); }
        });
        tool(row, "moon", this::toggleSilent);
        tool(row, "fps", this::toggleFps);
        tool(row, "gear", () -> {
            closePanel();
            startActivity(new Intent(this, MainActivity.class).putExtra("tab", 1).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        tool(row, "close", this::closePanel);
        l.addView(row);
        l.addView(editor);
        ScrollView s = new ScrollView(this);
        s.addView(l);
        panel = s;
        wm.addView(s, params(dp(this, 320), -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, true));
        l.setTranslationY(dp(this, 400));
        l.animate().translationY(0).setDuration(300);
    }
    private void closePanel() { if (panel != null) { wm.removeView(panel); panel = null; } }

    private void tool(LinearLayout row, String name, Runnable r) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(this, 54), 1);
        p.setMargins(dp(this, 3), 0, dp(this, 3), 0);
        row.addView(icon(this, new Icon(name), name, r), p);
    }

    private WindowManager.LayoutParams crossParams() {
        SharedPreferences s = getSharedPreferences("zaygan", 0);
        WindowManager.LayoutParams p = params(dp(this, 36), dp(this, 36), Gravity.CENTER, false);
        p.x = dp(this, s.getInt("x", 0)); p.y = dp(this, s.getInt("y", 0));
        return p;
    }

    void refresh() {
        if (cross != null) { wm.updateViewLayout(cross, crossParams()); cross.invalidate(); }
    }

    private void toggleCross() {
        if (cross != null) { wm.removeView(cross); cross = null; return; }
        cross = new View(this) {
            @Override protected void onDraw(Canvas c) {
                SharedPreferences s = getSharedPreferences("zaygan", 0);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(Icon.COLORS[s.getInt("color", 0)]); p.setStrokeWidth(dp(getContext(), 2));
                Icon.cross(c, p, s.getInt("shape", 0), getWidth() / 2f, getWidth() / 2f - dp(getContext(), 1));
            }
        };
        wm.addView(cross, crossParams());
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
        fps = text(this, "--", 16);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(Color.BLACK); bg.setCornerRadius(dp(this, 8));
        fps.setBackground(bg);
        fps.setPadding(dp(this, 10), dp(this, 4), dp(this, 10), dp(this, 4));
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
        live = null;
        super.onDestroy();
    }
}
