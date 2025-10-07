package com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.util.Date;

public class AppOpenManager implements Application.ActivityLifecycleCallbacks, LifecycleObserver {

    public static boolean isShowingAd = false;
    public static Activity currentActivity = null;

    private final MyAppOpen myApplication;
    public AppOpenAd appOpenAd = null;
    private AppOpenAd.AppOpenAdLoadCallback loadCallback;
    private AdRequest request;

    public long loadTime = 0;

    public AppOpenManager(MyAppOpen myApplication2) {
        this.myApplication = myApplication2;
        myApplication2.registerActivityLifecycleCallbacks(this);
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
    }

    public void fetchAd() {
        if (!isAdAvailable()) {
            this.loadCallback = new AppOpenAd.AppOpenAdLoadCallback() {
                public void onAppOpenAdFailedToLoad(LoadAdError loadAdError) {

                }

                public void onAppOpenAdLoaded(AppOpenAd appOpenAd) {
                    AppOpenAd unused = AppOpenManager.this.appOpenAd = appOpenAd;
                    long unused2 = AppOpenManager.this.loadTime = new Date().getTime();
                }
            };


            AdRequest adRequest = getAdRequest();
            this.request = adRequest;
            if (currentActivity != null) {
                AppOpenAd.load(this.myApplication, currentActivity.getString(R.string.admob_appopenad), adRequest, this.loadCallback);
            }
        }
    }

    private AdRequest getAdRequest() {
        return new AdRequest.Builder().build();
    }

    public boolean isAdAvailable() {
        return this.appOpenAd != null;
    }

    public void onActivityCreated(@NonNull Activity activity, Bundle bundle) {
        Log.d("AppOpenAdManager1", "onActivityCreated: ");
        currentActivity = activity;
    }

    public void onActivityStarted(@NonNull Activity activity) {
        currentActivity = activity;
    }

    public void onActivityResumed(@NonNull Activity activity) {
        currentActivity = activity;
    }

    public void onActivityPaused(@NonNull Activity activity) {
        currentActivity = activity;
    }

    public void onActivityStopped(@NonNull Activity activity) {
        currentActivity = activity;
    }

    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
        currentActivity = activity;
    }

    public void onActivityDestroyed(@NonNull Activity activity) {
        if (currentActivity == activity) {
            currentActivity = null;
        }
    }

    public void showAdIfAvailable() {
        if (isShowingAd || !isAdAvailable()) {
            fetchAd();
            return;
        }
        this.appOpenAd.show(currentActivity);
    }

    private boolean wasLoadTimeLessThanNHoursAgo(long j) {
        return new Date().getTime() - this.loadTime < j * 3600000;
    }


    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    public void onStart() {
        showAdIfAvailable();
    }

}
