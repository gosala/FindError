package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.content.Context;
import android.content.SharedPreferences;

public class DailyLimitCountManeger {

    private static final String PREFS_NAME = "DailyLimitCountManegerOverallApp";
    private static final String VISIT_COUNT_KEY = "dailyLimitCountManegerOverall";

    public static void setVisitCount(Context context, int visitCount) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        if (context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(VISIT_COUNT_KEY, visitCount);
            editor.apply();
        }

    }

    public static int getVisitCount(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(VISIT_COUNT_KEY, 0);
    }
}
