package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.bumptech.glide.Glide;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ProcesessingFlipTextView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.api.FaceSwapApiCall;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;


import java.util.Objects;

public class FacePackProcessingActivity extends AppCompatActivity {
    public static FacePackProcessingActivity facePackProcessingActivityInstance;
    public FirebaseAnalytics mFirebaseAnaytics;
    private final BroadcastReceiver abortedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String imageName = intent.getStringExtra("image_name");
            if (imageName != null && imageName.equals("faceNotFound")) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        logEvent("facepack_no_face_found");
                        noFace();
                    }
                });
            } else if (imageName != null && imageName.equals("abortedAboutExceptFace")) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        logEvent("facepack_aborted_due_to_except_face_not_found_issue");
                        noServer();
                    }
                });

            }
        }
    };
    private ProcesessingFlipTextView flipTextView;
    private FrameLayout frameLayout;

    private void logEvent(String eventaName) {
        if (mFirebaseAnaytics != null) {
            Bundle eventParams = new Bundle();
            mFirebaseAnaytics.logEvent(eventaName, eventParams);
        }
    }

    public void noServer() {
        if (!isFinishing()) {
            Dialog noServerDialog = new Dialog(FacePackProcessingActivity.this);
            noServerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            noServerDialog.setContentView(R.layout.dialog_no_server);
            Objects.requireNonNull(noServerDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noServerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            noServerDialog.getWindow().setGravity(Gravity.CENTER);
            noServerDialog.setCancelable(false);
            noServerDialog.show();

            final TextView cancel_dialog = noServerDialog.findViewById(R.id.cancel_warning_dialog);
            cancel_dialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (noServerDialog != null && noServerDialog.isShowing()) {
                        noServerDialog.dismiss();
                    }
                    FacePackProcessingActivity.super.onBackPressed();
                    finish();
                }
            });
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_face_pack_processing);


        facePackProcessingActivityInstance = this;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);

        initializeFlipTextView();
        setStatusBarBackground();
        ImageView processingGif = findViewById(R.id.facePackProcessingGif);
        frameLayout = findViewById(R.id.native_ad_facePack);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFaceProcessesingActivityOpened(true);
            CommonMethods.getInstance().setActivityName("FacePackProcessingActivity");
        }

        LocalBroadcastManager.getInstance(this).registerReceiver(abortedReceiver,
                new IntentFilter("aborted_notifications"));

        Glide.with(FacePackProcessingActivity.this).asGif().load(R.drawable.processing_).into(processingGif);

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isPremiumUser()) {
                frameLayout.setVisibility(View.GONE);
            } else {
                if (RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().isProcessingNative()) {
                            CommonMethods.getInstance().loadNativeAd(this, frameLayout);

                        Log.d("frameLayout.setVisibility", "onCreate: 3");
                    } else {
                        Log.d("frameLayout.setVisibility", "onCreate: 1");
                        frameLayout.setVisibility(View.GONE);
                    }
                } else {
                    Log.d("frameLayout.setVisibility", "onCreate: 2");
                }
            }
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                new FaceSwapApiCall(FacePackProcessingActivity.this).execute();
                Log.d("FacePackReq", "3: ");
            }
        }).start();
    }


    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }


    @Override
    protected void onResume() {
        super.onResume();
    }


    private void initializeFlipTextView() {
        flipTextView = findViewById(R.id.flipTextViewXML);
        flipTextView.startFlipping();
    }

    private void noFace() {
        if (!isFinishing()) {
            LayoutInflater inflater = getLayoutInflater();
            @SuppressLint("InflateParams") View alertView = inflater.inflate(R.layout.dialog_no_face, null);
            Dialog noFaceFound = new Dialog(FacePackProcessingActivity.this);
            noFaceFound.requestWindowFeature(Window.FEATURE_NO_TITLE);
            noFaceFound.setContentView(alertView);
            Objects.requireNonNull(noFaceFound.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noFaceFound.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            noFaceFound.getWindow().setGravity(Gravity.BOTTOM);
            noFaceFound.setCancelable(false);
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

    @Override
    public void onBackPressed() {

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1000) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            } else {

            }
        }
    }

    public void finishAct() {
        Log.d("facePackProcessingActivityInstance", "onCreate: called");
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFaceProcessesingActivityOpened(false);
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

}