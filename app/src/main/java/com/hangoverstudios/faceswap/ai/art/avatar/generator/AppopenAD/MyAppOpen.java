package com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD;

import static com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.LanguageAdapter.SHARED_PREF_NAME;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.mlkit.common.MlKit;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastFilter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.TempApiRequestTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackProcessingActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.DeviceLanguageHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.NetworkUtils;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.InsetsHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserSelectedStyle;

public class MyAppOpen extends Application implements Application.ActivityLifecycleCallbacks, LifecycleObserver, TempApiRequestTask.Callback {
    private static final String SPLASH_ACTIVITY_CLASS_NAME = "com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash";
    private static final String COMMON_ACTIVITY_NAME = "com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen";
    private static final String SAVE_ACTIVITY_NAME = "com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.Save";
    private static final String IN_APP_GALLERY_ACTIVITY_CLASS_NAME = "com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity";
    public static Activity currentActivity;
    private static SharedPreferences sharedPreferences;
    private static SharedPreferences.Editor editor;
    private static MyAppOpen mInstance;
    private static BottomSheetDialog noInternetBottomSheet;
    private static Context mContext;
    private static MyAppOpen instance;
    private AppOpenAdManager appOpenAdManager;
    private MyReceiver myReceiver;

    public static synchronized MyAppOpen getInstance() {
        return mInstance;
    }

