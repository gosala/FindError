package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.view.animation.RotateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.MyAppOpen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.LogEventsCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastFilter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.TempApiRequestTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.HomeAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.fragments.FaceMagicFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.NavigationCustomHomeDialogListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ApplyingStyle;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.TutorialDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserLauchCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserSelectedStyle;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.AboutAppReminderBroadcast;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Objects;


public class HomeActivity extends AppCompatActivity implements NavigationCustomHomeDialogListener, TempApiRequestTask.Callback {

    public static HomeActivity homeActivity;
    public static int clickCount;
    public static int maxCountValue;
    private final Bundle homeAnlyticsBundle = new Bundle();
    public LinearLayout proHome;
    public TextView headText;
    public FirebaseAnalytics mFirebaseAnaytics;
    public RewardedAd rewardedAdloaded;


    public ArrayList<String> categoryList = new ArrayList<>();
    public ArrayList<String> locanameTabsList = new ArrayList<>();

    boolean isIapUser;
    int appVersion;
    ImageView aiBaby;
    private ImageView creationsHome, help;
    private Dialog dailyLimit;
    private int local_count;
    private SharedPreferences.Editor editor;
    private long lastClickTimestamp;
    private SharedPreferences sharedPreferences1;
    private TextView scrollingText;
    private RelativeLayout info;
    private SharedPreferences preferences3;
    private SharedPreferences.Editor editor3;
    private boolean onlyOnce;
    private Dialog updateDialog;
    private SharedPreferences sharedPrefer;

    private RecyclerView homeRecyclerView;
    private HomeAdapter homeAdapter;
    private ArrayList<String> homeCategoryList = new ArrayList<>();
    private ArrayList<String> homeLocalizedList = new ArrayList<>();


    private RelativeLayout sorting_rel_layout;
    private ImageView girlIcon, closeFilterDialog, filterSelectionGif, allIcon, menIcon, womenIcon, boyIcon, sorting_clicked, coupleIcon;
    private Dialog changeImageStyle;
    private TextView alltxt, mentxt, womentxt, boytxt, girltxt, changeStyle, coupleTxt;
    private LinearLayout girlSelection, allSelection, menSelection, womenSelection, boySelection, coupleLayaout;

