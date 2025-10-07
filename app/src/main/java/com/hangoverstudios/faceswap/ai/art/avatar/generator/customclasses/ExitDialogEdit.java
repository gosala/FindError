package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;


import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

import androidx.cardview.widget.CardView;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;


import java.util.Objects;

public class ExitDialogEdit {

    private final Activity activity;
    private Dialog dialog;

    public ExitDialogEdit(Activity activity) {
        this.activity = activity;
    }

    public void show() {
        if (!activity.isFinishing()) {


            FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(activity);
            mFirebaseAnaytics.logEvent(AnalyticsConstants.edit_scr_back_click, null);


            dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_confirmation);
            Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;
            final CardView yesBtn = dialog.findViewById(R.id.yesBtn);
            final CardView noBtn = dialog.findViewById(R.id.noBtn);
            final FrameLayout nativeAd = dialog.findViewById(R.id.native_ad_confirmation);
            handleNativeAdVisibility(nativeAd);
            setupYesButton(yesBtn);
            setupNoButton(noBtn);

            dialog.show();
        }
    }

    private void handleNativeAdVisibility(FrameLayout nativeAd) {
        if (CommonMethods.getInstance() != null) {
            if (!CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isExitNative()) {
                        CommonMethods.getInstance().loadNativeAd(activity, nativeAd);

                } else {
                    nativeAd.setVisibility(View.GONE);
                }
            } else {
                nativeAd.setVisibility(View.GONE);
            }
        }
    }

    private void setupYesButton(CardView yesBtn) {
        if (yesBtn != null) {
            yesBtn.setOnClickListener(v -> {
                String fromSplashIntent = activity.getIntent().getStringExtra("resultFrom");
                if (fromSplashIntent != null) {
                    if (fromSplashIntent.equals("Splash")) {
                        Intent homeInt = new Intent(activity, HomeActivity.class);
                        homeInt.putExtra("from", "Splash");
                        activity.startActivity(homeInt);
                        activity.finish();
                        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    } else {
                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                        activity.finish();
                        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

                    }
                } else {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    activity.finish();
                    activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

                }


            });
        }
    }

    private void setupNoButton(CardView noBtn) {
        if (noBtn != null) {
            noBtn.setOnClickListener(v -> {
                if (noBtn != null) {
                    noBtn.setSelected(true);
                }
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            });
        }
    }
}
