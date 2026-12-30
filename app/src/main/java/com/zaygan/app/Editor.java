package com.zaygan.app;
import android.content.*;
import android.widget.*;
import static com.zaygan.app.Ui.*;

class Editor {
    static LinearLayout build(Context c, Runnable changed) {
        SharedPreferences s = c.getSharedPreferences("zaygan", 0);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout shapes = new LinearLayout(c), colors = new LinearLayout(c), move = new LinearLayout(c);
        for (int i = 0; i < 4; i++) {
            final int n = i;
            add(shapes, icon(c, new Icon("shape" + i), "Bentuk", () -> { s.edit().putInt("shape", n).apply(); changed.run(); }));
        }
        for (int i = 0; i < Icon.COLORS.length; i++) {
            final int n = i;
            add(colors, icon(c, new Icon("shape1", Icon.COLORS[i]), "Warna", () -> { s.edit().putInt("color", n).apply(); changed.run(); }));
        }
        String[] dir = {"left", "up", "reset", "down", "right"};
        int[][] d = {{-4, 0}, {0, -4}, {0, 0}, {0, 4}, {4, 0}};
        for (int i = 0; i < 5; i++) {
            final int[] v = d[i];
            add(move, icon(c, new Icon(dir[i]), "Letak", () -> {
                boolean reset = v[0] == 0 && v[1] == 0;
                s.edit().putInt("x", reset ? 0 : s.getInt("x", 0) + v[0]).putInt("y", reset ? 0 : s.getInt("y", 0) + v[1]).apply();
                changed.run();
            }));
        }
        box.addView(shapes); box.addView(colors); box.addView(move);
        return box;
    }
    private static void add(LinearLayout row, android.view.View v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(row.getContext(), 52), 1);
        p.setMargins(4, 6, 4, 6);
        row.addView(v, p);
    }
}
