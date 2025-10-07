package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SelectedUserLastImage {

    private static final String PREF_NAME = "UserLastImageSelection";
    private static final String KEY_SHARE_PREF = "UserLastImageSelectionForGallery";
    private static final String TAG = "SelectedUserLastImage";

    // Save shared preference file safely with null context check
    public static void saveSharePreferenceFile(Context context, String value) {
        if (context != null) {
            if (context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE) != null) {
                SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
                if (editor != null) {
                    editor.putString(KEY_SHARE_PREF, value);
                    editor.apply();
                } else {
                    Log.e(TAG, "SharedPreferences.Editor is null. Cannot save preference.");
                }
            }
        } else {
            Log.e(TAG, "Context is null. Cannot save shared preference.");
        }
    }

    // Retrieve shared preference file safely with null context check
    public static String getSharePreferenceFile(Context context) {
        if (context != null) {
            if (context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE) != null) {
                SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                if (prefs != null) {
                    return prefs.getString(KEY_SHARE_PREF, null);
                } else {
                    Log.e(TAG, "SharedPreferences is null. Cannot retrieve preference.");
                    return null;
                }
            } else {
                Log.e(TAG, "SharedPreferences is null. Cannot retrieve preference.");
                return null;
            }
        } else {
            Log.e(TAG, "Context is null. Cannot retrieve shared preference.");
            return null;
        }
    }
}