    private void initializeHomeRecyclerView() {

        GridLayoutManager gridLayoutManager = new GridLayoutManager(HomeActivity.this, 2);

        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // First two items take full width (2 columns), others take half width (1 column)
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                    return position < 1 ? 2 : 1;
                } else if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null && !RemoteValues.getRemoteValues().enableNativeHomeAdapter() && !CommonMethods.getInstance().isPremiumUser()) {
                    return position < 1 ? 2 : 1;
                } else {
                    return position < 2 ? 2 : 1;

                }
            }
        });


        if (!(homeRecyclerView.getLayoutManager() instanceof GridLayoutManager)) {
            homeRecyclerView.setLayoutManager(gridLayoutManager);
        }

        // Initialize with empty data
        homeAdapter = new HomeAdapter(this, getCatList(), loadLocalisedCatNameString(HomeActivity.this));
        homeRecyclerView.setAdapter(homeAdapter);
    }


    public ArrayList<String> loadLocalisedCatNameString(Context context) {
        String storedLanguage = "";
        String jsonData = "";
        ArrayList<String> localisedListFinal = new ArrayList<>();
        SharedPreferences sharedPreferences = context.getSharedPreferences("my_shared_pref", MODE_PRIVATE);
        storedLanguage = sharedPreferences.getString("chosen_language", "en");

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                    case "men":
                        if (CommonMethods.getInstance().getMenFrames() != null) {
                            jsonData = CommonMethods.getInstance().getMenFrames();
                        }
                        break;
                    case "women":
                        if (CommonMethods.getInstance().getWomenFrames() != null) {
                            jsonData = CommonMethods.getInstance().getWomenFrames();
                        }
                        break;
                    case "girl":
                        if (CommonMethods.getInstance().getGirlsFrames() != null) {
                            jsonData = CommonMethods.getInstance().getGirlsFrames();
                        }
                        break;

                    case "boy":
                        if (CommonMethods.getInstance().getBoyFrames() != null) {
                            jsonData = CommonMethods.getInstance().getBoyFrames();
                        }
                        break;

                    case "couple":
                        if (CommonMethods.getInstance().getCoupleJson() != null) {
                            jsonData = CommonMethods.getInstance().getCoupleJson();
                        }
                        break;


                    case "all":
                    default:
                        if (CommonMethods.getInstance().getAllFrames() != null) {
                            jsonData = CommonMethods.getInstance().getAllFrames();
                        } else {

                        }
                        break;

                }


                if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
                    try {
                        JSONObject jsonDataObj = new JSONObject(jsonData);
                        Iterator<String> categoryKeys = jsonDataObj.keys();
                        while (categoryKeys.hasNext()) {
                            String categoryKey = categoryKeys.next();
                            JSONObject category = jsonDataObj.getJSONObject(categoryKey);
                            Iterator<String> categoryDataKeys = category.keys();
                            while (categoryDataKeys.hasNext()) {
                                String dataKey = categoryDataKeys.next();
                                if (category.get(dataKey) instanceof JSONObject) {
                                    JSONObject dataObject = category.getJSONObject(dataKey);
                                    Iterator<String> catNameKeys = dataObject.keys();
                                    while (catNameKeys.hasNext()) {
                                        String catNameKey = catNameKeys.next();
                                        Object categoryNameObj = dataObject.get(catNameKey);
                                        if (categoryNameObj instanceof String) {
                                            String categoryName = (String) categoryNameObj;
                                            if (catNameKey.equals(storedLanguage)) {
                                                localisedListFinal.add(categoryName);
                                            }

                                        }
                                    }
                                }
                            }
                        }


                        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isSaveActivityRunning()) {
                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                localisedListFinal.add(0, "card");
                                localisedListFinal.add(1, "nativeAD");
                                Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  1 ");
                            } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                localisedListFinal.add(0, "card");
                                localisedListFinal.add(1, "nativeAD");
                                Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  2 ");
                            } else if (RemoteValues.getRemoteValues() != null && !RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                localisedListFinal.add(0, "card");
                            } else if (CommonMethods.getInstance().isPremiumUser()) {
                                localisedListFinal.add(0, "card");
                            } else {
                                Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  4 ");
                            }
                        } else {
                            Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  3 ");
                        }


                    } catch (Exception e) {
                        Log.d("catRenderIssue", "loadLocalisedCatNameString: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        }
        return localisedListFinal;
    }

    public ArrayList<String> getCatList() {
        String jsonInfo = null;
        ArrayList<String> categoriesList = new ArrayList<>();
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                    case "men":
                        if (CommonMethods.getInstance().getMenFrames() != null) {
                            jsonInfo = CommonMethods.getInstance().getMenFrames();
                        }
                        break;
                    case "women":
                        if (CommonMethods.getInstance().getWomenFrames() != null) {
                            jsonInfo = CommonMethods.getInstance().getWomenFrames();
                        }
                        break;
                    case "girl":
                        if (CommonMethods.getInstance().getGirlsFrames() != null) {
                            jsonInfo = CommonMethods.getInstance().getGirlsFrames();
                        }
                        break;

                    case "boy":
                        if (CommonMethods.getInstance().getBoyFrames() != null) {
                            jsonInfo = CommonMethods.getInstance().getBoyFrames();
                        }
                        break;

                    case "couple":
                        if (CommonMethods.getInstance().getCoupleJson() != null) {
                            jsonInfo = CommonMethods.getInstance().getCoupleJson();
                        }
                        break;

                    case "all":

                    default:
                        if (CommonMethods.getInstance().getAllFrames() != null) {
                            jsonInfo = CommonMethods.getInstance().getAllFrames();
                        } else {

                        }
                        break;


                }

            }
        }


        if (jsonInfo != null && jsonInfo.length() > 0 && !jsonInfo.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonInfo);
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next();
                    categoriesList.add(category);
                }


                if (CommonMethods.getInstance() != null) {
                    if (!CommonMethods.getInstance().isSaveActivityRunning()) {
                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                            categoriesList.add(0, "card");
                            categoriesList.add(1, "nativeAD");
                            Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  11");
                        } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                            categoriesList.add(0, "card");
                            categoriesList.add(1, "nativeAD");
                            Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  22");
                        } else if (RemoteValues.getRemoteValues() != null && !RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                            categoriesList.add(0, "card");
                        } else if (CommonMethods.getInstance().isPremiumUser()) {
                            categoriesList.add(0, "card");
                        }
                    } else {
                        Log.d("HomeScreenCatIssue", "loadLocalisedCatNameString:  22");
                    }
                }

                for (int i = 0; i < categoriesList.size(); i++) {
                    if (Objects.equals(categoriesList.get(i), "Videos")) {
                        CommonMethods.getInstance().setVideoTabPosition(i);
                    }
                }


            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {

        }
        return categoriesList;
    }

    private void showinterstialBasedOnFB() {

            /*InterstitialAdManager.getInstance().showAdWithLoading(
                    this,
                    "ca-app-pub-9569880823887785/3101673960",
                    () -> {

                    }
            );*/

        InterstitialAdManagerNew.getInstance().showAdWithLoading(
                this,
                () -> {

                }
        );

    }

    @SuppressLint("ObsoleteSdkInt")
    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);


