package org.satyavan.launcher;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.widget.LinearLayout;

final class Camera {
    static void render(Shell s, LinearLayout body) {
        s.heading(body, "Cameras", "EXTERNAL VIEWER");
        LinearLayout center = s.column();
        s.share(body, center);
        Intent apps = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : s.getPackageManager().queryIntentActivities(apps, 0)) {
            if (!"gCMOB".equalsIgnoreCase(info.loadLabel(s.getPackageManager()).toString().trim())) continue;
            String pkg = info.activityInfo.packageName;
            center.addView(s.label("Check the app source before opening\n" + pkg, 16));
            center.addView(s.action("Open gCMOB", v ->
                s.open(new Intent(apps).setClassName(pkg, info.activityInfo.name))));
            return;
        }
        center.addView(s.label("gCMOB is missing or cannot open", 19));
        center.addView(s.action("Check again", v -> s.show(2)));
    }
}
