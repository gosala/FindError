package com.hangoverstudios.faceswap.ai.art.avatar.generator.data;

import android.graphics.Bitmap;

public class ImageUtils {

    public static Bitmap cropImage(Bitmap originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // Calculate new dimensions for square crop
        int cropSize = Math.min(width, height);
        int x = 0;
        int y = 0; // Start from the top

        // Create a cropped bitmap from the original image
        Bitmap croppedBitmap = Bitmap.createBitmap(originalImage, x, y, cropSize, cropSize);

        return croppedBitmap;
    }

    public static Bitmap resizeBitmap(Bitmap originalBitmap, int newWidth, int newHeight) {
        return Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, false);
    }
}

