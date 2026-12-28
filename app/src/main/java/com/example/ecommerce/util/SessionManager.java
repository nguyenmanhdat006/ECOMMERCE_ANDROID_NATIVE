package com.example.ecommerce.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ecommerce.model.User;
import com.google.gson.Gson;




public final class SessionManager {

    private static final String PREFS_NAME = "session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER = "user";

    private static final String KEY_EXPIRED = "expired";
    private static final MutableLiveData<Boolean> sessionExpired = new MutableLiveData<>(false);
    private static SharedPreferences prefs;
    private static final Gson GSON = new Gson();

    private SessionManager() {
    }

    public static void init(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sessionExpired.setValue(prefs.getBoolean(KEY_EXPIRED, false));
    }

    private static volatile String temporaryToken;
    private static volatile String temporaryUser;

    public static void saveLogin(String token, User user) {
        saveLogin(token, user, temporaryToken == null);
    }

    public static void saveLogin(String token, User user, boolean remember) {
        String json = GSON.toJson(user);
        temporaryToken = remember ? null : token;
        temporaryUser = remember ? null : json;
        prefs.edit()
                .remove(KEY_EXPIRED)
                .putString(KEY_TOKEN, remember ? token : null)
                .putString(KEY_USER, remember ? json : null)
                .apply();
        sessionExpired.setValue(false);
    }

    public static String getToken() {
        if (temporaryToken != null) return temporaryToken;
        return prefs.getString(KEY_TOKEN, null);
    }

    public static boolean isLoggedIn() {
        return getToken() != null;
    }

    public static User getUser() {
        if (temporaryUser != null) return GSON.fromJson(temporaryUser, User.class);
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson == null) {
            return null;
        }
        return GSON.fromJson(userJson, User.class);
    }

    public static LiveData<Boolean> expired() {
        return sessionExpired;
    }


    public static void expireIfCurrent(String authorization) {
        String token = getToken();
        if (token == null || !("Bearer " + token).equals(authorization)) {
            return;
        }
        temporaryToken = null;
        temporaryUser = null;
        prefs.edit().clear().putBoolean(KEY_EXPIRED, true).apply();
        CheckoutSession.clear();
        sessionExpired.setValue(true);
    }


    public static boolean isAdmin() {
        User user = getUser();
        return user != null && user.isAdmin();
    }


    public static boolean isShipper() {
        User user = getUser();
        return user != null && user.isShipper();
    }

    public static void logout() {
        temporaryToken = null;
        temporaryUser = null;
        prefs.edit().clear().apply();
        sessionExpired.setValue(false);
    }
}
