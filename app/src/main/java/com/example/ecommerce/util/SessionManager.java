package com.example.ecommerce.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ecommerce.model.User;
import com.google.gson.Gson;

/**
 * Quản lý phiên làm việc và thông tin đăng nhập của người dùng.
 */
public final class SessionManager {

    private static final String PREFS_NAME = "session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER = "user";

    private static SharedPreferences prefs;
    private static final Gson GSON = new Gson();

    private SessionManager() {
    }

    public static void init(Context context) {
        if (context != null && prefs == null) {
            prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static void saveLogin(String token, User user) {
        if (prefs != null) {
            prefs.edit()
                    .putString(KEY_TOKEN, token)
                    .putString(KEY_USER, GSON.toJson(user))
                    .apply();
        }
    }

    public static String getToken() {
        return prefs == null ? null : prefs.getString(KEY_TOKEN, null);
    }

    public static boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.trim().isEmpty();
    }

    public static User getUser() {
        if (prefs == null) {
            return null;
        }
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson == null || userJson.trim().isEmpty()) {
            return null;
        }
        try {
            return GSON.fromJson(userJson, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public static void logout() {
        if (prefs != null) {
            prefs.edit().clear().apply();
        }
    }
}
