package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DownloadTask extends AsyncTask<String, Void, String> {

    private final VideoView videoView;
    private final Context mContext;
    private final LinearLayout cardView;
    private String videoPath;


    public DownloadTask(Context mContext, VideoView videoView, String videoPath, LinearLayout cardView) {
        this.videoView = videoView;
        this.mContext = mContext;
        this.videoPath = videoPath;
        this.cardView = cardView;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        this.cardView.setClickable(false);
        this.cardView.setForeground(new ColorDrawable(ContextCompat.getColor(mContext, R.color.shade)));
    }

    @Override
    protected String doInBackground(String... params) {
        String videoUrl = params[0];

        try {
            URL url = new URL(videoUrl);
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.connect();

            InputStream inputStream = urlConnection.getInputStream();
            BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = sdf.format(new Date());

            String fileName = "video_" + timestamp + ".mp4";

            // Use MediaStore to save the file
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/FSVideos");

            Uri externalContentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            Uri videoUri = mContext.getContentResolver().insert(externalContentUri, values);

            if (videoUri != null) {
                String fileShareIssue = getFilePathFromUri(mContext, videoUri);
                if (fileShareIssue != null) {
                    Log.d("videoPath", "doInBackground: final " + fileShareIssue);
                    if (CommonMethods.getInstance() != null) {
                        Log.d("fileShareIssue", "playVideo: " + fileShareIssue);
                        CommonMethods.getInstance().setSavedVideoSwapPath(fileShareIssue);
                    }

                }
                try (OutputStream outputStream = mContext.getContentResolver().openOutputStream(videoUri)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = bufferedInputStream.read(buffer)) != -1) {
                        if (outputStream != null) {
                            outputStream.write(buffer, 0, len);
                        }
                    }
                    if (outputStream != null) {
                        outputStream.flush();
                    }
                    bufferedInputStream.close();
                    Log.d("videoPath", "doInBackground: " + videoUri);
                    return videoUri.toString();
                } catch (IOException e) {
                    e.printStackTrace();

                }
            } else {
                Log.d("videoPath", "doInBackground: " + videoUri);
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
        return null;
    }


    // Method to get file path from URI
    public String getFilePathFromUri(Context mContext, Uri uri) {
        if (mContext == null || uri == null) {
            Log.e("GetFilePath", "Invalid context or URI");
            return null;
        }

        String filePath = null;
        String[] projection = {MediaStore.MediaColumns.DATA}; // This column provides the file path

        Cursor cursor = null;
        try {
            cursor = mContext.getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA);
                filePath = cursor.getString(columnIndex);
                Log.d("GetFilePath", "File path: " + filePath);
            } else {
                Log.e("GetFilePath", "Cursor is null or failed to move to first");
            }
        } catch (Exception e) {
            Log.e("GetFilePath", "Exception occurred: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return filePath;
    }


    public void playVideo() {
        MediaController mediaController = new MediaController(mContext);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(null);
        videoView.setVideoPath(videoPath);


        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mediaPlayer) {
                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().isPremiumUser()) {
                        videoView.start();
                    }
                }
            }
        });
        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                videoView.seekTo(0);
                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().isPremiumUser()) {
                        videoView.start();
                    }
                }
            }
        });
        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mediaPlayer, int what, int extra) {

                return false;
            }
        });


    }


    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (result != null) {
            this.cardView.setForeground(null);
            this.cardView.setEnabled(true);
            this.cardView.setClickable(true);
            if (CommonMethods.getInstance() != null) {
                Log.d("fileShareIssue", "onPostExecute: video path saved::::::" + result);
            }
            // to identify the use trial is done
            if (mContext != null) {

                int visitCount = FreeVideoTrialCountManager.getVisitCount(mContext);
                visitCount++;
                FreeVideoTrialCountManager.setVisitCount(mContext, visitCount);
                Log.d("downloadAndShare", "visitCount::::::" + visitCount);
                if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                    if (visitCount >= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                        FreeVideoTrialBooleanManager.setTrialUsed(mContext, true);
                    }
                }
            }
            videoView.setVisibility(View.VISIBLE);
            videoPath = result;
            playVideo();
        } else {
//            Toast.makeText(mContext, "Failed to download video", Toast.LENGTH_SHORT).show();
        }
    }
}