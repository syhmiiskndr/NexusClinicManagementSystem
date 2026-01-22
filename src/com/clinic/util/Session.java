// Session.java
package com.clinic.util;

import com.clinic.model.User;

public class Session {
    private static User currentUser;
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public static void logout() {
        currentUser = null;
    }
    
    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "Guest";
    }
    
    public static String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : "Guest";
    }
    
    public static int getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : 0;
    }
}