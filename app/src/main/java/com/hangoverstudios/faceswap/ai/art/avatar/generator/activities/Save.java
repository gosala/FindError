package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static android.widget.Toast.LENGTH_SHORT;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.transition.ChangeBounds;
import android.transition.ChangeImageTransform;
import android.transition.Transition;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RestictRatingShowManager;

import java.io.File;
import java.util.List;

public class Save extends AppCompatActivity {
    public static SharedPreferences sharedPreferencesStyleUsed;
    public static Save saveInstance;
    private final Bundle saveAnlyticsBundle = new Bundle();
    public FirebaseAnalytics mFirebaseAnaytics;

    String resultFrom;
    RelativeLayout fullScreenLayout;
    ImageView closeButton;
    VideoView fullScreenVideo;
    private ImageView imageSaved, back, facebook, share, instagram, whatsapp, preview;
    private String savePath;
    private VideoView videoOutputImage;
    private int fileValue;
    private Uri imgUri = null;
    private RelativeLayout header;
    private TextView shareText, saveSubText;
    private String shareIntentText;
    private LinearLayout shareLayout;
    private String videoPath;
    private TextView saveHead;
    private int a = 0;
    private boolean iapUser;
    private int useCount;
    private SharedPreferences.Editor stylesusedEditor;
    private int styleUsedCount;
    private int remoteratingCount;


    private void startWobble(View view) {
        Handler handler = new Handler(Looper.getMainLooper());
        RotateAnimation rotate = new RotateAnimation(-1, 1, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);

        rotate.setDuration(100);
        rotate.setRepeatCount(5);
        rotate.setRepeatMode(Animation.REVERSE);
        view.startAnimation(rotate);

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                startWobble(view);
            }
        }, rotate.getDuration() * rotate.getRepeatCount() + 1000);
    }

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_save);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setSaveActivityRunning(true);
        }


        setStatusBarBackground();
        saveInstance = this;


        closeButton = findViewById(R.id.closeButtonFullScreen);
        fullScreenVideo = findViewById(R.id.fullScreenVideo);

        savePath = getIntent().getStringExtra("savedVideoPath");

        findViewById(R.id.home_save).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_HomeButtonClicked");

                if (CommonMethods.getInstance() != null &&
                        (CommonMethods.getInstance().isUserClicksOnBabyPredictionNotification() ||
                                CommonMethods.getInstance().isUserClicksOnNormalFaceNotification() ||
                                CommonMethods.getInstance().isUserClickedOnShowImageDialog())) {

                    CommonMethods.getInstance().setUserClicksOnBabyPredictionNotification(false);
                    CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(false);
                    CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);

                    Intent homeInt = new Intent(Save.this, HomeActivity.class);
                    if (RemoteValues.getRemoteValues() != null) {
                        RemoteValues.getRemoteValues().setSortingChanged(true);
                    }
                    startActivity(homeInt);
                    finish();
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setRestictFilterDialogHome(false);
                    }
                    Log.d("saveAction", "1: ");
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                }else{
                Intent intent = new Intent(Save.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.putExtra("skipApi", true);
                startActivity(intent);
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSaveActivityRunning(false);
                }
                finish();


               /* Intent intent = new Intent(Save.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSaveActivityRunning(false);
                }
                finish();*/
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                }
            }
        });


        fullScreenLayout = findViewById(R.id.fullScreenLayout);

