package org.satyavan.launcher;

import android.app.AlertDialog;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.JSONArray;

final class Today {
    static void render(Shell s, LinearLayout body) {
        body.addView(s.label("Today", 30));
        body.addView(s.label("Offline   ·   Weather unavailable", 16));
        LinearLayout row = new LinearLayout(s);
        s.share(body, row);
        CalendarView calendar = new CalendarView(s);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        s.share(row, calendar);
        LinearLayout agenda = s.column();
        s.share(row, agenda);
        Calendar day = Calendar.getInstance();
        tasks(s, agenda, day);
        calendar.setOnDateChangeListener((view, year, month, date) -> {
            day.set(year, month, date);
            tasks(s, agenda, day);
        });
    }

    static void tasks(Shell s, LinearLayout agenda, Calendar day) {
        agenda.removeAllViews();
        String key = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(day.getTime());
        agenda.addView(s.label(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(day.getTime()), 21));
        JSONArray items;
        try { items = new JSONArray(s.prefs.getString(key, "[]")); }
        catch (org.json.JSONException e) {
            agenda.addView(s.label("Could not read local tasks", 18));
            return;
        }
        agenda.addView(s.action("+   Add task", v -> {
            EditText input = new EditText(s);
            input.setHint("Task");
            new AlertDialog.Builder(s).setView(input).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, button) -> {
                    String task = input.getText().toString().trim();
                    if (task.isEmpty()) return;
                    items.put(task);
                    s.prefs.edit().putString(key, items.toString()).apply();
                    tasks(s, agenda, day);
                }).show();
        }));
        ScrollView scroll = new ScrollView(s);
        LinearLayout list = s.column();
        scroll.addView(list);
        s.share(agenda, scroll);
        if (items.length() == 0) list.addView(s.label("No local tasks", 16));
        for (int i = 0; i < items.length(); i++) {
            String done = key + "/" + i;
            CheckBox box = new CheckBox(s);
            box.setMinHeight(s.dp(48));
            box.setText(items.optString(i));
            box.setChecked(s.prefs.getBoolean(done, false));
            box.setOnCheckedChangeListener((v, checked) -> s.prefs.edit().putBoolean(done, checked).apply());
            list.addView(box, -1, -2);
        }
    }
}
