package org.satyavan.launcher;

import android.content.*;
import android.media.AudioManager;
import android.net.Uri;
import android.provider.Settings;
import android.view.KeyEvent;
import android.widget.*;

final class Music {
    static void render(Shell s, LinearLayout body) {
        AudioManager audio = (AudioManager)s.getSystemService(Context.AUDIO_SERVICE);
        s.heading(body, "Music", "EXTERNAL PLAYER");
        LinearLayout center = s.column();
        s.share(body, center);
        Intent youtube = s.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.youtube.music");
        Intent spotify = s.getPackageManager().getLaunchIntentForPackage("com.spotify.music");
        center.addView(s.label("YouTube Music", 40));
        if (youtube != null) {
            center.addView(s.action("Open YouTube Music", v -> s.open(youtube)));
        } else {
            center.addView(s.caption("App missing  /  Legacy browsers may not support playback"));
            web(s, center, "YouTube Music", "https://music.youtube.com/");
            web(s, center, "YouTube mobile", "https://m.youtube.com/music");
        }
        if (spotify != null) center.addView(s.action("Open Spotify", v -> s.open(spotify)));
        TextView state = s.caption("");
        body.addView(state);
        LinearLayout controls = new LinearLayout(s);
        body.addView(controls, -1, s.dp(62));
        Runnable refresh = () -> {
            boolean active = audio.isMusicActive();
            state.setText(active ? "Audio active  /  Controls depend on player" : "Start playback in a player first");
        };
        refresh.run();
        int[] codes = {KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_NEXT};
        String[] titles = {"Previous", "Play / Pause", "Next"};
        for (int i = 0; i < codes.length; i++) {
            int code = codes[i];
            s.share(controls, s.action(titles[i], v -> {
                try {
                    audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
                    audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
                    state.postDelayed(refresh, 500);
                } catch (SecurityException denied) {
                    state.setText("Use controls in the player");
                }
            }));
        }
        body.addView(s.action("Bluetooth devices", v -> s.open(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
    }

    static void web(Shell s, LinearLayout box, String title, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (intent.resolveActivity(s.getPackageManager()) == null) {
            box.addView(s.caption("No browser available"));
            return;
        }
        box.addView(s.action(title + " in browser", v ->
            s.open(Intent.createChooser(intent, "Open " + title))));
    }
}