//        String packageName = this.getPackageName();

        shareIntentText = getString(R.string.discover_the_magic_of_face_swapping)
                + getString(R.string.transform_your_selfies_into_something_extraordinary_with_the_face_swap_magic_app)
                + getString(R.string.swap_faces_effortlessly) + getString(R.string.create_ai_powered_avatars)
                + getString(R.string.unleash_your_creativity)
                + getString(R.string.try_it_now_and_join_the_fun)
                + "https://play.google.com/store/apps/details?id=com.hangoverstudios.faceswap.ai.art.avatar.generator";


        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.SAVE_SCREEN, null);

        saveAnlyticsBundle.putString("Activity", "Save");

        FrameLayout native_ad_confirmation = findViewById(R.id.native_ad_confirmation);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            Log.d("AdLoader", "Start Ad Load: ");
            CommonMethods.getInstance().loadNativeAd(this, native_ad_confirmation);
        } else {
            native_ad_confirmation.setVisibility(View.GONE);
        }


        resultFrom = getIntent().getStringExtra("resultFrom");
        imageSaved = findViewById(R.id.imageSaved);
        back = findViewById(R.id.backSave);
        facebook = findViewById(R.id.facebook);
        share = findViewById(R.id.shareSave);
        instagram = findViewById(R.id.instagram);
        whatsapp = findViewById(R.id.whatsapp);
        preview = findViewById(R.id.preview);
        header = findViewById(R.id.header);
        shareText = findViewById(R.id.shareText);
        saveSubText = findViewById(R.id.saveSubText);
        shareLayout = findViewById(R.id.shareLayout);
        saveHead = findViewById(R.id.saveHeadText);
        videoOutputImage = findViewById(R.id.videoOutputImage);

        new Handler(Looper.getMainLooper()).post(() -> {
            startWobble(preview);
        });


        shareText.setSelected(true);

        if (CommonMethods.getInstance() != null) {
            iapUser = CommonMethods.getInstance().isPremiumUser();
            CommonMethods.getInstance().setInterstitialInResult(false);
        }

        sharedPreferencesStyleUsed = getSharedPreferences("StyleUsed_Pref", Context.MODE_PRIVATE);
        stylesusedEditor = sharedPreferencesStyleUsed.edit();
        styleUsedCount = sharedPreferencesStyleUsed.getInt("styleUsedCountKey", 0);
        useCount = sharedPreferencesStyleUsed.getInt("count", 1);

        if (RemoteValues.getRemoteValues() != null) {
            remoteratingCount = RemoteValues.getRemoteValues().getShowRating();
        }

        Intent intent = getIntent();
        String value = intent.getStringExtra("from");
        if (value != null) {
            if ("Result".equals(value)) {
                if (RemoteValues.getRemoteValues() != null && !RemoteValues.getRemoteValues().isInAppReview()) {

                } else {
                    if (useCount == remoteratingCount) {
                        ratingDialog();
                    } else {
                        useCount++;
                        stylesusedEditor.putInt("count", useCount);
                        stylesusedEditor.apply();
                    }
                }
            }
        }


        /*preview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_PreviewButtonClicked");
                findViewById(R.id.progress_bar).setVisibility(View.GONE);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Preview");
                showFullScreenImage();
            }
        });*/

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_BackButtonClicked");
                back.setSelected(true);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "SaveBack");
                onBackPressed();
            }
        });

        facebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_Facebook_Share_ButtonClicked");
                facebook.setSelected(true);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Facebook");

                shareImageOnfacebook();
            }
        });

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_Share_ButtonClicked");
                share.setSelected(true);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Share");
                shareImageAnyWhere();
            }
        });

        instagram.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_Instagram_Share_ButtonClicked");
                instagram.setSelected(true);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Instagram");
                shareImageOnInstagram();
            }
        });

        whatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Save.this,"save_WhatsApp_Share_ButtonClicked");
                whatsapp.setSelected(true);
                saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "WhatsApp");

                shareImageOnWhatsapp();
            }
        });


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
            shareText.setText(R.string.video_saved_to_your_gallery);
            saveSubText.setText(R.string.share_your_hd_video);

            Intent savedVideo = getIntent();
            if (savedVideo != null) {
                videoPath = savedVideo.getStringExtra("savedVideoPath");
                Log.d("VideoPath", "onCreate: 2 ;;;;;;;;" + videoPath);
                if (videoPath != null) {
                    Log.d("VideoPath", "onCreate: 3  ");
                    videoOutputImage.setVisibility(View.VISIBLE);
                    videoOutputImage.setVideoPath(videoPath);
                    videoOutputImage.start();
                    videoOutputImage.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                        @Override
                        public void onCompletion(MediaPlayer mediaPlayer) {
                            videoOutputImage.seekTo(0);
                            videoOutputImage.start();
                        }
                    });

                } else {

                }
            } else {

            }
        } else {
            videoOutputImage.setVisibility(View.GONE);
        }

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {


            /*videoOutputImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    imageSaved.setVisibility(View.GONE);
                    videoOutputImage.setSelected(true);
                    showFullScreenImage();
                }
            });*/
            Log.d("catNNNAMME", "onCreate: 1");
        } else {
            init();
            Log.d("catNNNAMME", "onCreate: 2");

        }

        Intent saveIntent = getIntent();
        if (saveIntent != null) {
            imageSaved.setVisibility(View.VISIBLE);
            String saveInt = saveIntent.getStringExtra("fromCreation");
            if (saveInt != null && saveInt.equals("toSave")) {
                init();
            }
        }

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Check if it's the request code for setting wallpaper
        if (requestCode == 5001) {
            // If the result is OK, show a welcome toast
            if (resultCode == RESULT_OK) {

            } else if (resultCode == RESULT_CANCELED) {
            }
        }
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
    protected void onPause() {
        super.onPause();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
            if (videoOutputImage != null) {
                videoOutputImage.start();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
            if (videoOutputImage != null) {
                videoOutputImage.start();
            }
        }
    }

    public void ratingDialog() {
        if (!isFinishing()) {
            stylesusedEditor.putInt("count", 1);
            stylesusedEditor.apply();
            Dialog dialog = new Dialog(this);
            dialog.setContentView(R.layout.rating_dialog);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
//            dialog.setCanceledOnTouchOutside(false);

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }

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
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    useCount++;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    star_one.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_three.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_four.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(getDrawable(R.drawable.empty_star));
                    a = 1;
                    if (a == 1 || a == 2 || a == 3) {
                        messagetoMail();
                        dialog.dismiss();
                    }
                }
            });

            star_two.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    useCount++;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    star_one.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_four.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(getDrawable(R.drawable.empty_star));
                    a = 2;
                    if (a == 1 || a == 2 || a == 3) {
                        messagetoMail();
                        dialog.dismiss();
                    }
                }
            });

            star_three.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    useCount++;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    star_one.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(getDrawable(R.drawable.empty_star));
                    star_five.setImageDrawable(getDrawable(R.drawable.empty_star));
                    a = 3;
                    if (a == 1 || a == 2 || a == 3) {
                        messagetoMail();
                        dialog.dismiss();
                    }
                }
            });

            star_four.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    useCount++;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    star_one.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_five.setImageDrawable(getDrawable(R.drawable.empty_star));
                    a = 4;
                    if (a == 4 || a == 5) {
                        RestictRatingShowManager.getInstance(Save.this).setShowRating(true);

                        ratingPlaystore();
                        dialog.dismiss();
                    }
                }
            });

            star_five.setOnClickListener(new View.OnClickListener() {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                public void onClick(View v) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    useCount++;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    star_one.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_two.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_three.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_four.setImageDrawable(getDrawable(R.drawable.full_star));
                    star_five.setImageDrawable(getDrawable(R.drawable.full_star));
                    a = 5;
                    if (a == 4 || a == 5) {
                        RestictRatingShowManager.getInstance(Save.this).setShowRating(true);
                        ratingPlaystore();
                        dialog.dismiss();
                    }
                }
            });

            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    useCount = 1;
                    stylesusedEditor.putInt("count", useCount);
                    stylesusedEditor.apply();
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }
            });

            rateus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (a == 0) {
                        Toast.makeText(Save.this, getString(R.string.please_rate_one_of_the_stars), LENGTH_SHORT).show();
                    } else if (a == 1 || a == 2 || a == 3) {
                        messagetoMail();
                        dialog.dismiss();
                    } else {
                        ratingPlaystore();
                        dialog.dismiss();
                    }
                }
            });
        }
    }


    private void ratingPlaystore() {
        String playStoreUrl = "market://details?id=" + getPackageName();
        String webUrl = "https://play.google.com/store/apps/details?id=" + getPackageName();

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        // Check if Play Store is available
        if (isPlayStoreAvailable(intent)) {
            startActivity(intent);
        } else {
            // Fallback to web browser if Play Store is unavailable
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(webIntent);
        }
    }

    private boolean isPlayStoreAvailable(Intent intent) {
        PackageManager packageManager = getPackageManager();
        List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return resolveInfos != null && !resolveInfos.isEmpty();
    }


    private void messagetoMail() {
        RestictRatingShowManager.getInstance(Save.this).setShowRating(true);
        openMail();
    }

    private void openMail() {
        try {
            Intent email = new Intent(Intent.ACTION_SEND);
            email.putExtra(Intent.EXTRA_EMAIL, new String[]{"hangoverstudios.mobile@gmail.com"});
            email.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name) + " Feedback ");
            email.putExtra(Intent.EXTRA_TEXT, "Please give us your feedback we will improve");
            email.setType("message/rfc822");
            email.setPackage("com.google.android.gm");
            startActivity(email);
        } catch (Exception i) {
            Toast.makeText(this, getString(R.string.gmail_app_not_found), LENGTH_SHORT).show();
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    private void showFullScreenImage() {
        ImageView fullScreenImage = findViewById(R.id.fullScreenImage);
        fullScreenLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("fullscreen", "onClick: full screen clciked");
            }
        });

        if (savePath != null) {
            if (savePath.endsWith(".mp4")) {
                fullScreenVideo.setVisibility(View.VISIBLE);
                imageSaved.setVisibility(View.GONE);
                fullScreenVideo.setVideoPath(savePath);
                fullScreenVideo.start();
                fullScreenVideo.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mediaPlayer) {
                        fullScreenVideo.seekTo(0);
                        fullScreenVideo.start();
                    }
                });
            } else {
                imageSaved.setVisibility(View.VISIBLE);
                fullScreenVideo.setVisibility(View.GONE);

                Glide.with(this).load(savePath).transition(DrawableTransitionOptions.withCrossFade()).into(fullScreenImage);

            }
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            TransitionSet transitionSet = new TransitionSet();
            Transition changeBounds = new ChangeBounds();
            Transition changeImageTransform = new ChangeImageTransform();
            transitionSet.addTransition(changeBounds);
            transitionSet.addTransition(changeImageTransform);
            transitionSet.setDuration(500);

            getWindow().setSharedElementEnterTransition(transitionSet);
            getWindow().setSharedElementReturnTransition(transitionSet);

            TransitionManager.beginDelayedTransition(fullScreenLayout, transitionSet);

            fullScreenLayout.setVisibility(View.VISIBLE);
            closeButton.setVisibility(View.VISIBLE);
            header.setVisibility(View.GONE);
            imageSaved.setVisibility(View.GONE);
            shareText.setVisibility(View.GONE);
            shareLayout.setVisibility(View.GONE);

            closeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    fullScreenVideo.stopPlayback();
                    closeButton.setSelected(true);
                    TransitionManager.beginDelayedTransition(fullScreenLayout, transitionSet);
                    fullScreenLayout.setVisibility(View.GONE);
                    closeButton.setVisibility(View.GONE);
                    header.setVisibility(View.VISIBLE);
                    imageSaved.setVisibility(View.VISIBLE);
                    shareText.setVisibility(View.VISIBLE);
                    shareLayout.setVisibility(View.VISIBLE);
                    videoOutputImage.start();
                }
            });
        } else {
            fullScreenLayout.setVisibility(View.VISIBLE);
            closeButton.setVisibility(View.VISIBLE);
            header.setVisibility(View.GONE);
            imageSaved.setVisibility(View.GONE);
            shareText.setVisibility(View.GONE);
            shareLayout.setVisibility(View.GONE);

            closeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    fullScreenVideo.stopPlayback();
                    closeButton.setSelected(true);
                    fullScreenLayout.setVisibility(View.GONE);
                    closeButton.setVisibility(View.GONE);
                    header.setVisibility(View.VISIBLE);
                    imageSaved.setVisibility(View.VISIBLE);
                    shareText.setVisibility(View.VISIBLE);
                    shareLayout.setVisibility(View.VISIBLE);
                    videoOutputImage.start();
                }
            });

        }
    }

    private void shareImageOnWhatsapp() {
        String packageName = this.getPackageName();
        if (CommonMethods.getInstance().isVideoSwap()) {
            Intent savedVideo = getIntent();
            if (savedVideo != null) {
                videoPath = savedVideo.getStringExtra("savedVideoPath");
                if (videoPath != null) {
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
                        whatsappIntent.setType("video/*");
                        whatsappIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        whatsappIntent.putExtra(Intent.EXTRA_TEXT, shareIntentText); // Adding text message
                        whatsappIntent.setPackage("com.whatsapp");
                        whatsappIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        if (whatsappIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(whatsappIntent);
                        } else {
                            Toast.makeText(Save.this, R.string.whatsapp_not_installed, LENGTH_SHORT).show();
                        }
                    } else {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                            videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                            Log.e("SaveActivity", "videoPath is null: " + videoPath);
                            File videoFileNew = new File(videoPath);
                            if (videoFileNew.exists()) {
                                Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                                Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                                facebookIntent.setType("video/*");
                                facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                                facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                facebookIntent.setPackage("com.facebook.katana");
                                if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                                    startActivity(facebookIntent);
                                } else {
                                    Toast.makeText(Save.this, R.string.facebook_not_installed, LENGTH_SHORT).show();
                                }
                            } else {
                                Log.d("fileShareIssue", "4: ");
                            }
                        } else {
                            Log.d("fileShareIssue", "5: ");
                        }
                        Log.d("fileShareIssue", "1: ");
                    }
                } else {
                    Log.d("fileShareIssue", "2: ");
                }
            } else {
                Log.d("fileShareIssue", "3: ");


            }
        } else {
            Log.d("fileShareIssue", "6: ");
            if (savePath == null) {
                Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
                return;
            }
            Uri imgUri = null;
            imgUri = FileProvider.getUriForFile(Save.this, packageName + ".fileprovider", new File(savePath));
            Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
            whatsappIntent.setType("image/*");
            whatsappIntent.setPackage("com.whatsapp");
            whatsappIntent.putExtra(Intent.EXTRA_TEXT, shareIntentText);
            whatsappIntent.putExtra(Intent.EXTRA_STREAM, imgUri);
            whatsappIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivity(whatsappIntent);
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "WhatsApp is not installed", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void shareImageOnInstagram() {
        if (CommonMethods.getInstance().isVideoSwap()) {
            Intent savedVideo = getIntent();
            if (savedVideo != null) {
                videoPath = savedVideo.getStringExtra("savedVideoPath");
                if (videoPath != null) {
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent instagramIntent = new Intent(Intent.ACTION_SEND);
                        instagramIntent.setType("video/*");
                        instagramIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        instagramIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        instagramIntent.setPackage("com.instagram.android");
                        if (instagramIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(instagramIntent);
                        } else {
                            Toast.makeText(this, "Instagram not installed", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                            videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                            Log.e("SaveActivity", "videoPath is null: " + videoPath);
                            File videoFileNew = new File(videoPath);
                            if (videoFileNew.exists()) {
                                Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                                Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                                facebookIntent.setType("video/*");
                                facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                                facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                facebookIntent.setPackage("com.facebook.katana");
                                if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                                    startActivity(facebookIntent);
                                } else {
                                    Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Log.d("fileShareIssue", "4: ");
                            }
                        } else {
                            Log.d("fileShareIssue", "5: ");
                        }
                    }
                } else {

                }
            } else {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                    videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                    Log.e("SaveActivity", "videoPath is null: " + videoPath);
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                        facebookIntent.setType("video/*");
                        facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        facebookIntent.setPackage("com.facebook.katana");
                        if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(facebookIntent);
                        } else {
                            Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                    }
                }
            }
        } else {

            if (savePath != null) {
                File file = new File(savePath);
                if (fileValue == 0) {
                    if (file.exists()) {
                        Log.d("SaveActivity", "File exists: " + savePath);
                        imgUri = FileProvider.getUriForFile(Save.this, this.getPackageName() + ".fileprovider", file);
                    } else {
                        Log.e("SaveActivity", "File does not exist: " + savePath);
                    }
                } else {
                    imgUri = FileProvider.getUriForFile(Save.this, this.getPackageName() + ".fileprovider", file);
                }
            }


            if (imgUri == null) {
                Toast.makeText(this, "Error: Image URI is null", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareIntentText);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imgUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.setPackage("com.instagram.android");
            try {
                startActivity(shareIntent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Instagram is not installed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void shareImageOnfacebook() {
        if (CommonMethods.getInstance().isVideoSwap()) {
            Intent savedVideo = getIntent();
            if (savedVideo != null) {
                videoPath = savedVideo.getStringExtra("savedVideoPath");
                if (videoPath != null) {
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                        facebookIntent.setType("video/*");
                        facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        facebookIntent.setPackage("com.facebook.katana");
                        if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(facebookIntent);
                        } else {
                            Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                            videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                            Log.e("SaveActivity", "videoPath is null: " + videoPath);
                            File videoFileNew = new File(videoPath);
                            if (videoFileNew.exists()) {
                                Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                                Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                                facebookIntent.setType("video/*");
                                facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                                facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                facebookIntent.setPackage("com.facebook.katana");
                                if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                                    startActivity(facebookIntent);
                                } else {
                                    Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Log.d("fileShareIssue", "4: ");
                            }
                        } else {
                            Log.d("fileShareIssue", "5: ");
                        }
                    }
                } else {


                }
            } else {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                    videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                    Log.e("SaveActivity", "videoPath is null: " + videoPath);
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                        facebookIntent.setType("video/*");
                        facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        facebookIntent.setPackage("com.facebook.katana");
                        if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(facebookIntent);
                        } else {
                            Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                    }
                }
            }
        } else {
            if (savePath != null) {
                File file = new File(savePath);
                if (fileValue == 0) {
                    if (file.exists()) {
                        Log.d("SaveActivity", "File exists: " + savePath);
                        imgUri = FileProvider.getUriForFile(Save.this, this.getPackageName() + ".fileprovider", file);
                    } else {
                        Log.e("SaveActivity", "File does not exist: " + savePath);
                    }
                } else {
                    imgUri = FileProvider.getUriForFile(Save.this, this.getPackageName() + ".fileprovider", file);
                }
            } else {
                Log.e("SaveActivity", "savePathisnull: " + savePath);
            }
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareIntentText);
            shareIntent.putExtra(Intent.EXTRA_STREAM, imgUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.setPackage("com.facebook.katana");
            try {
                startActivity(shareIntent);
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "Facebook have not been installed", LENGTH_SHORT).show();
            }
        }
    }

    public void shareImageAnyWhere() {
        if (CommonMethods.getInstance().isVideoSwap()) {
            Intent savedVideo = getIntent();
            if (savedVideo != null) {
                videoPath = savedVideo.getStringExtra("savedVideoPath");
                if (videoPath != null) {
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("video/*");
                        shareIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        String packageName = this.getPackageName();
                        String shareMessage = "I am using " + getResources().getString(R.string.app_name) + ". Install from Play Store: ";
                        shareMessage += "https://play.google.com/store/apps/details?id=" + packageName;
                        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        if (shareIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(Intent.createChooser(shareIntent, "Share video using"));
                        } else {
                            Toast.makeText(this, "No app can handle this action", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                            videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                            Log.e("SaveActivity", "videoPath is null: " + videoPath);
                            File videoFileNew = new File(videoPath);
                            if (videoFileNew.exists()) {
                                Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                                Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                                facebookIntent.setType("video/*");
                                facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                                facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                facebookIntent.setPackage("com.facebook.katana");
                                if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                                    startActivity(facebookIntent);
                                } else {
                                    Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Log.d("fileShareIssue", "4: ");
                            }
                        } else {
                            Log.d("fileShareIssue", "5: ");
                        }
                    }
                } else {

                }
            } else {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSavedVideoSwapPath() != null) {
                    videoPath = CommonMethods.getInstance().getSavedVideoSwapPath();
                    Log.e("SaveActivity", "videoPath is null: " + videoPath);
                    File videoFile = new File(videoPath);
                    if (videoFile.exists()) {
                        Uri videoUri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", videoFile);
                        Intent facebookIntent = new Intent(Intent.ACTION_SEND);
                        facebookIntent.setType("video/*");
                        facebookIntent.putExtra(Intent.EXTRA_STREAM, videoUri);
                        facebookIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        facebookIntent.setPackage("com.facebook.katana");
                        if (facebookIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(facebookIntent);
                        } else {
                            Toast.makeText(this, "Facebook not installed", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                    }
                }
            }
        } else {

            Uri imgUri = null;

            if (savePath != null) {
                File file = new File(savePath);
                if (fileValue == 0) {
                    if (file.exists()) {
                        Log.d("SaveActivity", "File exists: " + savePath);
                        imgUri = FileProvider.getUriForFile(Save.this, this.getPackageName() + ".fileprovider", file);
                    } else {
                        Log.e("SaveActivity", "File does not exist: " + savePath);
                    }
                } else {
                }
            }
            if (imgUri != null) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("image/*");
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareIntentText);
                shareIntent.putExtra(Intent.EXTRA_STREAM, imgUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    startActivity(Intent.createChooser(shareIntent, "Share image via"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Snackbar snackbar = Snackbar.make(imageSaved, "Select app not found to share image", Snackbar.LENGTH_SHORT);
                    View snackbarView = snackbar.getView();
                    snackbarView.setBackgroundColor(ContextCompat.getColor(Save.this, R.color.red));
                    snackbar.show();
                }
            } else {
                Snackbar snackbar = Snackbar.make(imageSaved, "Please try after some time.", Snackbar.LENGTH_SHORT);
                View snackbarView = snackbar.getView();
                snackbarView.setBackgroundColor(ContextCompat.getColor(Save.this, R.color.red));
                snackbar.show();
            }
        }
    }

    public void init() {
        savePath = getIntent().getStringExtra("savedVideoPath");
        if (savePath != null) {
            if (savePath.endsWith(".mp4")) {

                shareText.setText(R.string.video_saved_to_your_gallery);
                saveSubText.setText(R.string.share_your_hd_video);

                Log.d("rohhiiitthhh", "init: 2");

                videoOutputImage.setVisibility(View.VISIBLE);
                imageSaved.setVisibility(View.GONE);
                videoOutputImage.setVideoPath(savePath);
                videoOutputImage.start();
                videoOutputImage.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mediaPlayer) {
                        videoOutputImage.seekTo(0);
                        videoOutputImage.start();
                    }
                });

               /* videoOutputImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        videoOutputImage.setSelected(true);
                        showFullScreenImage();
                    }
                });*/
            } else {
                Log.d("rohhiiitthhh", "init: 1");

                shareText.setText(R.string.photo_saved_to_your_gallery);
                saveSubText.setText(R.string.share_your_hd_photo);

                imageSaved.setVisibility(View.VISIBLE);
                videoOutputImage.setVisibility(View.GONE);
                Glide.with(this).load(savePath).transition(DrawableTransitionOptions.withCrossFade()).into(imageSaved);
                videoOutputImage.setVisibility(View.GONE);
                /*imageSaved.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        preview.setSelected(true);
                        saveAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Preview");
                        showFullScreenImage();
                    }
                });*/
            }
        }
    }

    @Override
    public void onBackPressed() {

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setSaveActivityRunning(false);
            CommonMethods.getInstance().setUserClickedBackInResultScreen(true);
            CommonMethods.getInstance().setFromResultUserCameBack(true);

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCsIntAdOnBackPressFromResutl()) {
                CommonMethods.getInstance().setResultBottomItemClicked(true);
            } else {
                CommonMethods.getInstance().setResultBottomItemClicked(false);
            }
        }

        if (fullScreenLayout.getVisibility() == View.VISIBLE) {
            closeButton.setSelected(true);
            fullScreenLayout.setVisibility(View.GONE);
            closeButton.setVisibility(View.GONE);
            header.setVisibility(View.VISIBLE);
            imageSaved.setVisibility(View.VISIBLE);
            shareText.setVisibility(View.VISIBLE);
            shareLayout.setVisibility(View.VISIBLE);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setRestictFilterDialogHome(false);
            }
        } else {

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setRestictFilterDialogHome(false);
            }
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

            Log.d("saveAction", "3: ");

            if (CommonMethods.getInstance() != null &&
                    (CommonMethods.getInstance().isUserClicksOnBabyPredictionNotification() ||
                            CommonMethods.getInstance().isUserClicksOnNormalFaceNotification() ||
                            CommonMethods.getInstance().isUserClickedOnShowImageDialog())) {

                CommonMethods.getInstance().setUserClicksOnBabyPredictionNotification(false);
                CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(false);
                CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);

                Intent homeInt = new Intent(Save.this, HomeActivity.class);
                if (RemoteValues.getRemoteValues() != null) {
                    RemoteValues.getRemoteValues().setSortingChanged(true);
                }
                homeInt.putExtra("skipApi", true);
                startActivity(homeInt);
                finish();
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setRestictFilterDialogHome(false);
                }
                Log.d("saveAction", "1: ");
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }else{
                finish();
            }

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


    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }


}