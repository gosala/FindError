package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSelectedStyle {
    private static final String PREF_NAME = "USERS_ELECTED_STYLE";
    private static final String KEY_SHARE_PREF = "STYLE_NAME";

    public static void saveSharePreference(Context context, String stylename) {
        if (context == null) {

            return;
        }
        SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit();
        if (editor != null) {
            editor.putString(KEY_SHARE_PREF, stylename);
            editor.apply();

        } else {

        }
    }

    public static String getSharePreference(Context context) {
        if (context == null) {

            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (prefs != null) {
            String styleName = prefs.getString(KEY_SHARE_PREF, "");

            return styleName;
        } else {

            return null;
        }
    }
}
