package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static android.content.ContentValues.TAG;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.ads.mediation.admob.AdMobAdapter;
import com.google.ads.mediation.inmobi.InMobiConsent;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
 import com.google.android.gms.ads.rewarded.RewardedAd;
 import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.GoogleMobileAdsConsentManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.MyAppOpen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP.BillingSubscription;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP.ProductPrice;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ArrayListPreferenceHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FlipTextView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.LogEventsCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PackRuntimePurchaseHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UserImageSavePreferences;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity.EditImageActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackProcessingActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManagerForBottomReward;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditBackgroundsCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditStickersCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoLeftTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.HomeScreenRatingCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.MainScreenRatingCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ShowPremiumScreenCountManeger;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserLaunchCountToShowPremiumManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserSelectedStyle;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.CachedNativeAd;
import com.inmobi.sdk.InMobiSdk;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class Splash extends AppCompatActivity {


     public static Splash splashInstance;
    public static boolean isFirstTime;
    public static SharedPreferences sharedPrefer;
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);
    public ArrayList<String> productIdList = new ArrayList<>();
    public FirebaseAnalytics mFirebaseAnalytics;
    public List<String> successIds = new ArrayList<>();
    public RewardedAd rewardedAdloaded;
    public TextView trythisTextCs;
    CheckBox customCheckBox;
    GoogleMobileAdsConsentManager googleMobileAdsConsentManager;
    private BroadcastReceiver networkReceiver;
    private TextView terms, subtext, welcome, thisactionMay;
    private CardView getStarted;
    private RelativeLayout relLay;
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private ImageView splashBg, splashImageView;
    private ProgressBar progressbar;
    private TextView loading;
    private LinearLayout no_internet_lay, bottomLayOfSplashContent;
    private ProductPrice productPrice;
    private BillingSubscription billingSubscription;
    private boolean subscribed = false;
    private ConsentInformation consentInformation;
    private CardView splashImage;
     private AdView adViewBanner;
    private FlipTextView flipTextView, flipTextViewPreparingAssetes;
    private String babyToken;
    private String normalFaceSwapToken;
    private String backgroundRemovedToken;
    private String failedCaseSettingAllJsonData;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable startRunnable;


    public static Splash getInstance() {
        return splashInstance;
    }


    public String getFailedCaseSettingAllJsonData() {
        return failedCaseSettingAllJsonData;
    }

    public void setFailedCaseSettingAllJsonData(String failedCaseSettingAllJsonData) {
        this.failedCaseSettingAllJsonData = failedCaseSettingAllJsonData;
    }

    public String getBackgroundRemovedToken() {
        return backgroundRemovedToken;
    }

    public void setBackgroundRemovedToken(String backgroundRemovedToken) {
        this.backgroundRemovedToken = backgroundRemovedToken;
    }

    public String getNormalFaceSwapToken() {
        return normalFaceSwapToken;
    }

    public void setNormalFaceSwapToken(String normalFaceSwapToken) {
        this.normalFaceSwapToken = normalFaceSwapToken;
    }

    public String getBabyToken() {
        return babyToken;
    }

    public void setBabyToken(String babyToken) {
        this.babyToken = babyToken;
    }

    public String readRawResource(int resourceId, Context context) {
        StringBuilder stringBuilder = new StringBuilder();
        InputStream inputStream = context.getResources().openRawResource(resourceId);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        try {
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return stringBuilder.toString();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);


        Window window = getWindow();
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);


        splashInstance = this;


        splashBg = findViewById(R.id.splash_img);
        splashImage = findViewById(R.id.splashImage);
        splashImageView = findViewById(R.id.splashImageView);
        terms = findViewById(R.id.terms);
        subtext = findViewById(R.id.subtext);
        welcome = findViewById(R.id.welcome);
        relLay = findViewById(R.id.relLay);
        trythisTextCs = findViewById(R.id.trythisTextCs);
        getStarted = findViewById(R.id.getStarted);
        thisactionMay = findViewById(R.id.thisactionMay);
        customCheckBox = findViewById(R.id.customCheckBox);
         progressbar = findViewById(R.id.progress_bar);
        loading = findViewById(R.id.loading);
        no_internet_lay = findViewById(R.id.no_internet_lay);
        bottomLayOfSplashContent = findViewById(R.id.bottomLayOfSplashContent);





        billingSubscription = new BillingSubscription(Splash.this, Splash.this);
        productIdList.clear();
        if (productIdList != null) {
            productIdList.add("weekly_subscription");
            productIdList.add("monthly_subscription");
            productIdList.add("yearly_subscription");
        }


        subtext.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(v.getContext(), "Think Logic :: Rohith", Toast.LENGTH_SHORT).show();
                    }
                }, 10000);
                return true;
            }
        });


        preferences = getSharedPreferences("launching", Context.MODE_PRIVATE);
        editor = preferences.edit();
        isFirstTime = preferences.getBoolean("isFirstTime", true);


        initializeFlipTextView();
        setRandomImage();
