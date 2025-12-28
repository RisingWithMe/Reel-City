package com.example.reelcitydemo1010.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.reelcitydemo1010.model.DatabaseHelper;

public class DatabaseInitializer {

    private static final String PREFS_NAME = "db_initializer_pref";
    private static final String KEY_SEEDED_VERSION = "seeded_version";
    private static final int CURRENT_VERSION = 3;

    public static void ensureSeeded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int seededVersion = prefs.getInt(KEY_SEEDED_VERSION, 0);
        if (seededVersion < CURRENT_VERSION) {
            DatabaseHelper helper = new DatabaseHelper(context);
            helper.clearAndRecreateDatabase();
            prefs.edit().putInt(KEY_SEEDED_VERSION, CURRENT_VERSION).apply();
        }
    }
}
