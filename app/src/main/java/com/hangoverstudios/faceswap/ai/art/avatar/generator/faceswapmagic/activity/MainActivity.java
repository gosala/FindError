package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.MyCreations;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.PremiumScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.SearchTags;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Settings;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.fragments.FaceMagicFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.fragments.FaceSwap;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.fragments.CommonFrag;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.HomeScreenRatingCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RestictRatingShowManager;

public class MainActivity extends AppCompatActivity {

    public static TextView heading_text;
    @SuppressLint("StaticFieldLeak")
    public static ProgressBar loaderprogress;
    @SuppressLint("StaticFieldLeak")
    public static LinearLayout loadingLayout;
    @SuppressLint("StaticFieldLeak")
    public static FrameLayout frameLayout;
    private final Handler handler = new Handler(Looper.getMainLooper());
    FaceMagicFragment fragment = new FaceMagicFragment();
    ShimmerFrameLayout progress_bar;
    private ImageView backCs;
    private String previousFilter;
    private ImageView faceswap, creations, settings, pro, mycreations;
    private LinearLayout faceSwapLinear, creationsLinear, settingsLinear;
    private TextView settingsText, faceswapText, creationsText;
    private boolean isIapUser;
    private FirebaseAnalytics mFirebaseAnalytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_main);

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(MainActivity.this);
        mFirebaseAnalytics.logEvent(AnalyticsConstants.tabs_scr_view, null);


        heading_text = findViewById(R.id.headCsm);
        loadingLayout = findViewById(R.id.loadingPlaceHolder);
        frameLayout = findViewById(R.id.frameLayout);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
            if (RemoteValues.getRemoteValues().isEnableSearchInHomeScreen()) {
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


        findViewById(R.id.searchLinLay).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SearchTags.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });


        if (CommonMethods.getInstance() != null) {
            isIapUser = CommonMethods.getInstance().isPremiumUser();
            CommonMethods.getInstance().setMainActivityOpend(true);
        }

        pro = findViewById(R.id.pro);

        if (isIapUser) {
            pro.setVisibility(View.GONE);
        }


        faceswap = findViewById(R.id.faceswap);
        creations = findViewById(R.id.creations);
        mycreations = findViewById(R.id.mycreations);
        settings = findViewById(R.id.settings);
        faceSwapLinear = findViewById(R.id.faceswapLinear);
        creationsLinear = findViewById(R.id.creationsLinear);
        settingsLinear = findViewById(R.id.settingsLinear);
        settingsText = findViewById(R.id.settingsText);
        faceswapText = findViewById(R.id.faceswapText);
        creationsText = findViewById(R.id.creationsText);
        backCs = findViewById(R.id.backCs);


        setStatusBarBackground();
        Intent resultIntent = new Intent();
        setResult(Activity.RESULT_OK, resultIntent);

        initViews();
        setupListeners();

//        progress_bar = findViewById(R.id.progress_bar);


//        progress_bar.setVisibility(View.GONE);
//        progress_bar.startShimmer();
//        Executors.newSingleThreadExecutor().execute(() -> {

        if (!isFinishing() && !isDestroyed()) {
            setCurrentFragment(new FaceSwap());
        }
        //        });


    }

    private void setCurrentFragment(Fragment fragment) {
        if (isFinishing() || isDestroyed()) return;

        FragmentManager fragmentManager = getSupportFragmentManager();
        if (!fragmentManager.isStateSaved()) {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.setReorderingAllowed(true);
            fragmentTransaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
            fragmentTransaction.replace(R.id.frameLayout, fragment);
//            fragmentTransaction.runOnCommit(() -> findViewById(R.id.progress_bar).setVisibility(View.GONE));
//            progress_bar.stopShimmer();
            fragmentTransaction.commit();
        }
    }

    private void initViews() {
        settingsText.setSelected(true);
        faceswapText.setSelected(true);
        creationsText.setSelected(true);
        backCs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void setupListeners() {
        mycreations.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MyCreations.class)));
        pro.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(MainActivity.this, "premium_clicked_main_screen");
            Intent intent = new Intent(MainActivity.this, PremiumScreen.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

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
    protected void onResume() {
        super.onResume();


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser() && findViewById(R.id.proView) != null) {
            findViewById(R.id.proView).setVisibility(View.GONE);
        }


        FaceMagicFragment fragment = new FaceMagicFragment();
        if (fragment != null) {

            int visitCount = FreeVideoTrialCountManager.getVisitCount(MainActivity.this);
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                if (visitCount >= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                    Log.d("MainScreenDattaCHanged", "ddd: working");
                    reloadData();
                }
            }
            if (RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().isSortingChanged()) {
                    Log.d("MainScreenDattaCHanged", "eeeee: working");
                    reloadData();
                    RemoteValues.getRemoteValues().setSortingChanged(false);
                } else {
                    Log.d("MainScreenDattaCHanged", "onResume: 33");
                }
            }
        } else {
            Log.d("MainScreenDattaCHanged", "onResume: 2");
        }


        if (RemoteValues.getRemoteValues() != null) {
            int visitCount = HomeScreenRatingCountManager.getVisitCount(this);
            int remoteratingCount = RemoteValues.getRemoteValues().getShowRatingHomeAndMainScreen();

            // Check if remoteratingCount is not zero to avoid division by zero
            if (remoteratingCount != 0 && visitCount % remoteratingCount == 0) {
                if (CommonMethods.getInstance().isFromResultUserCameBack()) {
                    if (!RestictRatingShowManager.getInstance(MainActivity.this).isGiveRating()) {
                        Settings settingInstance = new Settings();
                        settingInstance.ratingDialog(MainActivity.this);
                        HomeScreenRatingCountManager.setVisitCount(MainActivity.this, 0);
                    }
                }
            } else {
                Log.d("CallbacksAct", "user count::::::" + visitCount);
            }
        }


        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getMainUrl() == null) {
                Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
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

    @SuppressLint("NotifyDataSetChanged")
    private void reloadData() {
        if (fragment != null) {
            fragment.categoryList.clear();
            if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                fragment.categoryList.addAll(HomeActivity.homeActivity.getCatList());
                fragment.locanameTabsList.clear();
                fragment.locanameTabsList.addAll(HomeActivity.homeActivity.loadLocalisedCatNameString(MainActivity.this));
                if (fragment.adapter != null) {
                    if (RemoteValues.getRemoteValues() != null) {
                        Log.d("setSortingChanged", "onClick: ");
                        RemoteValues.getRemoteValues().setSortingChanged(true);
                    }
                    if (fragment.adapter.getItemCount() > 0) {
                        fragment.adapter.notifyDataSetChanged();
                    }
                   /* if (CommonFrag.recyclerView != null) {
                        CommonFrag.recyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                        CommonFrag.recyclerView.setAdapter(fragment.adapter);
                    }*/
                } else {

                }
            }
        }
    }


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }


}