//        setOnLauchAnimation();


        int launchCount = 0;
        try {
            launchCount = LogEventsCountManager.getLaunchCountOnly(Splash.this);
            switch (launchCount) {
                case 0:
                    UserImageSavePreferences.saveUserVisitCount(Splash.this, 0);
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 1);
                    break;
                case 1:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 2);
                    break;
                case 2:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 3);
                    break;
                case 3:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 4);
                    break;
                case 4:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 5);
                    break;
                case 5:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 6);
                    break;
                default:
                    LogEventsCountManager.saveUserLaunchCountPreference(Splash.this, 7);
                    break;

            }
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving launch count: ", e);
        }


        networkReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (checkInternetConnection()) {

                    productPrice = new ProductPrice(Splash.this);
                    FirebaseApp.initializeApp(Splash.this);

                    initializeMobileAdsWithConsent();

                    checkInternetAndProceed();
                    initializeMobileAdsSdk();
                    FirebaseMessaging.getInstance().subscribeToTopic("FaceSwapMagicHangover");


                    JSONObject consentObject = new JSONObject();
                    try {
                        consentObject.put(InMobiSdk.IM_GDPR_CONSENT_AVAILABLE, true);
                        consentObject.put("gdpr", "1");
                    } catch (JSONException exception) {
                        exception.printStackTrace();
                    }

                    InMobiConsent.updateGDPRConsent(consentObject);

                    if (CommonMethods.getInstance() != null) {
                        if (!CommonMethods.getInstance().isPremiumUser()) {
                            MyAppOpen.AppOpenAdManager appOpenAdManager = new MyAppOpen.AppOpenAdManager();
                            appOpenAdManager.loadAd(Splash.this);
                        }
                    }
                    mFirebaseAnalytics = FirebaseAnalytics.getInstance(Splash.this);
                    mFirebaseAnalytics.logEvent("splash_view", null);
                    if (productPrice != null) {
                        if (productIdList != null && productIdList.size() > 0) {
                            productPrice.establishConnection(Splash.this, productIdList);
                        }
                    }
                } else {


                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            splashBg.setVisibility(View.GONE);
                            progressbar.setVisibility(View.GONE);
                            loading.setVisibility(View.GONE);
                            thisactionMay.setVisibility(View.INVISIBLE);
                            trythisTextCs.setVisibility(View.VISIBLE);
                            Log.d("CheckButton", "7: ");
                            trythisTextCs.setText(R.string.no_internet_connection);
                            trythisTextCs.setBackgroundColor(getResources().getColor(R.color.red));
                            splashImage.setVisibility(View.GONE);
                            no_internet_lay.setVisibility(View.VISIBLE);
                        }
                    }, 4000);
                }
            }
        };
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkReceiver, filter);


    }


    private void initializeMobileAdsSdk() {
        Log.d("Splash ", "Mobile Ads Initialize: ");
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return;
        }

        runOnUiThread(() -> {
            MobileAds.initialize(this, initializationStatus -> {
             });
        });

        InterstitialAdManagerNew.getInstance().preloadAd(
                this,
                getString(R.string.admob_interstitial)
        );

    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && startRunnable != null) {
            handler.removeCallbacks(startRunnable);
        }
    }


    public void bannerAdShowAdUnit(FrameLayout frameLayout, String adUnit, View shimmerFrameLayout) {
        frameLayout.post(new Runnable() {
            @Override
            public void run() {
                loadBanner(frameLayout, adUnit, shimmerFrameLayout);
            }
        });
    }

    public void bannerAdShowCollapsible(Context context, View layoutShimmer, FrameLayout frameLayout, String adUnit) {
        // Find shimmer layout from included layout

        frameLayout.post(() -> {
            adViewBanner = new AdView(context);
            adViewBanner.setAdUnitId(adUnit);

            // Don't removeAllViews — preserve shimmer
            AdSize adSize = getAdSize(context, frameLayout);
            adViewBanner.setAdSize(adSize);

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isCollapsibleBannerEnabledViaSettingInSeeAll()) {
                Bundle extras = new Bundle();
                extras.putString("collapsible", "bottom");

                AdRequest adRequest = new AdRequest.Builder()
                        .addNetworkExtrasBundle(AdMobAdapter.class, extras)
                        .build();
                adViewBanner.loadAd(adRequest);

            } else {
                AdRequest adRequest = new AdRequest.Builder().build();
                adViewBanner.loadAd(adRequest);

            }
            // Add AdView below shimmer
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            frameLayout.addView(adViewBanner, params);

            adViewBanner.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    layoutShimmer.setVisibility(View.GONE);
                    layoutShimmer.setVisibility(View.GONE);
                    // Hide shimmer once ad is loaded
                    adViewBanner.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                    // Optionally hide shimmer on failure
                }
            });

        });
    }

    public void bannerAdShowCollapsible(FrameLayout frameLayout) {
        // Find shimmer layout from included layout
        ShimmerFrameLayout shimmerLayout = frameLayout.findViewById(R.id.shimmer_container_banner);
        shimmerLayout.setVisibility(View.VISIBLE);
        shimmerLayout.startShimmer();

        frameLayout.post(() -> {
            adViewBanner = new AdView(Splash.this);
            adViewBanner.setAdUnitId(getString(R.string.admob_banner));

            // Don't removeAllViews — preserve shimmer
            AdSize adSize = getAdSize(Splash.this, frameLayout);
            adViewBanner.setAdSize(adSize);

            Bundle extras = new Bundle();
            extras.putString("collapsible", "bottom");
            AdRequest adRequest = new AdRequest.Builder()
                    .addNetworkExtrasBundle(AdMobAdapter.class, extras)
                    .build();

            // Add AdView below shimmer
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            frameLayout.addView(adViewBanner, params);

            adViewBanner.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Hide shimmer once ad is loaded
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                    adViewBanner.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAdFailedToLoad(LoadAdError adError) {
                    // Optionally hide shimmer on failure
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }
            });

            adViewBanner.loadAd(adRequest);
        });
    }

    public void bannerAdShowNormal(FrameLayout frameLayout) {
        // Find shimmer layout from included layout
        ShimmerFrameLayout shimmerLayout = frameLayout.findViewById(R.id.shimmer_container_banner);
        shimmerLayout.setVisibility(View.VISIBLE);
        shimmerLayout.startShimmer();

        frameLayout.post(() -> {
            adViewBanner = new AdView(Splash.this);
            adViewBanner.setAdUnitId(getString(R.string.admob_banner));

            // Don't removeAllViews — preserve shimmer
            AdSize adSize = getAdSize(Splash.this, frameLayout);
            adViewBanner.setAdSize(adSize);

            AdRequest adRequest = new AdRequest.Builder().build();

            // Add AdView below shimmer
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            frameLayout.addView(adViewBanner, params);

            adViewBanner.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Hide shimmer once ad is loaded
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                    adViewBanner.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAdFailedToLoad(LoadAdError adError) {
                    // Optionally hide shimmer on failure
                    shimmerLayout.stopShimmer();
                    shimmerLayout.setVisibility(View.GONE);
                }
            });

            adViewBanner.loadAd(adRequest);
        });
    }


    private void loadBanner(FrameLayout frameLayout, String adUnit, View shimmerFrameLayout) {
        adViewBanner = new AdView(this);
        adViewBanner.setAdUnitId(adUnit);
        frameLayout.addView(adViewBanner);
        AdSize adSize = getAdSize(this, frameLayout);
        adViewBanner.setAdSize(adSize);
        AdRequest adRequest = new AdRequest.Builder().build();
        adViewBanner.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                shimmerFrameLayout.setVisibility(View.GONE);
            }

            @Override
            public void onAdFailedToLoad(LoadAdError adError) {
                super.onAdFailedToLoad(adError);
                // Optionally, handle ad load failure (e.g., show a placeholder)
                Log.e("BannerAd", "Ad failed to load: " + adError.getMessage());
            }
        });
        adViewBanner.loadAd(adRequest);
    }

    public AdSize getAdSize(Context context, View adContainerView) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();

        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float density = outMetrics.density;

        float adWidthPixels = adContainerView.getWidth();
        if (adWidthPixels == 0) {
            adWidthPixels = outMetrics.widthPixels;
        }
        int adWidth = (int) (adWidthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth);
    }


    private void setRandomImage() {
        int[] imageArray = {R.drawable.splash_img_1, R.drawable.splash_img_2, R.drawable.splash_img_4, R.drawable.splash_img_6};

        Random random = new Random();
        int randomImage = imageArray[random.nextInt(imageArray.length)];
        if (!holdViewsFristTime()) {
            terms.setVisibility(View.GONE);
            flipTextView.setVisibility(View.VISIBLE);
            flipTextViewPreparingAssetes.setVisibility(View.GONE);
            thisactionMay.setVisibility(View.VISIBLE);
            trythisTextCs.setText(R.string.let_s_start);
        } else {
            terms.setVisibility(View.VISIBLE);
            flipTextViewPreparingAssetes.setVisibility(View.VISIBLE);
            flipTextView.setVisibility(View.GONE);
            thisactionMay.setVisibility(View.GONE);

        }
        splashImageView.setImageResource(randomImage);
    }


    /**
     * Let's add and return our announcements
     *
     * @return
     */
    private List<String> getFlipTextData() {
        List<String> flipTexts = new ArrayList<>();
        flipTexts.add(getString(R.string.time_to_bring_your_selfies_to_the_next_level));
        flipTexts.add(getString(R.string.new_day_new_faces_let_s_swap));
        flipTexts.add(getString(R.string.ready_to_explore_more_fun_faces));
        flipTexts.add(getString(R.string.turn_ordinary_photos_into_extraordinary_swaps));
        flipTexts.add(getString(R.string.transform_your_selfies_into_extraordinary));
        flipTexts.add(getString(R.string.unlock_a_world_of_face_swapping_fun_today));
        flipTexts.add(getString(R.string.elevate_your_photo_game_with_our_face_swap_magic));
        flipTexts.add(getString(R.string.discover_endless_possibilities_with_every_face_swap));
        flipTexts.add(getString(R.string.unleash_your_creativity_swap_faces_and_have_a_blast));
        flipTexts.add(getString(R.string.from_ordinary_to_extraordinary_the_face_swap_revolution));
        flipTexts.add(getString(R.string.take_your_selfies_to_new_heights_with_amazing_face_swaps));
        flipTexts.add(getString(R.string.get_ready_for_a_new_level_of_fun_with_face_swaps));
        flipTexts.add(getString(R.string.reimagine_your_photos_with_our_incredible_face_swap));
        flipTexts.add(getString(R.string.turn_your_images_into_playful_masterpieces));


        return flipTexts;
    }

    /**
     * Let's now initialize our flipTextView
     */
    private void initializeFlipTextView() {
        flipTextView = findViewById(R.id.flipTextViewXML);
        flipTextViewPreparingAssetes = findViewById(R.id.flipTextViewPreparingAssetes);
        if (isCalledOnce()) {
            flipTextView.addFlipDataLogic(getFlipTextData(), Splash.this);
            flipTextViewPreparingAssetes.addFlipDataLogic(getFlipTextData(), Splash.this);
        } else {
            flipTextView.addFlipDataLogic(getFlipTextData());
            flipTextViewPreparingAssetes.addFlipDataLogic(getFlipTextData());
        }
        flipTextViewPreparingAssetes.startFlipping();
        flipTextView.startFlipping();
    }


    public boolean checkSubscription() {

        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                // Check if the billingSubscription is initialized and restore purchases
                if (billingSubscription != null) {
                    billingSubscription.restorePurchases(Splash.this);
                }

                // Retrieve the subscription status from SharedPreferences
                sharedPrefer = getSharedPreferences("FaceSwapMagic_Pref", MODE_PRIVATE);
                subscribed = sharedPrefer.getBoolean("GO_PREMIUM", false);

                // Log events and handle UI changes based on subscription status
                if (subscribed) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().disableAds();
                    }
                } else {
                }
            }
        });


        return subscribed;

    }


    private void setGetStatred() {


        if (callGetStaredOnce()) {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setSecondLaunch(false);
            }
            progressbar.setVisibility(View.GONE);
            trythisTextCs.setVisibility(View.VISIBLE);
            Log.d("CheckButton", "9: ");
            flipTextViewPreparingAssetes.setVisibility(View.GONE);
            thisactionMay.setVisibility(View.VISIBLE);
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                thisactionMay.setText(R.string.change_your_look_change_your_story);
            } else {
                thisactionMay.setText(R.string.this_action_may_contain_ads);
            }
        } else {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setSecondLaunch(true);
            }
            progressbar.setVisibility(View.GONE);
            trythisTextCs.setVisibility(View.VISIBLE);
            flipTextViewPreparingAssetes.setVisibility(View.GONE);
            thisactionMay.setVisibility(View.VISIBLE);
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                thisactionMay.setText(R.string.change_your_look_change_your_storyy);
            } else {
                thisactionMay.setText(R.string.this_action_may_contain_ads);
            }
        }


        getStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (!checkInternetConnection()) {
                    Toast.makeText(Splash.this, getString(R.string.please_turn_on_internet), Toast.LENGTH_SHORT).show();
                    return;
                }


                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().isUserClickedOnVideoNotificationFromSplash()) {
                        setVideoFlowIntent();
                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "video_notification_clicked_from_splash");
                    } else if (CommonMethods.getInstance().isUserClicksOnBabyPredictionNotification()) {
                        setBabyFlowFromSplash();
                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "baby_prediction_notification_clicked_from_splash");
                    } else if (CommonMethods.getInstance().isUserClicksOnFacePackNotification()) {
                        setFacePackIntent();
                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "face_pack_notification_clicked_from_splash");
                    } else if (CommonMethods.getInstance().isUserClicksOnNormalFaceNotification()) {
                        Log.d("directFlowWorking", "1: ");
                        setIntentActionForNormalFaceSwap();
                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "normal_face_swap_notification_clicked_from_splash");
                    } else if (CommonMethods.getInstance().isUserClicksOnBackgroundRemovedNotification()) {
                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "background_removed_notification_clicked_from_splash");
                        clickedBackgroundImageNotification();
                    } else {
                        if (navigateToHomeScreenFrist()) {
                            boolean isChecked = customCheckBox.isChecked();
                            if (isChecked) {
                                Intent intent = null;
                                if (RemoteValues.getRemoteValues().isEnableLanguageScreen()) {
                                    MyFirebaseLogEvents.logCustomEvent(Splash.this, "language_selection_started_from_splash");
                                    intent = new Intent(Splash.this, LanguageSelection.class);
                                    intent.putExtra("from", "Splash");
                                    intent.putExtra("getStarted", true);
                                    startActivity(intent);
                                    finish();
                                } else if (RemoteValues.getRemoteValues().isEnableTutorialScreen()) {
                                    MyFirebaseLogEvents.logCustomEvent(Splash.this, "tutorial_screen_started_from_splash");
                                    intent = new Intent(Splash.this, Tutorial.class);
                                    intent.putExtra("from", "Splash");
                                    intent.putExtra("getStarted", true);
                                    startActivity(intent);
                                    finish();
                                } else if (RemoteValues.getRemoteValues().enablePremiumAfterTutorial()) {
                                    MyFirebaseLogEvents.logCustomEvent(Splash.this, "premium_screen_started_from_splash");
                                    intent = new Intent(Splash.this, PremiumScreen.class);
                                    intent.putExtra("from", "Splash");
                                    startActivity(intent);
                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                    finish();
                                } else {
                                    MyFirebaseLogEvents.logCustomEvent(Splash.this, "home_screen_started_from_splash");
                                    Intent goHome = new Intent(Splash.this, HomeActivity.class);
                                    goHome.putExtra("from", "Splash");
                                    startActivity(goHome);
                                    finish();
                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                }

                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            } else {
                                Snackbar snackbar = Snackbar.make(v, "Please accept Terms & Conditions", 400);
                                View snackbarView = snackbar.getView();
                                snackbarView.setBackgroundColor(ContextCompat.getColor(Splash.this, R.color.red));
                                snackbar.show();
                            }
                        } else {
                            if (RemoteValues.getRemoteValues().isEnableDirectPremiumScreenFlowFromSplashDepdsCount()) {
                                if (RemoteValues.getRemoteValues().getGoPremiumCountFromTutorial() != -1 && RemoteValues.getRemoteValues().getGoPremiumCountFromTutorial() > 0) {
                                    int lauchCount = UserLaunchCountToShowPremiumManager.getVisitCount(Splash.this);
                                    if (lauchCount > 0 && lauchCount % RemoteValues.getRemoteValues().getGoPremiumCountFromTutorial() == 0) {
                                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "premium_screen_on_count_started_from_splash");
                                        Intent intent = new Intent(Splash.this, PremiumScreen.class);
                                        intent.putExtra("fromTutorialTo", "PremiumClass");
                                        startActivity(intent);
                                        finish();
                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                                    } else {
                                        MyFirebaseLogEvents.logCustomEvent(Splash.this, "home_screen_started_from_splash_after_count");
                                        Intent intent = new Intent(Splash.this, HomeActivity.class);
                                        intent.putExtra("from", "Splash");
                                        startActivity(intent);
                                        finish();
                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);


                                    }
                                }
                            } else {
                                MyFirebaseLogEvents.logCustomEvent(Splash.this, "home_screen_started_from_splash_after_final");
                                Intent intent = new Intent(Splash.this, HomeActivity.class);
                                intent.putExtra("from", "Splash");
                                startActivity(intent);
                                finish();
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            }

                        }

                    }


                }

                finish();

            }

        });
        Context localizedContext = LocaleHelper.onAttach(Splash.this);

        welcome.setText(localizedContext.getString(R.string.welcome_to));

        subtext.setText(localizedContext.getString(R.string.faceswap_magic));
        terms.setText(localizedContext.getString(R.string.by_continuing_you_accept_our_terms_amp_conditions_and_nacknowledge_receipt_of_our_privacy_policy));

        SpannableStringBuilder builder = new SpannableStringBuilder();

        String text = localizedContext.getString(R.string.by_continuing_you_accept_our_terms_amp_conditions_and_nacknowledge_receipt_of_our_privacy_policy);

        builder.append(text);

        int termsStart = text.indexOf(localizedContext.getString(R.string.terms_conditions));
        int termsEnd = termsStart + localizedContext.getString(R.string.terms_conditions_new).length();

        int privacyStart = text.indexOf(localizedContext.getString(R.string.privacy_policy));
        int privacyEnd = privacyStart + localizedContext.getString(R.string.privacy_policy_new).length();

        ClickableSpan termsClickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                showWebView("T&C");
            }
        };

        ClickableSpan privacyClickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                showWebView("PRIVACY_POLICY");
            }
        };
        int whiteColor = Color.WHITE;

        // Ensure termsStart and termsEnd are within bounds
        if (termsStart >= 0 && termsEnd <= builder.length() && termsStart <= termsEnd) {
            builder.setSpan(termsClickableSpan, termsStart, termsEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new UnderlineSpan(), termsStart, termsEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new ForegroundColorSpan(whiteColor), termsStart, termsEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Ensure privacyStart and privacyEnd are within bounds
        if (privacyStart >= 0 && privacyEnd <= builder.length() && privacyStart <= privacyEnd) {
            builder.setSpan(privacyClickableSpan, privacyStart, privacyEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new UnderlineSpan(), privacyStart, privacyEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new ForegroundColorSpan(whiteColor), privacyStart, privacyEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        terms.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        terms.setText(builder);

        customCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updateCardView(isChecked);
            }
        });


        if (RemoteValues.getRemoteValues() != null) {
            int delay = RemoteValues.getRemoteValues().getSplashInternalDelay() * 1000;
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {

                }
            }, delay);
        }


    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    private void updateCardView(boolean isChecked) {
        if (isChecked) {
            getStarted.setForeground(null);
        } else {
            getStarted.setForeground(new ColorDrawable(Color.parseColor("#B7000000")));
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }


    public void assignDefaultValues() {
        RemoteValues.getRemoteValues().setMainUrl("");
        RemoteValues.getRemoteValues().setSubUrl("");
        CommonMethods.getInstance().setSaveActivityRunning(false);
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setSelectedCatNameForImage("all");
        }
        loadRemoteConfig();
    }

    public void loadRemoteConfig() {
        FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
        // Set minimum fetch interval to 0 to always fetch fresh values
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0)
                .build();
        remoteConfig.setConfigSettingsAsync(configSettings);
        remoteConfig.fetchAndActivate()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        if (RemoteValues.getRemoteValues() != null && CommonMethods.getInstance() != null) {
                            int splashInternalDelay = (int) remoteConfig.getLong("splashInternalDelay");
                            RemoteValues.getRemoteValues().setSplashInternalDelay(splashInternalDelay);


                            CommonScreenAdCountManager.setVisitCount(Splash.this, 0);
                            EditBackgroundsCountManagerForIntAd.setVisitCount(Splash.this, 0);
                            EditStickersCountManagerForIntAd.setVisitCount(Splash.this, 0);
                            MainScreenRatingCountManager.setVisitCount(Splash.this, 0);
                            HomeScreenRatingCountManager.setVisitCount(Splash.this, 0);
                            UserLaunchCountToShowPremiumManager.setVisitCount(Splash.this, 1);
                            CommonScreenAdCountManagerForBottomReward.setVisitCount(Splash.this, 0);
                            ShowPremiumScreenCountManeger.setVisitCount(Splash.this, 0);
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setBottomSelectedMenu("FaceMagicFragment");
                                CommonMethods.getInstance().setAiAvatarsFrames(remoteConfig.getString("aiAvatarsjson"));
                                CommonMethods.getInstance().setAiPortraitFrames(remoteConfig.getString("aiPotraitsjson"));
                                RemoteValues.getRemoteValues().setSortingChanged(false);
                                CommonMethods.getInstance().setSaveActivityRunning(false);
                                CommonMethods.getInstance().setPurchasedPackedSaveClick(false);
                                //above value handled for handle sorting issue we are not handling from remove config.
                            }
                            String urlsJson = remoteConfig.getString("URLsJson");
                            try {

                                JSONObject jsonObject = new JSONObject(urlsJson);
                                String aiAvatarMainUrl = jsonObject.getString("aiAvatarMainUrl");
                                String aiAvatarSubUrl = jsonObject.getString("aiAvatarSubUrl");
                                String mainUrl = jsonObject.getString("mainUrl");
                                String subUrl = jsonObject.getString("subUrl");
                                String videoSwapNormalUserMainUrl = jsonObject.getString("videoSwapNormalUserMainUrl");
                                String videoSwapNormalUserTokenUrl = jsonObject.getString("videoSwapNormalUserTokenUrl");
                                RemoteValues.getRemoteValues().setFaceSwapMainUrl(mainUrl);
                                RemoteValues.getRemoteValues().setFaceSwapTokenUrl(subUrl);

                                RemoteValues.getRemoteValues().setVideoSwapNormalUserMainUrl(videoSwapNormalUserMainUrl);
                                RemoteValues.getRemoteValues().setVideoSwapNormalUserTokenUrl(videoSwapNormalUserTokenUrl);


                                RemoteValues.getRemoteValues().setAiAvatarMainUrl(aiAvatarMainUrl);
                                RemoteValues.getRemoteValues().setAiAvatarSubUrl(aiAvatarSubUrl);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            String timeJson = remoteConfig.getString("timeToWaitJson");


                            String appPrmontionJson = remoteConfig.getString("appPrmontionJson");

                            try {
                                JSONObject appPrmontionHomeJson = new JSONObject(appPrmontionJson);
                                RemoteValues.getRemoteValues().setEnableAppPromotionalBannerInHome(appPrmontionHomeJson.getBoolean("enableAppPromotionalBannerInHome"));
                                RemoteValues.getRemoteValues().setPromotionBannerUrl(appPrmontionHomeJson.getString("promptingBannerUrl"));
                                RemoteValues.getRemoteValues().setPromotionAppUrl(appPrmontionHomeJson.getString("prmotingAppUrl"));


                            } catch (Exception e) {
                                Log.d("finalResultToCHeck", "onComplete: " + e.getMessage());
                                e.printStackTrace();
                            }

                            try {
                                JSONObject jsonObject = new JSONObject(timeJson);
                                RemoteValues.getRemoteValues().setTimeToWaitForAIAvatar(jsonObject.getInt("timeToWaitForAIAvatar"));
                                RemoteValues.getRemoteValues().setTimeToWaitForAIPortrait(jsonObject.getInt("timeToWaitForAIPortrait"));
                                RemoteValues.getRemoteValues().setTimeToWaitForAIFaceSwap(jsonObject.getInt("timeToWaitForAIFaceSwap"));
                                RemoteValues.getRemoteValues().setTimeToWaitForAIVideo(jsonObject.getInt("timeToWaitForAIVideo"));

                            } catch (Exception e) {
                                Log.d("finalResultToCHeck", "onComplete: " + e.getMessage());
                                e.printStackTrace();
                            }


                            String facePadding = remoteConfig.getString("facePadding");
                            JSONObject facePaddingJsonObj = null;


                            try {
                                JSONObject facePaddingObj = new JSONObject(facePadding);
                                facePaddingJsonObj = facePaddingObj.getJSONObject("FacePadding");
                                int leftFacePadding = facePaddingJsonObj.getInt("leftFacePadding");
                                int rightFacePadding = facePaddingJsonObj.getInt("rightFacePadding");
                                int topFacePadding = facePaddingJsonObj.getInt("topFacePadding");
                                int bottomFacePadding = facePaddingJsonObj.getInt("bottomFacePadding");


                                // Set the padding values to your RemoteValues
                                RemoteValues.getRemoteValues().setLeftFacePadding(leftFacePadding);
                                RemoteValues.getRemoteValues().setRightFacePadding(rightFacePadding);
                                RemoteValues.getRemoteValues().setTopFacePadding(topFacePadding);
                                RemoteValues.getRemoteValues().setBottomFacePadding(bottomFacePadding);


                            } catch (JSONException e) {
                                Log.d("finalResultToCheck", "padding JSON: " + e.getMessage());
                                e.printStackTrace();
                            }

                            RemoteValues.getRemoteValues().setEnableIntAfterAdding1stPhotoInCS(remoteConfig.getBoolean("enableIntAfterAddingFirstPhotoInCS"));

                            RemoteValues.getRemoteValues().setShowIntAfterSelectingPhotoForFacePackInGenderScreen(remoteConfig.getBoolean("showIntAfterSelectingPhotoForFacePackInGenderScreen"));

                            RemoteValues.getRemoteValues().setRemoveBGAPIUrl(remoteConfig.getString("removeBGMainAPIUrl"));
                            RemoteValues.getRemoteValues().setRemoveBGTokenUrl(remoteConfig.getString("removeBGTokenUrl"));
                            RemoteValues.getRemoteValues().setEnableEditInResultScreen(remoteConfig.getBoolean("enableEditInResultScreen"));
                            RemoteValues.getRemoteValues().setEnableRemoveBackgrounInEditActivity(remoteConfig.getBoolean("enableRemoveBackgrounInEditActivity"));
                            RemoteValues.getRemoteValues().setStopAppOpenAdInInappGallery(remoteConfig.getBoolean("stopAppOpenAdInInappGallery"));

                            RemoteValues.getRemoteValues().setTemplateAPI(remoteConfig.getString("TemplateAPI"));
                            RemoteValues.getRemoteValues().setTempAPIAppId(remoteConfig.getString("tempAPIAppIdV144"));

                            RemoteValues.getRemoteValues().setEnableTempleteFromAPI(remoteConfig.getBoolean("enableTempleteFromAPIV84"));
                            RemoteValues.getRemoteValues().setEnableHomeScreenTopCards(remoteConfig.getBoolean("enableHomeScreenTopCards"));

                            RemoteValues.getRemoteValues().setEnableNativeADInFutureBabyScreen(remoteConfig.getBoolean("enableNativeADInFutureBabyScreen"));
                            RemoteValues.getRemoteValues().setFutureBabyMainUrl(remoteConfig.getString("futureBabyMainUrlV64"));
                            RemoteValues.getRemoteValues().setFutureBabyTokenUrl(remoteConfig.getString("futureBabyTokenUrlV64"));

                            RemoteValues.getRemoteValues().setChangeThreadInPushNotificationClass(remoteConfig.getBoolean("changeThreadInPushNotificationClass"));

                            RemoteValues.getRemoteValues().setEnableNativeADinSaveScreenBetweenItem(remoteConfig.getBoolean("enableNativeADinSaveScreenBetweenItem"));

                            RemoteValues.getRemoteValues().setEnableLanguageScreenInterstitialFromSplash(remoteConfig.getBoolean("enableLanguageScreenInterstitialFromSplash"));
                            RemoteValues.getRemoteValues().setEnableCollapsibleOrNormalBannerInSeeAll(remoteConfig.getBoolean("enableCollapsibleOrNormalBannerInSeeAll"));
                            RemoteValues.getRemoteValues().setEnableResultScreenBottomRecyclerView(remoteConfig.getBoolean("enableResultScreenBottomRecyclerView"));


                            RemoteValues.getRemoteValues().setStopAnimationInHome(remoteConfig.getBoolean("stopAnimationInHomeAdapter"));


                            int goPremiumCountFromTutorial = (int) remoteConfig.getLong("goPremiumCountFromTutorial");
                            int onLaunchAPICount = (int) remoteConfig.getLong(
                                    "newonLaunchAPITemplateCount");

                            RemoteValues.getRemoteValues().setOnLaunchAPITemplateCount(onLaunchAPICount);
                            RemoteValues.getRemoteValues().setGoPremiumCountFromTutorial(goPremiumCountFromTutorial);
                            RemoteValues.getRemoteValues().setHomeScreenFilterDialogJson(remoteConfig.getString("homeScreenFilterDialogJson"));


                            RemoteValues.getRemoteValues().setEnablePremiumAfterTutorial(remoteConfig.getBoolean("enablePremiumScreenAfterTutorialV58"));

                            RemoteValues.getRemoteValues().setFacePackJson(remoteConfig.getString("facePackJson"));
                            RemoteValues.getRemoteValues().setNativePlaceSliderJson(remoteConfig.getString("nativePlaceSliderJson"));
                            RemoteValues.getRemoteValues().setOnLaunchInterstitial(remoteConfig.getBoolean("onLaunchInterstitial"));
                            RemoteValues.getRemoteValues().setExitNative(remoteConfig.getBoolean("exitNative"));
                            RemoteValues.getRemoteValues().setTrythisNative(remoteConfig.getBoolean("trythisNative"));
                            RemoteValues.getRemoteValues().setGallerydialogNative(remoteConfig.getBoolean("gallerydialogNative"));
                            RemoteValues.getRemoteValues().setSelectedImageInterstitial(remoteConfig.getBoolean("selectedImageInterstitial"));
                            RemoteValues.getRemoteValues().setGetStartedInterstitial(remoteConfig.getBoolean("getStartedInterstitial"));
                            RemoteValues.getRemoteValues().setGetStartedInterstitialNew(remoteConfig.getBoolean("getStartedInterstitialNew"));
                            RemoteValues.getRemoteValues().setSelectedImageNative(remoteConfig.getBoolean("selectedImageNative"));
                            RemoteValues.getRemoteValues().setProcessingNative(remoteConfig.getBoolean("processingNative"));
                            RemoteValues.getRemoteValues().setOnbackclickConfirmationNative(remoteConfig.getBoolean("onbackclickConfirmationNative"));
                            RemoteValues.getRemoteValues().setResultBanner(remoteConfig.getBoolean("resultBanner"));
                            RemoteValues.getRemoteValues().setSaveInterstitial(remoteConfig.getBoolean("saveInterstitial"));
                            RemoteValues.getRemoteValues().setSaveNative(remoteConfig.getBoolean("saveNative"));
                            RemoteValues.getRemoteValues().setInAppReview(remoteConfig.getBoolean("inAppReview"));
                            RemoteValues.getRemoteValues().setFreeTrail(remoteConfig.getBoolean("freeTrail"));
                            RemoteValues.getRemoteValues().setUpdateText(remoteConfig.getString("updateText"));
                            int maxFeatureUsageLimit = (int) remoteConfig.getLong("dailylimit");
                            RemoteValues.getRemoteValues().setMaxLimit(maxFeatureUsageLimit);
                            RemoteValues.getRemoteValues().setNativeHomeAdapter(remoteConfig.getBoolean("enableAppPromotionalBannerInHome"));
                            RemoteValues.getRemoteValues().setEnableRewardedInterstitial(remoteConfig.getBoolean("enableRewardedInterstitial"));
                            int commonScreenCountOfInterstitial = (int) remoteConfig.getLong("commonScreenCountOfInterstitialV58");
                            RemoteValues.getRemoteValues().setCommonScreenCountOfInterstitial(commonScreenCountOfInterstitial);
                            int swapCountBeforeSubscriptionPrompt = (int) remoteConfig.getLong("swapCountBeforeSubscriptionPrompt");
                            RemoteValues.getRemoteValues().setSwapCountBeforeSubscriptionPrompt(swapCountBeforeSubscriptionPrompt);
                            int mainscreenSrollerCount = (int) remoteConfig.getLong("mainscreenSrollerCount");

                            RemoteValues.getRemoteValues().setMainscreenSrollerCount(mainscreenSrollerCount);


                            RemoteValues.getRemoteValues().setEnableRewardAdWhileSaving(remoteConfig.getBoolean("enableRewardAdWhileSaving"));


                            RemoteValues.getRemoteValues().setCommonScreenInterstitial(remoteConfig.getBoolean("isCommonScreenInterstitialV58"));
                            RemoteValues.getRemoteValues().setInterstitialAfterApplyingFilter(remoteConfig.getBoolean("isInterstitialAfterApplyingFilter"));
                            RemoteValues.getRemoteValues().setNativeAdOnFilterDialog(remoteConfig.getBoolean("isNativeAdOnFilterDialog"));
                            RemoteValues.getRemoteValues().setEnableMothlySubscription(remoteConfig.getBoolean("enableMothlySubscription"));
                            RemoteValues.getRemoteValues().setCreationInterstitial(remoteConfig.getBoolean("isCreationInterstitial"));
                            RemoteValues.getRemoteValues().setEnableSortinglayoutInHome(remoteConfig.getBoolean("enableSortinglayoutInHome"));
                            RemoteValues.getRemoteValues().setWeeklyHighlight(remoteConfig.getBoolean("weeklyHighlight"));
                            RemoteValues.getRemoteValues().setEnableFacePackTab(remoteConfig.getBoolean("enableFacePackTab"));
                            RemoteValues.getRemoteValues().setEnableSortingLayInMainScreen(remoteConfig.getBoolean("enableSortingLayInSeeAllScreen"));
                            int appversion = (int) remoteConfig.getLong("appversion");
                            RemoteValues.getRemoteValues().setAppVersion(appversion);
                            int showRating = (int) remoteConfig.getLong("showRating");
                            int showRatingHomeAndMainScreen = (int) remoteConfig.getLong("showRatingHomeAndMain");
                            RemoteValues.getRemoteValues().setShowRatingHomeAndMainScreen(showRatingHomeAndMainScreen);
                            RemoteValues.getRemoteValues().setShowRating(showRating);
                            RemoteValues.getRemoteValues().setWatermarkReward(remoteConfig.getBoolean("watermarkReward"));
                            RemoteValues.getRemoteValues().setLanguageNative(remoteConfig.getBoolean("languageNative"));
                            RemoteValues.getRemoteValues().setSetMessage(remoteConfig.getBoolean("messageOnMainScreen"));
                            RemoteValues.getRemoteValues().setEnableHomeScreenFilerDialog(remoteConfig.getBoolean("enableHomeScreenFilerDialogFB"));
                            RemoteValues.getRemoteValues().setEnableNativeAdInViewPagerCommonScreen(remoteConfig.getBoolean("enableNativeAdInViewPagerCommonScreen"));
                            int nativeAdCountInViewPager = (int) remoteConfig.getLong("nativeAdCountInViewPager");
                            RemoteValues.getRemoteValues().setNativeAdCountInViewPager(nativeAdCountInViewPager);
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setSelectedCatNameForImage("all");
                            }
                            UserSelectedStyle.saveSharePreference(Splash.this, "all");
                            RemoteValues.getRemoteValues().setVideoSwapEnable(remoteConfig.getBoolean("isVideoSwapEnable"));
                            RemoteValues.getRemoteValues().setEnableBannerAdInSplash(remoteConfig.getBoolean("enableBannerAdInSplash"));

                            RemoteValues.getRemoteValues().setEnableBannerAdinEdit(remoteConfig.getBoolean("enableBannerAdinEdit"));
                            RemoteValues.getRemoteValues().setCollapsibleBannerEnabledViaSettingInSeeAll(remoteConfig.getBoolean("enableCollapsibleBannerViaSettingInSeeAll"));
                            RemoteValues.getRemoteValues().setEnableONBLocally(remoteConfig.getBoolean("enableONBLocally"));
                            RemoteValues.getRemoteValues().setDefaultfcmToken(remoteConfig.getString("defaultfcmToken"));
                            RemoteValues.getRemoteValues().setDefaultAppcheck(remoteConfig.getString("defaultAppcheckToken"));
                            int fcmInternalDelay = (int) remoteConfig.getLong("fcmInternalDelayToNavigateResultScreen");
                            RemoteValues.getRemoteValues().setFcmInternalDelayToNavigateResultScreen(fcmInternalDelay);
                            int queueSizeToShowMessage = (int) remoteConfig.getLong("QueueSizeToShowMessage");
                            RemoteValues.getRemoteValues().setQueueSizeToShowMessage(queueSizeToShowMessage);


                            int timetoWait = (int) remoteConfig.getLong("timeToWait");


                            RemoteValues.getRemoteValues().setTimeToWait(timetoWait);
                            int timeToWaitForFacepack2ndReq = (int) remoteConfig.getLong("timeToWaitForFacepack2ndReq");
                            RemoteValues.getRemoteValues().setTimeToWaitForFacepack2ndReq(timeToWaitForFacepack2ndReq);
                            int applyFilterBottomSheetCount = (int) remoteConfig.getLong("applyFilterBottomSheetAdCount");
                            RemoteValues.getRemoteValues().setApplyFilterBottomSheetAdCount(applyFilterBottomSheetCount);
                            int commonScreenCountToShowRewardDialog = (int) remoteConfig.getLong("commonScreenCountToShowRewardBottomDialog");
                            RemoteValues.getRemoteValues().setCommonScreenCountToShowRewardDialog(commonScreenCountToShowRewardDialog);
                            RemoteValues.getRemoteValues().setPreMiumCategoriesName(remoteConfig.getString("preMiumCategoriesName"));
                            RemoteValues.getRemoteValues().setPremiumImageCategoryNmae(remoteConfig.getString("preMiumCategoriesName"));
                            RemoteValues.getRemoteValues().setPremiumVideoCatNameResultScreen(remoteConfig.getString("premiumVideoCatName"));
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setRestictFilterDialog(false);
                                CommonMethods.getInstance().setRestictFilterDialogHome(true);
                            }
                            RemoteValues.getRemoteValues().setEnableVideoPremiumDialogInResult(remoteConfig.getBoolean("enableVideoPremiumDialogInResult"));
                            RemoteValues.getRemoteValues().setEnableImagePremiumDialogInResult(remoteConfig.getBoolean("enableImagePremiumDialogInResult"));
                            RemoteValues.getRemoteValues().setEnableAppOpenAdInGetStarted(remoteConfig.getBoolean("enableAppOpenAdInGetStarted"));
                            RemoteValues.getRemoteValues().setEnableAppOpenAdInHomeScreen(remoteConfig.getBoolean("enableAppOpenAdInHomeScreen"));
                            int getFcmInternalDelayToNavigatePackResultScreen = (int) remoteConfig.getLong("fcmInternalDelayToNavigatePackResultScreen");
                            RemoteValues.getRemoteValues().setFcmInternalDelayToNavigatePackResultScreen(getFcmInternalDelayToNavigatePackResultScreen);

                            int freeVideoTrialCount = (int) remoteConfig.getLong("freeVideoTrialCount");
                            RemoteValues.getRemoteValues().setFreeVideoTrialCount(freeVideoTrialCount);

                            if (setVideoCountAtFristTimeOnce()) {
                                FreeVideoLeftTrialCountManager.setVisitCount(Splash.this, freeVideoTrialCount);
                            }


                            RemoteValues.getRemoteValues().setEnableFreeVideoSwapFlow(remoteConfig.getBoolean("enableFreeVideoSwapFlow"));
                            RemoteValues.getRemoteValues().setEnableVideoTab(remoteConfig.getBoolean("enableVideoTab"));
                            RemoteValues.getRemoteValues().setEnableRewardAdWhileEditSaving(remoteConfig.getBoolean("enableRewardAdWhileEditSaving"));


                            RemoteValues.getRemoteValues().setEnableVideoInTutorialScreen(remoteConfig.getBoolean("enableVideoInTutorialScreen"));


                            RemoteValues.getRemoteValues().setEnableTutorialInCommonScreen(remoteConfig.getBoolean("enableTutorialInCommonScreen"));
                            RemoteValues.getRemoteValues().setEnableAnimationInLanguageScreen(remoteConfig.getBoolean("enableAnimationInLanguageScreen"));
                            RemoteValues.getRemoteValues().setEnableHomeScreenTutorial(remoteConfig.getBoolean("enableHomeScreenTutorial"));

                            RemoteValues.getRemoteValues().setEnableSearchBoxInLanguage(remoteConfig.getBoolean("enableSearchBoxInLanguage"));


                            RemoteValues.getRemoteValues().setEnableSettingScreenTutorial(remoteConfig.getBoolean("enableSettingScreenTutorial"));
                            RemoteValues.getRemoteValues().setEnableLanguageScreen(remoteConfig.getBoolean("enableLanguageScreenV144"));


                            RemoteValues.getRemoteValues().setEnableTutorialScreen(remoteConfig.getBoolean("enableTutorialScreenV58"));
                            RemoteValues.getRemoteValues().setEnableADPrivacyInsetting(remoteConfig.getBoolean("enableADPrivacyInsetting"));


                            RemoteValues.getRemoteValues().setEnableDirectPremiumScreenFlowFromSplashDepdsCount(remoteConfig.getBoolean("enableDirectPremiumScreenFlowFromSplashDepdsCount"));

                            RemoteValues.getRemoteValues().setOurAppsJson(remoteConfig.getString("ourAppsJson"));
                            RemoteValues.getRemoteValues().setOurAppJsonVijay(remoteConfig.getString("ourAppJsonVijay"));


                            RemoteValues.getRemoteValues().setImageFromLoacl(remoteConfig.getBoolean("imageFromLocal"));
                            RemoteValues.getRemoteValues().setEnableFullNative(remoteConfig.getBoolean("enableFullNative"));
                            RemoteValues.getRemoteValues().setEnableHand(remoteConfig.getBoolean("enableHand"));


                            SharedPreferences prefs = getSharedPreferences("AppPrefss", MODE_PRIVATE);
                            boolean isFirstLaunch = prefs.getBoolean("isFirstLaunchh", true);

                            if(isFirstLaunch){
                                Log.d("Splash OB", "loading On Board Ads: ");
                                CachedNativeAd.preloadNativeAdOB1(
                                        Splash.this,
                                        "ca-app-pub-9569880823887785/6297558843");
                                CachedNativeAd.preloadNativeAdOB2(
                                        Splash.this,
                                        "ca-app-pub-9569880823887785/8632078141");
                                CachedNativeAd.preloadNativeAdOB3(
                                        Splash.this,
                                        "ca-app-pub-9569880823887785/7318996472");
                            }

                            if (isFirstLaunch && remoteConfig.getBoolean("enableFullNative")) {
                                CachedNativeAd.preloadNativeAdFull(Splash.this, "ca-app-pub-9569880823887785/1788592293");
                            }

                            RemoteValues.getRemoteValues().setOnboarding_pages_config(remoteConfig.getString("onboarding_pages_config"));
                            preloadImagesFromJson(remoteConfig.getString("onboarding_pages_config"));


                            RemoteValues.getRemoteValues().setEnableScrollFilterDialogInHomeScreen(remoteConfig.getBoolean("enableScrollFilterDialogInHomeScreen"));
                            RemoteValues.getRemoteValues().setDisableOurAppsInSettings(remoteConfig.getBoolean("disableOurAppsInSettings"));

                            //new keys
                            RemoteValues.getRemoteValues().setEnableInAppGalleryFlow(remoteConfig.getBoolean("enableInAppGalleryFlow"));
                            RemoteValues.getRemoteValues().setEnableCoupleCategory(remoteConfig.getBoolean("enableCoupleCategoryInDialog"));
                            RemoteValues.getRemoteValues().setEnableSmallNativeAdInAppGallery(remoteConfig.getBoolean("enableSmallNativeAdInAppGallery"));


                            if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getOurAppJsonVijay() != null) {
                                CommonMethods.getInstance().setOurAppJson(RemoteValues.getRemoteValues().getOurAppJsonVijay());
                            }

                            getAPPCheckAndFCM();


                            RemoteValues.getRemoteValues().setBackgroundJson(remoteConfig.getString("backgroundJson"));
                            RemoteValues.getRemoteValues().setStickerJson(remoteConfig.getString("stickerJson"));


                            RemoteValues.getRemoteValues().setUserCountry(remoteConfig.getString("userCountry"));


                            RemoteValues.getRemoteValues().setSkintone(remoteConfig.getString("skintone"));
                            setFailedCaseSettingAllJsonData(remoteConfig.getString("allvideojson"));

                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setSeprateCoupleJSON(remoteConfig.getString("couplejson"));
                            }


                            // new added
                            RemoteValues.getRemoteValues().setEnableNoThanksInUpdateDialog(remoteConfig.getBoolean("enableNoThanksInUpdateDialog"));
                            int intAdInEditBackgroundsCount = (int) remoteConfig.getLong("intAdInEditBackgroundsCount");
                            int intAdInEditStickerCount = (int) remoteConfig.getLong("intAdInEditStickerCount");

                            RemoteValues.getRemoteValues().setIntAdInEditBackgroundsCount(intAdInEditBackgroundsCount);
                            RemoteValues.getRemoteValues().setIntAdInEditStickerCount(intAdInEditStickerCount);
                            RemoteValues.getRemoteValues().setEnableCsIntAdOnBackPressFromResutl(remoteConfig.getBoolean("enableCsIntAdOnBackPressFromResutl"));

                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                                Log.d("loadingWithoutAPI", "called api: 2");
                            } else {

                                CommonMethods.getInstance().setGirlsFrames(remoteConfig.getString("girljson"));
                                CommonMethods.getInstance().setMenFrames(remoteConfig.getString("menjson"));
                                CommonMethods.getInstance().setBoyFrames(remoteConfig.getString("boyjson"));
                                CommonMethods.getInstance().setWomenFrames(remoteConfig.getString("womenjson"));
                                CommonMethods.getInstance().setAllFrames(remoteConfig.getString("allvideojson"));
                                CommonMethods.getInstance().setBottomSelectedMenu("FaceMagicFragment");
                                CommonMethods.getInstance().setAiAvatarsFrames(remoteConfig.getString("aiAvatarsjson"));
                                CommonMethods.getInstance().setAiPortraitFrames(remoteConfig.getString("aiPotraitsjson"));
                                CommonMethods.getInstance().setCoupleJson(remoteConfig.getString("couplejson"));
                            }

                            RemoteValues.getRemoteValues().setEnableOnBaordingScreen(remoteConfig.getBoolean("enableOnboradingFlow"));


                            RemoteValues.getRemoteValues().setEnableSearchInSeeAllScreen(remoteConfig.getBoolean("enableSearchInSeeAllScreen"));
                            RemoteValues.getRemoteValues().setEnableSearchInHomeScreen(remoteConfig.getBoolean("enableSearchInHomeScreen"));


                            //new keys
                            RemoteValues.getRemoteValues().setEnableNativeAdInAIBabyGen(remoteConfig.getBoolean("enableNativeAdInAIBabyGen"));
                            RemoteValues.getRemoteValues().setEnablenNativeAdInInAppGallery(remoteConfig.getBoolean("enablenNativeAdInInAppGallery"));
                            RemoteValues.getRemoteValues().setEnableNativeAdInFacePackSelectGender(remoteConfig.getBoolean("enableNativeAdInFacePackSelectGender"));
                            RemoteValues.getRemoteValues().setEnableBannerInCommonScreen(remoteConfig.getBoolean("enableBannerInCommonScreen"));
                            RemoteValues.getRemoteValues().setEnableBannerInSaveScreen(remoteConfig.getBoolean("enableBannerInSaveScreen"));
                            RemoteValues.getRemoteValues().setEnableBannerInFacePackDescription(remoteConfig.getBoolean("enableBannerInFacePackDescription"));
                            RemoteValues.getRemoteValues().setEnableCollapsingBannerInFacePackHomeScreen(remoteConfig.getBoolean("enableCollapsingBannerInFacePackHomeScreen"));
                            RemoteValues.getRemoteValues().setEnableCollapsingBannerInFaceSwapSeeAll(remoteConfig.getBoolean("enableCollapsingBannerInFaceSwapSeeAll"));
                            RemoteValues.getRemoteValues().setEnableBannerAdInFaceDesc(remoteConfig.getBoolean("enableBannerAdInFaceDesc"));


                            checkSubscription();


                            setGetStatred();


                        }
                    } else {
                        Log.e(TAG, "Remote config fetch failed");

                    }
                });

    }

    private void checkInternetAndProceed() {
        if (checkInternetConnection()) {
            assignDefaultValues();
        } else {
            showNoInternetUI();
        }
    }

    private void initializeMobileAdsWithConsent() {
        Log.d("ROADS", "Starting initializeMobileAdsWithConsent()");

        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build();
        Log.d("ROADS", "ConsentRequestParameters built with underAgeOfConsent=false");

        consentInformation = UserMessagingPlatform.getConsentInformation(this);
        Log.d("ROADS", "Obtained ConsentInformation instance");

        Log.d("ROADS", "Requesting consent info update...");
        consentInformation.requestConsentInfoUpdate(
                this,
                params,
                () -> {
                    Log.d("ROADS", "Consent info update successful");

                    if (consentInformation.isConsentFormAvailable()) {
                        Log.d("ROADS", "Consent form is available. Loading and showing if required...");
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                                this,
                                loadAndShowError -> {
                                    if (loadAndShowError != null) {
                                        Log.w("ROADS", "Consent form error: " + loadAndShowError.getMessage());
                                    } else {
                                        Log.d("ROADS", "Consent form processed successfully");
                                    }
                                    Log.d("ROADS", "Proceeding to initialize Mobile Ads SDK");
                                    initializeMobileAdsSdk();
                                });
                    } else {
                        Log.d("ROADS", "Consent form not available. Proceeding directly to initialize Mobile Ads SDK");
                        initializeMobileAdsSdk();
                    }
                },
                requestConsentError -> {
                    Log.w("ROADS", "Consent info update failed: " + requestConsentError.getMessage());
                    Log.d("ROADS", "Proceeding to initialize Mobile Ads SDK despite consent error");
                    initializeMobileAdsSdk();
                });

        Log.d("ROADS", "requestConsentInfoUpdate() called (this is asynchronous)");
    }

    private void proceedAfterAdsInitialization() {
        // Proceed with app initialization
        FirebaseMessaging.getInstance().subscribeToTopic("FaceSwapMagicHangover");
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(Splash.this);
        mFirebaseAnalytics.logEvent("splash_view", null);

        if (productPrice != null && productIdList != null && productIdList.size() > 0) {
            productPrice.establishConnection(Splash.this, productIdList);
        }

        setGetStatred();
    }

    private void showNoInternetUI() {
        new Handler().postDelayed(() -> {
            splashBg.setVisibility(View.GONE);
            progressbar.setVisibility(View.GONE);
            loading.setVisibility(View.GONE);
            thisactionMay.setVisibility(View.INVISIBLE);
            trythisTextCs.setVisibility(View.VISIBLE);
            trythisTextCs.setText(R.string.no_internet_connection);
            trythisTextCs.setBackgroundColor(getResources().getColor(R.color.red));
            splashImage.setVisibility(View.GONE);
            no_internet_lay.setVisibility(View.VISIBLE);
        }, 4000);
    }


    private void handleFaceNotFountNotification() {
        Intent abortedIntent = new Intent("aborted_notifications");
        abortedIntent.putExtra("image_name", "faceNotFound");
        LocalBroadcastManager.getInstance(this).sendBroadcast(abortedIntent);

        CommonMethods commonMethods = CommonMethods.getInstance();
        if (commonMethods != null) {
            commonMethods.setFCMcome(false);
            commonMethods.setFCMnotCome(false);
            commonMethods.setResultscreenOpen(false);
        }
    }

    private void preloadImagesFromJson(String json) {
        try {
            JSONArray pagesArray = new JSONArray(json);
            for (int i = 0; i < pagesArray.length(); i++) {
                JSONObject page = pagesArray.getJSONObject(i);
                boolean isEnabled = page.optBoolean("isEnabled", false);
                if (isEnabled) {
                    String imageUrl = page.optString("imageUrl", null);
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(getApplicationContext())
                                .load(imageUrl)
                                .preload();
                        Log.d(TAG, "Preloading image: " + imageUrl);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing onboarding config", e);
        }
    }


    @Override
    protected void onRestart() {
        super.onRestart();
    }

    private void showWebView(String url) {
        Intent intent = new Intent(this, PrivacyPolicy.class);
        intent.putExtra("FROM", url);
        startActivity(intent);
    }

    public void startMain() {
        Intent intenttt = getIntent();
        if (intenttt != null && intenttt.getExtras() != null) {
            String message = intenttt.getStringExtra("body");
            if (message != null) {

                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setGlobalNotification(true);
                }
                if (message.contains("is Aborted as the face detection")) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    handleFaceNotFountNotification();
                } else if (message.contains("Aborted")) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    Intent intent = new Intent(this, AbortedActivity.class);
                    startActivity(intent);
                } else if (message.contains("The image packs processing is completed")) {

                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    RemoteValues remoteValues = RemoteValues.getRemoteValues();
                    if (remoteValues != null && remoteValues.getFaceSwapTokenUrl() != null) {

                        ArrayList<String> imageList = new ArrayList<>();
                        String[] images = message.substring(message.indexOf("[") + 1, message.indexOf("]")).replace("'", "").split(", ");
                        for (String image : images) {
                            imageList.add(remoteValues.getFaceSwapTokenUrl() + image);
                        }

                        String[] placeholderImages = new String[0];

                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedGender() != null) {
                            if (CommonMethods.getInstance().getSelectedGender().equals("Male")) {
                                placeholderImages = new String[]{"pack_dummy_m_1", "pack_dummy_m_2", "pack_dummy_m_3", "pack_dummy_m_4", "pack_dummy_m_5", "pack_dummy_m_6", "pack_dummy_m_7", "pack_dummy_m_8", "pack_dummy_m_9", "pack_dummy_m_10", "pack_dummy_m_11", "pack_dummy_m_12", "pack_dummy_m_13", "pack_dummy_m_14", "pack_dummy_m_15"};
                            } else {
                                placeholderImages = new String[]{"pack_dummy_w_1", "pack_dummy_w_2", "pack_dummy_w_3", "pack_dummy_w_4", "pack_dummy_w_5", "pack_dummy_w_6", "pack_dummy_w_7", "pack_dummy_w_8", "pack_dummy_w_9", "pack_dummy_w_10", "pack_dummy_w_11", "pack_dummy_w_12", "pack_dummy_w_13", "pack_dummy_w_14", "pack_dummy_w_15"};
                            }
                        }

                        ArrayList<String> placeholderList = new ArrayList<>(Arrays.asList(placeholderImages));
                        Collections.shuffle(placeholderList);
                        placeholderList.toArray(placeholderImages);

                        int packImageTotalCount = 14;
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTotalPackItemCount() != null) {
                            packImageTotalCount = Integer.parseInt(CommonMethods.getInstance().getTotalPackItemCount());
                        }

                        int currentSize = imageList.size();
                        int placeholdersNeeded = packImageTotalCount - currentSize;
                        placeholdersNeeded = Math.min(placeholdersNeeded, placeholderImages.length);
                        imageList.addAll(Arrays.asList(placeholderImages).subList(0, placeholdersNeeded));

                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (CommonMethods.getInstance() != null) {
                                ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(Splash.this);
                                ArrayList<String> finalArraylistOfafterPack = new ArrayList<>();
                                if (PackRuntimePurchaseHandler.getInstance(Splash.this).isPackRuntimePurchased()) {
                                    if (handler.getStringArrayList() != null) {
                                        finalArraylistOfafterPack.addAll(handler.getStringArrayList());
                                    }
                                    PackRuntimePurchaseHandler.getInstance(Splash.this).setPackRuntimePurchased(Splash.this, false);
                                    finalArraylistOfafterPack.addAll(imageList);
                                    Log.d("checkFacePackBagroundnoti", "SA  : " + finalArraylistOfafterPack);
                                } else {
                                    Log.d("checkFacePackBagroundnoti", "SB  : " + finalArraylistOfafterPack);
                                    finalArraylistOfafterPack.addAll(imageList);
                                }
                                int urlCount = 0;
                                for (String url : finalArraylistOfafterPack) {
                                    if (url.startsWith("http") || url.startsWith("https")) {
                                        urlCount++;
                                    }
                                }
                                CommonMethods.getInstance().setFacePackNotificationPurchasedUser(urlCount > 6);
                                CommonMethods.getInstance().setFacePackResultArraylist(finalArraylistOfafterPack);
                                CommonMethods.getInstance().setUserClicksOnFacePackNotification(true);
                            }
                        });


                        if (FacePackProcessingActivity.facePackProcessingActivityInstance != null) {
                            FacePackProcessingActivity.facePackProcessingActivityInstance.finishAct();
                        }


                        setFaceSwapAndFaceSwapCommonIntent(message);


                    }
                } else if (message.contains("The image processing is completed successfully")) {


                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }


                    Log.d("directFlowWorking", "2: ");
                    setFaceSwapAndFaceSwapCommonIntent(message);

                } else if (message.contains("The baby prediction is completed successfully")) {

                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    setFaceSwapAndFaceSwapCommonIntent(message);

                    if (CommonMethods.getInstance() != null) {
                        String[] parts = message.split(":");
                        String imageName = parts[parts.length - 1].trim();
                        setBabyToken(imageName);

                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                setGetStatred();
                            }
                        });

                        CommonMethods.getInstance().setUserClicksOnBabyPredictionNotification(true);
                    }

                } else if (message.contains("The Template image processing is completed successfully")) {


                    Log.d("directFlowWorking", "3: ");

                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    String[] parts = message.split(":");
                    String value = parts[parts.length - 1].trim();
                    setBackgroundRemovedToken(value);
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setUserClicksOnBackgroundRemovedNotification(true);
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            setGetStatred();
                        }
                    });

                } else if (message.contains("Output_Video_Name")) {


                    if (Processing.processingInstace != null) {
                        Processing.processingInstace.finish();
                    }
                    setFaceSwapAndFaceSwapCommonIntent(message);

                    String[] parts = message.split(":");
                    String imageName = parts[parts.length - 1].trim();


                    int freevisitCount = FreeVideoTrialCountManager.getVisitCount(this);
                    if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                        if (freevisitCount <= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                            int leftCount = FreeVideoLeftTrialCountManager.getVisitCount(this);
                            if (leftCount > 0) {
                                leftCount--;
                                FreeVideoLeftTrialCountManager.setVisitCount(this, leftCount);
                                Log.d("LEFTCOUNT", "after decrement: " + leftCount);
                            } else {
                                Log.d("LEFTCOUNT", "No left counts to decrement");
                            }
                        } else {
                            Log.d("LEFTCOUNT", "Free visit count exceeds the allowed trial count.");
                        }
                    }

                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(true);
                    }

                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoWithtTokenToPlay(imageName);
                        CommonMethods.getInstance().setUserClickedOnVideoNotificationFromSplash(true);
                    }


                } else {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setVideoSwap(false);
                    }
                    setGetStatred();
                }
            } else {
//                setGetStatred();
            }
        } else {
//            setGetStatred();
        }
    }


    private void clickedBackgroundImageNotification() {
        if (getBackgroundRemovedToken() != null) {
            Intent goEdit = new Intent(Splash.this, EditImageActivity.class);
            goEdit.putExtra("resultFrom", "Splash");
            goEdit.putExtra("tokenValue", getBackgroundRemovedToken());
            startActivity(goEdit);
            finish();
        }
    }

    private void setFacePackIntent() {
        Intent intent = new Intent(this, FacePackResultActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("resultFrom", "Splash");
        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
        startActivity(intent, options.toBundle());
        finish();
        Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
        LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);
    }

    private void setBabyFlowFromSplash() {
        new Handler(Looper.getMainLooper()).post(() -> {

            Log.d("directFlowWorking", "a: ");

            if (getBabyToken() != null) {
                Intent intent = new Intent(this, Result.class);
                intent.putExtra("Inappropriate", "false");
                intent.putExtra("resultImageId", getBabyToken());
                intent.putExtra("resultFrom", "Splash");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
                finish();
                Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);
            }
        });
    }


    private void getAPPCheckAndFCM() {
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getDefaultAppcheck() != null) {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setTokenGenerated(RemoteValues.getRemoteValues().getDefaultAppcheck());
            }
        }
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
//        firebaseAppCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
        firebaseAppCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance());
        FirebaseAppCheck.getInstance().getAppCheckToken(true).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult().getToken();
                if (token != null) {
                    if (CommonMethods.getInstance() != null) {
                        Log.e("AppCheck", "App  : " + token);
                        CommonMethods.getInstance().setTokenGenerated(token);
                    }
                }
            } else {
                Exception exception = task.getException();
                if (exception != null) {
                    Log.e("AppCheck", "App Check Token Generation Failed: " + exception.getMessage());
                } else {
                    Log.e("AppCheck", "App Check Token Generation Failed: Unknown error");
                }
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getDefaultAppcheck() != null) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setTokenGenerated(RemoteValues.getRemoteValues().getDefaultAppcheck());
                    }
                }
            }
        });

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isSuccessful()) {
                    String token = task.getResult();
                    if (token != null) {
                        Log.e("token", " " + token);
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setFcmToken(token);
                        }
                    }
                } else {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getDefaultfcmToken() != null) {
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setFcmToken(RemoteValues.getRemoteValues().getDefaultfcmToken());
                        }
                    }
                }
            }
        });


    }


    private void setFaceSwapAndFaceSwapCommonIntent(String message) {
        String[] parts = message.split(":");
        String imageName = parts[parts.length - 1].trim();
        setNormalFaceSwapToken(imageName);
        if (successIds != null) {
            successIds.add(imageName);
        }


        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(true);
        }
    }

    @Override
    public void onBackPressed() {

    }

    private void setIntentActionForNormalFaceSwap() {
        if (getNormalFaceSwapToken() != null) {

            Log.d("directFlowWorking", "b: ");

            Intent intent = new Intent(getApplicationContext(), Result.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("resultFrom", "Splash");
            intent.putExtra("resultImageId", getNormalFaceSwapToken());
            startActivity(intent);
            finish();
        }
    }




    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        SharedPreferences prefs = getSharedPreferences("AppPrefss", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isFirstLaunchh", false);
        editor.apply();
    }

    private void setVideoFlowIntent() {
        if (CommonMethods.getInstance() != null) {

            Log.d("directFlowWorking", "c" +
                    ": ");

            Intent intent = new Intent(Splash.this, Result.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("resultFrom", "Splash");
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            if (Processing.processingInstace != null) {
                Processing.processingInstace.finish();
            }
            finish();
        }
    }

    public void whenAdFailed() {
        progressbar.setVisibility(View.GONE);
        trythisTextCs.setVisibility(View.VISIBLE);
        Log.d("CheckButton", "1: ");
        flipTextViewPreparingAssetes.setVisibility(View.GONE);
        thisactionMay.setVisibility(View.VISIBLE);
        thisactionMay.setText(R.string.this_action_may_contain_ads);
    }

    public boolean callGetStaredOnce() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("callGetStaredOnceSplash", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("callGetStaredOnceSplash", true);
            editor.apply();
            return true;
        }
        return false;
    }

    public boolean setVideoCountAtFristTimeOnce() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("VideoCountManger", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("VideoCountMangerEveryone", true);
            editor.apply();
            return true;
        }
        return false;
    }


    public boolean isCalledOnce() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("isCalledOncee", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("isCalledOncee", true);
            editor.apply();
            return true;
        }
        return false;
    }

    public boolean navigateToHomeScreenFrist() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("navigateToHomeScreenFristFromSplash", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("navigateToHomeScreenFristFromSplash", true);
            editor.apply();
            return true;
        }
        return false;
    }

    public boolean holdViewsFristTime() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("holdViewsFristTime", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("holdViewsFristTime", true);
            editor.apply();
            return true;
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

        updateUI(isConnected);

        return isConnected;
    }


    private void updateUI(final boolean isConnected) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (isConnected) {
                    SharedPreferences prefs = getSharedPreferences("AppPrefss", MODE_PRIVATE);
                    boolean isFirstLaunch = prefs.getBoolean("isFirstLaunchh", true);
                    if (isFirstLaunch) {
                        trythisTextCs.setText(R.string.accept_continue);
                    } else {
                        trythisTextCs.setText(R.string.let_s_start);
                    }
                    RemoteValues remoteValues = RemoteValues.getRemoteValues();
                    if (remoteValues != null && remoteValues.getFaceSwapMainUrl() != null) {
                        if (!remoteValues.getFaceSwapMainUrl().isEmpty()) {
                            Log.d("CheckButton", "2: ");
                            trythisTextCs.setBackground(getResources().getDrawable(R.drawable.common_bg_button));

                        } else {
                            progressbar.setVisibility(View.VISIBLE);
                            thisactionMay.setVisibility(View.VISIBLE);
                            trythisTextCs.setVisibility(View.GONE);
                            Log.d("CheckButton", "3: ");

                        }
                    } else {
                        progressbar.setVisibility(View.VISIBLE);
                        trythisTextCs.setVisibility(View.GONE);
                        Log.d("CheckButton", "4: ");
                    }


                } else {
                    progressbar.setVisibility(View.GONE);
                    thisactionMay.setVisibility(View.INVISIBLE);
                    trythisTextCs.setVisibility(View.VISIBLE);
                    Log.d("CheckButton", "5: ");
                    trythisTextCs.setText(R.string.no_internet_connection);
                    trythisTextCs.setBackgroundColor(getResources().getColor(R.color.red));
                }
            }
        });
    }


}