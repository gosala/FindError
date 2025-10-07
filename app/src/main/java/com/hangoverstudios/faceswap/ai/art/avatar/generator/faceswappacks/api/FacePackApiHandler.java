package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.api;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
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
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackProcessingActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FacePackApiHandler {
    private static FacePackApiHandler instance;
    public FirebaseAnalytics mFirebaseAnaytics;
    public Handler mHandler;
    private String apiUrl = "";
    private Dialog notifyDialog;
    private Context getContext;
    private int freeCounForAfterPurchase;


    private FacePackApiHandler() {
        mHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized FacePackApiHandler getInstance() {
        if (instance == null) {
            instance = new FacePackApiHandler();
        }
        return instance;
    }

    public void makeRequest(String sourceImg, String targetImg, String gender, Context context) {
        new ApiRequestTask(context).execute(sourceImg, targetImg, gender);
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
        getContext = context;
        if (CommonMethods.getInstance() != null) {
            String freePackCountString = null;
            try {
                // Safely retrieve the string from CommonMethods
                CommonMethods commonMethods = CommonMethods.getInstance();
                freePackCountString = commonMethods.getFreePackCountUptoAfterPro();

                // Parse the string if it's not null
                if (freePackCountString != null) {
                    Log.d("facePackResp", "makeRequest: assign proper count");
                    // Check if the purchase is made and adjust the count accordingly
                    int freePackCount = Integer.parseInt(freePackCountString);
                    if (commonMethods.afterPurchaseMadeCall()) {
                        freeCounForAfterPurchase = freePackCount + 1; // Add 1 after purchase
                    } else {
                        freeCounForAfterPurchase = freePackCount; // Use the original count
                    }
                    Log.d("facePackResp", "Final count is: " + freeCounForAfterPurchase);
                } else {
                    // Handle the case where the free pack count string is null
                    Log.d("facePackResp", "makeRequest: freePackCountString is null");
                    freeCounForAfterPurchase = 1; // Default to 1
                }
            } catch (NumberFormatException e) {

                Log.d("facePackResp", "makeRequest:  met with an issue 111111111" + e.getMessage());

                // Log the exception and assign a fallback value
                e.printStackTrace();
                freeCounForAfterPurchase = 1; // Assign a default value on error
            }

        }

    }

    public void handlePermissionGranted() {
        if (notifyDialog != null && notifyDialog.isShowing() && notifyDialog.getWindow() != null) {
            try {
                notifyDialog.dismiss();
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setResultscreenOpen(false);
        }
    }

    @SuppressLint("StaticFieldLeak")
    public class ApiRequestTask extends AsyncTask<String, Void, String> {
        Context mcontext;
        Dialog noServerDialog;
        String finalId;

        String queryParameter;


        public ApiRequestTask(Context mcontext) {
            this.mcontext = mcontext;

            if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().getFaceSwapMainUrl() != null) {
                    apiUrl = RemoteValues.getRemoteValues().getFaceSwapMainUrl();
                }
            }
        }

        @Override
        protected String doInBackground(String... params) {

            if ((apiUrl != null) && ((apiUrl.contains("https")) || (apiUrl.contains("http")))) {
                String sourceImg = params[1];
                String targetImg = params[0];
                String gender = params[2];
                File file = new File(sourceImg);
                OkHttpClient client = new OkHttpClient.Builder().connectTimeout(1, TimeUnit.MINUTES).readTimeout(1, TimeUnit.MINUTES).build();
                String originalFileName = targetImg;
                String fcmToken = "";
                String appCheck = "";
                String freePackCountUpto = "";

                queryParameter = "app_name=faceswapMagic";


                if (CommonMethods.getInstance() != null
                        && CommonMethods.getInstance().getTokenGenerated() != null
                        && CommonMethods.getInstance().getFcmToken() != null
                        && CommonMethods.getInstance().getFreePackCountUpto() != null) {


                    freePackCountUpto = CommonMethods.getInstance().getFreePackCountUpto();
                    appCheck = CommonMethods.getInstance().getTokenGenerated();
                    fcmToken = CommonMethods.getInstance().getFcmToken();
                    if (originalFileName != null) {
                        RequestBody requestBody = new MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("sourceImage", file.getName(), RequestBody.create(MediaType.parse("image/jpeg"), file))
                                .build();
                        if (fcmToken != null && appCheck != null) {
                            try {
                                Request request = null;

                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().afterPurchaseMadeCall()) {
                                    request = new Request.Builder()
                                            .url(apiUrl + originalFileName + "_" + gender + "_" + freeCounForAfterPurchase + "_" + freePackCountUpto + "/null" + "?" + queryParameter)
                                            .post(requestBody)
                                            .addHeader("accept", "application/json")
                                            .addHeader("fcmtoken", fcmToken)
                                            .addHeader("X-Firebase-AppCheck", appCheck)
                                            .build();
                                    Log.d("facepackReq", "doInBackground: " + request);
                                } else {
                                    request = new Request.Builder()
                                            .url(apiUrl + originalFileName + "_" + gender + "_1_" + freePackCountUpto + "/null" + "?" + queryParameter)
                                            .post(requestBody)
                                            .addHeader("accept", "application/json")
                                            .addHeader("fcmtoken", fcmToken)
                                            .addHeader("X-Firebase-AppCheck", appCheck)
                                            .build();
                                }


                                Log.d("facePackResp", "request: " + request);

                                logCartoonEditLogEvents("facepack_requested");

                                Response response = client.newCall(request).execute();
                                if (response.isSuccessful()) {
                                    String resp = null;
                                    if (response.body() != null) {
                                        resp = response.body().string();
                                        Log.d("facePackResp", "doInBackground: " + resp);
                                    } else {
                                        throw new IOException("response is not successful:::" + response);
                                    }
                                    JSONObject responseJson = null;
                                    if (resp != null) {
                                        responseJson = new JSONObject(resp);
                                    }

                                    String request_id_packs_list = null;
                                    if (responseJson != null) {
                                        request_id_packs_list = responseJson.getString("request_id_packs_list");
                                        return request_id_packs_list;
                                    } else {
                                        return null;
                                    }

                                } else {

                                    //log fail event here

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
                                Log.d("facePackException", "JSONException: " + e.getMessage());
                                e.printStackTrace();
                            } catch (IOException e) {
                                Log.d("facePackException", "IOException: " + e.getMessage());
                                e.printStackTrace();
                            } catch (Exception e) {
                                Log.d("facePackException", "Exception: " + e.getMessage());
                                e.printStackTrace();
                            } catch (Error e) {
                                Log.d("facePackException", "Error: " + e.getMessage());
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
                finalId = result;
                Log.d("finalVideoPlaying", "onPostExecute: ");
                startNotificationTimerformove(result);
            } else {
                startNotificationTimer();
            }
        }

        private void startNotificationTimer() {
            if (RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().getTimeToWait() != -1) {
                    long delaySlash = RemoteValues.getRemoteValues().getTimeToWait();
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
                                        }
                                    }
                                });
                            }
                        }
                    }, delayValue);
                }
            }
        }


        private void startNotificationTimerformove(String finalId) {
            if (CommonMethods.getInstance() != null) {
                if (RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().getTimeToWaitForFacepack2ndReq() != -1) {
                        long timeToWaitPack = RemoteValues.getRemoteValues().getTimeToWaitForFacepack2ndReq();
                        long delayValue = timeToWaitPack * 1000;
                        mHandler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (CommonMethods.getInstance() != null) {
                                    if (!CommonMethods.getInstance().isNotificationReceived()) {
                                        if (mcontext instanceof FacePackProcessingActivity) {
                                            Log.d("2ndReq", "run: called 2nd req");
                                            whenNotificationNotRecived(finalId);
                                        }
                                    } else {
                                        mHandler.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                ((Activity) (mcontext)).runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        handlePermissionGranted();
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


        public void noServer() {
            mHandler.post(new Runnable() {
                @Override
                public void run() {

                    if (mcontext instanceof FacePackProcessingActivity && !((Activity) mcontext).isFinishing()) {
                        noServerDialog = new Dialog(mcontext);
                        noServerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        noServerDialog.setContentView(R.layout.dialog_no_server);
                        Objects.requireNonNull(noServerDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        noServerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        noServerDialog.getWindow().setGravity(Gravity.CENTER);
                        noServerDialog.setCancelable(false);
                        if (noServerDialog != null && !noServerDialog.isShowing()) {
                            try {
                                noServerDialog.show();
                            } catch (WindowManager.BadTokenException e) {
                                e.printStackTrace();
                            }
                        }
                        assert noServerDialog != null;
                        final TextView cancel_dialog = noServerDialog.findViewById(R.id.cancel_warning_dialog);
                        cancel_dialog.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (noServerDialog.isShowing() && noServerDialog != null) {
                                    try {
                                        noServerDialog.dismiss();
                                    } catch (WindowManager.BadTokenException e) {
                                        e.printStackTrace();
                                    }
                                }
                                if (mcontext != null) {
                                    if (mcontext instanceof FacePackProcessingActivity) {
                                        ((FacePackProcessingActivity) mcontext).finish();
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
                    if (mcontext instanceof FacePackProcessingActivity) {
                        FacePackProcessingActivity processingActivity = (FacePackProcessingActivity) mcontext;
                        if (processingActivity != null && !processingActivity.isFinishing()) {
                            notifyDialog = new Dialog(mcontext);
                            notifyDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                            notifyDialog.setContentView(R.layout.dialog_wait_or_notify);
                            Objects.requireNonNull(notifyDialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            notifyDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            notifyDialog.getWindow().setGravity(Gravity.CENTER);
                            notifyDialog.setCancelable(false);
                            if (notifyDialog != null && !notifyDialog.isShowing()) {
                                try {
                                    notifyDialog.show();
                                } catch (WindowManager.BadTokenException e) {
                                    e.printStackTrace();
                                }
                            }

                            assert notifyDialog != null;
                            final CardView wait_dialog = notifyDialog.findViewById(R.id.waitBtn);
                            final CardView notify_dialog = notifyDialog.findViewById(R.id.notifyBtn);

                            notify_dialog.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {

                                    if (ContextCompat.checkSelfPermission(processingActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        ActivityCompat.requestPermissions(processingActivity, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1000);
                                    } else {
                                        if (noServerDialog != null && !noServerDialog.isShowing() && notifyDialog != null && notifyDialog.isShowing()) {
                                            notifyDialog.dismiss();
                                        }
                                        CommonMethods.getInstance().setResultscreenOpen(false);
                                        processingActivity.finish();
                                    }
                                }
                            });

                            wait_dialog.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if (noServerDialog != null && !noServerDialog.isShowing() && notifyDialog != null && notifyDialog.isShowing()) {
                                        notifyDialog.dismiss();
                                    }
                                }
                            });
                        }
                    }
                }
            });
        }


        private void logCartoonEditLogEvents(String eventaName) {
            if (mFirebaseAnaytics != null) {
                Bundle eventParams = new Bundle();
                mFirebaseAnaytics.logEvent(eventaName, eventParams);
            }
        }

        private void whenNotificationNotRecived(String message) {
            RemoteValues remoteValues = RemoteValues.getRemoteValues();
            if (remoteValues != null && remoteValues.getFaceSwapTokenUrl() != null) {


                ArrayList<String> imageList = new ArrayList<>();
                String[] images = message.substring(message.indexOf("[") + 1, message.indexOf("]")).replace("'", "").split(", ");
                for (String image : images) {
                    imageList.add(remoteValues.getFaceSwapTokenUrl() + image);
                    Log.d("finalData", "onPostExecute: 2" + remoteValues.getFaceSwapTokenUrl() + image);
                }

                Log.d("finalData", "beforeAddingCount : " + imageList.size());
                String[] placeholderImages = new String[0];

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedGender() != null) {

                    if (CommonMethods.getInstance().getSelectedGender().equals("Male")) {

                        placeholderImages = new String[]{
                                "pack_dummy_m_1", "pack_dummy_m_2", "pack_dummy_m_3",
                                "pack_dummy_m_4", "pack_dummy_m_5", "pack_dummy_m_6",
                                "pack_dummy_m_7", "pack_dummy_m_8", "pack_dummy_m_9",
                                "pack_dummy_m_10", "pack_dummy_m_11", "pack_dummy_m_12",
                                "pack_dummy_m_13", "pack_dummy_m_14", "pack_dummy_m_15"
                        };

                    } else {

                        placeholderImages = new String[]{
                                "pack_dummy_w_1", "pack_dummy_w_2", "pack_dummy_w_3",
                                "pack_dummy_w_4", "pack_dummy_w_5", "pack_dummy_w_6",
                                "pack_dummy_w_7", "pack_dummy_w_8", "pack_dummy_w_9",
                                "pack_dummy_w_10", "pack_dummy_w_11", "pack_dummy_w_12",
                                "pack_dummy_w_13", "pack_dummy_w_14", "pack_dummy_w_15"
                        };

                    }

                }

                ArrayList<String> placeholderList = new ArrayList<>(Arrays.asList(placeholderImages));
                Collections.shuffle(placeholderList);
                placeholderList.toArray(placeholderImages);

                int packImageTotalCount = 14;
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTotalPackItemCount() != null) {
                    packImageTotalCount = Integer.parseInt(CommonMethods.getInstance().getTotalPackItemCount());
                }


                int currentSize = imageList.size();
                int placeholdersNeeded = packImageTotalCount - currentSize;

                placeholdersNeeded = Math.min(placeholdersNeeded, placeholderImages.length);

                for (int i = 0; i < placeholdersNeeded; i++) {
                    imageList.add(placeholderImages[i]);
                    Log.d("finalData", "afterAdded : " + imageList.size());
                }

                Log.d("finalData", "finalCount : " + imageList.size());

                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setFacePackResultArraylist(imageList);
                }

                Intent intent = new Intent(mcontext, FacePackResultActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(mcontext, R.anim.slide_in_right, R.anim.slide_out_left);
                mcontext.startActivity(intent, options.toBundle());


            }

        }

    }
}
