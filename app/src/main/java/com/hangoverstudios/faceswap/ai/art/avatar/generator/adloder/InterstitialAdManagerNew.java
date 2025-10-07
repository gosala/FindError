package com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder;

import android.app.Activity;
import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

public class InterstitialAdManagerNew {

    private static final String TAG = "InterstitialAdManagerNew";
    private static final long MIN_TIME_BETWEEN_ADS = 60_000; // 1 minute in millis

    private static InterstitialAdManagerNew instance;
    private InterstitialAd interstitialAd;
    private boolean isAdShowing = false;
    private long lastAdShownTime = 0;
    private Dialog loadingDialog;

    private String currentAdUnitId; // keep for reload

    private InterstitialAdManagerNew() {
    }

    public static synchronized InterstitialAdManagerNew getInstance() {
        if (instance == null) {
            instance = new InterstitialAdManagerNew();
        }
        return instance;
    }

    /**
     * 🔹 Call this in Splash (preload once)
     */
    public void preloadAd(Activity activity, String adUnitId) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Log.d(TAG, "Invalid activity for preload");
            return;
        }

        currentAdUnitId = adUnitId;
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(activity, adUnitId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(InterstitialAd ad) {
                Log.d(TAG, "Preloaded interstitial ad");
                interstitialAd = ad;
            }

            @Override
            public void onAdFailedToLoad(LoadAdError error) {
                Log.e(TAG, "Failed to preload ad: " + error.getMessage());
                interstitialAd = null;
            }
        });
    }

    /**
     * 🔹 Show ad with loading dialog, then reload after dismiss
     */
    public void showAdWithLoading(Activity activity, Runnable onAdClosed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Log.d(TAG, "Invalid activity state");
            safeRunCallback(onAdClosed);
            return;
        }

        if (isAdShowing || System.currentTimeMillis() - lastAdShownTime < MIN_TIME_BETWEEN_ADS) {
            Log.d(TAG, "Ad already showing or too frequent");
            safeRunCallback(onAdClosed);
            return;
        }

        if (interstitialAd == null) {
            Log.d(TAG, "No preloaded ad available, try preloading again");
            preloadAd(activity, currentAdUnitId);
            safeRunCallback(onAdClosed);
            return;
        }

        // show loading dialog first
        showLoadingDialog(activity);

        // wait few seconds before showing ad
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
//            dismissLoadingDialog();
            showInterstitial(activity, onAdClosed);
        }, 2000); // 2 seconds delay (adjust as needed)
    }

    private void showInterstitial(Activity activity, Runnable onAdClosed) {
        if (interstitialAd == null) {
            dismissLoadingDialog();
            safeRunCallback(onAdClosed);
            return;
        }

        isAdShowing = true;
        lastAdShownTime = System.currentTimeMillis();

        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                Log.d(TAG, "Ad dismissed");
                isAdShowing = false;
                interstitialAd = null; // release old ad
                safeRunCallback(onAdClosed);

                // preload new one for next use
                preloadAd(activity, currentAdUnitId);
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                Log.e(TAG, "Ad failed to show: " + adError.getMessage());
                isAdShowing = false;
                interstitialAd = null;
                safeRunCallback(onAdClosed);
                dismissLoadingDialog();
                // preload again
                preloadAd(activity, currentAdUnitId);
            }

            @Override
            public void onAdShowedFullScreenContent() {
                Log.d(TAG, "Ad showed successfully");
                dismissLoadingDialog();
            }
        });

        interstitialAd.show(activity);
    }

    /**
     * 🔹 Loading dialog
     */
    private void showLoadingDialog(Activity activity) {
        try {
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }

            loadingDialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            View view = LayoutInflater.from(activity).inflate(R.layout.dialog_loading, null);

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(loadingDialog);
            }

            ImageView gifView = view.findViewById(R.id.loadingGifinAd);
            Glide.with(activity)
                    .asGif()
                    .load(R.drawable.loading_ad_gif)
                    .into(gifView);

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
