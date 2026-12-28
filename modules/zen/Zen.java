package org.satyavan.launcher;

import android.content.*;
import android.graphics.Typeface;
import android.media.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Zen extends BroadcastReceiver implements Runnable {
    Shell host;
    TextView hours, minutes, period, date;
    ToneGenerator tone;
    long next;

    void start(Shell s, LinearLayout body) {
        host = s;
        boolean night = s.prefs.getBoolean("night", false);
        int ink = night ? 0xffa04437 : 0xffd8d5ce;
        int width = s.getResources().getDisplayMetrics().widthPixels;
        LinearLayout face = new LinearLayout(s);
        hours = s.label("", 1);
        minutes = s.label("", 1);
        for (TextView digit : new TextView[]{hours, minutes}) {
            digit.setTextSize(0, width * .245f);
            digit.setTypeface(Typeface.DEFAULT_BOLD);
            digit.setIncludeFontPadding(false);
            digit.setTextColor(ink);
            FrameLayout panel = new FrameLayout(s);
            panel.setBackgroundColor(night ? 0xff190e0e : 0xff191919);
            panel.addView(digit, -1, -1);
            View line = new View(s);
            line.setBackgroundColor(0xff090909);
            panel.addView(line, new FrameLayout.LayoutParams(-1, s.dp(2), Gravity.CENTER));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(s.dp(8), 0, s.dp(8), 0);
            face.addView(panel, p);
        }
        body.addView(face, (int)(width * .84), (int)(width * .32));
        body.addView(period = s.label("", 24));
        body.addView(date = s.label("", 19));
        period.setTextColor(ink);
        if (night) date.setTextColor(ink);
        body.setOnLongClickListener(v -> { s.settings(); return true; });
        IntentFilter filter = new IntentFilter(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        s.registerReceiver(this, filter);
        try { tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 24); }
        catch (RuntimeException unavailable) {
            Toast.makeText(s, "Chimes unavailable", Toast.LENGTH_SHORT).show();
        }
        run();
    }

    public void onReceive(Context c, Intent i) {
        hours.removeCallbacks(this);
        next = 0;
        run();
    }

    public void run() {
        long now = System.currentTimeMillis();
        Date time = new Date(now);
        String[] parts = new SimpleDateFormat("hh mm a", Locale.US).format(time).split(" ");
        hours.setText(parts[0]);
        minutes.setText(parts[1]);
        period.setText(parts[2]);
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(time));
        AudioManager audio = (AudioManager)host.getSystemService(Context.AUDIO_SERVICE);
        if (next != 0 && now >= next && now - next < 2000 && tone != null
                && audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0) {
            boolean hour = parts[1].equals("00");
            tone.startTone(hour ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP,
                    hour ? 300 : 100);
        }
        next = now + 60000 - now % 60000;
        hours.postDelayed(this, Math.max(1, next - System.currentTimeMillis()));
    }

    void stop() {
        if (host == null) return;
        host.unregisterReceiver(this);
        hours.removeCallbacks(this);
        if (tone != null) tone.release();
        tone = null;
        next = 0;
        host = null;
    }
}
