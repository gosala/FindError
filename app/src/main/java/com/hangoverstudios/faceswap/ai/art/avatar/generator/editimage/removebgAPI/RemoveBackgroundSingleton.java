package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.removebgAPI;

import android.content.Context;
import android.os.AsyncTask;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RemoveBackgroundSingleton {

    private static final String TAG = "RemoveBackgroundSingleton";
    private static String API_URL = null;

    private static RemoveBackgroundSingleton instance;
    private final OkHttpClient client;

    private RemoveBackgroundSingleton() {
        client = new OkHttpClient();
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getRemoveBGAPIUrl() != null) {
            API_URL = RemoteValues.getRemoteValues().getRemoveBGAPIUrl();
        }
    }

    public static synchronized RemoveBackgroundSingleton getInstance() {
        if (instance == null) {
            instance = new RemoveBackgroundSingleton();
        }
        return instance;
    }


    public void uploadImage(Context context, String fcmToken, String appCheckToken, File imageFile, Callback callback) {
        new UploadImageTask(fcmToken, appCheckToken, imageFile, callback).execute();
    }

    public interface Callback {
        void onResponse(String response);

        void onFailure(Exception e);
    }

    private static class UploadImageTask extends AsyncTask<Void, Void, String> {
        private final String fcmToken;
        private final String appCheckToken;
        private final File imageFile;
        private final Callback callback;
        private Exception error;

        protected UploadImageTask(String fcmToken, String appCheckToken, File imageFile, Callback callback) {
            this.fcmToken = fcmToken;
            this.appCheckToken = appCheckToken;
            this.imageFile = imageFile;
            this.callback = callback;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {

                if ((API_URL != null) && ((API_URL.contains("https")) || (API_URL.contains("http")))) {
                    if (fcmToken != null && appCheckToken != null) {
                        RequestBody imageBody = RequestBody.create(imageFile, MediaType.parse("image/jpeg"));

                        MultipartBody requestBody = new MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("sourceImage", imageFile.getName(), imageBody)
                                .build();


                        Request request = new Request.Builder()
                                .url(API_URL)
                                .addHeader("accept", "application/json")
                                .addHeader("fcmtoken", fcmToken)
                                .addHeader("x-firebase-appcheck", appCheckToken)
                                .addHeader("Content-Type", "multipart/form-data")
                                .post(requestBody)
                                .build();


                        OkHttpClient client = new OkHttpClient.Builder()
                                .connectTimeout(30, TimeUnit.SECONDS)
                                .readTimeout(30, TimeUnit.SECONDS)
                                .build();
                        Response response = client.newCall(request).execute();

                        if (response.isSuccessful()) {
                            if (response.body() != null) {
                                return response.body().string();
                            } else {
                                error = new Exception("response.body is nulll " + response.code());
                                return null;
                            }
                        } else {
                            error = new Exception("Request failed with code " + response.code());
                            return null;
                        }
                    } else {
                        return "FCM OR APP CHECK IS NULL CHECK REMOTE CONFIG OR LOCAL CONFIG";
                    }
                } else {
                    return "API IS NULL OR ISSUE WITH API";
                }
            } catch (IOException e) {
                error = e;
                return null;
            }
        }

        @Override
        protected void onPostExecute(String response) {
            if (error != null) {
                callback.onFailure(error);
            } else {
                callback.onResponse(response);
            }
        }
    }
}
