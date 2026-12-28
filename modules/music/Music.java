package org.satyavan.launcher;

import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;

final class Music {
    static void render(Shell s, LinearLayout body) {
        body.addView(s.label("Music", 34));
        body.addView(s.label("Playback controls are in your player", 18));
        body.addView(s.action("Choose music player", v ->
            s.open(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC))));
        body.addView(s.action("Browse local audio", v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*");
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            try { s.startActivityForResult(pick, 10); }
            catch (android.content.ActivityNotFoundException e) {
                android.widget.Toast.makeText(s, "File picker unavailable", 0).show();
            }
        }));
        body.addView(s.action("YouTube Music in browser", v ->
            s.open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/")))));
    }
}
