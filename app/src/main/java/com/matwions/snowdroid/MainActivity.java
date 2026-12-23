package com.matwions.snowdroid;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView status;
    private Button toggle, coldToggle;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("snow", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(10, 22, 48));
        getWindow().setNavigationBarColor(Color.rgb(10, 22, 48));
        buildUi();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        return t;
    }

    private android.graphics.drawable.GradientDrawable bg(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private Button makeButton(int color) {
        Button b = new Button(this);
        b.setAllCaps(false); b.setTextSize(16); b.setTextColor(Color.WHITE);
        b.setBackground(bg(color, 28));
        return b;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(28));
        root.setBackgroundColor(Color.rgb(10, 22, 48));
        scroll.addView(root);
        setContentView(scroll);

        TextView icon = text("❄", 48, Color.WHITE); icon.setGravity(Gravity.CENTER);
        root.addView(icon, new LinearLayout.LayoutParams(-1, dp(70)));
        TextView title = text("Snow Screen", 30, Color.WHITE); title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1); root.addView(title);
        TextView subtitle = text("Зимова атмосфера на кожному екрані", 14, 0xFFB9CBE8);
        subtitle.setGravity(Gravity.CENTER); subtitle.setPadding(0, dp(6), 0, dp(22)); root.addView(subtitle);

        status = text("", 14, 0xFFB9CBE8); status.setGravity(Gravity.CENTER);
        root.addView(status);

        toggle = makeButton(0xFF3978E8);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(54));
        bp.setMargins(0, dp(12), 0, dp(8)); root.addView(toggle, bp);
        toggle.setOnClickListener(v -> toggleSnow());

        coldToggle = makeButton(0xFF16A6C8);
        LinearLayout.LayoutParams cbp = new LinearLayout.LayoutParams(-1, dp(54));
        cbp.setMargins(0, dp(4), 0, dp(22)); root.addView(coldToggle, cbp);
        coldToggle.setOnClickListener(v -> toggleCold());

        section("НАЛАШТУВАННЯ СНІГОПАДУ");
        addSeek("Кількість сніжинок", "flakes", 30, 250, 110);
        addSeek("Швидкість падіння", "speed", 1, 10, 5);
        addSeek("Розмір сніжинок", "size", 2, 12, 5);
        addSeek("Сила вітру", "wind", -5, 5, 0);
        TextView note = text("Режим «Холод» запускає два літаючі смайлики. Обидва ефекти прозорі та не блокують дотики до інших програм.", 13, 0xFFB9CBE8);
        note.setPadding(dp(4), dp(20), dp(4), dp(4)); root.addView(note);
        refreshStatus();
    }

    private void section(String s) {
        TextView t = text(s, 12, 0xFF8EACD8); t.setTypeface(null, 1);
        t.setPadding(dp(4), dp(10), 0, dp(8)); root.addView(t);
    }

    private void addSeek(String label, String key, int min, int max, int def) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(16), dp(12), dp(16), dp(8));
        card.setBackground(bg(0xFF172B50, 20));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(6), 0, dp(6)); root.addView(card, cp);
        TextView heading = text("", 15, Color.WHITE); card.addView(heading);
        SeekBar bar = new SeekBar(this); bar.setMax(max-min);
        int value = prefs.getInt(key, def); bar.setProgress(value-min);
        heading.setText(label + " · " + value); card.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                int v=p+min; heading.setText(label + " · " + v);
                if(user) { prefs.edit().putInt(key,v).apply(); updateService(); }
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
    }

    private boolean running() { return prefs.getBoolean("running", false); }
    private boolean coldRunning() { return prefs.getBoolean("coldMode", false); }

    private void refreshStatus() {
        status.setText((running() ? "❄ Снігопад увімкнено" : "Сніг вимкнено") +
            (coldRunning() ? "   ·   🥶 Холод увімкнено" : "   ·   Холод вимкнено"));
        toggle.setText(running() ? "Вимкнути снігопад" : "Увімкнути снігопад");
        coldToggle.setText(coldRunning() ? "Вимкнути режим «Холод»" : "Увімкнути режим «Холод»");
    }

    private boolean overlayAllowed() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()));
            startActivity(i);
            return false;
        }
        return true;
    }

    private void toggleSnow() {
        if (!overlayAllowed()) return;
        prefs.edit().putBoolean("running", !running()).apply();
        syncService();
        refreshStatus();
    }

    private void toggleCold() {
        if (!overlayAllowed()) return;
        prefs.edit().putBoolean("coldMode", !coldRunning()).apply();
        syncService();
        refreshStatus();
    }

    private void syncService() {
        if (running() || coldRunning()) {
            Intent i = new Intent(this, SnowService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            i.setAction(SnowService.ACTION_UPDATE);
            startService(i);
        } else {
            stopService(new Intent(this, SnowService.class));
        }
    }

    private void updateService() {
        if (running() || coldRunning()) {
            Intent i = new Intent(this, SnowService.class).setAction(SnowService.ACTION_UPDATE);
            startService(i);
        }
    }

    @Override protected void onResume() { super.onResume(); if (toggle != null) refreshStatus(); }
}
