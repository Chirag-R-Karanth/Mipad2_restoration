package org.satyavan.launcher;

import android.content.Intent;
import android.view.Gravity;
import android.widget.*;

final class Home {
    static void render(Shell s, LinearLayout body) {
        s.heading(body, "Home", "GOOGLE HOME  /  DISCONNECTED");
        String[] names = {"Philips", "Atomberg", "Samsung", "LG"};
        String[] types = {"LIGHT", "FAN", "WASHER  /  STATUS ONLY", "TV"};
        for (int i = 0; i < 4; i += 2) {
            LinearLayout row = new LinearLayout(s);
            s.share(body, row);
            for (int j = i; j < i + 2; j++) {
                LinearLayout tile = s.column();
                s.panel(tile, 0xff181818);
                tile.setGravity(Gravity.START);
                int pad = s.dp(s.getResources().getConfiguration().screenHeightDp < 700 ? 12 : 20);
                tile.setPadding(pad, pad, pad, pad);
                tile.addView(s.caption(types[j]));
                TextView name = s.label(names[j], 32);
                name.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                s.share(tile, name);
                tile.addView(s.caption("Status unavailable"));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
                int gap = s.dp(5);
                p.setMargins(gap, gap, gap, gap);
                row.addView(tile, p);
            }
        }
        Intent home = s.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.chromecast.app");
        if (home != null) body.addView(s.action("Open Google Home", v -> s.open(home)));
        else body.addView(s.caption(android.os.Build.VERSION.SDK_INT < 29
                ? "Google Home integration requires Android 10 or later" : "Google Home app unavailable"));
    }
}
