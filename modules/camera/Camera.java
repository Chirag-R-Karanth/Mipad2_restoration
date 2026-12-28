package org.satyavan.launcher;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.widget.LinearLayout;

final class Camera {
    static void render(Shell s, LinearLayout body) {
        body.addView(s.label("Cameras", 34));
        Intent apps = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : s.getPackageManager().queryIntentActivities(apps, 0)) {
            if (!"gCMOB".equalsIgnoreCase(info.loadLabel(s.getPackageManager()).toString().trim())) continue;
            String pkg = info.activityInfo.packageName;
            body.addView(s.label("Check the app source before opening\n" + pkg, 16));
            body.addView(s.action("Open gCMOB", v ->
                s.open(new Intent(apps).setClassName(pkg, info.activityInfo.name))));
            return;
        }
        body.addView(s.label("No launchable gCMOB found", 19));
        body.addView(s.action("Check again", v -> s.show(2)));
    }
}
