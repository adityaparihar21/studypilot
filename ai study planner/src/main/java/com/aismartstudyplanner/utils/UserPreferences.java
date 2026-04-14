package com.aismartstudyplanner.utils;

import java.util.prefs.Preferences;

public class UserPreferences {
    private static final Preferences prefs = Preferences.userNodeForPackage(UserPreferences.class);
    private static final String USER_ID_KEY = "current_user_id";

    public static void saveCurrentUserId(int userId) {
        prefs.putInt(USER_ID_KEY, userId);
    }

    public static int getSavedUserId() {
        return prefs.getInt(USER_ID_KEY, -1); // -1 means no saved user
    }

    public static void clearSavedUserId() {
        prefs.remove(USER_ID_KEY);
    }
}