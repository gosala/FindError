package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import static com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing.imageLoaded;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.MyFirebaseMessagingService;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiHandler {
    private static ApiHandler instance;
    public FirebaseAnalytics mFirebaseAnaytics;
    public Handler mHandler;
    public String fromFea;
    private String apiUrl = "";
    private Dialog notifyDialog;
    private Context getContext;


    private ApiHandler() {
        mHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized ApiHandler getInstance() {
        if (instance == null) {
            instance = new ApiHandler();
        }
        return instance;
    }

    public void makeRequest(String sourceImg, String targetImg, Context context) {
        if (sourceImg == null || targetImg == null || context == null) {
            return;
        }

        fromFea = "old";
        new ApiRequestTask(context).execute(sourceImg, targetImg);
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
        getContext = context;
    }

    public void makeRequest(String fromFeat, Context context) {
        fromFea = "baby";
        new ApiRequestTask(context).execute(CommonMethods.getInstance().getStoreFatherImage(), CommonMethods.getInstance().getStoreMotherImage());
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
        getContext = context;
    }


    public void handlePermissionGranted() {
        if (notifyDialog != null && notifyDialog.isShowing()) {
            notifyDialog.dismiss();
        }
        CommonMethods.getInstance().setResultscreenOpen(false);
        ((Processing) getContext).finish();
    }

    @SuppressLint("StaticFieldLeak")
    public class ApiRequestTask extends AsyncTask<String, Void, String> {
        Context mcontext;
        Dialog noServerDialog;
        String finalId;

        String queryParameter;
        String userType;


        public ApiRequestTask(Context mcontext) {
            this.mcontext = mcontext;
            if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null) {
                if (fromFea.equals("baby")) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setAiBabySwap(true);
                    }
                    if (RemoteValues.getRemoteValues().getFutureBabyMainUrl() != null) {
                        apiUrl = RemoteValues.getRemoteValues().getFutureBabyMainUrl();
                    }
                } else {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setAiBabySwap(false);
                    }
                    if (CommonMethods.getInstance().isVideoSwap()) {
                        if (RemoteValues.getRemoteValues().getVideoSwapNormalUserMainUrl() != null) {
                            apiUrl = RemoteValues.getRemoteValues().getVideoSwapNormalUserMainUrl();
                        }
                    } else {
                        if (RemoteValues.getRemoteValues().getFaceSwapMainUrl() != null) {
                            apiUrl = RemoteValues.getRemoteValues().getFaceSwapMainUrl();
                        }
                    }
                }
            }
        }


        @Override
        protected String doInBackground(String... params) {
            if ((apiUrl != null) && ((apiUrl.contains("https")) || (apiUrl.contains("http")))) {

                if (params == null || params.length < 2 || params[0] == null || params[1] == null) {
                    return null;
                }


                String targetImg = params[0];
                String sourceImg = params[1];



                File file = new File(sourceImg);
                File fileTar = new File(targetImg);


                OkHttpClient client = new OkHttpClient.Builder().connectTimeout(1, TimeUnit.MINUTES).readTimeout(1, TimeUnit.MINUTES).build();
                String originalFileName = targetImg;
                String fcmToken = "";
                String appCheck = "";


                queryParameter = "app_name=faceswapMagic";
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                    userType = "user_type=pro";
                } else {
                    userType = "user_type=free";
                }
                Log.d("UserTypeCheck", "User type is set to: " + userType);

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getFcmToken() != null) {
                    appCheck = CommonMethods.getInstance().getTokenGenerated();
                    fcmToken = CommonMethods.getInstance().getFcmToken();
                    if (originalFileName != null && file != null) {
                        RequestBody requestBody = null;

                        requestBody = new MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("sourceImage", file.getName(), RequestBody.create(MediaType.parse("image/jpeg"), file))
                                .build();


                        if (fcmToken != null && appCheck != null) {
                            try {
                                Request request = null;
                                if (fromFea.equals("baby")) {

                                    if (file != null && fileTar != null && file != null) {
                                        requestBody = new MultipartBody.Builder()
                                                .setType(MultipartBody.FORM)
                                                .addFormDataPart("moth_image", file.getName(), RequestBody.create(MediaType.parse("image/jpeg"), file))
                                                .addFormDataPart("fath_image", fileTar.getName(), RequestBody.create(MediaType.parse("image/jpeg"), file))
                                                .build();

                                        queryParameter = "baby_gender=" + CommonMethods.getInstance().getBabyGender() + "&baby_country=usa&similarity=f&app_name=faceswapMagic&mother_percent=50&father_percent=50";
                                        request = new Request.Builder()
                                                .url(apiUrl + "?" + queryParameter + "&" + userType)
                                                .post(requestBody)
                                                .addHeader("accept", "application/json")
                                                .addHeader("fcmtoken", fcmToken)
                                                .addHeader("X-Firebase-AppCheck", appCheck)
                                                .build();


                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setStoreMotherImage(null);
                                            CommonMethods.getInstance().setStoreFatherImage(null);
                                        }


                                        MyFirebaseLogEvents.logCustomEvent(mcontext, "baby_swap_requested");


                                    } else {
                                        return "file is null";
                                    }
                                } else {
                                    if (CommonMethods.getInstance().isVideoSwap()) {

                                        if (RemoteValues.getRemoteValues() != null) {
                                            if (RemoteValues.getRemoteValues().getTimeToWaitForAIVideo() != -1 && RemoteValues.getRemoteValues().getTimeToWaitForAIVideo() >= 0) {
                                                RemoteValues.getRemoteValues().setTimeToWait(RemoteValues.getRemoteValues().getTimeToWaitForAIVideo());
                                            }
                                        } else {
                                            Log.d("finalTimeCheckValue", "xxxxx11111: getting null ");
                                        }

                                        request = new Request.Builder()
                                                .url(apiUrl + originalFileName + "?" + queryParameter + "&" + userType)
                                                .post(requestBody)
                                                .addHeader("accept", "application/json")
                                                .addHeader("fcmtoken", fcmToken)
                                                .addHeader("X-Firebase-AppCheck", appCheck)
                                                .build();

                                        MyFirebaseLogEvents.logCustomEvent(mcontext, "video_swap_requested");
                                    } else {

                                        request = new Request.Builder()
                                                .url(apiUrl + originalFileName + "?" + queryParameter+ "&" + userType)
                                                .post(requestBody)
                                                .addHeader("accept", "application/json")
                                                .addHeader("fcmtoken", fcmToken)
                                                .addHeader("X-Firebase-AppCheck", appCheck)
                                                .build();

                                        MyFirebaseLogEvents.logCustomEvent(mcontext, "face_swap_requested");

                                    }
                                }

                                Log.d("requestedAPI", "doInBackground: " + request);


                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                                }

                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setFromResultUserCameBack(false);
                                    if (CommonMethods.getInstance().isVideoSwap()) {

                                    } else {
                                    }
                                }


                                Response response = client.newCall(request).execute();

                                if (response.isSuccessful()) {

                                    String resp = null;
                                    if (response.body() != null) {
                                        resp = response.body().string();
                                    } else {
                                        throw new IOException("response is not successful:::" + response);
                                    }
                                    JSONObject responseJson = null;
                                    if (resp != null) {
                                        responseJson = new JSONObject(resp);
                                    }

                                    String status = null;
                                    if (responseJson != null) {

                                        status = responseJson.getString("request_id");
                                        Log.d("requestedAPI", "responseJson: " + status);
                                        return status;
                                    } else {
                                        return null;
                                    }

                                } else {



                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                                    }




                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                                        if (CommonMethods.getInstance().isVideoSwap()) {

                                        } else {
                                        }
                                    }


                                    mHandler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    noServer();
                                                    Log.d("failedCase", "4: ");
                                                }
                                            });
                                        }
                                    });
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (IOException e) {
                                e.printStackTrace();
                            } catch (Exception e) {
                                e.printStackTrace();
                            } catch (Error e) {
                                e.printStackTrace();
                            }
                        }
                    } else {
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Log.d("response", "4: ");
                                        noServer();
                                    }
                                });
                            }
                        });
                    }

                } else {
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    noServer();
                                    Log.d("response", "3: ");
                                }
                            });
                        }
                    });
                }
            } else {
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                noServer();
                                Log.d("response", "2: ");
                            }
                        });
                    }
                });
            }
            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                Log.d("finalResultToCHeck", "2: " + result);
                finalId = result;
                if (CommonMethods.getInstance() != null) {
                    Log.d("finalVideoPlaying", "onPostExecute: ");
                    CommonMethods.getInstance().setVideoWithtTokenToPlay(finalId);
                }
                startNotificationTimerformove();
            } else {
                Log.d("finalResultToCHeck", "1: " + result);
                startNotificationTimer();
            }
        }

        private void startNotificationTimer() {
            if (RemoteValues.getRemoteValues() != null) {
                long delaySlash = RemoteValues.getRemoteValues().getTimeToWait();
                Log.d("finalResultToCHeck", "delaySlash: " + delaySlash);
                long delayValue = delaySlash * 1000;
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (CommonMethods.getInstance() != null) {
                            ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setFCMcome(false);
                                        CommonMethods.getInstance().setFCMnotCome(false);
                                        noServer();
                                        Log.d("response", "1: ");
                                    }
                                }
                            });
                        }
                    }
                }, delayValue);
            }
        }

        private void startNotificationTimerformove() {
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().isVideoSwap()) {
                    if (!CommonMethods.getInstance().isNotificationReceived()) {
                        if (RemoteValues.getRemoteValues() != null) {
                            if (RemoteValues.getRemoteValues().getTimeToWait() != -1) {
                                long internalDelay = RemoteValues.getRemoteValues().getTimeToWait();
                                long delayValue = internalDelay * 1000;
                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (mcontext != null && mcontext instanceof Activity) {
                                            mHandler.post(new Runnable() {
                                                @Override
                                                public void run() {
                                                    ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            notifyDialog();
                                                        }
                                                    });
                                                }
                                            });
                                        }
                                    }
                                }, delayValue);
                            } else {
                                Log.d("finalTimeCheckValue", "xxxxx11111: after delay it closed ");
                            }
                        }
                    }
                } else {
                    if (RemoteValues.getRemoteValues() != null) {
                        if (RemoteValues.getRemoteValues().getTimeToWait() != -1) {
                            long delaySlash = RemoteValues.getRemoteValues().getTimeToWait();
                            long delayValue = delaySlash * 1000;
                            mHandler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (CommonMethods.getInstance() != null) {
                                        if (!CommonMethods.getInstance().isNotificationReceived()) {
                                            if (mcontext instanceof Processing) {
                                                new ApiSecondRequestTask(finalId).execute();
                                            }
                                        } else {
                                            mHandler.post(new Runnable() {
                                                @Override
                                                public void run() {
                                                    ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            notifyDialog();
                                                        }
                                                    });
                                                }
                                            });
                                        }
                                    }
                                }
                            }, delayValue);
                        }
                    }
                }
            }

        }


        public void noServer() {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (mcontext instanceof Processing && !((Activity) mcontext).isFinishing()) {
                        noServerDialog = new Dialog(mcontext);
                        noServerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        noServerDialog.setContentView(R.layout.dialog_no_server);
                        Objects.requireNonNull(noServerDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        noServerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        noServerDialog.getWindow().setGravity(Gravity.CENTER);
                        noServerDialog.setCancelable(false);
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().hideSystemUIForDialog(noServerDialog);
                        }

                        MyFirebaseLogEvents.logCustomEvent(mcontext, "no_server_dialog_opened_processing");

                        if (noServerDialog != null && !noServerDialog.isShowing()) {
                            try {
                                if (noServerDialog != null && mcontext instanceof Activity) {
                                    Activity activity = (Activity) mcontext;
                                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                                        noServerDialog.show();
                                    }
                                }
                            } catch (WindowManager.BadTokenException e) {
                                e.printStackTrace();
                            }
                        }

                        assert noServerDialog != null;
                        final TextView cancel_dialog = noServerDialog.findViewById(R.id.cancel_warning_dialog);
                        cancel_dialog.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (noServerDialog != null && noServerDialog.isShowing()
                                        && mcontext instanceof Activity
                                        && !((Activity) mcontext).isFinishing()) {
                                    try {
                                        noServerDialog.dismiss();
                                    } catch (WindowManager.BadTokenException e) {
                                        e.printStackTrace();
                                    }
                                }

                                if (mcontext != null) {
                                    if (mcontext instanceof Processing) {
                                        ((Processing) mcontext).finish();
                                    }
                                }
                            }
                        });
                    }
                }
            });
        }

        public void notifyDialog() {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (mcontext != null && mcontext instanceof Activity && mcontext instanceof Processing) {
                        Processing processingActivity = (Processing) mcontext;
                        if (processingActivity != null && !processingActivity.isFinishing()) {
                            notifyDialog = new Dialog(mcontext);
                            notifyDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                            notifyDialog.setContentView(R.layout.dialog_wait_or_notify);
                            Objects.requireNonNull(notifyDialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            notifyDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            notifyDialog.getWindow().setGravity(Gravity.CENTER);
                            notifyDialog.setCancelable(false);

                            MyFirebaseLogEvents.logCustomEvent(mcontext, "notify_dialog_opened_processing");


                            final CardView wait_dialog = notifyDialog.findViewById(R.id.waitBtn);
                            final CardView notify_dialog = notifyDialog.findViewById(R.id.notifyBtn);

                            notify_dialog.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setStoreMotherImage(null);
                                        CommonMethods.getInstance().setStoreFatherImage(null);
                                    }
                                    if (ContextCompat.checkSelfPermission(processingActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        ActivityCompat.requestPermissions(processingActivity, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1000);
                                    } else {
                                        if (noServerDialog != null && !noServerDialog.isShowing() && notifyDialog != null && notifyDialog.isShowing()) {
                                            notifyDialog.dismiss();
                                        }
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setResultscreenOpen(false);
                                        }
                                        processingActivity.finish();
                                        processingActivity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                    }
                                }
                            });

                            wait_dialog.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if (notifyDialog != null && notifyDialog.isShowing()) {
                                        notifyDialog.dismiss();
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setStoreMotherImage(null);
                                            CommonMethods.getInstance().setStoreFatherImage(null);
                                        }
                                    }
                                }
                            });
                        }
                        if (notifyDialog != null && mcontext instanceof Activity) {
                            Activity activity = (Activity) mcontext;
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                notifyDialog.show();
                            }
                        }
                    }
                }
            });
        }


        class ApiSecondRequestTask extends AsyncTask<String, Void, Bitmap> {
            String id;

            public ApiSecondRequestTask(String id) {
                this.id = id;
            }

            @Override
            protected Bitmap doInBackground(String... params) {
                String tookenUrl = null;
                if (RemoteValues.getRemoteValues() != null) {
                    if ((RemoteValues.getRemoteValues().getFaceSwapTokenUrl() != null)) {
                        if (!RemoteValues.getRemoteValues().getFaceSwapTokenUrl().equals("")) {

                            tookenUrl = RemoteValues.getRemoteValues().getFaceSwapTokenUrl();
                            if (fromFea.equals("baby")) {
                                if (RemoteValues.getRemoteValues().getFutureBabyTokenUrl() != null) {
                                    tookenUrl = RemoteValues.getRemoteValues().getFutureBabyTokenUrl();
                                }
                                try {
                                    URL url = new URL(tookenUrl);
                                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                                    connection.setConnectTimeout(5000);
                                    int responseCode = connection.getResponseCode();
                                    if (responseCode == HttpURLConnection.HTTP_OK) {
                                        InputStream input = connection.getInputStream();
                                        return BitmapFactory.decodeStream(input);
                                    } else {
                                        mHandler.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        notifyDialog();
                                                    }
                                                });
                                            }
                                        });
                                    }
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            } else {

                                if ((tookenUrl != null) && ((tookenUrl.contains("https")) || (tookenUrl.contains("http")))) {
                                    String imageUrl = tookenUrl + id;
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setVideoWithtTokenToPlay(imageUrl);
                                    }
                                    try {
                                        URL url = new URL(imageUrl);
                                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                                        connection.setConnectTimeout(5000);
                                        int responseCode = connection.getResponseCode();
                                        if (responseCode == HttpURLConnection.HTTP_OK) {
                                            InputStream input = connection.getInputStream();
                                            return BitmapFactory.decodeStream(input);
                                        } else {
                                            mHandler.post(new Runnable() {
                                                @Override
                                                public void run() {
                                                    ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            notifyDialog();
                                                        }
                                                    });
                                                }
                                            });
                                        }
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                    }
                    return null;
                }
                return null;
            }

            @Override
            protected void onPostExecute(Bitmap s) {
                if (s != null) {
                    Intent intentFCM = new Intent(getContext, MyFirebaseMessagingService.class);
                    getContext.stopService(intentFCM);
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setResultBitmap(s);
                        imageLoaded((Activity) mcontext, s);

                    }
                } else {
                    ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            notifyDialog();
                        }
                    });
                }
            }

        }

    }

}
