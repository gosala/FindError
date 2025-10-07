package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

public class ImageMerger {

    // Function to merge two ImageViews into one Bitmap horizontally
    public static Bitmap mergeTwoImages(ImageView imageView1, ImageView imageView2) {
        Drawable drawable1 = imageView1.getDrawable();
        Drawable drawable2 = imageView2.getDrawable();

        Bitmap bitmap1 = null;
        Bitmap bitmap2 = null;

        if (drawable1 != null && drawable1 instanceof BitmapDrawable) {
            bitmap1 = ((BitmapDrawable) drawable1).getBitmap();
        }

        if (drawable2 != null && drawable2 instanceof BitmapDrawable) {
            bitmap2 = ((BitmapDrawable) drawable2).getBitmap();
        }

        if (bitmap1 == null && bitmap2 == null) {
            return null;
        }

        if (bitmap1 == null) {
            return bitmap2;
        }

        if (bitmap2 == null) {
            return bitmap1;
        }

        // Calculate the width and height for the new horizontally merged image
        int width = bitmap1.getWidth() + bitmap2.getWidth();  // Total width is sum of both widths
        int height = Math.max(bitmap1.getHeight(), bitmap2.getHeight());  // Height is the max of both heights

        // Create the merged bitmap with calculated dimensions
        Bitmap mergedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mergedBitmap);

        // Draw the first bitmap on the left
        canvas.drawBitmap(bitmap1, 0f, 0f, null);

        // Draw the second bitmap to the right of the first bitmap
        canvas.drawBitmap(bitmap2, bitmap1.getWidth(), 0f, null);

        return mergedBitmap;
    }
}
