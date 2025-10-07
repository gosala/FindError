package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class UserImagePreferences {

    private static final String PREF_NAME = "UserImagePreferences";
    private static final String KEY_FIRST_IMAGE = "FirstImagePath";
    private static final String KEY_SECOND_IMAGE = "SecondImagePath";
    private static final String KEY_THIRD_IMAGE = "ThirdImagePath";
    private static final String KEY_FORTH_IMAGE = "ForthImagePath";




    private static final String KEY_USER_VISIT_COUNT = "UserVisitCount";
    private static final String TAG = "UserImagePreferences";

    // Save the first image path
    public static void saveFirstImagePath(Context context, String value) {
        saveImagePath(context, KEY_FIRST_IMAGE, value);
    }

    // Retrieve the first image path
    public static String getFirstImagePath(Context context) {
        return getImagePath(context, KEY_FIRST_IMAGE);
    }

    // Save the second image path
    public static void saveSecondImagePath(Context context, String value) {
        saveImagePath(context, KEY_SECOND_IMAGE, value);
    }

    // Retrieve the second image path
    public static String getSecondImagePath(Context context) {
        return getImagePath(context, KEY_SECOND_IMAGE);
    }

    // Save the third image path
    public static void saveThirdImagePath(Context context, String value) {
        saveImagePath(context, KEY_THIRD_IMAGE, value);
    }

    // Retrieve the third image path
    public static String getThirdImagePath(Context context) {
        return getImagePath(context, KEY_THIRD_IMAGE);
    }

    // Save the fourth image path
    public static void saveForthImagePath(Context context, String value) {
        saveImagePath(context, KEY_FORTH_IMAGE, value);
    }

    // Retrieve the fourth image path
    public static String getForthImagePath(Context context) {
        return getImagePath(context, KEY_FORTH_IMAGE);
    }


    // Set the user visit count to a specific value
    public static void setUserVisitCount(Context context, int count) {
        if (context != null) {
            SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            if (editor != null) {
                // Limit the count to 4 (if needed)
                int visitCount = (count <= 3) ? count : 3;
                editor.putInt(KEY_USER_VISIT_COUNT, visitCount);
                editor.apply();
            } else {
                Log.e(TAG, "SharedPreferences.Editor is null. Cannot save preference.");
            }
        } else {
            Log.e(TAG, "Context is null. Cannot save shared preference.");
        }
    }

    // Increment and retrieve the user visit count (up to 4 visits)
    public static int incrementAndGetUserVisitCount(Context context) {
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            if (prefs != null) {
                int count = prefs.getInt(KEY_USER_VISIT_COUNT, 0);
                Log.d("UserUploadProcess", "incrementAndGetUserVisitCount  1: "+count);
                count = (count <= 3) ? count+1 : 3; // Limit the count to 4
                Log.d("UserUploadProcess", "incrementAndGetUserVisitCount    2: "+count);
                prefs.edit().putInt(KEY_USER_VISIT_COUNT, count).apply();
                return count;
            } else {
                Log.e(TAG, "SharedPreferences is null. Cannot retrieve visit count.");
                return 0;
            }
        } else {
            Log.e(TAG, "Context is null. Cannot retrieve visit count.");
            return 0;
        }
    }

    // Check if the user is coming for the first, second, third, or fourth time
    public static int getUserVisitSession(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (prefs != null) {
            int visitCount = prefs.getInt(KEY_USER_VISIT_COUNT, 0);
            return visitCount; // 0, 1, 2, 3, or 4
        } else {
            Log.e(TAG, "SharedPreferences is null. Cannot determine session.");
            return 0;
        }
    }

    // Generic method to save image path
    private static void saveImagePath(Context context, String key, String value) {
        if (context != null) {
            SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
            if (editor != null) {
                editor.putString(key, value);
                editor.apply();
            } else {
                Log.e(TAG, "SharedPreferences.Editor is null. Cannot save preference.");
            }
        } else {
            Log.e(TAG, "Context is null. Cannot save shared preference.");
        }
    }

    // Generic method to retrieve image path
    private static String getImagePath(Context context, String key) {
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            if (prefs != null) {
                return prefs.getString(key, null);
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
