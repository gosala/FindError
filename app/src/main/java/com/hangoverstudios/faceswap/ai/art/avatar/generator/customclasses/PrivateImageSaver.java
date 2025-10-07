package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.graphics.Bitmap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PrivateImageSaver {

    public static PrivateImageSaver privateImageSaver = new PrivateImageSaver();

    public PrivateImageSaver() {

    }

    public static PrivateImageSaver getInstance() {
        return privateImageSaver;
    }

    public File saveImageToInternalStorage(Context context, Bitmap bitmap, String imageName) {
        // Get the internal storage directory
        File directory = context.getFilesDir();

        // Create a file in the internal storage with the given name
        File file = new File(directory, imageName + ".png");
        FileOutputStream fos = null;

        try {
            // Open a FileOutputStream to write the bitmap data
            fos = new FileOutputStream(file);

            // Compress the bitmap into PNG format and write to the output stream
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);

            // Flush the output stream
            fos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            // Ensure the output stream is closed to avoid memory leaks
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        // Return the File object pointing to the saved image
        return file;
    }

}
