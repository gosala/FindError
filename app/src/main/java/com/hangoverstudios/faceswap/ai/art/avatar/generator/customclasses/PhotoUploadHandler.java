package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

public class PhotoUploadHandler {

    private static final String PREFS_NAME = "photo_upload_prefs_cs";
    private static final String KEY_PHOTO_UPLOADED = "is_photo_uploaded_cs";
    public static String TAG = "PhotoUploadHandler";

    private static PhotoUploadHandler instance;
    private SharedPreferences sharedPreferences;
    private Context context;


    private PhotoUploadHandler(Context context) {
        if (context == null) {
            Log.d(TAG, "PhotoUploadHandler: context is null");
        }
        this.context = context;
        if (context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) == null) {
            Log.d(TAG, "check the sh prefrace context");
        }
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);


    }


    public static synchronized PhotoUploadHandler getInstance(Context context) {
        if (context == null) {
            Log.d(TAG, "Context cannot be null");
        }
        if (instance == null) {
            if (context != null) {
                instance = new PhotoUploadHandler(context.getApplicationContext());
            }
        }

        return instance;
    }

    // Getter to check if the photo is uploaded
    public boolean isPhotoUploaded() {

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                if (CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple")){
                    try {
                        if (sharedPreferences != null) {
                            Log.d("UserUploadProcess", "isPhotoUploaded: " + sharedPreferences.getBoolean(KEY_PHOTO_UPLOADED, false));
                            return sharedPreferences.getBoolean(KEY_PHOTO_UPLOADED, true); // default is false if not set
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return false; // return false if there was any issue
                }else{
                    return true;
                }
            }else{
                return true;
            }
        }else{
            return true;
        }


    }


    public void setPhotoUploaded(Context context, boolean isUploaded) {
        if (context == null) {
            Log.d(TAG, "Context cannot be null");
        }
        try {

            if (sharedPreferences != null) {
                if (uploadPhotoOnce(context)) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean(KEY_PHOTO_UPLOADED, isUploaded);
                    editor.apply();
                } else {
                    Log.d("UserUploadProcess", "2nd time onwords false: " + sharedPreferences.getBoolean(KEY_PHOTO_UPLOADED, false));
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean(KEY_PHOTO_UPLOADED, false);
                    editor.apply();
                }

            }
        } catch (Exception e) {
            // Catch any exceptions and log the error to prevent crashes
            e.printStackTrace();
        }
    }


    public boolean uploadPhotoOnce(Context context) {
        if (context == null) {
            Log.d(TAG, "Context cannot be null");

        }

        if (context != null && context.getSharedPreferences("UPLOADIMAGEATONCEONLY", Context.MODE_PRIVATE) != null) {
            SharedPreferences preferences = context.getSharedPreferences("UPLOADIMAGEATONCEONLY", Context.MODE_PRIVATE);
            if (preferences == null) {
                Log.d(TAG, "SharedPreferences is not properly initialized");

            }

            boolean isFirstTime = false;
            if (preferences != null) {
                isFirstTime = preferences.getBoolean("uploadedPhotoFristTimeFromPhotoUploadHandler", false);
            }
            SharedPreferences.Editor editor = null;
            if (preferences != null) {
                editor = preferences.edit();
            }

            if (!isFirstTime) {
                if (editor != null) {
                    editor.putBoolean("uploadedPhotoFristTimeFromPhotoUploadHandler", true);
                    editor.apply();

                }
                return true;
            } else {
                editor.putBoolean("uploadedPhotoFristTimeFromPhotoUploadHandler", false);
                editor.apply();
                return false;
            }
        }else{
            return false;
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


