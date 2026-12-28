package org.satyavan.launcher;

import android.app.AlertDialog;
import android.content.Intent;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.JSONArray;

final class Today {
    static void render(Shell s, LinearLayout body) {
        Calendar day = Calendar.getInstance();
        s.renderWeather(s.heading(body, new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(day.getTime()),
                "WEATHER UNAVAILABLE"));
        LinearLayout row = new LinearLayout(s);
        s.share(body, row);
        LinearLayout month = s.column();
        LinearLayout agenda = s.column();
        row.addView(month, new LinearLayout.LayoutParams(0, -1, 1.22f));
        s.share(row, agenda);
        month(s, month, agenda, day);
    }

    static void month(Shell s, LinearLayout box, LinearLayout agenda, Calendar day) {
        box.removeAllViews();
        LinearLayout title = new LinearLayout(s);
        box.addView(title, -1, s.dp(60));
        title.addView(s.action("<", v -> move(s, box, agenda, day, -1)));
        s.share(title, s.label(new SimpleDateFormat("MMMM yyyy", Locale.US).format(day.getTime()), 23));
        title.addView(s.action(">", v -> move(s, box, agenda, day, 1)));
        Calendar first = (Calendar)day.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int offset = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int count = first.getActualMaximum(Calendar.DAY_OF_MONTH);
        Calendar today = Calendar.getInstance();
        for (int week = -1; week < 6; week++) {
            LinearLayout row = new LinearLayout(s);
            s.share(box, row);
            for (int col = 0; col < 7; col++) {
                int date = week * 7 + col - offset + 1;
                TextView cell;
                if (week == -1) cell = s.caption("MTWTFSS".substring(col, col + 1));
                else if (date < 1 || date > count) cell = s.label("", 16);
                else {
                    cell = s.label(String.valueOf(date), 18);
                    cell.setFocusable(true);
                    cell.setOnClickListener(v -> {
                        day.set(Calendar.DAY_OF_MONTH, date);
                        month(s, box, agenda, day);
                    });
                    if (day.get(Calendar.DAY_OF_MONTH) == date) {
                        s.panel(cell, 0xffe8e8e8);
                        cell.setTextColor(0xff181818);
                    } else if (day.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                            && day.get(Calendar.MONTH) == today.get(Calendar.MONTH)
                            && date == today.get(Calendar.DAY_OF_MONTH)) {
                        s.panel(cell, 0xff303030);
                    }
                }
                s.share(row, cell);
            }
        }
        box.addView(s.action("Open device calendar", v ->
            s.open(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR))));
        tasks(s, agenda, day);
    }

    static void move(Shell s, LinearLayout box, LinearLayout agenda, Calendar day, int direction) {
        day.add(Calendar.MONTH, direction);
        month(s, box, agenda, day);
    }

    static void tasks(Shell s, LinearLayout agenda, Calendar day) {
        agenda.removeAllViews();
        agenda.setPadding(s.dp(28), 0, 0, 0);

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
        s.renderAgenda(list, (Calendar) day.clone());
        list.addView(s.caption("LOCAL TASKS"));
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