    private static void noInternetDialog(Context context) {
        if (!((Activity) context).isFinishing()) {
            noInternetBottomSheet = new BottomSheetDialog(context);
            noInternetBottomSheet.setContentView(R.layout.no_internet_dialog);
            noInternetBottomSheet.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(noInternetBottomSheet);
            }
            TextView turnOnButton = noInternetBottomSheet.findViewById(R.id.turnOnButton);

            if (turnOnButton != null) {
                turnOnButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(Settings.ACTION_DATA_ROAMING_SETTINGS);
                        context.startActivity(intent);
                    }
                });
            }
            if (noInternetBottomSheet != null && !noInternetBottomSheet.isShowing()) {
                noInternetBottomSheet.show();
            }

        }
    }

    public static void showCustomToast() {
        if (currentActivity != null) {
            Log.d("onAdDismissedFullScreenContent", "showCustomToast: called function");
            Toast toast = new Toast(currentActivity);
            TextView textView = new TextView(currentActivity);
            textView.setText(currentActivity.getString(R.string.no_internet_connection));
            textView.setTextColor(Color.WHITE);
            textView.setBackgroundResource(R.drawable.no_internet_toast);
            textView.setPadding(26, 26, 26, 26);
            toast.setView(textView);
            toast.setDuration(Toast.LENGTH_SHORT);
            toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 200);
            toast.show();
        } else {
            Log.e("showCustomToast", "Current activity is null. Cannot show toast.");
        }
    }

    public static Context getContext() {
        return instance.getApplicationContext();
    }



    @Override
    public void onCreate() {
        super.onCreate();
        this.registerActivityLifecycleCallbacks(this);
        mInstance = this;
        instance = this;
        if (getSharedPreferences("daily_limit", MODE_PRIVATE) != null) {
            sharedPreferences = getSharedPreferences("daily_limit", MODE_PRIVATE);
            if (sharedPreferences != null) {
                if (editor != null) {
                    editor = sharedPreferences.edit();
                }
            }
        }
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        appOpenAdManager = new AppOpenAdManager();
        if (!appOpenAdManager.isLoadingAd) {
            if (currentActivity != null) {
                appOpenAdManager.loadAd(currentActivity);
            }
        }
        registerConnectivityReceiver();

        try {
            MlKit.initialize(this);
            Log.d("MlKitInitialization", "ML Kit initialized successfully.");
        } catch (IllegalStateException e) {
            Log.e("MlKitInitialization", "ML Kit is already initialized.", e);
        } catch (Exception e) {
            Log.e("MlKitInitialization", "An error occurred during ML Kit initialization.", e);
        }


        if (getSharedPreferences("my_shared_pref", Context.MODE_PRIVATE) != null) {
            SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
            if (sharedPreferences != null) {
                boolean isLanguageChanged = sharedPreferences.getBoolean("chosen_language_changed", false);
                if (!isLanguageChanged) {
                    String deviceLanguage = DeviceLanguageHelper.getDeviceLanguage(this);
                    if (deviceLanguage != null) {
                        LocaleHelper.saveLanguage(this, deviceLanguage);
                    } else {
                        Log.e("LanguageCheck", "Device language is null, unable to save language.");
                    }
                }
            } else {
                // Handle the case where sharedPreferences is null
                Log.e("LanguageCheck", "SharedPreferences is null, unable to retrieve data.");
            }
        } else {
            Log.e("LanguageCheck", "Context is null");
        }

    }

    /**
     * LifecycleObserver method that shows the app open ad when the app moves to foreground.
     */


    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    protected void onMoveToForeground() {


       /* if (CommonMethods.getInstance() != null && SelectedUserLastFilter.getSharePreferenceFilter(currentActivity) != null) {
            CommonMethods.getInstance().setSelectedCatNameForImage(SelectedUserLastFilter.getSharePreferenceFilter(currentActivity));
            UserSelectedStyle.saveSharePreference(currentActivity, SelectedUserLastFilter.getSharePreferenceFilter(currentActivity));
        } else {
            Log.d("loadingWithoutAPI", "called api: 1");
        }*/

       /* FirebaseRemoteConfig.getInstance()
                .fetchAndActivate()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("MyAppOpenRemoteConfig", "Fetch and activate succeeded");
                        if (Splash.splashInstance != null) {
                            Splash.splashInstance.loadRemoteConfig();
                        }
                    } else {
                        Log.e("MyAppOpenRemoteConfig", "Fetch failed: " + task.getException());
                    }
                });*/

       /* if (currentActivity != null) {
            if (HomeActivity.homeActivity != null) {
                if (HomeActivity.homeActivity.loadLocalisedCatNameString(currentActivity).isEmpty()) {
                    if (CommonMethods.getInstance() != null && SelectedUserLastFilter.getSharePreferenceFilter(currentActivity) != null) {
                        CommonMethods.getInstance().setSelectedCatNameForImage(SelectedUserLastFilter.getSharePreferenceFilter(currentActivity));
                        UserSelectedStyle.saveSharePreference(currentActivity, SelectedUserLastFilter.getSharePreferenceFilter(currentActivity));
                    } else {
                        Log.d("loadingWithoutAPI", "called api: 1");
                    }
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                        TempApiRequestTask tempApiRequestTask = new TempApiRequestTask();

                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && SelectedUserLastFilter.getSharePreferenceFilter(currentActivity) != null) {
                            if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {
                                tempApiRequestTask.startApiRequest(currentActivity, RemoteValues.getRemoteValues().getTempAPIAppId(), CommonMethods.getInstance().getTokenGenerated(), SelectedUserLastFilter.getSharePreferenceFilter(currentActivity), RemoteValues.getRemoteValues().getUserCountry(), this, "", RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount());
                            } else {
                                Log.d("loadingWithoutAPI", "called api: 3");
                            }
                        } else {
                            Log.d("loadingWithoutAPI", "called api: 2");
                        }
                    }
                }
            }
        }*/


        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (currentActivity != null &&
                    !currentActivity.isFinishing() &&
                    !currentActivity.isDestroyed() &&
                    !checkIAP() &&
                    AppOpenAdManager.appOpenAd != null && !AdManager.isInterstitialAdShowing) {

                showAdIfAvailable(currentActivity, () -> Log.d("AppAd", "Ad shown"));
            }
        }, 500); // slight delay ensures activity is fully initialized
    }


    private void hideSystemUI(Activity activity) {
        if (activity == null) return;

        Window window = activity.getWindow();
        if (window == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.navigationBars());
                insetsController.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            View decorView = window.getDecorView();
            if (decorView != null) {
                decorView.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                );
            }
        }
    }


    private void registerConnectivityReceiver() {
        myReceiver = new MyReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(android.net.ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(myReceiver, intentFilter);
    }

    private void unregisterConnectivityReceiver() {
        try {
            if (myReceiver != null) unregisterReceiver(myReceiver);
        } catch (IllegalArgumentException e) {
            Log.e("UnregisterReceiver", "Receiver not registered", e);
        }
    }


    @Override
    public void onTerminate() {
        unregisterConnectivityReceiver();
        unregisterActivityLifecycleCallbacks(this);
        super.onTerminate();
    }

    /**
     * ActivityLifecycleCallback methods.
     */
    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        Log.d("MyAppOpenonActivityStarted", "0: ");
        currentActivity = activity;


        setUpDefaultLanguageToApp(activity);

        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);

        // Apply insets to root content view
        View content = activity.findViewById(android.R.id.content);
        if (content != null) {
            InsetsHelper.applySystemBarsInsets(content);
        }

    }

    private void setUpDefaultLanguageToApp(Activity activity) {
        if (activity != null && activity.getSharedPreferences("my_shared_pref", Context.MODE_PRIVATE) != null) {
            SharedPreferences sharedPreferences = activity.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
            if (sharedPreferences != null) {
                boolean isLanguageChanged = sharedPreferences.getBoolean("chosen_language_changed", false);
                if (!isLanguageChanged) {
                    String deviceLanguage = DeviceLanguageHelper.getDeviceLanguage(this);
                    if (deviceLanguage != null) {
                        LocaleHelper.saveLanguage(activity, deviceLanguage);
                    } else {
                        Log.e("LanguageCheck", "Device language is null, unable to save language.");
                    }
                }
            } else {
                // Handle the case where sharedPreferences is null
                Log.e("LanguageCheck", "SharedPreferences is null, unable to retrieve data.");
            }
        } else {
            Log.e("LanguageCheck", "Context is null");
        }
    }

    @Override
    public Context getBaseContext() {
        return super.getBaseContext();
    }

    @Override
    public Looper getMainLooper() {
        return super.getMainLooper();
    }

    @Override
    public Context getApplicationContext() {
        return super.getApplicationContext();
    }


    @Override
    public void onActivityPreCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        ActivityLifecycleCallbacks.super.onActivityPreCreated(activity, savedInstanceState);
    }

    @Override
    public void onActivityPostCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        ActivityLifecycleCallbacks.super.onActivityPostCreated(activity, savedInstanceState);
    }

    @Override
    public void onActivityPreStarted(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPreStarted(activity);
    }

    @Override
    public void onActivityPostStarted(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPostStarted(activity);
    }

    @Override
    public void onActivityPreResumed(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPreResumed(activity);
    }

    @Override
    public void onActivityPostResumed(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPostResumed(activity);
    }

    @Override
    public void onActivityPrePaused(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPrePaused(activity);
    }

    @Override
    public void onActivityPostPaused(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPostPaused(activity);
    }

    @Override
    public void onActivityPreStopped(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPreStopped(activity);
    }

    @Override
    public void onActivityPostStopped(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPostStopped(activity);
    }

    @Override
    public void onActivityPreSaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        ActivityLifecycleCallbacks.super.onActivityPreSaveInstanceState(activity, outState);
    }

    @Override
    public void onActivityPostSaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        ActivityLifecycleCallbacks.super.onActivityPostSaveInstanceState(activity, outState);
    }

    @Override
    public void onActivityPreDestroyed(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPreDestroyed(activity);
    }

    @Override
    public void onActivityPostDestroyed(@NonNull Activity activity) {
        ActivityLifecycleCallbacks.super.onActivityPostDestroyed(activity);
    }

    public MyAppOpen() {
        super();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
    }

    @Override
    public void registerComponentCallbacks(ComponentCallbacks callback) {
        super.registerComponentCallbacks(callback);
    }

    @Override
    public void unregisterComponentCallbacks(ComponentCallbacks callback) {
        super.unregisterComponentCallbacks(callback);
    }

    @Override
    public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
        super.registerActivityLifecycleCallbacks(callback);
    }

    @Override
    public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
        super.unregisterActivityLifecycleCallbacks(callback);
    }

    @Override
    public void registerOnProvideAssistDataListener(OnProvideAssistDataListener callback) {
        super.registerOnProvideAssistDataListener(callback);
    }

    @Override
    public void unregisterOnProvideAssistDataListener(OnProvideAssistDataListener callback) {
        super.unregisterOnProvideAssistDataListener(callback);
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {

        Log.d("MyAppOpenonActivityStarted", "9: ");
        currentActivity = activity;


        setUpDefaultLanguageToApp(activity);


    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {

        LocaleHelper.onAttach(this);
        Log.d("MyAppOpenonActivityStarted", "8: ");
        currentActivity = activity;
        hideSystemUI(activity);

    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        Log.d("MyAppOpenonActivityStarted", "7: ");
        currentActivity = activity;
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        Log.d("MyAppOpenonActivityStarted", "6: ");
        currentActivity = activity;
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        Log.d("MyAppOpenonActivityStarted", "5: ");
        currentActivity = activity;
    }

    public void onActivityDestroyed(@NonNull Activity activity) {
        if (currentActivity == activity) {
            currentActivity = null;
        }
    }


    public void showAdIfAvailable(@NonNull final Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
    }

    public boolean checkIAP() {
        // Check if the shared preferences are available
        SharedPreferences sharedPrefer = getSharedPreferences("FaceSwapMagic_Pref", MODE_PRIVATE);
        if (sharedPrefer != null) {
            boolean adspurchased = sharedPrefer.getBoolean("ITEM_OWNED", false);
            Log.d("MyAppOpenSubscribe", "Subscribe====== " + adspurchased);

            // Check if CommonMethods instance is not null
            CommonMethods commonMethods = CommonMethods.getInstance();
            if (commonMethods != null && commonMethods.isPremiumUser()) {
                adspurchased = commonMethods.isPremiumUser();
            }

            return adspurchased;
        } else {
            // Log or handle the case where shared preferences are null
            Log.e("checkIAP", "SharedPreferences is null");
            return false; // Default value when SharedPreferences is not available
        }
    }

    // API SUCCESS  CALLBACKS
    @Override
    public void onAllSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setAllFrames(result);
            /**
             API Templete issue just make it uncomment
             it will solve black screen issue
             */
        } else {
            Log.d("SplashApiData", "zx: ");
            if (Splash.splashInstance != null) {
                if (CommonMethods.getInstance() != null && Splash.splashInstance.getFailedCaseSettingAllJsonData() != null) {
                    CommonMethods.getInstance().setAllFrames(Splash.splashInstance.getFailedCaseSettingAllJsonData());
                }
            }

        }
        Log.d("SplashApiData", "1: ");
    }

    @Override
    public void onMenSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setMenFrames(result);
        }
        Log.d("SplashApiData", "2: ");

    }

    @Override
    public void onmWomenSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setWomenFrames(result);
        }
        Log.d("SplashApiData", "3: ");
    }

    @Override
    public void onmBoySuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setBoyFrames(result);
        }
        Log.d("SplashApiData", "4: ");
    }

    @Override
    public void onmGirlSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setGirlsFrames(result);
        }
        Log.d("SplashApiData", "5: ");
    }

    public void coupleSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            Log.d("ERRORCALLBACKS", "success: called");
            CommonMethods.getInstance().setCoupleJson(result);
        }
        Log.d("SplashApiData", "6: ");
    }

    @Override
    public void onCoupleError(String errorMessage) {
        Log.d("ERRORCALLBACKS", "onAllError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setCoupleJson(errorMessage);
        }
        Log.d("SplashApiData", "7: ");
    }

    @Override
    public void onAllError(String errorMessage) {

        FirebaseRemoteConfig.getInstance()
                .fetchAndActivate()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("MyAppOpenRemoteConfig", "Fetch and activate succeeded");
                        if (Splash.splashInstance != null) {
                            Splash.splashInstance.loadRemoteConfig();
                        }
                    } else {
                        Log.e("MyAppOpenRemoteConfig", "Fetch failed: " + task.getException());
                    }
                });
        Log.d("ERRORCALLBACKS", "onAllError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setAllFrames(errorMessage);
            /**
             API Templete issue just make it uncomment
             it will solve black screen issue
             */
        } else {
            if (Splash.splashInstance != null) {
                if (CommonMethods.getInstance() != null && Splash.splashInstance.getFailedCaseSettingAllJsonData() != null) {
                    CommonMethods.getInstance().setAllFrames(Splash.splashInstance.getFailedCaseSettingAllJsonData());
                }
            }
        }
        Log.d("SplashApiData", "8: ");


    }

    @Override
    public void onMenError(String errorMessage) {
        Log.d("ERRORCALLBACKS", "onMenError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setMenFrames(errorMessage);
        }
        Log.d("SplashApiData", "9: ");


    }

    @Override
    public void onWomenError(String errorMessage) {
        Log.d("ERRORCALLBACKS", "onWomenError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setWomenFrames(errorMessage);
        }
        Log.d("SplashApiData", "10: ");
    }


