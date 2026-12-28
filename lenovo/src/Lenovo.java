package org.satyavan.launcher;

import android.os.Build;
import android.view.*;
import android.widget.*;
import java.util.Calendar;

public final class Lenovo extends Shell {
    private final PlayerPage player = new PlayerPage();

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (!focus) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = getWindow().getInsetsController();
            if (bars != null) {
                bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                bars.hide(WindowInsets.Type.systemBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override void show(int index) {
        player.stop();
        super.show(index);
    }

    @Override protected void onPause() {
        player.stop();
        super.onPause();
    }

    @Override void renderMusic(LinearLayout body) { player.start(this, body); }
    @Override void renderWeather(TextView status) { Forecast.bind(this, status); }
    @Override void renderAgenda(LinearLayout list, Calendar day) { Agenda.bind(this, list, day); }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == Agenda.REQUEST && page == 1) show(1);
    }
}
