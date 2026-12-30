package com.zaygan.app;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

class Ui {
    static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }
    static GradientDrawable glass(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x66FFFFFF, 0x22FFFFFF, 0x3344AAFF});
        g.setCornerRadius(dp(c, 24));
        g.setStroke(dp(c, 1), 0x88FFFFFF);
        return g;
    }
    static TextView text(Context c, String s, int size) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        return t;
    }
    static TextView button(Context c, String s, Runnable r) {
        TextView t = text(c, s, 15);
        t.setBackground(glass(c));
        t.setOnClickListener(v -> r.run());
        return t;
    }
    static LinearLayout.LayoutParams gap(Context c) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(c, 6), 0, dp(c, 6));
        return p;
    }
}
