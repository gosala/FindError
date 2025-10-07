package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.bumptech.glide.Glide;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ProcesessingFlipTextView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ApiHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ShowPremiumScreenCountManeger;


import org.json.JSONObject;

import java.util.Iterator;
import java.util.Objects;


public class Processing extends AppCompatActivity {
    public static final String ACTION_FINISH_PROCESSING = "com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing";
    public static Processing processingInstace;
    public FirebaseAnalytics mFirebaseAnaytics;
    FrameLayout frameLayout;
    CardView ourApps;
    private ProcesessingFlipTextView flipTextView;
    private ApiHandler apiHandler;
    private TextView processingText;
    private Dialog noServerDialog;
    private final BroadcastReceiver abortedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String imageName = intent.getStringExtra("image_name");
            if (imageName != null && imageName.equals("faceNotFound")) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        noFace();
                    }
                });
            } else if (imageName != null && imageName.equals("abortedAboutExceptFace")) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        noServer();

                    }
                });
            }
        }
    };
    private LinearLayout linearLayoutOurApps;

    public static void imageLoaded(Activity context, Bitmap bitmap) {
        if (bitmap != null) {
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                Intent intent = new Intent(context, Result.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                context.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                try {
                    Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                    LocalBroadcastManager.getInstance(context).sendBroadcast(finishProcessingIntent);
                } catch (SecurityException e) {

                }
                if (context instanceof Activity) {
                    context.finish();
                } else {

                }
            } else {
                int visitCount = ShowPremiumScreenCountManeger.getVisitCount(context);
                if (RemoteValues.getRemoteValues() != null && CommonMethods.getInstance() != null) {
                    if (RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() != -1 && RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() > 0) {
                        if (visitCount >= 0 && RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() == 0) {
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setAPI2ndRquestCallDOone(true);
                            }
                            Intent intent = new Intent(context, PremiumScreen.class);
                            intent.putExtra("enablePremiumFlowAndChooseAction", "afterGettingResultPremium");
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivityForResult(intent, 111);
                            context.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        } else {
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setAPI2ndRquestCallDOone(true);
                            }
                            Intent intent = new Intent(context, Result.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent);
                            context.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            try {
                                Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                                LocalBroadcastManager.getInstance(context).sendBroadcast(finishProcessingIntent);
                            } catch (SecurityException e) {
                            }
                            if (context instanceof Activity) {
                                context.finish();
                            } else {

                            }
                        }
                    }
                }
            }
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_processing);

        setStatusBarBackground();
        processingInstace = this;

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setProcessesingActivityOpened(true);
            CommonMethods.getInstance().setActivityName("ProcessingActivity");
        }
        processingText = findViewById(R.id.loading_text);

        LocalBroadcastManager.getInstance(this).registerReceiver(abortedReceiver, new IntentFilter("aborted_notifications"));
        initializeFlipTextView();


        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        ImageView processingGif = findViewById(R.id.processingGif);
        Glide.with(Processing.this).asGif().load(R.drawable.processing_).into(processingGif);
        frameLayout = findViewById(R.id.native_ad_processing);
        ourApps = findViewById(R.id.ourApps);
        linearLayoutOurApps = findViewById(R.id.linearLayoutOurApps);

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getOurAppJson() != null) {
                // Sample JSON data
                String jsonData = CommonMethods.getInstance().getOurAppJson();

                try {
                    JSONObject jsonObject = new JSONObject(jsonData).getJSONObject("OurApps");
                    Iterator<String> keys = jsonObject.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();
                        if (key.contains("Link")) {
                            String iconKey = key.replace("Link", "icon");
                            String link = jsonObject.getString(key);
                            String iconUrl = jsonObject.getString(iconKey);

                            // Create an ImageView for the icon
                            ImageView imageView = new ImageView(this);
                            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(196, 196);
                            layoutParams.setMargins(10, 0, 10, 0);
                            imageView.setLayoutParams(layoutParams);

                            // Load the icon using Glide
                            Glide.with(this).load(iconUrl).into(imageView);

                            // Set a click listener to open the link
                            imageView.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                                    startActivity(browserIntent);
                                }
                            });

                            // Add the ImageView to the LinearLayout
                            linearLayoutOurApps.addView(imageView);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        new Handler(Looper.getMainLooper()).post(() -> {
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().isPremiumUser()) {
                    frameLayout.setVisibility(View.GONE);
                } else {
                    if (RemoteValues.getRemoteValues() != null) {
                        if (RemoteValues.getRemoteValues().isProcessingNative()) {
                                CommonMethods.getInstance().loadNativeAd(this, frameLayout);
                        }
                    } else {
                        Log.d("frameLayout.setVisibility", "onCreate: 2");
                    }
                }
            }
        });

        new Handler(Looper.getMainLooper()).post(() -> {
            new NetworkTask().execute();
        });


    }


    private void initializeFlipTextView() {
        flipTextView = findViewById(R.id.flipTextViewXML);
        flipTextView.startFlipping();
    }


    private void noFace() {
        if (!isFinishing()) {

            LayoutInflater inflater = getLayoutInflater();
            @SuppressLint("InflateParams") View alertView = inflater.inflate(R.layout.dialog_no_face, null);
            Dialog noFaceFound = new Dialog(Processing.this);
            noFaceFound.requestWindowFeature(Window.FEATURE_NO_TITLE);
            noFaceFound.setContentView(alertView);
            Objects.requireNonNull(noFaceFound.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noFaceFound.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            noFaceFound.getWindow().setGravity(Gravity.BOTTOM);
            noFaceFound.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(noFaceFound);
            }
            final TextView ok = noFaceFound.findViewById(R.id.ok_no_faces_in);

            ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (noFaceFound != null && noFaceFound.isShowing()) {
                        noFaceFound.dismiss();
                    }
                    finish();
                }
            });
            noFaceFound.show();
        }
    }

    private void setStatusBarBackground() {
        Window window = getWindow();
        Drawable background = ContextCompat.getDrawable(this, R.drawable.status_bar_gradient);
        window.setStatusBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }

        if (background != null) {
            window.getDecorView().setBackground(background);
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1000) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                apiHandler.handlePermissionGranted();
            } else {

            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 111) {
            if (resultCode == Activity.RESULT_OK || resultCode == Activity.RESULT_CANCELED) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getResultBitmap() != null) {
                    Intent intent = new Intent(getApplicationContext(), Result.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    try {
                        Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                        LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);
                    } catch (SecurityException e) {

                    }
                    finish();
                } else {
                    noServer();
                }
            } else {
                noServer();
            }
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    public void noServer() {
        if (!isFinishing()) {
            noServerDialog = new Dialog(this);
            noServerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            noServerDialog.setContentView(R.layout.dialog_no_server);
            Objects.requireNonNull(noServerDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noServerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            noServerDialog.getWindow().setGravity(Gravity.CENTER);
            noServerDialog.setCancelable(false);
            noServerDialog.show();
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(noServerDialog);
            }

            final TextView cancel_dialog = noServerDialog.findViewById(R.id.cancel_warning_dialog);
            cancel_dialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (noServerDialog != null && noServerDialog.isShowing()) {
                        noServerDialog.dismiss();
                    }
                    Processing.super.onBackPressed();
                    finish();
                }
            });
        }
    }


    @Override
    public void onBackPressed() {
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getMainUrl() == null) {
                Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        } else {
            Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setProcessesingActivityOpened(false);
        }
    }


    private class NetworkTask extends AsyncTask<Void, Void, String> {

        public NetworkTask() {

        }

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected String doInBackground(Void... voids) {
            apiHandler = ApiHandler.getInstance();
            String sourceImgPath = "";
            String userImageName = "";
            if (CommonMethods.getInstance() != null) {

                if (getIntent().hasExtra("fromFeature")) {

                    apiHandler.makeRequest(getIntent().getStringExtra("fromFeature"), Processing.this);
                } else {
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                        if (CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() != null) {
                            sourceImgPath = CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath();
                        }
                    } else {
                        if (CommonMethods.getInstance().getUserUploadedPath() != null) {
                            sourceImgPath = CommonMethods.getInstance().getUserUploadedPath();
                        }
                    }


                    if (CommonMethods.getInstance().getUserSelectedImageName() != null) {
                        userImageName = CommonMethods.getInstance().getUserSelectedImageName();
                    }

                    apiHandler.makeRequest(userImageName, sourceImgPath, Processing.this);
                }

            }
            return null;
        }

        @Override
        protected void onPostExecute(String result) {

        }

    }


}
