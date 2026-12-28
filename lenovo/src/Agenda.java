package org.satyavan.launcher;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.CalendarContract.Instances;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Agenda {
    static final int REQUEST = 12;

    static void bind(Lenovo s, LinearLayout list, Calendar day) {
        if (s.checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            list.addView(s.action("Show device calendar events", v ->
                s.requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, REQUEST)));
            return;
        }
        TextView events = s.label("Reading calendar…", 16);
        list.addView(events);
        new Thread(() -> {
            String result;
            try {
                result = read(s, day);
            } catch (RuntimeException unavailable) {
                result = "Calendar unavailable";
            }
            String text = result;
            s.runOnUiThread(() -> {
                if (events.isAttachedToWindow() && s.page == 1) events.setText(text);
            });
        }, "calendar-read").start();
    }

    private static String read(Lenovo s, Calendar day) {
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        long start = day.getTimeInMillis();
        day.add(Calendar.DAY_OF_MONTH, 1);
        long end = day.getTimeInMillis();
        SimpleDateFormat time = new SimpleDateFormat("h:mm a", Locale.US);
        StringBuilder lines = new StringBuilder();
        String[] projection = {Instances.BEGIN, Instances.END, Instances.ALL_DAY, Instances.TITLE};
        try (Cursor c = Instances.query(s.getContentResolver(), projection, start - 86400000L, end + 86400000L)) {
            if (c == null) return "Calendar unavailable";
            while (c.moveToNext()) {
                long from = c.getLong(0), to = c.getLong(1);
                boolean allDay = c.getInt(2) != 0;
                long offset = allDay ? day.getTimeZone().getOffset(start) : 0;
                if (from >= end + offset || Math.max(to, from + 1) <= start + offset) continue;
                if (lines.length() > 0) lines.append('\n');
                lines.append(allDay ? "All day" : from < start ? "Ongoing" : time.format(new Date(from)));
                lines.append("   ").append(c.isNull(3) ? "Event" : c.getString(3));
            }
        }
        return lines.length() == 0 ? "No calendar events" : lines.toString();
    }
}
