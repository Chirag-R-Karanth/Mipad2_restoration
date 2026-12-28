package org.satyavan.launcher;

import android.app.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.*;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Shell extends Activity {
    final String[] names = {"Zen", "Today", "Cameras", "Home", "Music"};
    final Zen zen = new Zen();
    LinearLayout root, dots;
    SharedPreferences prefs;
    int page;
    float x, y;
    boolean sleeping, waking;
    int previous;
    final Runnable idle = () -> {
        if (!hasWindowFocus() || sleeping) return;
        previous = page;
        sleeping = true;
        if (page != 0) show(0);
        brightness(.08f);
        dots.animate().cancel();
        dots.setAlpha(0);
    };

    void armIdle() {
        root.removeCallbacks(idle);
        if (!sleeping && hasWindowFocus()) {
            root.postDelayed(idle, prefs.getInt("timeout", 120) * 1000L);
        }
    }

    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (root == null) return;
        if (focus) armIdle();
        else root.removeCallbacks(idle);
    }

    void timeout() {
        int[] seconds = {15, 60, 120, 300, 600};
        new AlertDialog.Builder(this).setTitle("Return to dim clock after")
            .setItems(new String[]{"15 seconds", "1 minute", "2 minutes", "5 minutes", "10 minutes"},
                (dialog, i) -> {
                    prefs.edit().putInt("timeout", seconds[i]).apply();
                    armIdle();
                }).show();
    }

    final Runnable hide = () -> {
        if (page == 0 && !dots.hasFocus() &&
                !((android.view.accessibility.AccessibilityManager)getSystemService(ACCESSIBILITY_SERVICE))
                    .isTouchExplorationEnabled()) {
            dots.animate().alpha(0).setDuration(240);
        }
    };

    void reveal() {
        root.removeCallbacks(hide);
        dots.animate().cancel();
        dots.setAlpha(1);
        if (page == 0) root.postDelayed(hide, 3500);
    }

    void brightness(float value) {
        WindowManager.LayoutParams attrs = getWindow().getAttributes();
        attrs.screenBrightness = value;
        getWindow().setAttributes(attrs);
    }

    void preset(String key, String title, int initial) {
        int[] values = {-1, 10, 20, 35, 50, 65, 80};
        int selected = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == prefs.getInt(key, initial)) selected = i;
        }
        new AlertDialog.Builder(this).setTitle(title)
            .setSingleChoiceItems(new String[]{"System", "10%", "20%", "35%", "50%", "65%", "80%"},
                selected, (dialog, i) -> {
                    prefs.edit().putInt(key, values[i]).apply();
                    dialog.dismiss();
                    show(page);
                }).show();
    }

    void panel(View v, int fill) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(6));
        bg.setStroke(dp(1), 0xff303030);
        v.setBackground(bg);
    }

    TextView caption(String text) {
        TextView v = label(text, 15);
        v.setTypeface(Typeface.MONOSPACE);
        v.setLetterSpacing(.06f);
        v.setTextColor(0xffaaaaaa);
        return v;
    }

    TextView heading(LinearLayout body, String title, String status) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView h = label(title, 36);
        h.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        h.setLetterSpacing(-.035f);
        row.addView(h, new LinearLayout.LayoutParams(0, -2, 1));
        TextView detail = caption(status);
        row.addView(detail);
        body.addView(row, -1, dp(getResources().getConfiguration().screenHeightDp < 700 ? 68 : 92));
        return detail;
    }

    public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        prefs = getSharedPreferences("local", MODE_PRIVATE);
        root = column();
        root.setBackgroundColor(0xff0b0b0b);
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
        v.setTextColor(0xffe8e8e8);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(6), dp(6), dp(6), dp(6));
        return v;
    }

    TextView action(String title, View.OnClickListener click) {
        TextView v = label(title, 18);
        v.setMinHeight(dp(48));
        v.setMinWidth(dp(48));
        v.setFocusable(true);
        panel(v, 0xff181818);
        v.setPadding(dp(18), dp(8), dp(18), dp(8));
        v.setOnFocusChangeListener((view, focused) -> view.setAlpha(focused ? .7f : 1));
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
        new AlertDialog.Builder(this).setTitle("Satyavan")
            .setItems(new String[]{"Bluetooth", "Wi-Fi", "Display and sleep", "Sound",
                    "Choose Home", "Android settings", "Zen brightness", "Camera and Home brightness", "Idle clock timer", "Exit Satyavan"}, (dialog, i) -> {
                if (i < actions.length) {
                    Intent intent = new Intent(actions[i]);
                    if (intent.resolveActivity(getPackageManager()) == null) {
                        intent = new Intent(Settings.ACTION_SETTINGS);
                    }
                    open(intent);
                } else if (i == actions.length) {
                    preset("zen", "Zen brightness", 20);
                } else if (i == actions.length + 1) {
                    preset("bright", "Camera and Home brightness", 65);
                } else if (i == actions.length + 2) timeout();
                else finish();
            }).show();
    }

    void renderMusic(LinearLayout body) { Music.render(this, body); }
    void renderWeather(TextView status) {}
    void renderAgenda(LinearLayout list, java.util.Calendar day) {}

    void show(int index) {
        zen.stop();
        root.removeAllViews();
        page = (index + names.length) % names.length;
        LinearLayout body = column();
        if (page != 0) body.setPadding(dp(42), dp(18), dp(42), dp(16));
        int level = page == 0 ? prefs.getInt("zen", 20)
                : page == 2 || page == 3 ? prefs.getInt("bright", 65) : -1;
        brightness(level < 0 ? -1 : level / 100f);
        share(root, body);
        switch (page) {
            case 0: zen.start(this, body); break;
            case 1: Today.render(this, body); break;
            case 2: Camera.render(this, body); break;
            case 3: Home.render(this, body); break;
            case 4: renderMusic(body); break;
        }
        dots = new LinearLayout(this);
        dots.setGravity(Gravity.CENTER);
        for (int i = 0; i < names.length; i++) {
            final int target = i;
            TextView dot = label("\u2022", 20);
            dot.setTextColor(i == page ? 0xffffffff : 0xff575757);
            dot.setFocusable(true);
            dot.setOnFocusChangeListener((v, focus) -> reveal());
            dot.setOnClickListener(v -> show(target));
            dot.setContentDescription(names[i]);
            dot.setSelected(i == page);
            dots.addView(dot, dp(48), dp(48));
        }
        root.addView(dots, -1, dp(48));
        reveal();
    }

    public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN && sleeping) {
            sleeping = false;
            waking = true;
            show(previous);
            armIdle();
            return true;
        }
        if (waking) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL)
                waking = false;
            return true;
        }
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) root.removeCallbacks(idle);
        if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL)
            armIdle();
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            reveal();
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
    protected void onResume() { super.onResume(); sleeping = waking = false; show(page); armIdle(); }
    protected void onPause() { root.removeCallbacks(idle); root.removeCallbacks(hide); zen.stop(); brightness(-1); super.onPause(); }
    public void onBackPressed() {
        if (sleeping) {
            sleeping = false;
            show(previous);
        } else if (page == 0) settings();
        else show(0);
        armIdle();
    }
}
