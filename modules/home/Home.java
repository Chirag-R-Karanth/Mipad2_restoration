package org.satyavan.launcher;

import android.widget.*;

final class Home {
    static void render(Shell s, LinearLayout body) {
        body.addView(s.label("Home", 32));
        body.addView(s.label("Google Home unavailable on this Android build", 17));
        String[] names = {"Philips light", "Atomberg fan", "Samsung TV", "LG TV"};
        for (int i = 0; i < names.length; i += 2) {
            LinearLayout row = new LinearLayout(s);
            s.share(body, row);
            for (int j = i; j < i + 2; j++) {
                TextView tile = s.label(names[j] + "\nUnavailable", 20);
                tile.setBackgroundColor(0xff1b1b1b);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
                int gap = s.dp(5);
                p.setMargins(gap, gap, gap, gap);
                row.addView(tile, p);
            }
        }
        body.addView(s.label("Washer   ·   Status unavailable", 17));
    }
}
