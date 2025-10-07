package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class FreeVideoTrialBooleanManager {

    private static final String PREFS_NAME = "FreeVideoTrialPrefs";
    private static final String TRIAL_USED_KEY = "FreeVideoTrialUsed";
    private static final String TAG = "FreeVideoTrialManager"; // Log tag

    // Private constructor to prevent instantiation
    private FreeVideoTrialBooleanManager() {
        // Preventing instantiation of utility class
    }

    // Method to save the trial status (true/false)
    public static void setTrialUsed(Context context, boolean trialUsed) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(TRIAL_USED_KEY, trialUsed);
        editor.apply(); // Asynchronous save

        // Log the saved value
        Log.d(TAG, "Trial status set to: " + trialUsed);
    }

    // Method to check if the trial has been used, default value is false
    public static boolean isTrialUsed(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean trialUsed = prefs.getBoolean(TRIAL_USED_KEY, false); // Default value is false

        // Log the retrieved value
        Log.d(TAG, "Trial status retrieved as: " + trialUsed);

        return trialUsed;
    }

    // Method to reset the trial status (for debugging or reset purposes)
    public static void clearTrialUsed(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(TRIAL_USED_KEY);
        editor.apply();

        // Log the clearing action
        Log.d(TAG, "Trial status cleared");
    }
}