//        initializeHomeRecyclerView();

        intChangeImageStyle();
        showFilterDialogToChangeCat();
        setHilightBottomFilterDefaultSelectedCat();
        startWobble();

        /*if (savedInstanceState == null) {
            loadFaceMagicFragment();
        }*/

        boolean skipApi = getIntent().getBooleanExtra("skipApi", false);
        if (!skipApi) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                TempApiRequestTask tempApiRequestTask = new TempApiRequestTask();
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                    if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {
                        if (RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount() != -1 && RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount() > 0) {
                            tempApiRequestTask.startApiRequest(HomeActivity.this, RemoteValues.getRemoteValues().getTempAPIAppId(), CommonMethods.getInstance().getTokenGenerated(), CommonMethods.getInstance().getSelectedCatNameForImage(), RemoteValues.getRemoteValues().getUserCountry(), HomeActivity.this, "", RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount());
                        }
                    } else {
                        Log.d("loadingWithoutAPI", "called api: 3");
                    }
                } else {
                    Log.d("loadingWithoutAPI", "called api: 2");
                }
            } else {
                updateDataWithFilter();
            }
        } else {
            upadataAPIData();
        }


        setStatusBarBackground();
        setInitIdes();


        findViewById(R.id.serarchInHome).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, SearchTags.class);
                MyFirebaseLogEvents.logCustomEvent(HomeActivity.this, "search_clicked_home");
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
            if (RemoteValues.getRemoteValues().isEnableSearchInSeeAllScreen()) {
                findViewById(R.id.searchLinLay).setVisibility(View.VISIBLE);
            } else {
                findViewById(R.id.searchLinLay).setVisibility(View.GONE);
            }
        } else {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableSearchInHomeScreen()) {
                findViewById(R.id.searchLinLay).setVisibility(View.VISIBLE);
            } else {
                findViewById(R.id.searchLinLay).setVisibility(View.GONE);
            }
        }
        homeRecyclerView = findViewById(R.id.homeRecyclerView);
        sharedPrefer = getSharedPreferences("FaceSwapMagic_Pref", MODE_PRIVATE);
        UserLauchCountManager.setNavigationListener(this);
        homeActivity = this;


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableHomeScreenTutorial()) {
            help.setVisibility(View.VISIBLE);
        } else {
            help.setVisibility(View.GONE);
        }
        help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setEnabled(false);
                TutorialDialog tutorialDialog = new TutorialDialog(HomeActivity.this);
                tutorialDialog.showTutorialDialog();
                v.postDelayed(() -> v.setEnabled(true), 1000);
            }
        });

        headText.setSelected(true);


        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.HOME_SCREEN, null);


        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setAppOpenedFromNotification(false);
        }

        ShimmerFrameLayout shimmerLay = findViewById(R.id.shimmerLay);
        shimmerLay.startShimmer();

        aiBaby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mFirebaseAnaytics.logEvent(AnalyticsConstants.home_baby_click, null);
                startActivity(new Intent(HomeActivity.this, AiBabyInput.class));
                MyFirebaseLogEvents.logCustomEvent(HomeActivity.this, "home_ai_baby_clicked");

            }
        });


        scrollingText.setSelected(true);
        preferences3 = getSharedPreferences("justOnce", Context.MODE_PRIVATE);
        editor3 = preferences3.edit();
        onlyOnce = preferences3.getBoolean("onlyOnce", true);
        local_count = getIntent().getIntExtra("DAILY_COUNT", 0);
        sharedPreferences1 = getSharedPreferences("limit", Context.MODE_PRIVATE);
        editor = sharedPreferences1.edit();
        clickCount = sharedPreferences1.getInt("clickCount", 0);
        lastClickTimestamp = sharedPreferences1.getLong("lastClickTimestamp", 0);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFinalValueCount(clickCount);
            CommonMethods.getInstance().setLastClickcount(lastClickTimestamp);
        }
        long currentTimestamp = System.currentTimeMillis();
        if (!isSameDay(lastClickTimestamp, currentTimestamp)) {
            checkDailyLimit();
        }


        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().isSetMessage()) {
                info.setVisibility(View.VISIBLE);
            } else {
                info.setVisibility(View.GONE);
            }
            appVersion = RemoteValues.getRemoteValues().getAppVersion();
            maxCountValue = RemoteValues.getRemoteValues().getMaxLimit();
        }


        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            Intent intent = getIntent();
            String value = intent.getStringExtra("from");
            if (value != null) {
                if ("Splash".equals(value)) {
                    if (!isIapUser) {
                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isOnLaunchInterstitial()) {
                            if (CommonMethods.getInstance() != null) {
                                int launchCount = LogEventsCountManager.getUserLaunchCountPreference(this);
                                if (launchCount == 1) {
                                    if (RemoteValues.getRemoteValues() != null) {
                                        if (RemoteValues.getRemoteValues().enablePremiumAfterTutorial() && RemoteValues.getRemoteValues().isEnableTutorialScreen()) {
                                            showinterstialBasedOnFB();
                                        } else if (RemoteValues.getRemoteValues().enablePremiumAfterTutorial()) {
                                            showinterstialBasedOnFB();
                                        } else if (RemoteValues.getRemoteValues().isEnableTutorialScreen()) {
                                            showinterstialBasedOnFB();
                                        } else {
                                            if (RemoteValues.getRemoteValues().isEnableLanguageScreen()) {
                                                if (!RemoteValues.getRemoteValues().isEnableLanguageScreenInterstitialFromSplash()) {
                                                    showinterstialBasedOnFB();
                                                } else {
                                                    Log.d("onFristLunch", "5");
                                                }
                                            } else {
                                                showinterstialBasedOnFB();
                                                Log.d("onFristLunch", "6");
                                            }
                                        }
                                    }

                                } else {
                                    Log.d("onFristLunch", "7");
                                    showinterstialBasedOnFB();
                                }
                            }
                        } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableAppOpenAdInHomeScreen()) {
                            showAppOpen();
                            Log.d("onFristLunch", "8");
                        } else {
                            if (!CommonMethods.getInstance().isPremiumUser()) {
                                showinterstialBasedOnFB();
                            }
                        }
                    }

                    showCustomAppFeatureDialog();

                }
            } else if (CommonMethods.getInstance() != null && CommonMethods.getInstance().defaultLanguageClicked()) {
                if (!isIapUser) {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isOnLaunchInterstitial()) {
                        Log.d("onAdWork", "onCreate: 444444444");
                        showinterstialBasedOnFB();
                    } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableAppOpenAdInHomeScreen()) {
                        showAppOpen();
                        Log.d("onAdWork", "onCreate: 1111");
                    } else {
                    }
                }
            }
        }

        if (appVersion > 102) {
            if (onlyOnce) {
                editor3.putBoolean("onlyOnce", true);
                editor3.apply();
                updateDialog();
            }
        }

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setModelName("EDIT");
        }

        Intent intent1 = getIntent();
        if (intent1.hasExtra("lang")) {
            String fromValue = intent1.getStringExtra("lang");
            chooseLang(fromValue);
        }


        creationsHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(HomeActivity.this, "home_setting_clicked");
                Intent intent = new Intent(HomeActivity.this, Settings.class);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(HomeActivity.this, R.anim.slide_in_left, R.anim.slide_out_right);
                startActivity(intent, options.toBundle());
            }
        });


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
            proHome.setVisibility(View.GONE);
        }

        proHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(HomeActivity.this, "home_pro_clicked");
                homeAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Premium");
                Intent intent = new Intent(HomeActivity.this, PremiumScreen.class);
                intent.putExtra("enablePremiumFlowAndChooseAction", "homeProTopRight");
                ActivityOptions options = ActivityOptions.makeCustomAnimation(HomeActivity.this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
            }
        });

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            loadAndStoreTheRewardAd();
            checkDailyLimit();
        }

        categoryList.clear();
        locanameTabsList.clear();
        if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.loadLocalisedCatNameString(HomeActivity.this) != null && !HomeActivity.homeActivity.loadLocalisedCatNameString(HomeActivity.this).isEmpty()) {
            locanameTabsList.addAll(HomeActivity.homeActivity.loadLocalisedCatNameString(HomeActivity.this));
        }
        if (getCatList() != null && getCatList().size() > 0 && !getCatList().isEmpty()) {
            categoryList.addAll(getCatList());
        }

        /**
         Android 13 Notification Permission
         */


        NotificationChannel channel = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            channel = new NotificationChannel("My Notification", "My Notification", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        setAlarm();


        /**
         * Notifications
         */


        startZoomAnimationTuto();
//        startZoomAnimation();


    }


    private void enableDisableFiilterIcon() {
        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().enableSortinglayoutInHome()) {
                sorting_rel_layout.setVisibility(View.VISIBLE);
            } else {
                sorting_rel_layout.setVisibility(View.GONE);
            }
        }
    }

    private void showFilterDialogToChangeCat() {
        sorting_clicked = findViewById(R.id.sorting_clicked);
        sorting_clicked.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changeImageStyle();
                showFilterDialogToChangeCat();
            }
        });
    }

    private void changeImageStyle() {
        setHilightBottomFilterDefaultSelectedCat();
        String tempSelectedStyle = UserSelectedStyle.getSharePreference(HomeActivity.this);
        if (HomeActivity.this.isFinishing()) {
            return;
        }

        final FrameLayout nativeExit = changeImageStyle.findViewById(R.id.native_ad_filter_sheet);

        if (CommonMethods.getInstance() != null) {
            if (!CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isNativeAdOnFilterDialog()) {


                    CommonMethods.getInstance().loadNativeAd(HomeActivity.this, nativeExit);


                } else {
                    if (nativeExit != null) {
                        nativeExit.setVisibility(View.GONE);
                    }
                }
            } else {
                if (nativeExit != null) {
                    nativeExit.setVisibility(View.GONE);
                }
            }
        }
        closeFilterDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                UserSelectedStyle.saveSharePreference(HomeActivity.this, tempSelectedStyle);
                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                    changeImageStyle.dismiss();
                }

            }
        });
        changeStyle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    String currentCategory = UserSelectedStyle.getSharePreference(HomeActivity.this);
                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals(currentCategory)) {
                        Snackbar snackbar = Snackbar.make(view, CommonMethods.getInstance().getSelectedCatNameForImage() + " is already selected. Select another category", Snackbar.LENGTH_SHORT);
                        View snackbarView = snackbar.getView();
                        snackbarView.setBackgroundColor(Color.RED);
                        TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        snackbar.show();
                        return;
                    }
                    if (CommonMethods.getInstance().getDummyCatFilterName() != null) {
                        switch (CommonMethods.getInstance().getDummyCatFilterName()) {
                            case "men":
                                CommonMethods.getInstance().setSelectedCatNameForImage("men");
                                break;
                            case "women":
                                CommonMethods.getInstance().setSelectedCatNameForImage("women");
                                break;
                            case "girl":
                                CommonMethods.getInstance().setSelectedCatNameForImage("girl");
                                break;
                            case "boy":
                                CommonMethods.getInstance().setSelectedCatNameForImage("boy");

                                break;

                            case "couple":
                                CommonMethods.getInstance().setSelectedCatNameForImage("couple");
                                break;

                            case "all":
                                CommonMethods.getInstance().setSelectedCatNameForImage("all");
                            default:
                                break;
                        }
                    }
                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                        SelectedUserLastFilter.saveSharePreferenceFilter(HomeActivity.this, CommonMethods.getInstance().getSelectedCatNameForImage());

                        switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                            case "men":
                            case "women":
                            case "girl":
                            case "boy":
                            case "couple":
                            case "all":
                            default:
                                getCatList().clear();
                                loadLocalisedCatNameString(HomeActivity.this).clear();
