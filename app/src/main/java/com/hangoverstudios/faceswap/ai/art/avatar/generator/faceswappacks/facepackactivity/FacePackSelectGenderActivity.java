package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

public class FacePackSelectGenderActivity extends AppCompatActivity {

    public FirebaseAnalytics mFirebaseAnaytics;
    private RadioButton maleGenderRd, femaleGenderRb, otherGenderRb;
    private LinearLayout maleGender, femaleGender, otherGender;
    private CardView goForAPIProcess;

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_select_gender);

        FrameLayout nativeExit = findViewById(R.id.native_ad_exit);

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableNativeAdInFacePackSelectGender()) {
                CommonMethods.getInstance().loadNativeAd(this, "ca-app-pub-9569880823887785/5180977788", nativeExit);
            } else {
                nativeExit.setVisibility(View.GONE);
            }
        } else {
            nativeExit.setVisibility(View.GONE);
        }


        setStatusBarBackground();
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        maleGenderRd = findViewById(R.id.maleGenderRd);
        femaleGenderRb = findViewById(R.id.femaleGenderRb);
        otherGenderRb = findViewById(R.id.otherGenderRb);

        maleGender = findViewById(R.id.maleGender);
        femaleGender = findViewById(R.id.femaleGender);
        otherGender = findViewById(R.id.otherGender);

        goForAPIProcess = findViewById(R.id.goForAPIProcess);


        CompoundButton.OnCheckedChangeListener radioButtonListener = new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    goForAPIProcess.setForeground(null);
                }
            }
        };

        femaleGenderRb.setOnCheckedChangeListener(radioButtonListener);
        maleGenderRd.setOnCheckedChangeListener(radioButtonListener);
        otherGenderRb.setOnCheckedChangeListener(radioButtonListener);


        goForAPIProcess.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

               /* if (isPrivateDnsEnabled()) {
                    Snackbar snackbar = Snackbar.make(goForAPIProcess, R.string.please_turn_off_private_dns_to_avoid_network_connectivity_issues, Snackbar.LENGTH_INDEFINITE);
                    View snackbarView = snackbar.getView();
                    snackbarView.setBackgroundColor(Color.RED);
                    TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                    textView.setTextColor(Color.WHITE);
                    snackbar.show();
                    return;
                } else*/

                MyFirebaseLogEvents.logCustomEvent(FacePackSelectGenderActivity.this, "face_pack_gender_selected_and_started_for_progressing");
                if (!checkInternetConnection()) {

                    Snackbar snackbar = Snackbar.make(goForAPIProcess, getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE);
                    View snackbarView = snackbar.getView();
                    snackbarView.setBackgroundColor(Color.RED);
                    TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                    textView.setTextColor(Color.WHITE);
                    snackbar.show();
                    return;
                }
//                }


                boolean isAnyChecked = femaleGenderRb.isChecked() || maleGenderRd.isChecked() || otherGenderRb.isChecked();

                if (!isAnyChecked) {
                    showSnackbar("Please select gender");
                    goForAPIProcess.setForeground(new ColorDrawable(ContextCompat.getColor(FacePackSelectGenderActivity.this, R.color.shade)));
                } else {

                    goForAPIProcess.setForeground(null);
                    Intent goPackProcess = new Intent(FacePackSelectGenderActivity.this, FacePackProcessingActivity.class);
                    startActivity(goPackProcess);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                }
            }
        });

        //default selection
        femaleGender.setBackground(getDrawable(R.drawable.premium_gradient));
        maleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
        otherGender.setBackground(getDrawable(R.drawable.lang_bg_def));
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setSelectedGender("Female");
        }
        maleGenderRd.setChecked(false);
        femaleGenderRb.setChecked(true);
        otherGenderRb.setChecked(false);

        maleGender.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                maleGender.setBackground(getDrawable(R.drawable.premium_gradient));
                femaleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                otherGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Male");
                }
                maleGenderRd.setChecked(true);
                femaleGenderRb.setChecked(false);
                otherGenderRb.setChecked(false);
            }
        });

        femaleGender.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                femaleGender.setBackground(getDrawable(R.drawable.premium_gradient));
                maleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                otherGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Female");
                }
                maleGenderRd.setChecked(false);
                femaleGenderRb.setChecked(true);
                otherGenderRb.setChecked(false);
            }
        });

        otherGender.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                otherGender.setBackground(getDrawable(R.drawable.premium_gradient));
                maleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                femaleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Female");
                }
                maleGenderRd.setChecked(false);
                femaleGenderRb.setChecked(false);
                otherGenderRb.setChecked(true);
            }
        });

        otherGenderRb.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                otherGender.setBackground(getDrawable(R.drawable.premium_gradient));
                maleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                femaleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Female");
                }

                maleGenderRd.setChecked(false);
                femaleGenderRb.setChecked(false);
                otherGenderRb.setChecked(true);
            }
        });

        femaleGenderRb.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                femaleGender.setBackground(getDrawable(R.drawable.premium_gradient));
                maleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                otherGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Female");
                }

                maleGenderRd.setChecked(false);
                femaleGenderRb.setChecked(true);
                otherGenderRb.setChecked(false);
            }
        });

        maleGenderRd.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                maleGender.setBackground(getDrawable(R.drawable.premium_gradient));
                femaleGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                otherGender.setBackground(getDrawable(R.drawable.lang_bg_def));
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedGender("Male");
                }

                maleGenderRd.setChecked(true);
                femaleGenderRb.setChecked(false);
                otherGenderRb.setChecked(false);
            }
        });


        findViewById(R.id.genderBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });


    }

    public boolean isPrivateDnsEnabled() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            Network network = connectivityManager.getActiveNetwork();
            if (network != null) {
                LinkProperties linkProperties = connectivityManager.getLinkProperties(network);
                if (linkProperties != null) {
                    String privateDnsServerName = null;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        privateDnsServerName = linkProperties.getPrivateDnsServerName();
                    }
                    return privateDnsServerName != null;
                }
            }
        }
        return false;
    }

    public boolean checkInternetConnection() {
        boolean isConnected = false;
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null) {
                isConnected = activeNetworkInfo.isConnected();
            }
        }
        return isConnected;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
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
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isShowIntAfterSelectingPhotoForFacePackInGenderScreen()) {
            if (isFirstUploadedPhotoTime()) {
                if (CommonMethods.getInstance() != null) {
                    if (!CommonMethods.getInstance().isPremiumUser()) {
                        InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                    this,
                                    () -> {

                                    }
                            );

                    }
                }
            }
        }
    }

    public boolean isFirstUploadedPhotoTime() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("userUploadedFistTimePhotoForFacePacks", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("userUploadedFistTimePhotoForFacePacks", true);
            editor.apply();
            return true;
        }

        return false;
    }

    private void showSnackbar(String message) {
        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT);
        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
        snackbar.setActionTextColor(getResources().getColor(android.R.color.white));
        snackbar.show();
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