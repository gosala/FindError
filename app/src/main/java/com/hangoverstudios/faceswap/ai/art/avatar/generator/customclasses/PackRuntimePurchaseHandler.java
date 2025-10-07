package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class PackRuntimePurchaseHandler {

    private static final String PREFS_NAME = "pack_purchase_runtime_manegement";
    private static final String KEY_PHOTO_UPLOADED = "is_pack_purchase_runtime_manegement";
    public static String TAG = "PhotoUploadHandler";

    private static PackRuntimePurchaseHandler instance;
    private SharedPreferences sharedPreferences;
    private Context context;


    private PackRuntimePurchaseHandler(Context context) {
        if (context == null) {
            Log.d(TAG, "PhotoUploadHandler: context is null");
        }
        this.context = context;
        if (context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) == null) {
            Log.d(TAG, "check the sh prefrace context");
        }
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);


    }


    public static synchronized PackRuntimePurchaseHandler getInstance(Context context) {
        if (context == null) {
            Log.d(TAG, "Context cannot be null");
        }
        if (instance == null) {
            if (context != null) {
                instance = new PackRuntimePurchaseHandler(context.getApplicationContext());
            }
        }

        return instance;
    }

    // Getter to check if the photo is uploaded
    public boolean isPackRuntimePurchased() {
        try {
            if (sharedPreferences != null) {
                Log.d("UserUploadProcess", "isPhotoUploaded: " + sharedPreferences.getBoolean(KEY_PHOTO_UPLOADED, false));
                return sharedPreferences.getBoolean(KEY_PHOTO_UPLOADED, false); // default is false if not set
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; // return false if there was any issue
    }


    public void setPackRuntimePurchased(Context context, boolean isUploaded) {
        if (context == null) {
            Log.d(TAG, "Context cannot be null");
        }
        try {

            if (sharedPreferences != null) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(KEY_PHOTO_UPLOADED, isUploaded);
                editor.apply();
            }
        } catch (Exception e) {
            // Catch any exceptions and log the error to prevent crashes
            e.printStackTrace();
        }
    }

    // Check if the photo upload status is valid and the key exists in SharedPreferences
    public boolean isValid() {
        try {
            if (sharedPreferences != null) {
                return sharedPreferences.contains(KEY_PHOTO_UPLOADED); // checks if the key exists
            }
        } catch (Exception e) {
            // Catch any exceptions and log the error to prevent crashes
            e.printStackTrace();
        }
        return false; // return false if there was an issue
    }


}


