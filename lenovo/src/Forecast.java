package org.satyavan.launcher;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.*;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

final class Forecast {
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static final long INTERVAL = 1800000L;

    static void bind(Lenovo s, TextView view) {
        view.setMinHeight(s.dp(48));
        view.setFocusable(true);
        view.setOnClickListener(v -> {
            EditText input = new EditText(s);
            input.setText(s.prefs.getString("coords", "12.97,77.59"));
            input.setHint("Latitude, longitude");
            new AlertDialog.Builder(s).setTitle("Weather · Open-Meteo")
                .setMessage("Send approximate coordinates over HTTPS every 30 minutes at most when opening Today. Default is Bengaluru. No GPS.")
                .setView(input).setNegativeButton("Cancel", null)
                .setNeutralButton("Off", (d, i) -> {
                    s.prefs.edit().remove("coords").remove("degrees").remove("observed").apply();
                    update(s, view);
                })
                .setPositiveButton("Use location", (d, i) -> {
                    try {
                        String[] parts = input.getText().toString().split(",");
                        if (parts.length != 2) throw new NumberFormatException();
                        double lat = Double.parseDouble(parts[0]), lon = Double.parseDouble(parts[1]);
                        if (!(Math.abs(lat) <= 90 && Math.abs(lon) <= 180)) throw new NumberFormatException();
                        String point = String.format(Locale.US, "%.2f,%.2f", lat, lon);
                        if (!point.equals(s.prefs.getString("coords", ""))) {
                            s.prefs.edit().putString("coords", point).remove("degrees").remove("observed").apply();
                        }
                        update(s, view);
                    } catch (NumberFormatException e) {
                        Toast.makeText(s, "Enter latitude, longitude", Toast.LENGTH_LONG).show();
                    }
                }).show();
        });
        update(s, view);
    }

    private static void update(Lenovo s, TextView view) {
        SharedPreferences p = s.prefs;
        String point = p.getString("coords", null);
        if (point == null) { view.setText("＋ WEATHER"); return; }
        long now = System.currentTimeMillis();
        long last = p.getLong("attempt", 0);
        long observed = p.getLong("observed", 0);
        boolean due = now < last || now - last >= INTERVAL;
        String stamp = new SimpleDateFormat("d MMM h:mm a", Locale.US).format(new Date(observed));
        view.setText(observed == 0 ? (due ? "Getting weather…" : "Unavailable · retry after 30 min")
                : p.getString("degrees", "") + "  ·  " + stamp + (now - observed > INTERVAL ? "  STALE" : "")
                + "\nOpen-Meteo");
        if (!due) return;
        p.edit().putLong("attempt", now).apply();
        worker.execute(() -> {
            HttpsURLConnection conn = null;
            try {
                String[] pair = point.split(",");
                conn = (HttpsURLConnection)new URL("https://api.open-meteo.com/v1/forecast?latitude="
                        + pair[0] + "&longitude=" + pair[1] + "&current=temperature_2m&timeformat=unixtime").openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setInstanceFollowRedirects(false);
                if (conn.getResponseCode() != 200) return;
                try (Scanner reader = new Scanner(conn.getInputStream(), "UTF-8").useDelimiter("\\A")) {
                    JSONObject current = new JSONObject(reader.next()).getJSONObject("current");
                    String degrees = Math.round(current.getDouble("temperature_2m")) + "°C";
                    long observedAt = current.getLong("time") * 1000L;
                    s.runOnUiThread(() -> {
                        if (point.equals(p.getString("coords", null))) {
                            p.edit().putString("degrees", degrees).putLong("observed", observedAt).apply();
                        }
                    });
                }
            } catch (Exception unavailable) {
                // Keep the last observation and its original timestamp.
            } finally {
                if (conn != null) conn.disconnect();
                s.runOnUiThread(() -> { if (view.isAttachedToWindow()) update(s, view); });
            }
        });
    }
}
