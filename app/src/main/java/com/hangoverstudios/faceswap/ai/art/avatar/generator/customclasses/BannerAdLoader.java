package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;


import android.app.Activity;
import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

public class BannerAdLoader {

    private Context context;
    private FrameLayout adContainerView;

    public BannerAdLoader(Context context, FrameLayout adViewBanner) {
        this.context = context;
        this.adContainerView = adViewBanner;
    }

    public static AdSize getAdSize(Context context, View adContainerView) {
        // Determine the screen width (less decorations) to use for the ad width.
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();

        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float density = outMetrics.density;

        float adWidthPixels = adContainerView.getWidth();

        // If the ad hasn't been laid out, default to the full screen width.
        if (adWidthPixels == 0) {
            adWidthPixels = outMetrics.widthPixels;
        }

        int adWidth = (int) (adWidthPixels / density);

        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth);
    }

    public void loadBanner(FrameLayout adContainerView, View shimmerFrameLayout, String adUnits) {
        AdView adViewBanner = new AdView(context);
        adViewBanner.setAdUnitId(adUnits);
        adContainerView.addView(adViewBanner);

        AdSize adSize = getAdSize(((Activity) context), adContainerView);
        adViewBanner.setAdSize(adSize);


        AdRequest adRequest = new AdRequest.Builder().build();

        // Start loading the ad in the background.
        adViewBanner.loadAd(adRequest);
        adViewBanner.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                shimmerFrameLayout.setVisibility(View.GONE);
                adContainerView.setVisibility(View.VISIBLE);
                adContainerView.setBackgroundResource(0);
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                shimmerFrameLayout.setVisibility(View.VISIBLE);
                super.onAdFailedToLoad(loadAdError);
            }
        });
    }

    public void loadBannerCollapsible(FrameLayout adContainerView, View shimmerFrameLayout, String collapsiableBannerAdUnitId) {
        AdView adViewBanner = new AdView(context);
//        adViewBanner.setAdUnitId(context.getString(R.string.admob_banner));
        adViewBanner.setAdUnitId(collapsiableBannerAdUnitId);
        adContainerView.addView(adViewBanner);


        // Start loading the ad in the background.
        adViewBanner.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                Log.d("BannerAdLoader", "onAdLoaded: " );
                shimmerFrameLayout.setVisibility(View.GONE);
                adContainerView.setVisibility(View.VISIBLE);
                adContainerView.setBackgroundResource(0);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                Log.d("BannerAdLoader", "onAdFailedToLoad: " + loadAdError);
                shimmerFrameLayout.setVisibility(View.VISIBLE);
                super.onAdFailedToLoad(loadAdError);
            }
        });
    }
}