package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.LanguageAdapter.KEY_LANGUAGE;
import static com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.LanguageAdapter.SHARED_PREF_NAME;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.LanguageAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.OnLanguageSelectedListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.DeviceLanguageHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleUtils;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.model.Language;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.OnBoardingActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class LanguageSelection extends AppCompatActivity implements OnLanguageSelectedListener {


    public static LanguageSelection languageSelection;
    public TextView /*proTextHome*/ headerLanguageScreen, request_language;
    public RelativeLayout languageNotFoundLayout;
    public LinearLayout languageCheck;
    public String value;
    public FirebaseAnalytics mFirebaseAnalytics;
    private RecyclerView recyclerView;
    private LanguageAdapter languageAdapter;
    private List<Language> languageList;
    private FrameLayout frameLayout;

    private EditText searchEditText;
    private String requestLangString;
    private boolean isKeyboardVisible = false;
    private String selectedLanguageCode = "en";

    @SuppressLint("Range")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_selection);

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(LanguageSelection.this);
        mFirebaseAnalytics.logEvent("language_1_view", null);

        languageSelection = this;
        setStatusBarBackground();
//        proTextHome = findViewById(R.id.proTextHome);
        languageNotFoundLayout = findViewById(R.id.languageNotFoundLayout);
        request_language = findViewById(R.id.request_language);
        headerLanguageScreen = findViewById(R.id.headerLanguageScreen);

        searchEditText = findViewById(R.id.search_edit_text);

        recyclerView = findViewById(R.id.langrecyclerView);
        languageCheck = findViewById(R.id.languageCheck);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));

        languageList = new ArrayList<>();
        loadLanguages();

        String deviceLanguageCode = DeviceLanguageHelper.getDeviceLanguage(this);
        int defaultPosition = findDefaultLanguagePosition(deviceLanguageCode);

        languageAdapter = new LanguageAdapter(languageList, this, defaultPosition, this);
        recyclerView.setAdapter(languageAdapter);

        frameLayout = findViewById(R.id.native_ad_language_selection);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed before text changes
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                languageAdapter.filterLanguageList(s.toString());
                requestLangString = s.toString();

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
            frameLayout.setVisibility(View.GONE);
        }


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableSearchBoxInLanguage()) {
            searchEditText.setVisibility(View.VISIBLE);
        } else {
            searchEditText.setVisibility(View.GONE);
        }
        if (CommonMethods.getInstance()!=null && !CommonMethods.getInstance().isPremiumUser()) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isLanguageNative()) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().loadNativeAd(this, frameLayout,"ca-app-pub-9569880823887785/5577725692");

                }
            } else {
                frameLayout.setVisibility(View.GONE);
            }
        }else{
            frameLayout.setVisibility(View.GONE);
        }

        final View rootLayout = findViewById(android.R.id.content);
        rootLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootLayout.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootLayout.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                // Keyboard is considered open if keypadHeight is greater than a threshold (15% of screen height)
                boolean isKeyboardNowVisible = keypadHeight > screenHeight * 0.15;

                if (isKeyboardNowVisible && !isKeyboardVisible && searchEditText.isFocused()) {
                    frameLayout.setVisibility(View.GONE);
                    isKeyboardVisible = true;  // Update state
                } else if (!isKeyboardNowVisible && isKeyboardVisible) {
                    frameLayout.setVisibility(View.VISIBLE);
                    isKeyboardVisible = false;
                }
            }
        });

        request_language.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMail(LanguageSelection.this, requestLangString);
            }
        });


        if (CommonMethods.getInstance() != null) {
            if (!CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableLanguageScreenInterstitialFromSplash()) {
                         InterstitialAdManager.getInstance().showAdWithLoading(
                                this,
                                "ca-app-pub-9569880823887785/3101673960",
                                () -> {

                                }
                        );

                }
            }
        }




        Intent intent = getIntent();
        value = intent.getStringExtra("from");


        startZoomAnimation();


        languageCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                MyFirebaseLogEvents.logCustomEvent(LanguageSelection.this,"language_selection_clicked_started_home");
                LocaleHelper.saveLanguage(LanguageSelection.this, selectedLanguageCode);
                saveLanguage(LanguageSelection.this, selectedLanguageCode);
                updateLocale(selectedLanguageCode);

                new Handler().postDelayed(() -> {
                    saveLanguage(LanguageSelection.this, selectedLanguageCode);
                    updateLocale(selectedLanguageCode);
                }, 100);


                Intent getIntent = getIntent();
                String fromSettings = getIntent.getStringExtra("from");
                if (fromSettings != null && fromSettings.equals("Settings")) {
                    MyFirebaseLogEvents.logCustomEvent(LanguageSelection.this,"language_selected_from_settings");
                    finish();
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setRestictFilterDialogHome(false);
                        CommonMethods.getInstance().setDefaultLanguageClicked(false);
                    }
                    Log.d("TUTORIAL", "onCreate: 9");
                } else {
                    if (value != null) {
                        if ("Splash".equals(value)) {
                            Intent intent = null;
                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableOnBaordingScreen()) {
//                                intent = new Intent(LanguageSelection.this, Tutorial.class);
                                intent = new Intent(LanguageSelection.this, OnBoardingActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                intent.putExtra("from", "Splash");
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                finish();
                                SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
                                String language = sharedPreferences.getString(KEY_LANGUAGE, "en");

                            } else {
                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enablePremiumAfterTutorial()) {
                                    Intent goP = new Intent(LanguageSelection.this, PremiumScreen.class);
                                    goP.putExtra("from", "Splash");
                                    startActivity(goP);
                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                    finish();
                                } else {
                                    SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
                                    String language = sharedPreferences.getString(KEY_LANGUAGE, "en");

                                    Intent intent1 = new Intent(LanguageSelection.this, HomeActivity.class);
                                    intent1.putExtra("from", "Splash");
                                    startActivity(intent1);
                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                    finish();
                                }


                            }

                        } else {
                            Intent intent1 = new Intent(LanguageSelection.this, HomeActivity.class);
                            intent1.putExtra("from", "Splash");
                            startActivity(intent1);

                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            finish();
                        }
                    } else {
                        Intent intent1 = new Intent(LanguageSelection.this, HomeActivity.class);
                        intent1.putExtra("from", "Splash");
                        startActivity(intent1);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        finish();

                    }

                }

            }
        });


        if (value != null) {
            if ("Settings".equals(value)) {
                if (CommonMethods.getInstance() != null) {
                    if (!CommonMethods.getInstance().isPremiumUser()) {
                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableLangageScreenInterstitialFromSetting()) {
                            CommonMethods.getInstance().setCreationAdVoilention(true);
//                            CommonMethods.getInstance().viewInterstitialAd(LanguageSelection.this, LanguageSelection.this,"ca-app-pub-9569880823887785/3101673960");
                        }
                    }
                }

            }
        }


    }


    private void openMail(Context context, String selectedLanguage) {
        String appVersion = getAppVersion(context);
        String details = generateEmailBody(selectedLanguage);

        try {
            Intent email = new Intent(Intent.ACTION_SEND);
            email.setType("message/rfc822");
            email.putExtra(Intent.EXTRA_EMAIL, new String[]{"hangoverstudios.mobile@gmail.com"});
            email.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name) + " " + appVersion + " Request Language.");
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

    private String generateEmailBody(String selectedLanguage) {
        return getString(R.string.hello) +
                getString(R.string.i_hope_this_message_finds_you_well) +
                getString(R.string.i_am_writing_to_request_the_addition_of_a_new_language_in_your_application) + getString(R.string.app_name) + "\n\n" +
                getString(R.string.requested_language) + selectedLanguage + "\n\n" +
                getString(R.string.we_appreciate_your_attention_to_this_matter_and_look_forward_to_your_response) +
                getString(R.string.thank_you_for_your_support) +
                getString(R.string.best_regards);
    }

    private void startZoomAnimation() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(languageCheck, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(languageCheck, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(languageCheck, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(languageCheck, "scaleY", 1.0f, 0.9f);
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

    @Override
    protected void onRestart() {
        super.onRestart();

        languageList = new ArrayList<>();
        loadLanguages();

        String deviceLanguageCode = DeviceLanguageHelper.getDeviceLanguage(this);
        if (deviceLanguageCode != null) {
            int defaultPosition = findDefaultLanguagePosition(deviceLanguageCode);
            if (!languageList.isEmpty() && recyclerView != null) {
                languageAdapter = new LanguageAdapter(languageList, this, defaultPosition, this);
                recyclerView.setAdapter(languageAdapter);
            }
        }

    }

    private void loadLanguages() {
        languageList.add(new Language("English", "English", "en", "flg_united_states"));
        languageList.add(new Language("Español", "Spanish", "es", "flg_spain"));
        languageList.add(new Language("हिंदी", "Hindi", "hi", "flg_India"));
        languageList.add(new Language("فارسی", "Persian", "fa", "flg_iran"));
        languageList.add(new Language("Français", "French", "fr", "flg_france"));
        languageList.add(new Language("Deutsch", "German", "de", "flg_germany"));
        languageList.add(new Language("中文", "Chinese (Simplified)", "zh", "flg_china"));
        languageList.add(new Language("日本語", "Japanese", "ja", "flg_japan"));
        languageList.add(new Language("한국어", "Korean", "ko", "flg_slovakia"));
        languageList.add(new Language("Русский", "Russian", "ru", "flg_russia"));
        languageList.add(new Language("Português", "Portuguese", "pt", "flg_portugal"));
        languageList.add(new Language("Italiano", "Italian", "it", "flg_italy"));
        languageList.add(new Language("Türkçe", "Turkish", "tr", "flg_turkey"));
        languageList.add(new Language("عربي", "Arabic", "ar", "flg_north_africa"));
        languageList.add(new Language("ไทย", "Thai", "th", "flg_thailand"));
        languageList.add(new Language("Dansk", "Danish", "da", "flg_denmark"));
        languageList.add(new Language("Norsk", "Norwegian", "no", "flg_norway"));
        languageList.add(new Language("Svenska", "Swedish", "sv", "flg_sweden"));
        languageList.add(new Language("Polski", "Polish", "pl", "flg_poland"));
        languageList.add(new Language("Filipino", "Filipino", "fil", "flg_philippines"));
        languageList.add(new Language("Indonesia", "Indonesian", "in", "flg_indonesia"));
        languageList.add(new Language("Finnish", "Finnish", "fi", "flg_finland"));
        languageList.add(new Language("Malay", "Malay", "ms", "flg_malaysia"));
        languageList.add(new Language("Nederlands", "Dutch", "nl", "flg_denmark"));
        languageList.add(new Language("Slovak", "Slovak", "sk", "flg_slovakia"));
        languageList.add(new Language("Việt", "Vietnamese", "vi", "flg_vietnam"));
        languageList.add(new Language("עברית", "Hebrew", "iw", "flg_israel"));
        languageList.add(new Language("বাংলা", "Bengali", "bn", "flg_bangladesh"));
        languageList.add(new Language("اردو", "Urdu", "ur", "flg_pakistan"));


        // Get device language and ensure it is at the 2nd position
        String deviceLanguageCode = Locale.getDefault().getLanguage();
        int defaultPosition = findDefaultLanguagePosition(deviceLanguageCode);

        if (defaultPosition != -1 && defaultPosition != 1) {
            // Remove the device language and insert it at the 2nd position
            Language defaultLanguage = languageList.remove(defaultPosition);
            languageList.add(1, defaultLanguage);
        }
    }

    private int findDefaultLanguagePosition(String deviceLanguage) {
        for (int i = 0; i < languageList.size(); i++) {
            if (languageList.get(i).getCode().equals(deviceLanguage)) {
                return i;
            }
        }
        return -1;  // Default position if not found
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
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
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

    public void updateTextViews(String languageCode) {
//        proTextHome.setText(LocaleUtils.getLocalizedString(this, languageCode, R.string.next));
        headerLanguageScreen.setText(LocaleUtils.getLocalizedString(this, languageCode, R.string.choose_language));
    }


    @Override
    public void onBackPressed() {
        Intent intent = getIntent();
        String value = intent.getStringExtra("from");
        if (value != null) {
            if ("Settings".equals(value)) {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    // Method to save language in SharedPreferences
    private void saveLanguage(Context context, String language) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(LanguageAdapter.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(LanguageAdapter.KEY_LANGUAGE, language);
        editor.putBoolean(LanguageAdapter.KEY_LANGUAGE_CHANGED, true);
        editor.apply();
    }

    // Method to update the locale
    private void updateLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        android.content.res.Configuration config = new android.content.res.Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }


    @Override
    public void onLanguageSelected(String selectedLanguageCode) {
        this.selectedLanguageCode = selectedLanguageCode;
    }
}