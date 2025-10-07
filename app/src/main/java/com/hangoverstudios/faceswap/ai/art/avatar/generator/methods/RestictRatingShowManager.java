package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class RestictRatingShowManager {

    private static final String PREFS_NAME = "RestictRatingShowManagerKey";
    private static final String VISIT_COUNT_KEY = "RestictRatingvisitCount";
    private static final String TAG = "RestictRatingShowManager";

    private static RestictRatingShowManager instance;
    private SharedPreferences sharedPreferences;

    // Private constructor to prevent instantiation
    private RestictRatingShowManager(Context context) {
        if (context != null) {
            this.sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } else {
            Log.e(TAG, "Context is null in constructor");
        }
    }

    // Method to get the singleton instance
    public static synchronized RestictRatingShowManager getInstance(Context context) {
        if (instance == null) {
            instance = new RestictRatingShowManager(context);
        }
        return instance;
    }

    public void setShowRating(boolean isEnable) {
        if (sharedPreferences != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(VISIT_COUNT_KEY, isEnable);
            editor.apply();
        } else {
            Log.e(TAG, "SharedPreferences is null in setShowRating");
        }
    }

    public boolean isGiveRating() {
        if (sharedPreferences != null) {
            return sharedPreferences.getBoolean(VISIT_COUNT_KEY, false);
        } else {
            Log.e(TAG, "SharedPreferences is null in isGiveRating");
            return false;
        }
    }
}
