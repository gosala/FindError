package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class SaveAndShareRuntimeAsyncTask {

    private static SaveAndShareRuntimeAsyncTask instance;

    private SaveAndShareRuntimeAsyncTask() {
    }

    public static synchronized SaveAndShareRuntimeAsyncTask getInstance() {
        if (instance == null) {
            instance = new SaveAndShareRuntimeAsyncTask();
        }
        return instance;
    }

    public void saveAndShareBitmap(final Context context, final boolean isProOrWatched, final Bitmap bitmap, final String typeOfCategoty, final String checkIntentFrom, final String message) {
        new BitmapSaveTask(context, isProOrWatched, bitmap, typeOfCategoty, checkIntentFrom, message).execute();
    }

    public void saveAndShareBitmap(final Context context, final boolean isProOrWatched, final Uri videoUri, final String typeOfCategoty, final String checkIntentFrom, final String message) {
        new BitmapSaveTask(context, isProOrWatched, videoUri, typeOfCategoty, checkIntentFrom, message).execute();
    }

    private void shareImageToInstagram(Context context, String message, Uri imageUri) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.setPackage("com.instagram.android"); // Specify Instagram package
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Check if Instagram is installed
            if (shareIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(shareIntent);
            } else {
                Toast.makeText(context, "Instagram app is not installed.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("ShareError", "Error sharing image to Instagram: " + e.getMessage());
            Toast.makeText(context, "Sharing to Instagram failed, please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareImageToFacebook(Context context, String message, Uri imageUri) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.setPackage("com.facebook.katana"); // Specify Facebook package
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Check if Facebook is installed
            if (shareIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(shareIntent);
            } else {
                Toast.makeText(context, "Facebook app is not installed.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("ShareError", "Error sharing image to Facebook: " + e.getMessage());
            Toast.makeText(context, "Sharing to Facebook failed, please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareImageGeneric(Context context, String message, Uri imageUri) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Share via"));
        } catch (Exception e) {
            Log.e("ShareError", "Error sharing image: " + e.getMessage());
            Toast.makeText(context, "Sharing failed, please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private class BitmapSaveTask extends AsyncTask<Void, Void, Uri> {

        private final Context context;
        private final String checkIntentFrom;
        private final String message;
        private final String typeOfCategoty;
        private final boolean isProOrWatched;
        private Bitmap bitmap;
        private Uri videoUri;

        public BitmapSaveTask(Context context, boolean isProOrWatched, Bitmap bitmap, String typeOfCategoty, String checkIntentFrom, String message) {
            this.context = context;
            this.bitmap = bitmap;
            this.checkIntentFrom = checkIntentFrom;
            this.isProOrWatched = isProOrWatched;
            this.message = message;
            this.typeOfCategoty = typeOfCategoty;
        }

        public BitmapSaveTask(Context context, boolean isProOrWatched, Uri videoUri, String typeOfCategoty, String checkIntentFrom, String message) {
            this.context = context;
            this.videoUri = videoUri;
            this.checkIntentFrom = checkIntentFrom;
            this.isProOrWatched = isProOrWatched;
            this.message = message;
            this.typeOfCategoty = typeOfCategoty;
        }

        @Override
        protected Uri doInBackground(Void... voids) {
            if (typeOfCategoty.equals("videoswap")) {
                return videoUri;
            } else {
                File directory = new File(context.getFilesDir(), "internal_sharing_image");
                if (!directory.exists() && !directory.mkdirs()) {
                    Log.e("BitmapSaveTask", "Failed to create directory");
                    return null;
                }

                File imageFile = new File(directory, "FSM_" + System.currentTimeMillis() + ".jpg");

                try {
                    Bitmap resultBitmap = bitmap;

                    if (!isProOrWatched) {
                        Bitmap watermark = BitmapFactory.decodeResource(context.getResources(), R.drawable.watermark);
                        int watermarkWidth = 200;
                        int watermarkHeight = 105;

                        Bitmap scaledWatermark = Bitmap.createScaledBitmap(watermark, watermarkWidth, watermarkHeight, false);
                        resultBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig());

                        Canvas canvas = new Canvas(resultBitmap);
                        Paint paint = new Paint();

                        canvas.drawBitmap(bitmap, 0, 0, paint);

                        int left = bitmap.getWidth() - scaledWatermark.getWidth() - 10; // 10px margin
                        int top = bitmap.getHeight() - scaledWatermark.getHeight() - 10; // 10px margin
                        canvas.drawBitmap(scaledWatermark, left, top, paint);
                    }

                    try (FileOutputStream out = new FileOutputStream(imageFile)) {
                        resultBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                        out.flush();

                        // Notify media scanner
                        MediaScannerConnection.scanFile(context, new String[]{imageFile.getAbsolutePath()}, null, null);
                        return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", imageFile);
                    }
                } catch (IOException e) {
                    Log.e("BitmapSaveTask", "Error saving bitmap: " + e.getMessage());
                    return null;
                }
            }
        }

        @Override
        protected void onPostExecute(Uri savedImageUri) {
            if (savedImageUri != null) {
                new Handler().postDelayed(() -> {
                    if ("whatsapp-wb".equals(checkIntentFrom)) {
                        shareImageToWhatsApp(context, message, savedImageUri);
                    } else if ("instagram".equals(checkIntentFrom)) {
                        shareImageToInstagram(context, message, savedImageUri);
                    } else if ("facebook".equals(checkIntentFrom)) {
                        shareImageToFacebook(context, message, savedImageUri);
                    } else{
                        shareImageGeneric(context, message, savedImageUri);
                    }
                }, 500);
            } else {
                Toast.makeText(context, "Failed to save image. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }

        private void shareImageToWhatsApp(Context context, String message, Uri imageUri) {
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("image/*");
                shareIntent.putExtra(Intent.EXTRA_TEXT, message);
                shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setPackage("com.whatsapp"); // WhatsApp package name

                // Check if WhatsApp is installed
                if (shareIntent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(shareIntent);
                } else {
                    Toast.makeText(context, "WhatsApp is not installed.", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("ShareError", "Error sharing image to WhatsApp: " + e.getMessage());
                Toast.makeText(context, "Sharing failed, please try again.", Toast.LENGTH_SHORT).show();
            }
        }

    }

}
