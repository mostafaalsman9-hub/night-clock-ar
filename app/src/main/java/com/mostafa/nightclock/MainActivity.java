package com.mostafa.nightclock;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    static final int[] COLORS = {0xFF00E676, 0xFFFF5252, 0xFF40C4FF, 0xFFFFD740, 0xFFFFFFFF};
    final Handler h = new Handler();
    TextView clock, date;
    boolean is24;
    int colorIdx, bright;
    SharedPreferences sp;

    final Runnable tick = new Runnable() {
        public void run() { update(); h.postDelayed(this, 500); }
    };

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Night Clock", "ساعة السهر"));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        sp = getSharedPreferences("nc", MODE_PRIVATE);
        is24 = sp.getBoolean("is24", true);
        colorIdx = sp.getInt("color", 0);
        bright = sp.getInt("bright", 2);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        clock = new TextView(this);
        clock.setTextSize(64);
        clock.setGravity(Gravity.CENTER);
        clock.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { is24 = !is24; sp.edit().putBoolean("is24", is24).apply(); update(); }
        });
        root.addView(clock, new LinearLayout.LayoutParams(-1, -2));
        date = new TextView(this);
        date.setTextSize(22);
        date.setGravity(Gravity.CENTER);
        root.addView(date, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(0, dp(32), 0, 0);
        Button c = new Button(this);
        c.setText(t("Colour", "اللون"));
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { colorIdx = (colorIdx + 1) % COLORS.length; sp.edit().putInt("color", colorIdx).apply(); update(); }
        });
        bar.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        Button br = new Button(this);
        br.setText(t("Brightness", "السطوع"));
        br.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { bright = (bright + 1) % 4; sp.edit().putInt("bright", bright).apply(); applyBright(); }
        });
        bar.addView(br, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        applyBright();
        update();
    }

    void applyBright() {
        float[] lv = {0.05f, 0.2f, 0.5f, 1f};
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = lv[bright];
        getWindow().setAttributes(lp);
    }

    void update() {
        Date now = new Date();
        String pat = is24 ? "HH:mm:ss" : "hh:mm:ss a";
        clock.setText(new SimpleDateFormat(pat, Locale.getDefault()).format(now));
        date.setText(new SimpleDateFormat("EEEE d MMMM yyyy", Locale.getDefault()).format(now));
        int col = COLORS[colorIdx];
        clock.setTextColor(col);
        date.setTextColor(col);
    }

    @Override
    protected void onResume() { super.onResume(); h.post(tick); }

    @Override
    protected void onPause() { super.onPause(); h.removeCallbacks(tick); }
}
