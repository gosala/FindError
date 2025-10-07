package com.hangoverstudios.faceswap.ai.art.avatar.generator.language;

import android.content.Context;
import android.os.Build;

import java.util.Locale;

public class DeviceLanguageHelper {

    public static String getDeviceLanguage(Context context) {
        Locale locale;

        // For API 24+ (Nougat and above), get the first locale from the LocaleList
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                locale = context.getResources().getConfiguration().getLocales().get(0);
        } else { // For older versions, directly use the locale
            locale = context.getResources().getConfiguration().locale;
        }

        // Return the device language code (e.g., "en", "hi", "fr")
        return locale.getLanguage();
    }

    public static String getDeviceLocale(Context context) {
        Locale locale;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            locale = context.getResources().getConfiguration().locale;
        }

        // Return the full locale (e.g., "en_US", "hi_IN", "fr_CA")
        return locale.toString();
    }
}
