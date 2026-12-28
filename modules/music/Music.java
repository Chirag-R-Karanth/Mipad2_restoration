package org.satyavan.launcher;

import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;

final class Music {
    static void render(Shell s, LinearLayout body) {
        body.addView(s.label("Music", 34));
        body.addView(s.label("Playback controls are in your player", 18));
        body.addView(s.action("YouTube Music in browser", v ->
            s.open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/")))));
    }
}
