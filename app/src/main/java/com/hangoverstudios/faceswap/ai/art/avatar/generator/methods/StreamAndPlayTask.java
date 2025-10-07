package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StreamAndPlayTask extends AsyncTask<String, Void, File> {

    private static File lastPlayedVideoCacheFile = null; // Add this
    private Context mContext;
    private VideoView videoView;
    private LinearLayout cardView;
    private File tempFile;

    public StreamAndPlayTask() {
    }

    public StreamAndPlayTask(Context context, VideoView videoView, LinearLayout cardView) {
        this.mContext = context;
        this.videoView = videoView;
        this.cardView = cardView;
    }

    public static File getLastPlayedVideoCacheFile() {
        return lastPlayedVideoCacheFile;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        Log.d("StreamAndPlayTask", "Starting video download...");
        cardView.setClickable(false);
        cardView.setForeground(new android.graphics.drawable.ColorDrawable(
                ContextCompat.getColor(mContext, R.color.shade)
        ));
    }

    @Override
    protected File doInBackground(String... strings) {
        String videoUrl = strings[0];
        Log.d("StreamAndPlayTask", "Video URL: " + videoUrl);

        try {
            URL url = new URL(videoUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.connect();

            InputStream inputStream = connection.getInputStream();
            tempFile = File.createTempFile("temp_video", ".mp4", mContext.getCacheDir());
            FileOutputStream outputStream = new FileOutputStream(tempFile);

            byte[] buffer = new byte[8192];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();
            lastPlayedVideoCacheFile = tempFile;
            Log.d("StreamAndPlayTask", "Video downloaded to: " + tempFile.getAbsolutePath());
            return tempFile;

        } catch (Exception e) {
            Log.e("StreamAndPlayTask", "Error downloading video", e);
            return null;
        }
    }

    @Override
    protected void onPostExecute(File file) {
        super.onPostExecute(file);
        cardView.setForeground(null);
        cardView.setClickable(true);

        if (file != null && file.exists()) {
            try {
                Uri uri = FileProvider.getUriForFile(mContext,
                        mContext.getPackageName() + ".fileprovider", file);
                Log.d("StreamAndPlayTask", "Playing video from URI: " + uri.toString());
                playVideo(uri);
            } catch (Exception e) {
                Log.e("StreamAndPlayTask", "Error preparing video URI", e);
            }
        } else {
        }
    }

    private void playVideo(Uri videoUri) {
        try {
            videoView.setVisibility(View.VISIBLE);
            videoView.setVideoURI(videoUri);

            MediaController mediaController = new MediaController(mContext);
            mediaController.setAnchorView(videoView);
            videoView.setMediaController(null);
            videoView.requestFocus();

            // Grant URI permission to the video view to access the file
            mContext.grantUriPermission(mContext.getPackageName(), videoUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

            videoView.setOnPreparedListener(mp -> {
                Log.d("StreamAndPlayTask", "Video is prepared.");
                mp.setLooping(true); // Optional: loop video
                videoView.start();
            });

            videoView.setOnErrorListener((mp, what, extra) -> {
                Log.e("StreamAndPlayTask", "Error playing video: what=" + what + ", extra=" + extra);
                return true;
            });

            videoView.setOnCompletionListener(mp -> {
                Log.d("StreamAndPlayTask", "Video playback completed.");
            });

        } catch (Exception e) {
            Log.e("StreamAndPlayTask", "Error in playVideo()", e);
        }
    }


    public void saveToGallery(Context context) {
        if (tempFile == null || !tempFile.exists()) {
            return;
        }

        try {
            String fileName = "video_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".mp4";

            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/FSVideos");

            Uri videoUri = mContext.getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            Log.d("StreamAndPlayTask", "Saving to URI: " + videoUri);

            if (videoUri != null) {
                try (
                        OutputStream out = mContext.getContentResolver().openOutputStream(videoUri);
                        FileInputStream in = new FileInputStream(tempFile)
                ) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                    }

                    out.flush();

                    Intent intent = new Intent(context, Save.class);
                    intent.putExtra("from", "Result");
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    context.startActivity(intent);
                    if (context instanceof Activity) {
                        ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        ((Activity) context).finish();
                    }

                    boolean deleted = tempFile.delete();
                    Log.d("StreamAndPlayTask", "Temp file deleted: " + deleted);
                }
            } else {
            }

        } catch (Exception e) {
            Log.e("StreamAndPlayTask", "Error saving to gallery", e);
        }
    }

    public File getTempFile() {
        return tempFile;
    }
}
