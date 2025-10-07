package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.google.firebase.analytics.FirebaseAnalytics;

public class MyFirebaseLogEvents {

    private static final String TAG = "MyFirebaseLogEvents";
    public static FirebaseAnalytics mFirebaseAnalytics;

    public MyFirebaseLogEvents() {

    }

    public static void logCustomEvent(Context context, String defaultEventName) {
        // Check if context is null
        if (context == null) {
            Log.e(TAG, "Context is null, cannot log event.");
        } else {
            // Check if defaultEventName is null or empty
            if (defaultEventName == null || defaultEventName.trim().isEmpty()) {
                Log.e(TAG, "Event name is null or empty, cannot log event.");
            } else {
                // Initialize FirebaseAnalytics instance
                if (mFirebaseAnalytics == null) {
                    mFirebaseAnalytics = FirebaseAnalytics.getInstance(context);
                }

                if (mFirebaseAnalytics == null) {
                    Log.e(TAG, "FirebaseAnalytics instance is null, cannot log event.");
                } else {
                    try {
                        // Log the event with Firebase
                        if (defaultEventName != null) {
                            Bundle params = new Bundle();
                            mFirebaseAnalytics.logEvent(defaultEventName, params);
                            Log.d("appendCode", "3: " + defaultEventName);
                        }

                        Log.d(TAG, "Logging event: " + defaultEventName);


                    } catch (Exception e) {
                        Log.e(TAG, "Error retrieving launch count: ", e);
                    }
                }
            }

        }


    }
}
