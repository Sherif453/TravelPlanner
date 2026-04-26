package com.example.travelplanner.utils;

public final class AppConfig {

    public static final String FIREBASE_DB_URL =
            "https://travel-planner453-default-rtdb.europe-west1.firebasedatabase.app";
    public static final String HOME_NOTIFICATION_WORK_NAME = "home_notify_once";
    public static final long HOME_NOTIFICATION_MIN_INTERVAL_MS = 12L * 60L * 60L * 1000L;

    private AppConfig() {
        // Utility class
    }
}
