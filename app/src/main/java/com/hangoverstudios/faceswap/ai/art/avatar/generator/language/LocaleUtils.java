package com.hangoverstudios.faceswap.ai.art.avatar.generator.language;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import java.util.Locale;

public class LocaleUtils {

    /**
     * Fetches a localized string from the given resource ID based on the specified locale code.
     *
     * @param context   The context to access resources.
     * @param localeCode The language code (e.g., "en", "hi").
     * @param resId     The resource ID of the string.
     * @return The localized string for the specified locale.
     */
    public static String getLocalizedString(Context context, String localeCode, int resId) {
        if (context == null || localeCode == null || localeCode.isEmpty()) {
            return "";  // Return empty string if context or localeCode is null or empty.
        }

        Configuration originalConfig = context.getResources().getConfiguration();

        if (originalConfig == null) {
            return "";  // Return empty string if configuration is null.
        }

        // Create new Locale based on the passed locale code
        Locale newLocale = new Locale(localeCode);
        Locale.setDefault(newLocale);  // Set default Locale to the newLocale.

        Configuration newConfig = new Configuration(originalConfig);

        // For devices running Android 7.0 (API 24) and above, use setLocale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            newConfig.setLocale(newLocale);
        } else {
            newConfig.locale = newLocale;  // For pre-Nougat devices.
        }

        // Create a new context with the updated configuration
        Context newContext = context.createConfigurationContext(newConfig);

        // Return the localized string from the new context
        try {
            return newContext.getResources().getString(resId);
        } catch (Exception e) {
            e.printStackTrace();
            return "";  // Return empty string in case of an error.
        }
    }
}
