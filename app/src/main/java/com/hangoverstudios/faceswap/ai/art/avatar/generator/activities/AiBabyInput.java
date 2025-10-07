package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

public class AiBabyInput extends AppCompatActivity {

    public PhotoData photoData;
    public FirebaseAnalytics mFirebaseAnaytics;
    private ImageView addFath, addMoth, backBabyInput, nativeAdInAppGal;
    private LinearLayout generateBaby, femaleSel, maleSel;
    private TextView fBack, mBack;
    private String babyGender;
    private FrameLayout small_native_ad_container, ad_view_banner_ai_baby;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_ai_baby_input);

        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.AI_BABY_SCREEN, null);
        ad_view_banner_ai_baby = findViewById(R.id.ad_view_banner_ai_baby);

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (Splash.splashInstance != null) {
                Splash.splashInstance.bannerAdShowCollapsible(ad_view_banner_ai_baby);
            }
        }

        setStatusBarBackground();
        setViewIds();
        setOnClicksListners();
        retriveDataFromAct();

    }


    private void retriveDataFromAct() {
        generateBaby.setForeground(new ColorDrawable(ContextCompat.getColor(this, R.color.shade)));
        maleSel.setForeground(new ColorDrawable(ContextCompat.getColor(this, R.color.shade)));

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableNativeADInFutureBabyScreen()) {
                Glide.with(this).asGif().load(R.drawable.loading_ad).into(nativeAdInAppGal);
                findViewById(R.id.nativeAdParent).setVisibility(View.GONE);
            } else {
                findViewById(R.id.nativeAdParent).setVisibility(View.GONE);
            }
        } else {
            findViewById(R.id.nativeAdParent).setVisibility(View.GONE);
        }

        babyGender = "boy";
        photoData = new PhotoData(this);
    }

    private void setOnClicksListners() {

        addFath.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto(true);
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImage(true);
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto(false);
                }
                Intent goInAppGal = new Intent(AiBabyInput.this, InAppGalleryActivity.class);
                startActivity(goInAppGal);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });
        addMoth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImage(true);
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto(false);
                    CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto(true);
                }
                Intent goInAppGal = new Intent(AiBabyInput.this, InAppGalleryActivity.class);
                startActivity(goInAppGal);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        backBabyInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        femaleSel.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View v) {
                mFirebaseAnaytics.logEvent(AnalyticsConstants.baby_scr_female_selcted, null);
                babyGender = "girl";
                femaleSel.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke_ai_baby));
                maleSel.setBackground(getResources().getDrawable(R.drawable.border_background));
                mBack.setTextColor((getResources().getColor(R.color.unselect_txt)));
                fBack.setTextColor((getResources().getColor(R.color.white)));
            }
        });

        maleSel.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View v) {
                mFirebaseAnaytics.logEvent(AnalyticsConstants.baby_scr_male_selcted, null);
                babyGender = "boy";
                maleSel.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke_ai_baby));
                femaleSel.setBackground(getResources().getDrawable(R.drawable.border_background));

                mBack.setTextColor((getResources().getColor(R.color.white)));
                fBack.setTextColor((getResources().getColor(R.color.unselect_txt)));

            }
        });


        final FrameLayout nativeExit = findViewById(R.id.native_ad_exit);

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().isEnableNativeAdInAIBabyGen()) {
                    CommonMethods.getInstance().loadNativeAd(this, "ca-app-pub-9569880823887785/4985552576", nativeExit);
                }
            } else {
                nativeExit.setVisibility(View.GONE);
            }
        }else{
            nativeExit.setVisibility(View.GONE);
        }

        generateBaby.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getStoreMotherImage() != null && CommonMethods.getInstance().getStoreFatherImage() != null) {
                    mFirebaseAnaytics.logEvent(AnalyticsConstants.baby_gen_click, null);
                    CommonMethods.getInstance().setBabyGender(babyGender);
                    Intent intent = new Intent(AiBabyInput.this, Processing.class);
                    intent.putExtra("fromFeature", "baby");
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    ActivityOptions options = ActivityOptions.makeCustomAnimation(AiBabyInput.this, R.anim.slide_in_right, R.anim.slide_out_left);
                    startActivity(intent, options.toBundle());
                } else {
                    Toast.makeText(AiBabyInput.this, R.string.please_add_both_parents_photo, Toast.LENGTH_SHORT).show();
                }

            }
        });

    }

    private void setViewIds() {

        backBabyInput = findViewById(R.id.backBabyInput);
        small_native_ad_container = findViewById(R.id.small_native_ad_container);
        addFath = findViewById(R.id.addFath);
        addMoth = findViewById(R.id.addMoth);
        generateBaby = findViewById(R.id.generateBaby);
        femaleSel = findViewById(R.id.femaleSel);
        maleSel = findViewById(R.id.maleSel);
        nativeAdInAppGal = findViewById(R.id.nativeAdInAppGal);
        fBack = findViewById(R.id.fBack);
        mBack = findViewById(R.id.mBack);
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


    public boolean fristTimeFatherTextView() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("showFatherTextVieww", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("showFatherTextVieww", true);
            editor.apply();
            return true;
        }
        return false;
    }

    public boolean fristTimeMotherTextView() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("showMotherTextVieww", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("showMotherTextVieww", true);
            editor.apply();
            return true;
        }
        return false;
    }


    @Override
    protected void onResume() {
        super.onResume();


        if (CommonMethods.getInstance() != null) {
            //restriction
            if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
                // Check if the father photo file path is not null
                if (CommonMethods.getInstance().getStoreFatherImage() != null) {
                    if (fristTimeFatherTextView()) {
                        replaceImageTextView(findViewById(R.id.replaceTextViewFather));
                    }
                    Glide.with(this).load(CommonMethods.getInstance().getStoreFatherImage()).into((ImageView) findViewById(R.id.addFath));
                }
            } else {
                // Handle the mother photo case
                if (CommonMethods.getInstance().getStoreMotherImage() != null) {
                    if (fristTimeMotherTextView()) {
                        replaceImageTextView(findViewById(R.id.replaceTextViewMother));
                    }
                    Glide.with(this).load(CommonMethods.getInstance().getStoreMotherImage()).into((ImageView) findViewById(R.id.addMoth));
                }
            }
            if (CommonMethods.getInstance().getStoreMotherImage() != null && CommonMethods.getInstance().getStoreFatherImage() != null) {
                generateBaby.setForeground(null);
                maleSel.setForeground(null);
            }
        }

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedBackInResultScreen()) {
            generateBaby.setForeground(new ColorDrawable(ContextCompat.getColor(this, R.color.shade)));
            CommonMethods.getInstance().setUserClickedBackInResultScreen(false);
            Glide.with(this).load(R.drawable.baby_img_stroke).into((ImageView) findViewById(R.id.addMoth));
            Glide.with(this).load(R.drawable.baby_img_stroke).into((ImageView) findViewById(R.id.addFath));
        }

    }

    private void replaceImageTextView(TextView replaceTextView) {
        replaceTextView.setVisibility(TextView.VISIBLE);

        AlphaAnimation blinkAnimation = new AlphaAnimation(0.0f, 1.0f);
        blinkAnimation.setDuration(1000);
        blinkAnimation.setRepeatMode(Animation.REVERSE);
        blinkAnimation.setRepeatCount(3); // Blink 3 times total (2 repetitions)

        // Start the animation
        replaceTextView.startAnimation(blinkAnimation);

        // After the blink, dismiss the TextView
        blinkAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                // No action on animation start
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                replaceTextView.setVisibility(TextView.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
                // No action on animation repeat
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        addFath.setImageDrawable(null);
        addMoth.setImageDrawable(null);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setStoreMotherImage(null);
            CommonMethods.getInstance().setStoreFatherImage(null);
        }
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

}