//                                categoryList.clear();
                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                                    TempApiRequestTask task = new TempApiRequestTask();
                                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                                        if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {
                                            if (CommonMethods.getInstance().getPaginationCount() != null) {
                                                CommonMethods.getInstance().setPaginationCount(String.valueOf(0));
                                            }
                                            Log.d("loadingWithoutAPI", "called api: 4");
                                            task.startApiRequest(HomeActivity.this, RemoteValues.getRemoteValues().getTempAPIAppId(), CommonMethods.getInstance().getTokenGenerated(), CommonMethods.getInstance().getSelectedCatNameForImage(), RemoteValues.getRemoteValues().getUserCountry(), HomeActivity.this, "", RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount());
                                        } else {
                                            Log.d("loadingWithoutAPI", "called api: 3");
                                        }
                                    }
                                } else {
                                    synchronized (this) {
                                        Log.d("loadingWithoutAPI", "without api:  fragment");
                                        updateDataWithFilter();
                                    }
                                }

                                break;
                        }
                    }
                }


                new ApplyingStyle(HomeActivity.this, HomeActivity.this).execute();

                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                    changeImageStyle.dismiss();
                }


            }
        });

        girlSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "girl");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.WHITE);
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.WHITE);
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("girl");
                }
            }
        });

        coupleLayaout.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "couple");
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleIcon.setColorFilter(Color.WHITE);
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.WHITE);
                    CommonMethods.getInstance().setDummyCatFilterName("couple");
                }
            }
        });

        allSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "all");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.WHITE);
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.WHITE);
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));

                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("all");
                }
            }
        });

        boySelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "boy");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.WHITE);
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.WHITE);
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("boy");
                }
            }
        });

        womenSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "women");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.WHITE);
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.WHITE);
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("women");
                }
            }
        });

        menSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(HomeActivity.this, "men");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.WHITE);
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.WHITE);
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("men");
                }
            }
        });

        if (changeImageStyle != null && !changeImageStyle.isShowing()) {
            changeImageStyle.show();
        }

    }


    private void updateDataWithFilter() {


        runOnUiThread(new Runnable() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void run() {

                loadLocalisedCatNameString(HomeActivity.this).clear();
                getCatList().clear();
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    findViewById(R.id.loadingPlaceHolder).setVisibility(View.GONE);
                    initializeHomeRecyclerView();
                    setRecyclerViewAnimation();
                }, 1000);


                // Dismiss dialogs if they are showing
                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                    changeImageStyle.dismiss();
                }


            }
        });
    }

    private void setRecyclerViewAnimation() {
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(HomeActivity.this, R.anim.layout_animation_fall_down_right);
        homeRecyclerView.setLayoutAnimation(animation);
        homeRecyclerView.scheduleLayoutAnimation();  // Trigger animation
    }

    private void intChangeImageStyle() {
        if (!HomeActivity.this.isFinishing()) {
            changeImageStyle = new Dialog(HomeActivity.this);
            changeImageStyle.requestWindowFeature(Window.FEATURE_NO_TITLE);
            changeImageStyle.setContentView(R.layout.dialog_bottomsheet_filter_selection);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(changeImageStyle);
            }
            Objects.requireNonNull(changeImageStyle.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            changeImageStyle.getWindow().setGravity(Gravity.BOTTOM);
            changeImageStyle.setCanceledOnTouchOutside(true);
            changeImageStyle.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(changeImageStyle);
            }

            changeImageStyle.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;

            girlSelection = changeImageStyle.findViewById(R.id.girlFrames);
            closeFilterDialog = changeImageStyle.findViewById(R.id.closeFilterDialog);
            allSelection = changeImageStyle.findViewById(R.id.allFrames);
            menSelection = changeImageStyle.findViewById(R.id.menFrames);
            womenSelection = changeImageStyle.findViewById(R.id.womenFrames);
            boySelection = changeImageStyle.findViewById(R.id.boyFrames);
            coupleLayaout = changeImageStyle.findViewById(R.id.coupleLayaout);

            changeStyle = changeImageStyle.findViewById(R.id.changeStyle);

            allIcon = changeImageStyle.findViewById(R.id.allIcon);
            menIcon = changeImageStyle.findViewById(R.id.menIcon);
            womenIcon = changeImageStyle.findViewById(R.id.womenIcon);
            boyIcon = changeImageStyle.findViewById(R.id.boyIcon);
            girlIcon = changeImageStyle.findViewById(R.id.girlIcon);
            coupleIcon = changeImageStyle.findViewById(R.id.coupleIcon);


            alltxt = changeImageStyle.findViewById(R.id.alltxt);
            mentxt = changeImageStyle.findViewById(R.id.mentxt);
            womentxt = changeImageStyle.findViewById(R.id.womentxt);
            boytxt = changeImageStyle.findViewById(R.id.boytxt);
            girltxt = changeImageStyle.findViewById(R.id.girltxt);
            coupleTxt = changeImageStyle.findViewById(R.id.coupleTxt);

            CardView coupleCardLayaout = changeImageStyle.findViewById(R.id.coupleCardLayaout);

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCoupleCategory()) {
                coupleCardLayaout.setVisibility(View.VISIBLE);
            } else {
                coupleCardLayaout.setVisibility(View.GONE);
            }

            alltxt.setSelected(true);
            mentxt.setSelected(true);
            womentxt.setSelected(true);
            boytxt.setSelected(true);
            girltxt.setSelected(true);
            coupleTxt.setSelected(true);

        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void setHilightBottomFilterDefaultSelectedCat() {
        String selectedStyle = UserSelectedStyle.getSharePreference(HomeActivity.this);

        if (selectedStyle == null || selectedStyle.isEmpty()) {
            return;
        }

        girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));

        allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));

        alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));

        switch (selectedStyle) {
            case "girl":
                girlSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                girlIcon.setColorFilter(Color.WHITE);
                girltxt.setTextColor(Color.WHITE);
                break;
            case "all":
                allSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                allIcon.setColorFilter(Color.WHITE);
                alltxt.setTextColor(Color.WHITE);
                break;
            case "boy":
                boySelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                boyIcon.setColorFilter(Color.WHITE);
                boytxt.setTextColor(Color.WHITE);
                break;
            case "women":
                womenSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                womenIcon.setColorFilter(Color.WHITE);
                womentxt.setTextColor(Color.WHITE);
                break;
            case "men":
                menSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                menIcon.setColorFilter(Color.WHITE);
                mentxt.setTextColor(Color.WHITE);
                break;
            case "couple":
                coupleLayaout.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                coupleIcon.setColorFilter(Color.WHITE);
                coupleTxt.setTextColor(Color.WHITE);
                break;
            default:
                break;
        }
    }


    private void loadFaceMagicFragment() {
        try {
            FaceMagicFragment fragment = new FaceMagicFragment();
            getSupportFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .setCustomAnimations(
                            android.R.anim.fade_in,
                            android.R.anim.fade_out
                    )
                    .replace(R.id.fragment_container, fragment) // Replace with your fragment container ID
                    .commit();
        } catch (Exception e) {
            Log.e("FragmentError", "Error loading FaceMagicFragment", e);
        }
    }

    private void setInitIdes() {
        headText = findViewById(R.id.headText);
        help = findViewById(R.id.help);
        aiBaby = findViewById(R.id.aiBaby);
        creationsHome = findViewById(R.id.mycreationsHome);
        proHome = findViewById(R.id.proHome);
        scrollingText = findViewById(R.id.scrollingText);
        info = findViewById(R.id.info);
    }

    public void showCustomAppFeatureDialog() {
        if (CommonMethods.getInstance() != null) {
            if (!restrictFristTimeDialog()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableHomeScreenFilerDialog()) {
                    if (RemoteValues.getRemoteValues().getHomeScreenFilterDialogJson() != null) {
                        String jsonString = RemoteValues.getRemoteValues().getHomeScreenFilterDialogJson();
                        UserLauchCountManager.incrementLaunchCount(HomeActivity.this, HomeActivity.this, jsonString);
                        Log.d("filterDialog", "hadleDailog:4 ");
                    } else {
                        Log.d("filterDialog", "hadleDailog:2 ");
                    }
                } else {
                    Log.d("filterDialog", "hadleDailog:3 ");
                }
            }
        }
    }


    public void askPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1000);
        } else {

        }
    }

    private void showAppOpen() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getBottomSelectedMenu() != null && CommonMethods.getInstance().getBottomSelectedMenu().equals("FaceMagicFragment")) {
            if (MyAppOpen.AppOpenAdManager.appOpenAd != null) {
                MyAppOpen.AppOpenAdManager.appOpenAd.show(this);
                Log.d("showAppOpenAd", "true case working");
            } else {
                Log.d("showAppOpenAd", "false case working");
            }
        }
    }

    public boolean restrictFristTimeDialog() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("doNotShowFristTime", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("doNotShowFristTime", true);
            editor.apply();
            return true;
        }

        return false;
    }

    @Override
    protected void onPause() {
        super.onPause();

    }

    private void startZoomAnimation() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(proHome, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(proHome, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(proHome, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(proHome, "scaleY", 1.0f, 0.9f);
        zoomOutX.setDuration(1000);
        zoomOutY.setDuration(1000);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                zoomAnimatorSet.start();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
            }
        });
        zoomAnimatorSet.start();
    }


    private void startZoomAnimationTuto() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(help, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(help, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(help, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(help, "scaleY", 1.0f, 0.9f);
        zoomOutX.setDuration(1000);
        zoomOutY.setDuration(1000);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                zoomAnimatorSet.start();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
            }
        });

        zoomAnimatorSet.start();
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


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.master_bottom_navigation, menu);
        for (int i = 0; i < menu.size(); i++) {
            MenuItem menuItem = menu.getItem(i);
            menuItem.setActionView(R.layout.custom_menu_item);
            TextView textView = Objects.requireNonNull(menuItem.getActionView()).findViewById(R.id.menu_item_textview);
            textView.setText(menuItem.getTitle());
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return super.onOptionsItemSelected(item);
    }


    private void setAlarm() {
        SharedPreferences prefs = getSharedPreferences("Notifications_Frame", MODE_PRIVATE);
        boolean startServ = prefs.getBoolean("STARTSERVICE", true);
        if (startServ) {
            AlarmManager alarmMgr = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent receiverIntent = new Intent(getApplicationContext(), AboutAppReminderBroadcast.class);
            PendingIntent alarmIntent = PendingIntent.getBroadcast(getApplicationContext(), 0, receiverIntent, PendingIntent.FLAG_IMMUTABLE);
            long nextNotificationTime = System.currentTimeMillis() + (8 * 60 * 60 * 1000);
            if (alarmMgr != null) {
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, nextNotificationTime, 8 * 60 * 60 * 1000, alarmIntent);
            }
            SharedPreferences.Editor editorService = getSharedPreferences("Notifications_Frame", MODE_PRIVATE).edit();
            editorService.putBoolean("STARTSERVICE", false);
            editorService.apply();
        }
    }


    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    private void updateDialog() {
        if (!isFinishing()) {
            updateDialog = new Dialog(this);
            updateDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            updateDialog.setContentView(R.layout.update_dialog);
            Objects.requireNonNull(updateDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            updateDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            updateDialog.getWindow().setGravity(Gravity.CENTER);
            updateDialog.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(updateDialog);
            }
            Window window = updateDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
            CardView update = updateDialog.findViewById(R.id.update);
            TextView close = updateDialog.findViewById(R.id.close);
            TextView version = updateDialog.findViewById(R.id.version);
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableNoThanksInUpdateDialog()) {
                close.setVisibility(View.GONE);
            }
            TextView updateInfo = updateDialog.findViewById(R.id.updateInfo);
            if (appVersion > 0) {
                version.setText("V.1.8.1");
            }
            updateDialog.show();

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getUpdateText() != null) {
                updateInfo.setText(RemoteValues.getRemoteValues().getUpdateText());
            }

            update.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent updateIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                    startActivity(updateIntent);
                }
            });

            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (updateDialog != null && updateDialog.isShowing()) {
                        updateDialog.dismiss();
                    }
                }
            });
        }

    }

    public void loadAndStoreTheRewardAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(HomeActivity.this, getString(R.string.admob_reward), adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
//                loadAndStoreTheRewardAd();
            }

            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                rewardedAdloaded = rewardedAd;
            }
        });
    }


    public void dailyLimitdialog(Context context) {


        if (!((Activity) context).isFinishing()) {
            dailyLimit = new Dialog(context);
            dailyLimit.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dailyLimit.setContentView(R.layout.daily_limit_dialog);
            Objects.requireNonNull(dailyLimit.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dailyLimit.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dailyLimit.getWindow().setGravity(Gravity.CENTER);
            dailyLimit.getWindow().setWindowAnimations(R.style.DialogAnimation);
            dailyLimit.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dailyLimit);
            }
            final ImageView close = dailyLimit.findViewById(R.id.close_this);
            final CardView goPro = dailyLimit.findViewById(R.id.goPro);
            TextView dailyHead = dailyLimit.findViewById(R.id.limitHeadText);
            TextView dailyInfoText = dailyLimit.findViewById(R.id.unlimitedAccessText);
            ImageView dailyLimitDialogGif = dailyLimit.findViewById(R.id.dailyLimitDialogGif);
            Glide.with(context.getApplicationContext()).asGif().load(R.drawable.daily_limit_gif).into(dailyLimitDialogGif);
            dailyHead.setSelected(true);
            dailyInfoText.setSelected(true);
            dailyLimit.show();

            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dailyLimit != null && dailyLimit.isShowing()) {
                        dailyLimit.dismiss();
                    }
                }
            });

            goPro.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    MyFirebaseLogEvents.logCustomEvent(HomeActivity.this, "home_pro_clicked_daily_limit");
                    Intent intent = new Intent(context, PremiumScreen.class);
                    intent.putExtra("enablePremiumFlowAndChooseAction", "homeProTopRight");
                    context.startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
            });
        }
    }

    public void checkDailyLimit() {
        if (clickCount >= maxCountValue) {
            long currentTimestamp = System.currentTimeMillis();
            if (!isSameDay(lastClickTimestamp, currentTimestamp)) {
                editor.putLong("lastClickTimestamp", System.currentTimeMillis());
                editor.putInt("clickCount", 0);
                editor.apply();
                CommonMethods.getInstance().setFinalValueCount(0);
                clickCount = 0;

                Log.d("dailyLimitCount ", "Home Screen count set to 0 :::: " + CommonMethods.getInstance().getFinalValueCount());
                Log.d("dailyLimitCount ", "Home Screen is same day   :::: " + isSameDay(lastClickTimestamp, currentTimestamp));

            } else {

                Log.d("dailyLimitCount ", "HomeScreen last click:::: " + CommonMethods.getInstance().getLastClickcount());
                Log.d("dailyLimitCount ", "HomeScreen last clickCount::::  :::: " + CommonMethods.getInstance().getFinalValueCount());


                editor.putLong("lastClickTimestamp", CommonMethods.getInstance().getLastClickcount());
                editor.putInt("clickCount", CommonMethods.getInstance().getFinalValueCount());
                editor.apply();
            }
        }
    }

    public void updateData() {
        synchronized (this) {
            editor.putLong("lastClickTimestamp", CommonMethods.getInstance().getLastClickcount());
            editor.putInt("clickCount", CommonMethods.getInstance().getFinalValueCount());
            editor.apply();
        }
    }

    public boolean isSameDay(long timestamp1, long timestamp2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(new Date(timestamp1));
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(new Date(timestamp2));
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    @Override
    public void onBackPressed() {

        bottomDialog();


    }


    private void bottomDialog() {
        if (!isFinishing()) {


            final Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_exit);
            Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }
            dialog.getWindow().setGravity(Gravity.BOTTOM);
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;
            final CardView exitApp = dialog.findViewById(R.id.exitBtn);
            final CardView cancelExitApp = dialog.findViewById(R.id.cancelBtn);
            final FrameLayout nativeExit = dialog.findViewById(R.id.native_ad_exit);

            if (CommonMethods.getInstance() != null) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isExitNative()) {
                    CommonMethods.getInstance().loadNativeAd(this, nativeExit);
                } else {
                    nativeExit.setVisibility(View.GONE);
                }
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                nativeExit.setVisibility(View.GONE);
            }

            exitApp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setOnlyOnce(true);
                    }

                    rewardedAdloaded = null;

                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    if (Splash.splashInstance != null) {
                        if (Splash.splashInstance.trythisTextCs != null) {
                            Splash.splashInstance.trythisTextCs.setVisibility(View.GONE);

                        }
                        Splash.splashInstance.finish();
                    }
                    // Finish all activities and remove from recents
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        moveTaskToBack(true);
                        finishAndRemoveTask();
                        System.exit(0);
                    } else {
                        finishAffinity();
                        android.os.Process.killProcess(android.os.Process.myPid());
                    }
                }
            });


            cancelExitApp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }
            });

            dialog.show();

        }
    }

    private void chooseLang(String language) {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
            Localize.setLocale(HomeActivity.this, language);
            this.recreate();
        } else {
            checkDailyLimit();
            getIntent().putExtra("DAILY_COUNT", clickCount);
            Localize.setLocale(HomeActivity.this, language);
            this.recreate();
        }
    }

    public boolean isFirstTime() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("afterSubFristTime", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("afterSubFristTime", true);
            editor.apply();
            return true;
        }

        return false;
    }


    @Override
    protected void onResume() {
        super.onResume();

        CommonMethods commonMethods = CommonMethods.getInstance();
        if (commonMethods != null && commonMethods.isPremiumUser() && proHome != null) {
            proHome.setVisibility(View.GONE);
        }


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isIapPuchasedFromBillingClassLocal()) {
            if (homeAdapter != null && homeAdapter.getItemCount() > 0) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                    upadataAPIData();
                } else {
                    updateDataWithFilter();
                }
                Log.d("FaceSwapFragment", "onResume: bbbbb");
                CommonMethods.getInstance().setIapPuchasedFromBillingClassLocal(false);
            } else {
                Log.d("FaceSwapFragment", "onResume: 2");
            }
        }


        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getMainUrl() == null) {
                Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (intent != null) {
                    Toast.makeText(this, "Remote COnfig value got null", Toast.LENGTH_SHORT).show();
                    Log.d("restarting", "restarting");
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    Log.d("restarting", "restarting");
                    finish();
                }
            }
        } else {
            Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        }
    }


    @Override
    protected void onStart() {
        super.onStart();
    }

    /*public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }*/

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNavigate(int fragmentId) {

    }

    @Override
    public void onAllSuccess(String result) {
        runOnUiThread(() -> {

            // Update data
            CommonMethods.getInstance().setAllFrames(result);

            upadataAPIData();


        });
    }

    private void startWobble() {
        RotateAnimation rotate = new RotateAnimation(-5, 5, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);

        rotate.setDuration(100);
        rotate.setRepeatCount(5);
        rotate.setRepeatMode(Animation.REVERSE);
        sorting_clicked.startAnimation(rotate);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                startWobble();
            }
        }, rotate.getDuration() * rotate.getRepeatCount() + 1000);
    }

    @Override
    public void onMenSuccess(String result) {
        runOnUiThread(() -> {

            CommonMethods.getInstance().setMenFrames(result);

            upadataAPIData();


        });
    }

    private void upadataAPIData() {
        loadLocalisedCatNameString(HomeActivity.this).clear();
        getCatList().clear();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            findViewById(R.id.loadingPlaceHolder).setVisibility(View.GONE);
            initializeHomeRecyclerView();
            setRecyclerViewAnimation();
        }, 1000);
    }

    @Override
    public void onmWomenSuccess(String result) {
        runOnUiThread(() -> {
            CommonMethods.getInstance().setWomenFrames(result);
            upadataAPIData();
        });
    }

    @Override
    public void onmBoySuccess(String result) {
        runOnUiThread(() -> {
            CommonMethods.getInstance().setBoyFrames(result);
            upadataAPIData();
        });
    }

    @Override
    public void onmGirlSuccess(String result) {
        runOnUiThread(() -> {
            CommonMethods.getInstance().setGirlsFrames(result);
            upadataAPIData();
        });
    }

    @Override
    public void coupleSuccess(String result) {
        runOnUiThread(() -> {
            CommonMethods.getInstance().setCoupleJson(result);
            upadataAPIData();
        });
    }

    @Override
    public void onCoupleError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }

    @Override
    public void onAllError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }

    @Override
    public void onMenError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }

    @Override
    public void onWomenError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }

    @Override
    public void onBoyError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }

    @Override
    public void onGirlError(String errorMessage) {
        runOnUiThread(() -> {
            maintancace();
        });
    }


    public void maintancace() {
        if (!isFinishing()) {
            Dialog noServerDialog = new Dialog(this);
            noServerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            noServerDialog.setContentView(R.layout.maintanance);
            Objects.requireNonNull(noServerDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noServerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            noServerDialog.getWindow().setGravity(Gravity.CENTER);
            noServerDialog.setCancelable(false);
            noServerDialog.show();
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(noServerDialog);
            }

        }
    }


}
