package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.VideoController;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class CachedNativeAd {
    private static final String TAG = "CachedNativeAd";
    private static com.google.android.gms.ads.nativead.NativeAd cachedNativeAd;
    private static boolean isLoading = false;
    private static com.google.android.gms.ads.nativead.NativeAd cachedAdFull;
    private static boolean isLoadingFull = false;

    public static void preloadNativeAdOB1(Context context, String adUnit) {
        if (context == null || isLoading || cachedNativeAd != null) {
            return;
        }

        isLoading = true;
        AdLoader adLoader = new AdLoader.Builder(context, adUnit)
                .forNativeAd(nativeAd -> {
                    if (cachedNativeAd != null) {
                        cachedNativeAd.destroy();
                    }
                    cachedNativeAd = nativeAd;
                    isLoading = false;
                    Log.d(TAG, "Native Ad Preloaded Successfully");
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        Log.d(TAG, "Native Ad Failed to Load: " + error.getMessage());
                        isLoading = false;
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void preloadNativeAdFull(Context context, String adUnit) {
        if (context == null || isLoadingFull || cachedAdFull != null) return;

        Log.d(TAG, "preloadNativeAdFull: Cache");
        isLoadingFull = true;

        AdLoader adLoader = new AdLoader.Builder(context, adUnit)
                .forNativeAd(nativeAd -> {
                    if (cachedAdFull != null) cachedAdFull.destroy();
                    cachedAdFull = nativeAd;
                    isLoadingFull = false;
                    Log.d(TAG, "Native Ad Full Preloaded Successfully");
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        Log.d(TAG, "FullAdFailed: " + error.getMessage());
                        isLoadingFull = false;
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void showNativeAdFull(Context context, FrameLayout frameLayout, String adUnit) {
        if (context == null || frameLayout == null) return;

        if (cachedAdFull != null) {
            Log.d(TAG, "Showing Cached Native Ad Full");
            NativeAdView adView = (NativeAdView) LayoutInflater.from(context)
                    .inflate(R.layout.layout_native_full, null);
            populateNativeAdViewFUll(cachedAdFull, adView);
            frameLayout.removeAllViews();
            frameLayout.addView(adView);
            cachedAdFull = null;
        } else {
            Log.d(TAG, "No Full Cached Ad...");
        }
    }

    public static void populateNativeAdViewFUll(NativeAd nativeAd, NativeAdView adView) {
        adView.setMediaView((MediaView) adView.findViewById(R.id.ad_media));

        // Set other ad assets.
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        // The headline and mediaContent are guaranteed to be in every NativeAd.
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        adView.getMediaView().setMediaContent(nativeAd.getMediaContent());

        // These assets aren't guaranteed to be in every NativeAd, so it's important to
        // check before trying to display them.
        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.GONE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }


        // This method tells the Google Mobile Ads SDK that you have finished populating your
        // native ad view with this native ad.
        adView.setNativeAd(nativeAd);

        // Get the video controller for the ad. One will always be provided, even if the ad doesn't
        // have a video asset.
        VideoController vc = nativeAd.getMediaContent().getVideoController();

        // Updates the UI to say whether or not this ad has a video asset.
        if (vc.hasVideoContent()) {


            // Create a new VideoLifecycleCallbacks object and pass it to the VideoController. The
            // VideoController will call methods on this object when events occur in the video
            // lifecycle.
            vc.setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
                @Override
                public void onVideoEnd() {
                    // Publishers should allow native ads to complete video playback before
                    // refreshing or replacing them with another ad in the same UI location.
                    super.onVideoEnd();
                }
            });
        } else {
        }
    }

    public static void preloadNativeAdOB2(Context context, String adUnit) {
        if (context == null || isLoading || cachedNativeAd != null) {
            return;
        }

        isLoading = true;
        AdLoader adLoader = new AdLoader.Builder(context, adUnit)
                .forNativeAd(nativeAd -> {
                    if (cachedNativeAd != null) {
                        cachedNativeAd.destroy();
                    }
                    cachedNativeAd = nativeAd;
                    isLoading = false;
                    Log.d(TAG, "Native Ad Preloaded Successfully");
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        Log.d(TAG, "Native Ad Failed to Load: " + error.getMessage());
                        isLoading = false;
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }


    public static void preloadNativeAdOB3(Context context, String adUnit) {
        if (context == null || isLoading || cachedNativeAd != null) {
            return;
        }

        isLoading = true;
        AdLoader adLoader = new AdLoader.Builder(context, adUnit)
                .forNativeAd(nativeAd -> {
                    if (cachedNativeAd != null) {
                        cachedNativeAd.destroy();
                    }
                    cachedNativeAd = nativeAd;
                    isLoading = false;
                    Log.d(TAG, "Native Ad Preloaded Successfully");
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError error) {
                        Log.d(TAG, "Native Ad Failed to Load: " + error.getMessage());
                        isLoading = false;
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void showNativeAdOB1(Context context, FrameLayout frameLayout, String adUnit) {
        if (frameLayout == null || context == null) {
            return;
        }

        if (cachedNativeAd != null) {
            Log.d(TAG, "Displaying Cached Native Ad");
            NativeAdView adView = (NativeAdView) LayoutInflater.from(context)
                    .inflate(R.layout.ad_unified_main_home, null);
            populateNativeAdView(cachedNativeAd, adView);
            frameLayout.removeAllViews();
            frameLayout.addView(adView);

            // Clear cache and preload next ad
            cachedNativeAd = null;
            preloadNativeAdOB1(context, adUnit);
        } else {
            Log.d(TAG, "No Cached Ad Available. Loading Fresh Ad 1...");
            preloadNativeAdOB1(context, adUnit);
        }
    }


    public static void showNativeAdOB2(Context context, FrameLayout frameLayout, String adUnit) {
        if (frameLayout == null || context == null) {
            return;
        }

        if (cachedNativeAd != null) {
            Log.d(TAG, "Displaying Cached Native Ad");
            NativeAdView adView = (NativeAdView) LayoutInflater.from(context)
                    .inflate(R.layout.ad_unified_main_home, null);
            populateNativeAdView(cachedNativeAd, adView);
            frameLayout.removeAllViews();
            frameLayout.addView(adView);

            // Clear cache and preload next ad
            cachedNativeAd = null;
            preloadNativeAdOB2(context, adUnit);
        } else {
            Log.d(TAG, "No Cached Ad Available. Loading Fresh Ad 2...");
            preloadNativeAdOB2(context, adUnit);
        }
    }

    public static void showNativeAdOB3(Context context, FrameLayout frameLayout, String adUnit) {
        if (frameLayout == null || context == null) {
            return;
        }

        if (cachedNativeAd != null) {
            Log.d(TAG, "Displaying Cached Native Ad");
            NativeAdView adView = (NativeAdView) LayoutInflater.from(context)
                    .inflate(R.layout.ad_unified_main_home, null);
            populateNativeAdView(cachedNativeAd, adView);
            frameLayout.removeAllViews();
            frameLayout.addView(adView);

            // Clear cache and preload next ad
            cachedNativeAd = null;
            preloadNativeAdOB3(context, adUnit);
        } else {
            Log.d(TAG, "No Cached Ad Available. Loading Fresh Ad 3...");
            preloadNativeAdOB3(context, adUnit);
        }
    }

    private static void populateNativeAdView(com.google.android.gms.ads.nativead.NativeAd nativeAd, NativeAdView adView) {
        adView.setMediaView(adView.findViewById(R.id.ad_media));
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));

        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        adView.getMediaView().setMediaContent(nativeAd.getMediaContent());

        if (nativeAd.getBody() != null) {
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        } else {
            adView.getBodyView().setVisibility(View.GONE);
        }

        if (nativeAd.getCallToAction() != null) {
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        } else {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        }

        if (nativeAd.getIcon() != null) {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
        } else {
            adView.getIconView().setVisibility(View.GONE);
        }

        adView.setNativeAd(nativeAd);
    }
}
