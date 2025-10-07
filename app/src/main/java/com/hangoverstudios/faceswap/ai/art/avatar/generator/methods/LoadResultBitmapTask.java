package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act.NoServerFoundDialogFragment;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoadResultBitmapTask extends AsyncTask<Void, Void, Bitmap> {
    private static final String TAG = "LoadResultBitmapTask";
    private final String tokenUrl;
    private final ImageView imageView;
    private final int retryCount;
    private final Context context;
    private final LinearLayout saveImage;

    public LoadResultBitmapTask(Context context, String tokenUrl, ImageView imageView, LinearLayout saveImage, int retryCount) {
        if (context == null || tokenUrl == null || imageView == null) {
            throw new IllegalArgumentException("Context, URL, and ImageView must not be null");
        }
        Log.d(TAG, "Initializing task with URL: " + tokenUrl + ", Retry Count: " + retryCount);
        this.context = context.getApplicationContext(); // Use application context to avoid memory leaks
        this.tokenUrl = tokenUrl;
        this.imageView = imageView;
        this.retryCount = retryCount;
        this.saveImage = saveImage;
    }

    @Override
    protected Bitmap doInBackground(Void... voids) {
        Log.d(TAG, "Starting image download in background.");
        HttpURLConnection connection = null;
        try {
            saveImage.setClickable(false);
            saveImage.setBackground(new ColorDrawable(ContextCompat.getColor(context, R.color.shade)));
            URL url = new URL(tokenUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "Response Code: " + responseCode);

            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream input = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                Log.d(TAG, "Image downloaded successfully.");
                return bitmap;
            } else {
                Log.e(TAG, "Failed to download image. Response Code: " + responseCode);
            }
        } catch (IOException e) {
            Log.e(TAG, "Error occurred during image download: " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
                Log.d(TAG, "HTTP connection closed.");
            }
        }
        return null;
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onPostExecute(Bitmap bitmap) {
        if (bitmap != null) {
            Log.d(TAG, "Image successfully set to ImageView.");
            if (imageView != null) {
                imageView.setImageBitmap(bitmap);
                saveImage.setClickable(true);
                saveImage.setBackground(context.getDrawable(R.drawable.download_hd_gradient_background));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setResultBitmap(bitmap);
                    Log.d(TAG, "Bitmap passed to CommonMethods.");
                }
            }
        } else if (retryCount > 0) {
            Log.w(TAG, "Retrying image download. Remaining retries: " + retryCount);
            loadBitmapWithRetry(context, tokenUrl, imageView, saveImage, retryCount - 1);
        } else {
            Log.e(TAG, "All retries exhausted. Showing failure dialog.");
            showFailureDialog();
        }
    }

    private void loadBitmapWithRetry(Context context, String tokenUrl, ImageView imageView, LinearLayout saveImage, int retryCount) {
        Log.d(TAG, "Retrying with URL: " + tokenUrl + ", Retry Count: " + retryCount);
        new LoadResultBitmapTask(context, tokenUrl, imageView, saveImage, retryCount).execute();
    }

    private void showFailureDialog() {
        if (context != null && context instanceof AppCompatActivity) {
            AppCompatActivity activity = (AppCompatActivity) context;
            if (!activity.isFinishing()) {
                FragmentManager fragmentManager = activity.getSupportFragmentManager();
                NoServerFoundDialogFragment dialogFragment = NoServerFoundDialogFragment.newInstance();
                dialogFragment.show(fragmentManager, "NoServerFoundDialog");
            }
        } else {
            Log.e(TAG, "Context is not an instance of AppCompatActivity. Cannot show dialog.");
        }
    }

}
