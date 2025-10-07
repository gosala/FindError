package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;


import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.Log;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity.EditImageActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageBitmapLoaderTask extends AsyncTask<String, Void, Bitmap> {


    private final Context context;

    public ImageBitmapLoaderTask(Context context) {
        this.context = context;
    }

    @Override
    protected Bitmap doInBackground(String... urls) {
        String imageUrl = urls[0];
        Bitmap bitmap = null;
        try {
            // Create a URL object from the string URL
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();

            // Get the input stream and decode it into a Bitmap
            InputStream inputStream = connection.getInputStream();
            bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            Log.d("SuccessListener", "dede ");

        } catch (Exception e) {
            Log.d("SuccessListener", "error " + e.getMessage());

            e.printStackTrace();
        }
        return bitmap;
    }

    @Override
    protected void onPostExecute(Bitmap result) {
        if (result != null) {
            // Set the bitmap to the ImageView
            Log.d("SuccessListener", "cde");
            if (context != null && context instanceof EditImageActivity) {
                ((EditImageActivity) context).setOutputImage(result);
                ((EditImageActivity) context).hideOrignalImage();
                ((EditImageActivity) context).setButtonTint();
                Log.d("SuccessListener", "onPostExecute: bitmap seted");
            } else {
                Log.d("SuccessListener", "onPostExecute: context null ");
            }
        }
    }
}
