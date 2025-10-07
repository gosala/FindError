package com.hangoverstudios.faceswap.ai.art.avatar.generator.data;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;

public class PhotoData {

    private static final String PHOTO_PREFERENCE_NAME = "temp_data_photo";
    private static final String PHOTO_KEY = "IMAGE_URI_PATH_PHOTO";
    private final Context context;

    public PhotoData(Context context) {
        this.context = context;
    }

    public void saveUriPath(String selectedImageUriPath) {
        if (context != null && context instanceof Activity) {
            if (context.getSharedPreferences(PHOTO_PREFERENCE_NAME, Context.MODE_PRIVATE) != null) {
                SharedPreferences savePhotoData = context.getSharedPreferences(PHOTO_PREFERENCE_NAME, Context.MODE_PRIVATE);
                SharedPreferences.Editor prefEditor = savePhotoData.edit();
                prefEditor.putString(PHOTO_KEY, selectedImageUriPath);
                prefEditor.apply();
            }
        }
    }

    public String getUriPath() {
        if (context != null && context instanceof Activity) {
            if (context.getSharedPreferences(PHOTO_PREFERENCE_NAME, Context.MODE_PRIVATE) != null) {
                SharedPreferences getSelectedImageUriPath = context.getSharedPreferences(PHOTO_PREFERENCE_NAME, Context.MODE_PRIVATE);
                return getSelectedImageUriPath.getString(PHOTO_KEY, null);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public Uri getFileProviderUri() {
        String path = getUriPath();
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                return FileProvider.getUriForFile(context,
                        context.getPackageName() + ".fileprovider",
                        file);
            }
        }
        return null;
    }

}
