package org.satyavan.launcher;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.widget.LinearLayout;

final class Camera {
    // https://play.google.com/store/apps/details?id=com.mm.android.direct.g_CMOB_XU
    private static final String PACKAGE = "com.mm.android.direct.g_CMOB_XU";

    static void render(Shell s, LinearLayout body) {
        s.heading(body, "Cameras", "CP PLUS  /  EXTERNAL VIEWER");
        LinearLayout center = s.column();
        s.share(body, center);
        PackageManager pm = s.getPackageManager();
        try {
            ApplicationInfo info = pm.getApplicationInfo(PACKAGE, 0);
            Intent launch = pm.getLaunchIntentForPackage(PACKAGE);
            if (!info.enabled) {
                center.addView(s.label("gCMOB is disabled", 22));
            } else if (launch == null) {
                center.addView(s.label("Installed, but no launch activity is available", 19));
            } else {
                if (!"com.android.vending".equals(pm.getInstallerPackageName(PACKAGE))) {
                    center.addView(s.caption("Source unconfirmed. Verify the publisher before signing in."));
                }
                center.addView(s.action("Open CP PLUS gCMOB", v -> {
                    try {
                        s.startActivity(launch);
                    } catch (ActivityNotFoundException | SecurityException unavailable) {
                        v.setEnabled(false);
                        center.addView(s.caption("Android blocked launch. Check app settings."));
                    }
                }));
            }
            center.addView(s.action("App settings", v -> s.open(new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + PACKAGE)))));
        } catch (PackageManager.NameNotFoundException missing) {
            center.addView(s.label("CP PLUS gCMOB is not installed on this tablet", 21));
            center.addView(s.caption("Check Google Play for device compatibility"));
            Intent store = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + PACKAGE))
                    .setPackage("com.android.vending");
            if (store.resolveActivity(pm) == null) {
                store = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + PACKAGE));
            }
            Intent listing = store;
            center.addView(s.action("View on Google Play", v -> s.open(listing)));
        } catch (SecurityException denied) {
            center.addView(s.caption("Android denied access to app details"));
        }
        center.addView(s.action("Check again", v -> s.show(2)));
    }
}
