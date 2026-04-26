package com.example.travelplanner.utils;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppPreferences {

    private static final String PREFS_NAME = "travel_planner_prefs";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_LAST_HOME_NOTIFICATION_AT = "last_home_notification_at";

    private AppPreferences() {
        // Utility class
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean areNotificationsEnabled(Context context) {
        return getPreferences(context).getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        getPreferences(context).edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public static long getLastHomeNotificationAt(Context context) {
        return getPreferences(context).getLong(KEY_LAST_HOME_NOTIFICATION_AT, 0L);
    }

    public static void setLastHomeNotificationAt(Context context, long timestamp) {
        getPreferences(context).edit().putLong(KEY_LAST_HOME_NOTIFICATION_AT, timestamp).apply();
    }
}