// API ERROR CALLBACKS

    @Override
    public void onBoyError(String errorMessage) {
        Log.d("ERRORCALLBACKS", "onBoyError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setBoyFrames(errorMessage);
        }
        Log.d("SplashApiData", "11: ");
    }

    @Override
    public void onGirlError(String errorMessage) {
        Log.d("ERRORCALLBACKS", "onGirlError: called");
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setGirlsFrames(errorMessage);
        }
        Log.d("SplashApiData", "12: ");
    }

    public interface OnShowAdCompleteListener {
        void onShowAdComplete();
    }

    public static class MyReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("MyReceiver", "onReceive: Network connectivity changed");
            mContext = context;
            if (!NetworkUtils.isNetworkAvailable(context)) {
                if (currentActivity != null) {
                    if ((currentActivity instanceof Processing) || (currentActivity instanceof FacePackProcessingActivity)) {
                        if (noInternetBottomSheet == null || !noInternetBottomSheet.isShowing()) {
                            noInternetDialog(currentActivity);
                        }
                    } else {
                        if (!(currentActivity instanceof Splash)) {
                            showCustomToast();
                        }
                    }
                }
            } else {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (noInternetBottomSheet != null && noInternetBottomSheet.isShowing()) {
                                noInternetBottomSheet.dismiss();
                            }
                        } catch (IllegalArgumentException e) {
                            e.printStackTrace();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }
                });

            }
        }
    }

    /**
     * Inner class that loads and shows app open ads.
     */
    public static class AppOpenAdManager {
        private static final String LOG_TAG = "AppOpenAdManager";
        public static AppOpenAd appOpenAd = null;
        private final Object lock = new Object(); // Object for synchronization
        public volatile boolean isLoadingAd = false;
        private volatile boolean isShowingAd = false;
        private long loadTime = 0;
        private Activity activity;

        public AppOpenAdManager() {
        }


        public void loadAd(Activity activity) {
            synchronized (lock) {
                if (isLoadingAd || isAdAvailable()) {
                    Log.d(LOG_TAG, "Ad is already loading or available");
                    return;
                }

                isLoadingAd = true;

                // Load the ad on the main UI thread
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            AdRequest request = new AdRequest.Builder().build();
                            AppOpenAd.load(activity, activity.getString(R.string.admob_appopenad), request, new AppOpenAd.AppOpenAdLoadCallback() {
                                @Override
                                public void onAdLoaded(AppOpenAd ad) {
                                    appOpenAd = ad;
                                    isLoadingAd = false;
                                    loadTime = System.currentTimeMillis();
                                    Log.d(LOG_TAG, "App open ad loaded");
                                }

                                @Override
                                public void onAdFailedToLoad(LoadAdError loadAdError) {
                                    isLoadingAd = false;
                                    Log.e(LOG_TAG, "Failed to load app open ad: " + loadAdError.getMessage());
                                }
                            });

                        }
                    });
                } else {
                    Log.e("AppOpenAdManager", "Rohith block of code issue");
                }
            }
        }


        private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
            synchronized (lock) {
                long dateDifference = System.currentTimeMillis() - loadTime;
                long numMilliSecondsPerHour = 3600000;
                return (dateDifference < (numMilliSecondsPerHour * numHours));
            }
        }

        public boolean isAdAvailable() {
            synchronized (lock) {
                return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4);
            }
        }

        public void showAdIfAvailable(@NonNull final Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
            synchronized (lock) {
                if (isShowingAd) {
                    Log.d(LOG_TAG, "The app open ad is already showing.");
                    return;
                }

                if (!isAdAvailable()) {
                    Log.d(LOG_TAG, "The app open ad is not ready yet.");
                    onShowAdCompleteListener.onShowAdComplete();
                    loadAd(activity);
                    return;
                }

                Log.d(LOG_TAG, "Will show ad.");

                appOpenAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        synchronized (lock) {
                            appOpenAd = null;
                            isShowingAd = false;
                            onShowAdCompleteListener.onShowAdComplete();
                            loadAd(activity);

                        }
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                        synchronized (lock) {
                            appOpenAd = null;
                            isShowingAd = false;
                            Log.e(LOG_TAG, "Failed to show app open ad: " + adError.getMessage());
                            onShowAdCompleteListener.onShowAdComplete();
                            loadAd(activity);
                        }
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {
                        Log.d(LOG_TAG, "App open ad shown.");
                    }
                });


                if (currentActivity != null) {
                    String currentActivityName = currentActivity.getClass().getName();

                    if (SPLASH_ACTIVITY_CLASS_NAME.equals(currentActivityName) ||
                            IN_APP_GALLERY_ACTIVITY_CLASS_NAME.equals(currentActivityName) ||
                            SAVE_ACTIVITY_NAME.equals(currentActivityName) ||
                            COMMON_ACTIVITY_NAME.equals(currentActivityName)) {

                        Log.d("MyAppOpenMoveToForeground", "Splash or Gallery or Common activity detected. Ad not required.");
                    } else {
                        if (currentActivity != null && !currentActivity.isFinishing() && !currentActivity.isDestroyed() && appOpenAd != null) {
                            appOpenAd.show(currentActivity);
                            Log.d("MyAppOpenMoveToForeground", "Ad shown successfully.");
                        } else {
                            Log.d("MyAppOpenMoveToForeground", "App open ad not loaded.");
                        }
                    }
                } else {
                    Log.d("MyAppOpenMoveToForeground", "Current activity is null.");
                }

            }
        }
    }


}

