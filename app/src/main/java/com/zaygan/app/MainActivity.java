package com.zaygan.app;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import static com.zaygan.app.Ui.*;

public class MainActivity extends Activity {
    private FrameLayout root;
    private LinearLayout page;
    private SharedPreferences prefs;
    private int tab = 0;
    private boolean ready = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("zaygan", 0);
        tab = getIntent().getIntExtra("tab", 0);
        root = new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF020B2A, 0xFF0A4DCC, 0xFF35C2FF}));
        root.setFitsSystemWindows(true);
        setContentView(root);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        root.addView(logo, new FrameLayout.LayoutParams(dp(this, 140), dp(this, 140), Gravity.CENTER));
        logo.setAlpha(0f);
        logo.animate().alpha(1f).setDuration(800).withEndAction(() ->
            logo.animate().alpha(0f).setStartDelay(600).setDuration(500).withEndAction(() -> { ready = true; show(); }));
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        tab = i.getIntExtra("tab", 0);
        if (ready) show();
    }

    private Set<String> chosen() { return new HashSet<>(prefs.getStringSet("apps", new HashSet<>())); }

    private void show() {
        root.removeAllViews();
        LinearLayout all = new LinearLayout(this);
        all.setOrientation(LinearLayout.VERTICAL);
        all.setPadding(dp(this, 16), dp(this, 16), dp(this, 16), dp(this, 16));
        all.addView(text(this, "ZAYGAN", 26));
        ScrollView s = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        s.addView(page);
        all.addView(s, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this);
        String[] names = {"boost", "gear", "dev"};
        for (int i = 0; i < 3; i++) {
            final int n = i;
            ImageView t = icon(this, new Icon(names[i]), names[i], () -> { tab = n; show(); });
            t.setAlpha(tab == i ? 1f : .5f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(this, 60), 1);
            lp.setMargins(dp(this, 6), 0, dp(this, 6), 0);
            nav.addView(t, lp);
        }
        all.addView(nav);
        root.addView(all);
        all.setAlpha(0f); all.animate().alpha(1f).setDuration(350);
        if (tab == 0) booster(); else if (tab == 1) settings(); else page.addView(button(this, "ZAYGAN v1.0\nDeveloper: Gunawan", () -> {}), gap(this));
    }

    private void booster() {
        PackageManager pm = getPackageManager();
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        int size = (getResources().getDisplayMetrics().widthPixels - dp(this, 32)) / 4 - dp(this, 8);
        java.util.List<View> items = new ArrayList<>();
        for (String pkg : chosen()) {
            try {
                items.add(icon(this, pm.getApplicationIcon(pkg), pkg, () -> confirm(pkg)));
            } catch (PackageManager.NameNotFoundException ignored) {}
        }
        items.add(icon(this, new Icon("plus"), "Pilih APK", this::pick));
        for (View v : items) {
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = size; lp.height = size;
            lp.setMargins(dp(this, 4), dp(this, 4), dp(this, 4), dp(this, 4));
            grid.addView(v, lp);
        }
        page.addView(grid);
        if (chosen().isEmpty()) pick();
    }

    private void pick() {
        PackageManager pm = getPackageManager();
        List<ResolveInfo> list = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        list.removeIf(r -> r.activityInfo.packageName.equals(getPackageName()));
        list.sort((a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        CharSequence[] names = new CharSequence[list.size()];
        boolean[] on = new boolean[list.size()];
        Set<String> set = chosen();
        for (int i = 0; i < names.length; i++) {
            names[i] = list.get(i).loadLabel(pm);
            on[i] = set.contains(list.get(i).activityInfo.packageName);
        }
        new AlertDialog.Builder(this).setTitle("Wajib pilih minimal 1 APK").setCancelable(false)
            .setMultiChoiceItems(names, on, (d, i, c) -> {
                String p = list.get(i).activityInfo.packageName;
                if (c) set.add(p); else set.remove(p);
            })
            .setPositiveButton("\u2713", (d, w) -> { prefs.edit().putStringSet("apps", set).apply(); show(); })
            .show();
    }

    private void confirm(String pkg) {
        Dialog d = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        FrameLayout f = new FrameLayout(this);
        f.setBackgroundColor(0x99000000);
        f.setOnClickListener(v -> d.dismiss());
        SlideView s = new SlideView(this, () -> { d.dismiss(); snake(pkg); });
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-1, dp(this, 68), Gravity.BOTTOM);
        p.setMargins(dp(this, 24), 0, dp(this, 24), dp(this, 48));
        f.addView(s, p);
        d.setContentView(f);
        d.show();
        s.setTranslationY(dp(this, 160));
        s.animate().translationY(0).setDuration(350);
    }

    private void snake(String pkg) {
        if (!Settings.canDrawOverlays(this)) { overlayPermission(); return; }
        Dialog d = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.setCancelable(false);
        d.setContentView(new Snake(this, () -> { d.dismiss(); launch(pkg); }));
        d.show();
    }

    private void launch(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) return;
        startForegroundService(new Intent(this, OverlayService.class));
        startActivity(i);
    }

    private void overlayPermission() {
        Toast.makeText(this, "Aktifkan izin tampil di atas aplikasi lain", Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
    }

    private void settings() {
        LinearLayout row = new LinearLayout(this);
        NotificationManager n = getSystemService(NotificationManager.class);
        permit(row, "layer", "Izin overlay", Settings.canDrawOverlays(this), this::overlayPermission);
        permit(row, "moon", "Izin mode senyap", n.isNotificationPolicyAccessGranted(),
            () -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
        permit(row, "bell", "Izin notifikasi", n.areNotificationsEnabled(),
            () -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()))));
        permit(row, "power", "Matikan panel", false, () -> stopService(new Intent(this, OverlayService.class)));
        page.addView(row, gap(this));
        View preview = new View(this) {
            @Override protected void onDraw(android.graphics.Canvas c) {
                SharedPreferences s = prefs;
                android.graphics.Paint p = new android.graphics.Paint(1);
                p.setColor(Icon.COLORS[s.getInt("color", 0)]); p.setStrokeWidth(dp(getContext(), 2));
                c.translate(getWidth() / 2f + dp(getContext(), s.getInt("x", 0)), getHeight() / 2f + dp(getContext(), s.getInt("y", 0)));
                float r = dp(getContext(), 16);
                c.translate(-r, -r);
                Icon.cross(c, p, s.getInt("shape", 0), r, r);
            }
        };
        preview.setBackground(glass(this));
        page.addView(preview, new LinearLayout.LayoutParams(-1, dp(this, 160)));
        page.addView(Editor.build(this, () -> {
            preview.invalidate();
            if (OverlayService.live != null) OverlayService.live.refresh();
        }));
    }

    private void permit(LinearLayout row, String ic, String label, boolean ok, Runnable r) {
        ImageView v = icon(this, new Icon(ic, ok ? 0xFF00FF66 : 0xFFFFFFFF), label, r);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(this, 60), 1);
        p.setMargins(dp(this, 4), 0, dp(this, 4), 0);
        row.addView(v, p);
    }

    @Override protected void onResume() {
        super.onResume();
        if (ready && tab == 1) show();
    }
}
