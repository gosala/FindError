package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class  UserImageSavePreferences{

    private static final String PREF_NAME = "UserImageSavePreferences";
    private static final String KEY_USER_VISIT_COUNT = "UserImageSavePreferencesCount";
    private static final String TAG = "UserImageSavePreferences";

    // Set the user visit count to a specific value
    public static void saveUserVisitCount(Context context, int count) {
        if (context != null) {
            SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            if (editor != null) {
                 int visitCount = Math.min(count, 3);
                editor.putInt(KEY_USER_VISIT_COUNT, visitCount);
                editor.apply();
            } else {
                Log.e(TAG, "SharedPreferences.Editor is null. Cannot save preference.");
            }
        } else {
            Log.e(TAG, "Context is null. Cannot save shared preference.");
        }
    }

    // Retrieve the user visit count
    public static int getUserVisitCount(Context context) {
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            if (prefs != null) {
                return prefs.getInt(KEY_USER_VISIT_COUNT, 0); // Default is 0 if not set
            } else {
                Log.e(TAG, "SharedPreferences is null. Cannot retrieve visit count.");
                return 0;
            }
        } else {
            Log.e(TAG, "Context is null. Cannot retrieve shared preference.");
            return 0;
        }
    }
}
