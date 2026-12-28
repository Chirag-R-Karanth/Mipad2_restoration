package org.satyavan.launcher;

import android.service.notification.NotificationListenerService;

// Android grants access to active media sessions through this component.
// The app never reads, stores or forwards notification payloads.
public final class PlayerAccess extends NotificationListenerService {}
