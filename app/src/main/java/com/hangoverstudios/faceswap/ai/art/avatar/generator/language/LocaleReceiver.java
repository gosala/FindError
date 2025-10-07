package com.hangoverstudios.faceswap.ai.art.avatar.generator.language;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Locale;

public class LocaleReceiver extends BroadcastReceiver {

    private static final String TAG = "LocaleReceiver";
    private static final String SHARED_PREF_NAME = "my_shared_pref"; // Replace with your constant

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && Intent.ACTION_LOCALE_CHANGED.equals(intent.getAction())) {
            Log.v(TAG, "Received ACTION_LOCALE_CHANGED");

            if (context == null) {
                Log.e(TAG, "Context is null, aborting operation.");
                return;
            }

            Locale newLocale = null;
            if (context.getResources() != null && context.getResources().getConfiguration() != null) {
                newLocale = context.getResources().getConfiguration().getLocales().get(0);
            }

            if (newLocale == null) {
                Log.e(TAG, "New locale is null, unable to process.");
                return;
            }

            String languageCode = newLocale.getLanguage();
            if (languageCode == null || languageCode.isEmpty()) {
                Log.e(TAG, "Language code is null or empty, aborting.");
                return;
            }

            if (context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE) != null) {
                SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
                if (sharedPreferences == null) {
                    Log.e(TAG, "SharedPreferences is null, unable to retrieve data.");
                    return;
                }

                boolean isLanguageChanged = sharedPreferences.getBoolean("chosen_language_changed", false);

                if (!isLanguageChanged) {
                    String deviceLanguage = DeviceLanguageHelper.getDeviceLanguage(context);
                    if (deviceLanguage != null && !deviceLanguage.isEmpty()) {
                        LocaleHelper.saveLanguage(context, languageCode);
                        Log.v(TAG, "Language successfully saved: " + languageCode);
                    } else {
                        Log.e(TAG, "Device language is null or empty, unable to save language.");
                    }
                } else {
                    Log.v(TAG, "Language has already been changed by the user, no action needed.");
                }
            } else {
                Log.v(TAG, "sh context issue.");
            }
        } else {
            Log.e(TAG, "Invalid intent or action, ignoring broadcast.");
        }
    }
}
