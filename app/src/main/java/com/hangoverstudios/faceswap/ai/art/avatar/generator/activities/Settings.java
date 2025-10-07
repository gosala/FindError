package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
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
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.AppAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RestictRatingShowManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.model.AppModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Settings extends AppCompatActivity {
    public static Settings settingsInstance;
    public CardView goPro;
    public LinearLayout proCompleteLay;
    public ShapeableImageView pro_image_shapable, normal_image_shapable, app_name;
    boolean isSharingInProgress = false;
    private FirebaseAnalytics mFirebaseAnalytics;
    private ImageView backSettings, twitterIcon, facebookIcon, instagramIcon;
    private RelativeLayout reportIssue, creations, rateUs, share, language, privacy, terms, tutorial, contactus, ourAppsRel, adPolicy;
    private TextView creationsT, rateUsT, shareT, languageT, privacyT, termsT, tutorialT, goProT, seeOurApps;
    private int a = 0;
    private LinearLayout customFaceSwapQuote, socialMediaLayout, ourAppsLinear;
    private RecyclerView recyclerView;
    private AppAdapter appAdapter;
    private List<AppModel> appList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_settings);

        settingsInstance = this;


        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnalytics.logEvent(AnalyticsConstants.SETTINGS_SCREEN, null);

        setStatusBarBackground();
        backSettings = findViewById(R.id.backSettings);
        ourAppsLinear = findViewById(R.id.ourAppsLinear);
        socialMediaLayout = findViewById(R.id.socialMediaLayout);
        proCompleteLay = findViewById(R.id.proCompleteLay);
        goPro = findViewById(R.id.goProSettings);
        creations = findViewById(R.id.creationsSettings);
        rateUs = findViewById(R.id.rateUsSettings);
        share = findViewById(R.id.shareSettings);
        language = findViewById(R.id.languageSettings);
        privacy = findViewById(R.id.privacypolicySettings);
        terms = findViewById(R.id.termsSettings);
        tutorial = findViewById(R.id.tutorialSettings);
        creationsT = findViewById(R.id.creationsTextS);
        rateUsT = findViewById(R.id.rateUsTextS);
        shareT = findViewById(R.id.shareTextS);
        languageT = findViewById(R.id.languageTextS);
        privacyT = findViewById(R.id.privacyPolicyTextS);
        termsT = findViewById(R.id.termsTextS);
        tutorialT = findViewById(R.id.tutorialTextS);
        goProT = findViewById(R.id.goProTextS);
        contactus = findViewById(R.id.contactus);
        pro_image_shapable = findViewById(R.id.pro_image_shapable);
        normal_image_shapable = findViewById(R.id.normal_image_shapable);
        app_name = findViewById(R.id.app_name);
        twitterIcon = findViewById(R.id.twitterIcon);
        facebookIcon = findViewById(R.id.facebookIcon);
        instagramIcon = findViewById(R.id.instagramIcon);
        ourAppsRel = findViewById(R.id.ourAppsRel);
        seeOurApps = findViewById(R.id.seeOurApps);


        adPolicy = findViewById(R.id.adPolicy);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableADPrivacyInsetting()) {
            adPolicy.setVisibility(View.VISIBLE);
        } else {
            adPolicy.setVisibility(View.GONE);
        }


        adPolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_ad_policy_click");
                if (Splash.splashInstance != null && Splash.splashInstance.googleMobileAdsConsentManager != null) {
                    Splash.splashInstance.googleMobileAdsConsentManager.showPrivacyOptionsForm(
                            Settings.this,
                            formError -> {
                                if (formError != null) {
                                    Log.e("ConsentFormError", "Failed to load privacy options form: " + formError.getMessage());
                                } else {
                                    Log.d("ConsentForm", "Privacy options form displayed successfully.");
                                }
                            }
                    );
                } else {
                    Log.w("ConsentForm", "ConsentManager or Splash instance is null.");
                }
            }
        });


        seeOurApps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_see_our_apps_click");
                navigateConsole();
            }
        });


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isDisableOurAppsInSettings()) {
            ourAppsLinear.setVisibility(View.GONE);
        }
        customFaceSwapQuote = findViewById(R.id.customFaceSwapQuote);
        reportIssue = findViewById(R.id.reportIssue);
        reportIssue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_report_issue_click");
                reportIssue(Settings.this, retrieveDeviceDetailsReportIssue(Settings.this));
            }
        });


        customFaceSwapQuote.setVisibility(View.GONE);

        contactus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_contact_us_click");
                openMail(Settings.this, retrieveDeviceDetails(Settings.this));
            }
        });
        twitterIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_twitter_click");
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?screen_name=FaceSwapMagic"));
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/FaceSwapMagic"));
                        startActivity(intent);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });


        facebookIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_facebook_click");
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("fb://profile/61560761266718"));
                    startActivity(intent);
                } catch (Exception e) {
                    // If the Facebook app is not installed, open the specific Facebook URL
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/people/FaceSwap-Magic/61560761266718/"));
                    startActivity(intent);
                }
            }
        });

        instagramIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_instagram_click");
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://user?username=face_swapmagic"));
                    startActivity(intent);
                } catch (Exception e) {
                    // If the Instagram app is not installed, open the specific Instagram URL
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/face_swapmagic/reels/"));
                    startActivity(intent);
                }
            }
        });


        TextView versionTxt = findViewById(R.id.versionTxt);
        versionTxt.setText(getString(R.string.version) + " " + "V.1.8.8");

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
            pro_image_shapable.setVisibility(View.GONE);
            goPro.setVisibility(View.GONE);
            proCompleteLay.setVisibility(View.GONE);
            normal_image_shapable.setVisibility(View.VISIBLE);
            app_name.setVisibility(View.VISIBLE);
        } else {
            pro_image_shapable.setVisibility(View.VISIBLE);
            normal_image_shapable.setVisibility(View.GONE);
            proCompleteLay.setVisibility(View.VISIBLE);
            goPro.setVisibility(View.VISIBLE);
            app_name.setVisibility(View.GONE);
        }


        backSettings.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_back_click");
            onBackPressed();
        });

        goPro.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_go_pro_click");
            Intent intent = new Intent(Settings.this, PremiumScreen.class);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(Settings.this, R.anim.slide_in_right, R.anim.slide_out_left);
            intent.putExtra("enablePremiumFlowAndChooseAction", "homeProTopRight");
            startActivity(intent, options.toBundle());
            finish();
        });

        creations.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_creations_click");
            mFirebaseAnalytics.logEvent(AnalyticsConstants.set_creation_click, null);
            Intent intent = new Intent(Settings.this, MyCreations.class);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(Settings.this, R.anim.slide_in_right, R.anim.slide_out_left);
            startActivity(intent, options.toBundle());
        });

        rateUs.setOnClickListener(v -> {

                    MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_rate_us_click");
                    ratingDialog(this);
                }

        );

        share.setOnClickListener(v -> {
            if (!isSharingInProgress) {
                isSharingInProgress = true;
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_share_click");
                shareApp();
                new Handler(Looper.getMainLooper()).postDelayed(() -> isSharingInProgress = false, 3000);
            }
        });

        language.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_language_click");
            mFirebaseAnalytics.logEvent(AnalyticsConstants.set_language_click, null);
            Intent intent = new Intent(Settings.this, LanguageSelection.class);
            intent.putExtra("from", "Settings");
            ActivityOptions options = ActivityOptions.makeCustomAnimation(Settings.this, R.anim.slide_in_right, R.anim.slide_out_left);
            startActivity(intent, options.toBundle());
        });


        privacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_privacy_policy_click");
                showWebView("PRIVACY_POLICY");
            }
        });

        terms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_terms_conditions_click");
                showWebView("T&C");

            }
        });

        tutorial.setOnClickListener(v -> {
            MyFirebaseLogEvents.logCustomEvent(Settings.this, "setting_tutorial_click");
            startActivity(new Intent(Settings.this, Tutorial.class).putExtra("fromHome", "toTuto"));
            finish();
        });

        startZoomAnimation();

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        appList = new ArrayList<>();

        try {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getOurAppsJson() != null) {
                JSONArray jsonArray = new JSONArray(RemoteValues.getRemoteValues().getOurAppsJson());

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);

                    if (jsonObject.has("app_icon") && jsonObject.has("app_url") && jsonObject.has("app_name")) {
                        AppModel appModel = new AppModel();
                        appModel.setApp_icon(jsonObject.getString("app_icon"));
                        appModel.setApp_url(jsonObject.getString("app_url"));
                        appModel.setApp_name(jsonObject.getString("app_name"));
                        appList.add(appModel);
                    }
                }
            } else {
                Log.e("AppAdapter", "Remote values or JSON string is null");
            }
        } catch (JSONException e) {
            // Log the error to track any issues in parsing the JSON
            Log.e("AppAdapter", "JSONException occurred: " + e.getMessage());
            e.printStackTrace();
        }

        if (!appList.isEmpty()) {
            appAdapter = new AppAdapter(appList, this);
            recyclerView.setAdapter(appAdapter);
        } else {
            Log.e("AppAdapter", "appList is empty, nothing to display");
            // Optionally, show a message to the user or handle gracefully
        }


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableSettingScreenTutorial()) {
            tutorial.setVisibility(View.VISIBLE);
        } else {
            tutorial.setVisibility(View.GONE);
        }

    }

    private void startZoomAnimation() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(goPro, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(goPro, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(goPro, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(goPro, "scaleY", 1.0f, 0.9f);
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

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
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

    private void logScreenView() {
        if (mFirebaseAnalytics != null) {
            Bundle params = new Bundle();
            params.putString(FirebaseAnalytics.Param.SCREEN_NAME, "Settings");
            params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, getClass().getSimpleName());
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
        }
    }


    private void showWebView(String url) {
        Intent intent = new Intent(Settings.this, PrivacyPolicy.class);
        intent.putExtra("FROM", url);
        startActivity(intent);
    }

    private void shareApp() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        String packageName = getPackageName();
        String appLink = "https://play.google.com/store/apps/details?id=" + packageName;
        String shareBody = getString(R.string.hey_there) + " " + getString(R.string.i_just_tried_faceswap_magic_and_it_s_amazing_you_can_swap_faces_create_fun_videos_and_much_more_check_it_out_and_have_some_fun) + " " + getString(R.string.download) + " " + getString(R.string.app_name) + ": " + appLink;
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        intent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(intent, "Share"));
    }

    private void ratingPlaystore(Context context) {
        Intent ratingIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + context.getPackageName()));
        context.startActivity(ratingIntent);
    }

    private void navigateConsole() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("https://play.google.com/store/apps/dev?id=5818413742592962651"));
        intent.setPackage("com.android.vending");
        startActivity(intent);
    }

    public void ratingDialog(Context context) {
        if (!isFinishing()) {
            if (context instanceof Settings) {
            } else if (context instanceof MainActivity) {
            }
            Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.rating_dialog);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }
//            dialog.setCanceledOnTouchOutside(false);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ImageView star_one = dialog.findViewById(R.id.one_star);
            ImageView star_two = dialog.findViewById(R.id.two_star);
            ImageView star_three = dialog.findViewById(R.id.three_star);
            ImageView star_four = dialog.findViewById(R.id.four_star);
            ImageView star_five = dialog.findViewById(R.id.five_star);
            CardView rateus = dialog.findViewById(R.id.rate_us);
            TextView close = dialog.findViewById(R.id.close);
            dialog.show();

            dialog.setOnCancelListener(dialogInterface -> {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setFromResultUserCameBack(false);
                }
            });

            star_one.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    if (context instanceof Settings) {
                    } else if (context instanceof MainActivity) {
                    }
                    star_one.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_three.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_four.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    a = 1;
                    if (a == 1 || a == 2 || a == 3) {
                        openMail(context, retrieveDeviceDetails(context));
                        dialog.dismiss();
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);

                    }
                }
            });

            star_two.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    if (context instanceof Settings) {
                    } else if (context instanceof MainActivity) {
                    }
                    star_one.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_four.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    a = 2;
                    if (a == 1 || a == 2 || a == 3) {
                        openMail(context, retrieveDeviceDetails(context));
                        dialog.dismiss();
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);

                    }
                }
            });

            star_three.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    star_one.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    a = 3;
                    if (a == 1 || a == 2 || a == 3) {
                        openMail(context, retrieveDeviceDetails(context));
                        dialog.dismiss();
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);

                    }
                    if (context instanceof Settings) {
                    } else if (context instanceof MainActivity) {
                    }
                }
            });

            star_four.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    star_one.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_five.setImageDrawable(context.getDrawable(R.drawable.empty_star));
                    a = 4;
                    if (a == 4 || a == 5) {
                        ratingPlaystore(context);
                        dialog.dismiss();
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);
                    }
                    if (context instanceof Settings) {
                    } else if (context instanceof MainActivity) {
                    }
                }
            });

            star_five.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    star_one.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    star_five.setImageDrawable(context.getDrawable(R.drawable.full_star));
                    a = 5;
                    if (a == 4 || a == 5) {
                        ratingPlaystore(context);
                        dialog.dismiss();
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);
                    }
                    if (context instanceof Settings) {
                    } else if (context instanceof MainActivity) {
                    }
                }
            });

            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }
            });

            rateus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFromResultUserCameBack(false);
                    }
                    if (a == 0) {
                        Toast.makeText(Settings.this, getString(R.string.please_rate_one_of_the_stars1), Toast.LENGTH_SHORT).show();
                    } else if (a == 1 || a == 2 || a == 3) {
                        RestictRatingShowManager.getInstance(Settings.this).setShowRating(true);
                        openMail(context, retrieveDeviceDetails(context));
                        dialog.dismiss();
                    } else {
                        ratingPlaystore(context);
                        dialog.dismiss();
                    }
                }
            });
        }
    }


    private String retrieveDeviceDetails(Context context) {
        String appVersion = null;
        appVersion = getAppVersion(context);

        String brand = Build.BRAND;
        String model = Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;

        String message = "Hello, " + "\n\n #### Please type a reply below ####\n\n" + "\n\nThank you," + "\n\nBrand: " + brand + "\nModel: " + model + "\nAndroid Version: " + androidVersion + "\nApp Version: " + appVersion;


        return message;
    }

    private String retrieveDeviceDetailsReportIssue(Context context) {
        String appVersion = getAppVersion(context);

        String brand = Build.BRAND;
        String model = Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;

        return "Hello," + "\nDetails of the Issue:" + "\n\nScreenshots or Recordings:\n[Attach any relevant files]\n" + "\n#### Please provide a detailed description of the issue you faced here ###\n\n\n" + "\n\nThank you," + "\n\n\n- Device Model: " + brand + " " + model + "\n- Operating System: Android " + androidVersion + "\n- App Version: " + appVersion;
    }

    private String getAppVersion(Context context) {
        if (context == null) {
            return " V.1.8.8";
        }
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return " V.1.8.8";
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return " V.1.8.8";
        }
    }


    // navigating directly to mail.. not to choose email
    private void openMail(Context context, String details) {
        String appVersion = getAppVersion(context);
        try {
            Intent email = new Intent(Intent.ACTION_SEND);
            email.setType("message/rfc822");
            email.putExtra(Intent.EXTRA_EMAIL, new String[]{"hangoverstudios.mobile@gmail.com"});
            email.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name) + appVersion + " Feature Request.");
            email.putExtra(Intent.EXTRA_TEXT, details);

            // Replace with the package name of the email client you want to use
            String emailClientPackage = "com.google.android.gm"; // Gmail app package

            email.setPackage(emailClientPackage);
            if (email.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(email);
            } else {
                showSnackbar("Email client not installed.", context);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showSnackbar("An error occurred while trying to send the email.", context);
        }
    }


    private void reportIssue(Context context, String details) {
        String appVersion = getAppVersion(context);
        try {
            Intent email = new Intent(Intent.ACTION_SEND);
            email.setType("message/rfc822");
            email.putExtra(Intent.EXTRA_EMAIL, new String[]{"hangoverstudios.mobile@gmail.com"});
            email.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name) + appVersion + " Issue Report.");
            email.putExtra(Intent.EXTRA_TEXT, details);

            // Replace with the package name of the email client you want to use
            String emailClientPackage = "com.google.android.gm"; // Gmail app package

            email.setPackage(emailClientPackage);
            if (email.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(email);
            } else {
                showSnackbar("Email client not installed.", context);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showSnackbar("An error occurred while trying to send the email.", context);
        }
    }

    private void showSnackbar(String message, Context context) {
        // Check if context is valid
        if (context == null) {
            Log.e("showSnackbar", "Context is null. Cannot show Snackbar.");
            return;
        }

        Snackbar snackbar = Snackbar.make(((Activity) context).findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT);
        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundColor(ContextCompat.getColor(context, R.color.red));
        snackbar.show();
    }


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}