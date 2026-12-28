package org.satyavan.launcher;

import android.content.*;
import android.graphics.*;
import android.media.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Zen extends BroadcastReceiver implements Runnable {
    Shell host;
    MatrixClock clock;
    ToneGenerator tone;
    long next;

    static final class MatrixClock extends View {
        // Each row is a five-bit mask, from the approved 7a4d26a artwork.
        static final int[][] ROWS = {
            {14, 17, 17, 17, 17, 17, 14},
            {4, 12, 4, 4, 4, 4, 14},
            {14, 17, 1, 2, 4, 8, 31},
            {30, 1, 1, 14, 1, 1, 30},
            {2, 6, 10, 18, 31, 2, 2},
            {31, 16, 16, 30, 1, 1, 30},
            {14, 16, 16, 30, 17, 17, 14},
            {31, 1, 2, 4, 8, 8, 8},
            {14, 17, 17, 14, 17, 17, 14},
            {14, 17, 17, 15, 1, 1, 14}
        };
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        String digits = "", period;

        MatrixClock(Context context) {
            super(context);
            paint.setColor(0xffe8e8e8);
            paint.setTypeface(Typeface.MONOSPACE);
            paint.setTextAlign(Paint.Align.RIGHT);
        }

        void setTime(String[] parts) {
            digits = parts[0] + parts[1];
            period = parts[2];
            setContentDescription(parts[0] + ":" + parts[1] + " " + period);
            invalidate();
        }

        protected void onDraw(Canvas canvas) {
            if (digits.isEmpty()) return;
            float step = Math.min(getWidth() / 24.6f, getHeight() / 9f);
            float left = getWidth() / 2f - 11.5f * step;
            float top = getHeight() / 2f - 3.45f * step;
            for (int i = 0; i < 4; i++) {
                int[] rows = ROWS[digits.charAt(i) - '0'];
                float x = left + (6 * i + (i >= 2 ? 1 : 0)) * step;
                for (int r = 0; r < 7; r++) {
                    for (int c = 0; c < 5; c++) {
                        if ((rows[r] & (16 >> c)) != 0) {
                            canvas.drawCircle(x + c * step, top + r * step, step * .415f, paint);
                        }
                    }
                }
            }
            for (int row = 2; row <= 4; row += 2) {
                canvas.drawCircle(getWidth() / 2f, top + row * step, step * .32f, paint);
            }
            paint.setTextSize(.68f * step);
            canvas.drawText(period, left + 23.4f * step, top + 7.7f * step, paint);
        }
    }

    void start(Shell s, LinearLayout body) {
        host = s;
        clock = new MatrixClock(s);
        body.addView(clock, -1, -1);
        clock.setOnLongClickListener(v -> { s.settings(); return true; });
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
        clock.removeCallbacks(this);
        next = 0;
        run();
    }

    public void run() {
        long now = System.currentTimeMillis();
        Date time = new Date(now);
        String[] parts = new SimpleDateFormat("hh mm a", Locale.US).format(time).split(" ");
        clock.setTime(parts);
        AudioManager audio = (AudioManager)host.getSystemService(Context.AUDIO_SERVICE);
        if (next != 0 && now >= next && now - next < 2000 && tone != null
                && audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0) {
            boolean hour = parts[1].equals("00");
            tone.startTone(hour ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP,
                    hour ? 300 : 100);
        }
        next = now + 60000 - now % 60000;
        clock.postDelayed(this, Math.max(1, next - System.currentTimeMillis()));
    }

    void stop() {
        if (host == null) return;
        host.unregisterReceiver(this);
        clock.removeCallbacks(this);
        if (tone != null) tone.release();
        tone = null;
        next = 0;
        host = null;
    }
}
