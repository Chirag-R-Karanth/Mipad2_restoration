package org.satyavan.launcher;

import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public final class Shell extends Activity {
    final String[] names = {"Zen", "Today", "Cameras", "Home", "Music"};
    final Zen zen = new Zen();
    LinearLayout root;
    SharedPreferences prefs;
    int page;
    float x, y;

    public void onCreate(Bundle saved) {
        super.onCreate(saved);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        prefs = getSharedPreferences("local", MODE_PRIVATE);
        root = column();
        root.setBackgroundColor(0xff0c0c0c);
        setContentView(root);
    }

    int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        return box;
    }

    void share(LinearLayout box, View child) {
        boolean row = box.getOrientation() == LinearLayout.HORIZONTAL;
        box.addView(child, new LinearLayout.LayoutParams(row ? 0 : -1, row ? -1 : 0, 1));
    }

    TextView label(String text, int size) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(0xffd8d5ce);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(6), dp(6), dp(6), dp(6));
        return v;
    }

    TextView action(String title, View.OnClickListener click) {
        TextView v = label(title, 18);
        v.setMinHeight(dp(48));
        v.setMinWidth(dp(48));
        v.setFocusable(true);
        v.setBackgroundResource(android.R.drawable.list_selector_background);
        v.setOnClickListener(click);
        return v;
    }

    void open(Intent intent) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException | SecurityException ex) {
            Toast.makeText(this, "No compatible app available", Toast.LENGTH_LONG).show();
        }
    }

    void settings() {
        String[] actions = {
            Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_WIFI_SETTINGS,
            Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SOUND_SETTINGS,
            Settings.ACTION_HOME_SETTINGS, Settings.ACTION_SETTINGS
        };
        String night = prefs.getBoolean("night", false) ? "Use day colours" : "Use night colours";
        new AlertDialog.Builder(this).setTitle("Satyavan")
            .setItems(new String[]{"Bluetooth", "Wi-Fi", "Display and sleep", "Sound",
                    "Choose Home", "Android settings", night, "Exit Satyavan"}, (dialog, i) -> {
                if (i < actions.length) {
                    Intent intent = new Intent(actions[i]);
                    if (intent.resolveActivity(getPackageManager()) == null) {
                        intent = new Intent(Settings.ACTION_SETTINGS);
                    }
                    open(intent);
                } else if (i == actions.length) {
                    prefs.edit().putBoolean("night", !prefs.getBoolean("night", false)).apply();
                    show(0);
                } else finish();
            }).show();
    }

    void show(int index) {
        zen.stop();
        root.removeAllViews();
        page = (index + names.length) % names.length;
        LinearLayout body = column();
        body.setPadding(dp(28), dp(12), dp(28), 0);
        share(root, body);
        switch (page) {
            case 0: zen.start(this, body); break;
            case 1: Today.render(this, body); break;
            case 2: Camera.render(this, body); break;
            case 3: Home.render(this, body); break;
            case 4: Music.render(this, body); break;
        }
        LinearLayout dots = new LinearLayout(this);
        dots.setGravity(Gravity.CENTER);
        for (int i = 0; i < names.length; i++) {
            final int target = i;
            TextView dot = action(i == page ? "\u2501" : "\u2022", v -> show(target));
            dot.setContentDescription(names[i]);
            dot.setSelected(i == page);
            dot.setAlpha(i == page ? 1 : .5f);
            dots.addView(dot, dp(48), dp(48));
        }
        root.addView(dots, -1, dp(48));
        dots.animate().alpha(.48f).setStartDelay(3500).setDuration(500);
    }

    public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            x = e.getX();
            y = e.getY();
        } else if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx = e.getX() - x;
            if (Math.abs(dx) > dp(64) && Math.abs(dx) > 1.6 * Math.abs(e.getY() - y)) {
                e.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(e);
                show(page + (dx < 0 ? 1 : -1));
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    protected void onNewIntent(Intent intent) { super.onNewIntent(intent); page = 0; }
    protected void onResume() { super.onResume(); show(page); }
    protected void onPause() { zen.stop(); super.onPause(); }
    public void onBackPressed() { if (page == 0) settings(); else show(0); }
}
