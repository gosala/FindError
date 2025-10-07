package com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder;

import android.app.Activity;
import android.app.Dialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.target.ImageViewTarget;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.AdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

public class InterstitialAdManager {

    private static final String TAG = "InterstitialAdManager";
    private static final long MIN_TIME_BETWEEN_ADS = 300; // 1 minute minimum between ads

    private static InterstitialAdManager instance;
    private boolean isAdShowing = false;
    private long lastAdShownTime = 0;
    private Dialog loadingDialog;

    private InterstitialAdManager() {}

    public static synchronized InterstitialAdManager getInstance() {
        if (instance == null) {
            instance = new InterstitialAdManager();
        }
        return instance;
    }

    public void showAdWithLoading(Activity activity, String adUnitId, Runnable onAdClosed) {
        // Check if activity is valid
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Log.d(TAG, "Invalid activity state");
            safeRunCallback(onAdClosed);
            return;
        }

        // Check if ad is already showing or if minimum time hasn't passed
        if (isAdShowing || System.currentTimeMillis() - lastAdShownTime < MIN_TIME_BETWEEN_ADS) {
            Log.d(TAG, "Ad already showing or too frequent");
            safeRunCallback(onAdClosed);
            return;
        }

        // Show loading dialog
        showLoadingDialog(activity);

        // Create fresh ad request every time
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(activity, adUnitId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(InterstitialAd interstitialAd) {
                Log.d(TAG, "Ad loaded successfully");
                showFreshInterstitial(activity, interstitialAd, onAdClosed);
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.e(TAG, "Ad failed to load: " + loadAdError.getMessage());
                dismissLoadingDialog();
                safeRunCallback(onAdClosed);
            }
        });
    }

    private void showFreshInterstitial(Activity activity, InterstitialAd interstitialAd, Runnable onAdClosed) {
        if (interstitialAd == null || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Log.d(TAG, "Cannot show ad - invalid state");
            safeRunCallback(onAdClosed);
            return;
        }

        isAdShowing = true;
        lastAdShownTime = System.currentTimeMillis();

        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                Log.d(TAG, "Ad dismissed");
                dismissLoadingDialog();
                isAdShowing = false;
                AdManager.isInterstitialAdShowing=false;
                interstitialAd.setFullScreenContentCallback(null);
                safeRunCallback(onAdClosed);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                Log.e(TAG, "Ad failed to show: " + adError.getMessage());
                isAdShowing = false;
                AdManager.isInterstitialAdShowing=false;
                interstitialAd.setFullScreenContentCallback(null);
                safeRunCallback(onAdClosed);
            }

            @Override
            public void onAdShowedFullScreenContent() {
                Log.d(TAG, "Ad showed successfully");
            }
        });

        interstitialAd.show(activity);
    }

    private void showLoadingDialog(Activity activity) {
        try {
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }

            loadingDialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            View view = LayoutInflater.from(activity).inflate(R.layout.dialog_loading, null);
            AdManager.isInterstitialAdShowing=true;

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(loadingDialog);
            }

            ImageView gifView = view.findViewById(R.id.loadingGifinAd);
            Glide.with(activity)
                    .asGif()
                    .load(R.drawable.loading_ad_gif)
                    .into(new ImageViewTarget<GifDrawable>(gifView) {
                        @Override
                        protected void setResource(GifDrawable resource) {
                            gifView.setImageDrawable(resource);
                        }
                    });

            loadingDialog.setContentView(view);
            loadingDialog.setCancelable(false);

            Window window = loadingDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawableResource(android.R.color.transparent);
            }

            loadingDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing loading dialog", e);
        }
    }

    private void dismissLoadingDialog() {
        try {
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error dismissing loading dialog", e);
        } finally {
            loadingDialog = null;
        }
    }

    private void safeRunCallback(Runnable callback) {
        if (callback != null) {
            try {
                callback.run();
            } catch (Exception e) {
                Log.e(TAG, "Error running callback", e);
            }
        }
    }
}