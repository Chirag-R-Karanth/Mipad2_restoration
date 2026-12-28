package org.satyavan.launcher;

import android.app.AlertDialog;
import android.content.*;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

final class PlayerPage {
    private MediaSessionManager manager;
    private MediaController selected;
    private Lenovo host;
    private TextView title, artist, status;
    private ImageView art;
    private LinearLayout controls;
    private final MediaSessionManager.OnActiveSessionsChangedListener changed = this::select;
    private final MediaController.Callback callback = new MediaController.Callback() {
        public void onMetadataChanged(MediaMetadata m) { refresh(); }
        public void onPlaybackStateChanged(PlaybackState state) { refresh(); }
        public void onSessionDestroyed() { if (host != null) select(null); }
    };

    void start(Lenovo s, LinearLayout body) {
        host = s;
        status = s.heading(body, "Music", "NO ACTIVE PLAYER");
        LinearLayout row = new LinearLayout(s);
        s.share(body, row);
        art = new ImageView(s);
        art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout details = s.column();
        s.share(row, art);
        s.share(row, details);
        title = s.label("Choose a player", 30);
        title.setMaxLines(2);
        artist = s.caption("Streaming opens in your player");
        artist.setMaxLines(2);
        details.addView(title);
        details.addView(artist);
        controls = new LinearLayout(s);
        details.addView(controls, -1, s.dp(56));
        LinearLayout providers = new LinearLayout(s);
        body.addView(providers, -1, s.dp(56));
        Intent youtube = s.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.youtube.music");
        Intent spotify = s.getPackageManager().getLaunchIntentForPackage("com.spotify.music");
        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/"));
        if (s.getPackageManager().getLaunchIntentForPackage("com.brave.browser") != null)
            web.setPackage("com.brave.browser");
        s.share(providers, s.action(youtube != null ? "YouTube Music" :
                web.getPackage() != null ? "YouTube Music in Brave" : "YouTube Music online",
                v -> s.open(youtube == null ? web : youtube)));
        if (spotify != null) s.share(providers, s.action("Spotify", v -> s.open(spotify)));
        s.share(providers, s.action("Bluetooth", v -> s.open(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
        manager = s.getSystemService(MediaSessionManager.class);
        ComponentName access = new ComponentName(s, PlayerAccess.class);
        try {
            manager.addOnActiveSessionsChangedListener(changed, access);
            select(manager.getActiveSessions(access));
        } catch (SecurityException denied) {
            select(null);
            status.setText("PLAYER ACCESS OFF");
            details.addView(s.action("Enable now playing", v ->
                new AlertDialog.Builder(s).setTitle("Media access")
                    .setMessage("Android requires notification access for other apps’ media sessions. This is broad access. Satyavan uses only playback information and controls. You can leave it off.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Open settings", (d, i) ->
                        s.open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))).show()));
        }
    }

    private void select(List<MediaController> sessions) {
        if (host == null) return;
        if (selected != null) selected.unregisterCallback(callback);
        selected = null;
        if (sessions != null) for (MediaController c : sessions) {
            PlaybackState state = c.getPlaybackState();
            if (state == null) continue;
            if (selected == null) selected = c;
            if (state.getState() == PlaybackState.STATE_PLAYING) { selected = c; break; }
        }
        if (selected != null) selected.registerCallback(callback);
        refresh();
    }

    private void refresh() {
        if (host == null) return;
        MediaMetadata m = selected == null ? null : selected.getMetadata();
        PlaybackState state = selected == null ? null : selected.getPlaybackState();
        boolean playing = state != null && state.getState() == PlaybackState.STATE_PLAYING;
        status.setText(state == null ? "NO ACTIVE PLAYER" : playing ? "PLAYING" : "PLAYER CONNECTED");
        String track = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_TITLE);
        String by = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        title.setText(track != null ? track : state == null ? "Choose a player" : "Title unavailable");
        artist.setText(by != null ? by : state == null ? "Start playback, then return here" : "");
        Bitmap cover = m == null ? null : m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (m != null && cover == null) cover = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        art.setImageBitmap(cover);
        art.setVisibility(cover == null ? View.GONE : View.VISIBLE);
        controls.removeAllViews();
        controls.setVisibility(state == null ? View.GONE : View.VISIBLE);
        if (state == null) return;
        MediaController.TransportControls transport = selected.getTransportControls();
        long flags = state.getActions();
        if ((flags & PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0)
            host.share(controls, host.action("Previous", v -> transport.skipToPrevious()));
        if ((flags & (PlaybackState.ACTION_PLAY_PAUSE | (playing ? PlaybackState.ACTION_PAUSE : PlaybackState.ACTION_PLAY))) != 0)
            host.share(controls, host.action(playing ? "Pause" : "Play", v -> {
                if (playing) transport.pause(); else transport.play();
            }));
        if ((flags & PlaybackState.ACTION_SKIP_TO_NEXT) != 0)
            host.share(controls, host.action("Next", v -> transport.skipToNext()));
    }

    void stop() {
        if (manager != null) manager.removeOnActiveSessionsChangedListener(changed);
        if (selected != null) selected.unregisterCallback(callback);
        manager = null;
        selected = null;
        if (art != null) art.setImageDrawable(null);
        host = null;
    }
}
