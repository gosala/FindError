package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class
LogEventsCountManager {

    private static final String PREF_NAME = "LogEventsCountManager";
    private static final String KEY_SHARE_PREF = "LogEventsCountManagerKey";
    private static final String TAG = "LogEventsCountManager";

    // Default constructor
    public LogEventsCountManager() {
    }

    public static void saveUserLaunchCountPreference(Context context, int value) {
        if (context == null) {
            Log.e(TAG, "Context is null, cannot save user launch count.");
        } else {
            if (context.getSharedPreferences(PREF_NAME, MODE_PRIVATE) != null) {
                SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                if (sharedPreferences == null) {
                    Log.e(TAG, "SharedPreferences is null, cannot save user launch count.");
                } else {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    if (editor == null) {
                        Log.e(TAG, "SharedPreferences.Editor is null, cannot apply changes.");
                    } else {
                        editor.putInt(KEY_SHARE_PREF, value);
                        editor.apply();
                    }
                }
            } else {
                Log.e(TAG, "Context is null, cannot save user launch count.");
            }
        }
    }

    public static int getUserLaunchCountPreference(Context context) {
        if (context == null) {
            Log.e(TAG, "Context is null, returning default value 0.");
            return 0;
        } else {
            if (context.getSharedPreferences(PREF_NAME, MODE_PRIVATE) != null) {
                SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                if (prefs == null) {
                    Log.e(TAG, "SharedPreferences is null, returning default value 0.");
                    return 0;
                } else {
                    return prefs.getInt(KEY_SHARE_PREF, 0);
                }
            } else {
                return 0;
            }
        }
    }

    public static int getLaunchCountOnly(Context context) {
        if (context == null) {
            Log.e(TAG, "Context is null, returning default value 0.");
            return 0;
        } else {
            if (context.getSharedPreferences(PREF_NAME, MODE_PRIVATE) != null) {
                SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                if (prefs == null) {
                    Log.e(TAG, "SharedPreferences is null, returning default value 0.");
                    return 0;
                } else {
                    return getUserLaunchCountPreference(context);
                }
            } else {
                return 0;
            }
        }
    }
}
