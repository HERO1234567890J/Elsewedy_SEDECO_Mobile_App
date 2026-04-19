package com.example.sedeco;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.sedeco.model.User;
import com.google.gson.Gson;

/**
 * Singleton class to manage user session.
 */
public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER = "current_user";
    private static SessionManager instance;
    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    private SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        sharedPreferences.edit().putString(KEY_USER, userJson).apply();
    }

    public User getUser() {
        String userJson = sharedPreferences.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    public void logout() {
        sharedPreferences.edit().clear().apply();
    }

    public boolean isAdmin() {
        User user = getUser();
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }
}