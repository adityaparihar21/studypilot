package com.aismartstudyplanner.utils;

import com.aismartstudyplanner.model.StudentUser;

public class SessionContext {
    private static StudentUser currentUser;

    public static StudentUser getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(StudentUser currentUser) {
        SessionContext.currentUser = currentUser;
    }
}
