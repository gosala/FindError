package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static android.content.ContentValues.TAG;
import static android.widget.Toast.LENGTH_SHORT;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SaveAndShareRuntimeAsyncTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastImage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity.EditImageActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.HomeScreenRatingCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.LoadResultBitmapTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.MainScreenRatingCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.StreamAndPlayTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom.CustomImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;

public class Result extends AppCompatActivity {

    public static Result result;

    private final Bundle resultAnlyticsBundle = new Bundle();
    public FirebaseAnalytics mFirebaseAnaytics;
    int fileValue;
    boolean rewardAdDisplayed, hdImages;
    boolean iapUser;
    String message;
    int resumeCount = 0;
    private ImageView mute, unmute;
    private ImageView back;
    private CustomImageView outputImage;
    private CardView cardView;
    private LinearLayout watermarkClose, save;
    private Dialog watchRewaradDialog;
    private ImageView watermark_close, userUploadeedImage;
    private VideoView videoOutputImage;
    private ConstraintLayout resultImage;
    private Drawable switchThumbChecked, switchTrackChecked, switchTrackDefault;
    private Uri imgUri = null;
    private LinearLayout inappropriateLay;
    private Dialog dialog;
    private String finalImageUrlPathAfterDownload = "";
    private TextView savingImgTxt, shareVideo_Img_Text;

    public static String pathtoSave() {
        String SAVE_PATH = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() : Environment.getExternalStorageDirectory().toString();
        return new File(SAVE_PATH + "/Faceswap").getPath();
    }


    public static String pathToSaveFacePackImage() {
        String SAVE_PATH = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() : Environment.getExternalStorageDirectory().toString();
        return new File(SAVE_PATH + "/FacePack").getPath();
    }

    public static void saveImageToGallery(Context context, File imageFile) {
        scanMediaFile(context, imageFile);
    }

    private static void scanMediaFile(Context context, File imageFile) {
        MediaScannerConnection.scanFile(context, new String[]{imageFile.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
            public void onScanCompleted(String path, Uri uri) {
            }
        });
    }


    @Override
    protected void onStart() {
        super.onStart();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
            findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().isPremiumUser()) {
                    if (videoOutputImage != null) {
                        videoOutputImage.start();
                    }
                } else {
                    if (resumeCount > 1) {
                        if (videoOutputImage != null) {
                            videoOutputImage.start();
                        }
                    }
                }
            }
        }
    }


    @SuppressLint({"ClickableViewAccessibility", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_result);

        result = this;

        message = getString(R.string.discover_the_magic_of_face_swapping) +
                getString(R.string.transform_your_selfies_into_something_extraordinary_with_the_face_swap_magic_app) +
                getString(R.string.swap_faces_effortlessly) +
                getString(R.string.create_ai_powered_avatars) +
                getString(R.string.unleash_your_creativity) +
                getString(R.string.try_it_now_and_join_the_fun) +
                "https://play.google.com/store/apps/details?id=com.hangoverstudios.faceswap.ai.art.avatar.generator";

        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.RESULT_SCREEN, null);

        inappropriateLay = findViewById(R.id.inappropriateLay);
        setStatusBarBackground();


        userUploadeedImage = findViewById(R.id.userUploadeedImage);
        savingImgTxt = findViewById(R.id.savingImgTxt);
        shareVideo_Img_Text = findViewById(R.id.shareVideo_Img_Text);


        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFromResultUserCameBack(false);
            CommonMethods.getInstance().setResultscreenOpen(true);
            if (CommonMethods.getInstance().isVideoSwap()) {
                findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
                findViewById(R.id.watermarkClose).setVisibility(View.GONE);
                savingImgTxt.setText(R.string.save_hd_video);
                shareVideo_Img_Text.setText(R.string.share_hd_video);
            } else {
                savingImgTxt.setText(getString(R.string.save_hd_photo));
                if (HomeActivity.homeActivity != null) {
                    CommonMethods.getInstance().checkLimit();
                    Log.d("dailyLimitCount ", "result screen clickCount :::: " + CommonMethods.getInstance().getFinalValueCount());
                }
            }
        }

        ImageView watchAdIcon = findViewById(R.id.watchAdIcon);

        if (CommonMethods.getInstance() != null) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableRewardAdWhileSaving()) {
                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                    savingImgTxt.setText("Watch AD & Save");
                    watchAdIcon.setImageDrawable(getDrawable(R.drawable.reward_icon_remove_watermark));
                } else {
                    if (CommonMethods.getInstance().isVideoSwap()) {
                        savingImgTxt.setText(R.string.save_hd_video);
                    } else {
                        savingImgTxt.setText(getString(R.string.save_hd_photo));
                    }
                    watchAdIcon.setImageDrawable(getDrawable(R.drawable.save));
                }
            } else {
                if (CommonMethods.getInstance().isVideoSwap()) {
                    savingImgTxt.setText(R.string.save_hd_video);
                } else {
                    savingImgTxt.setText(getString(R.string.save_hd_photo));
                }
                watchAdIcon.setImageDrawable(getDrawable(R.drawable.save));
            }
        }


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
            MyFirebaseLogEvents.logCustomEvent(Result.this, "couple_image_result_success");
            findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
            findViewById(R.id.replaceICOn).setVisibility(View.GONE);
        }

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableEditInResultScreen()) {
            findViewById(R.id.editYourAvatar).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
        }

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnVideoNotificationFromSplash()) {
            findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
        }


        int homeScreevisitCount = HomeScreenRatingCountManager.getVisitCount(this);
        homeScreevisitCount++;
        HomeScreenRatingCountManager.setVisitCount(this, homeScreevisitCount);
        int mainScreenVisitCount = MainScreenRatingCountManager.getVisitCount(this);
        mainScreenVisitCount++;
        MainScreenRatingCountManager.setVisitCount(this, mainScreenVisitCount);


        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                CardView cardView = findViewById(R.id.cardView);
                ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) cardView.getLayoutParams();
                layoutParams.dimensionRatio = "9:16";
                cardView.setLayoutParams(layoutParams);
            }
        }


        resultAnlyticsBundle.putString("Activity", "Result");
        outputImage = findViewById(R.id.outputImage);
        back = findViewById(R.id.backresult);
        save = findViewById(R.id.saveImage);
        watermarkClose = findViewById(R.id.watermarkClose);
        watermark_close = findViewById(R.id.watermark_close);
        resultImage = findViewById(R.id.resultImage);


        cardView = findViewById(R.id.cardView);


        videoOutputImage = findViewById(R.id.videoOutputImage);


        mute = findViewById(R.id.muteButton);
        unmute = findViewById(R.id.unmuteButton);
        switchThumbChecked = ContextCompat.getDrawable(this, R.drawable.switch_thumb_checked);
        switchTrackChecked = ContextCompat.getDrawable(this, R.drawable.switch_track_checked);
        switchTrackDefault = ContextCompat.getDrawable(this, R.drawable.switch_track_default);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setResultscreenOpen(false);
            CommonMethods.getInstance().setActivityName("ResultActivity");
        }


        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setInResultScreen(false);
            iapUser = CommonMethods.getInstance().isPremiumUser();
        }

        if (iapUser) {
            watermarkClose.setVisibility(View.GONE);
        }


        outputImage.setVisibility(View.INVISIBLE);


        unmute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mute.setVisibility(View.VISIBLE);
                unmute.setVisibility(View.GONE);
                AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
            }
        });

        mute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unmute.setVisibility(View.VISIBLE);
                mute.setVisibility(View.GONE);
                AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0);
            }
        });


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setEnabled(false);
                homeDialog();
                v.postDelayed(() -> v.setEnabled(true), 1000); // 1000ms delay

            }
        });


        findViewById(R.id.editYourAvatar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                MyFirebaseLogEvents.logCustomEvent(Result.this, "edit_your_avatar_clicked_result_screen");
                Intent inappropriateContent = getIntent();
                if (inappropriateContent != null && inappropriateContent.getStringExtra("resultImageId") != null) {
                    String resultImageId = inappropriateContent.getStringExtra("resultImageId");
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getFaceSwapTokenUrl() != null) {
                        String subUrl = RemoteValues.getRemoteValues().getFaceSwapTokenUrl();


                        if (getIntent().hasExtra("fromOption")) {
                            if (RemoteValues.getRemoteValues().getFutureBabyTokenUrl() != null) {
                                subUrl = RemoteValues.getRemoteValues().getFutureBabyTokenUrl();
                            }
                        } else {
                            subUrl = RemoteValues.getRemoteValues().getFaceSwapTokenUrl();
                        }


                        String commonUrl = subUrl + resultImageId;


                        Intent intent = new Intent(Result.this, EditImageActivity.class);
                        intent.putExtra("commonImageUrl", commonUrl);
                        startActivity(intent);


                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }

                } else {
                    Log.d("finalImageResult", "1: ");
                }
            }
        });


        watermarkClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                watermarkClose.setSelected(true);
                if (iapUser) {
                    iapUserWatermark();
                } else {
                    resultAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "RemoveWatermark");
                    adtoremove();
                }
            }
        });


        if (RemoteValues.getRemoteValues() != null) {
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues().isSaveInterstitial()) {
                    CommonMethods.getInstance().setInResultScreen(true);
                    InterstitialAdManagerNew.getInstance().showAdWithLoading(
                            this,
                            () -> {
                                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                    if (CommonMethods.getInstance().isVideoSwap() || CommonMethods.getInstance().isUserClickedOnVideoNotificationFromSplash()) {
                                        new Handler(Looper.getMainLooper()).post(() -> {
                                            downloadVideo();
                                        });
                                    }
                                }
                            }
                    );


                }
            }
        }


        Intent inappropriateContent = getIntent();
        if (inappropriateContent != null && inappropriateContent.getStringExtra("Inappropriate") != null) {
            String contentMsg = inappropriateContent.getStringExtra("Inappropriate");
            if (contentMsg != null && contentMsg.equals("foundInappropriateContent")) {
                inappropriateLay.setVisibility(View.VISIBLE);
            }
        }
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isAPI2ndRquestCallDOone()) {
            if (CommonMethods.getInstance().getResultBitmap() != null) {
                outputImage.setImageBitmap(CommonMethods.getInstance().getResultBitmap());
                CommonMethods.getInstance().setAPI2ndRquestCallDOone(false);
            }
        } else {
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isVideoSwap()) {
                if (inappropriateContent != null && inappropriateContent.getStringExtra("resultImageId") != null) {
                    String resultImageId = inappropriateContent.getStringExtra("resultImageId");
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getFaceSwapTokenUrl() != null) {
                        String subUrl = null;
                        if (getIntent().hasExtra("fromOption")) {
                            findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
                            findViewById(R.id.replaceICOn).setVisibility(View.GONE);
                            CardView cardView = findViewById(R.id.cardView);
                            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) cardView.getLayoutParams();
                            layoutParams.dimensionRatio = "3:4";
                            cardView.setLayoutParams(layoutParams);
                            if (RemoteValues.getRemoteValues().getFutureBabyTokenUrl() != null) {
                                subUrl = RemoteValues.getRemoteValues().getFutureBabyTokenUrl();
                            }
                        } else {
                            subUrl = RemoteValues.getRemoteValues().getFaceSwapTokenUrl();
                        }
                        if (CommonMethods.getInstance().isAiBabySwap()) {
                            CardView cardView = findViewById(R.id.cardView);
                            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) cardView.getLayoutParams();
                            layoutParams.dimensionRatio = "3:4";
                            subUrl = RemoteValues.getRemoteValues().getFutureBabyTokenUrl();
                        }

                        Log.d("finalImageResult", "asd11122: " + subUrl);
                        Log.d("finalImageResult", "asd111221111111: " + subUrl + resultImageId);
                        String commonUrl = subUrl + resultImageId;
                        finalImageUrlPathAfterDownload = commonUrl;

                        synchronized (this) {
                            new LoadResultBitmapTask(this, commonUrl, outputImage, findViewById(R.id.saveImage), 2).execute();
                        }

                    }

                }
            }
        }


        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                MyFirebaseLogEvents.logCustomEvent(Result.this, "save_clicked_result_screen");

                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableRewardAdWhileSaving()) {
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                        commonSharedDataForSave();
                    } else {
                        watchADWhileSaving();
                    }
                } else {
                    commonSharedDataForSave();
                }
            }

        });


        new Handler(Looper.getMainLooper()).post(this::uploadNewImageForFaceSwap);


        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isUserClicksOnBabyPredictionNotification()) {
                setDatasetDoneForNotification();
                findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
                findViewById(R.id.replaceICOn).setVisibility(View.GONE);
            } else if (CommonMethods.getInstance().isUserClicksOnNormalFaceNotification()) {
                setDatasetDoneForNotification();
            } else if (CommonMethods.getInstance().isUserClickedOnShowImageDialog()) {
                findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
                findViewById(R.id.replaceICOn).setVisibility(View.GONE);
//                findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
            }
        }


        findViewById(R.id.wp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isWhatsappInstalled()) {
                    shareImage(Result.this, "whatsapp-wb");
                } else {
                    Toast.makeText(Result.this, "Whatsapp app is not installed.", LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.shareSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyFirebaseLogEvents.logCustomEvent(Result.this, "share_save_clicked_result_screen");
                shareImage(Result.this, null);
            }
        });


        findViewById(R.id.instagram).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isInstagramInstalled()) {
                    MyFirebaseLogEvents.logCustomEvent(Result.this, "instagram_share_clicked_result_screen");
                    shareImage(Result.this, "instagram");
                } else {
                    Toast.makeText(Result.this, "Instagram app is not installed.", LENGTH_SHORT).show();
                }

            }
        });


        findViewById(R.id.facebook).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFacebookInstalled()) {
                    MyFirebaseLogEvents.logCustomEvent(Result.this, "facebook_share_clicked_result_screen");
                    shareImage(Result.this, "facebook");
                } else {
                    Toast.makeText(Result.this, "Facebook app is not installed.", LENGTH_SHORT).show();
                }
            }
        });


        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isVideoSwap() || CommonMethods.getInstance().isUserClickedOnVideoNotificationFromSplash()) {
                findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
                findViewById(R.id.replaceICOn).setVisibility(View.GONE);
                findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
                watermarkClose.setVisibility(View.GONE);
                outputImage.setVisibility(View.GONE);
                videoOutputImage.setVisibility(View.GONE);
                mute.setVisibility(View.VISIBLE);
                watermarkClose.setVisibility(View.GONE);
                CommonMethods.getInstance().setUserClickedOnVideoNotificationFromSplash(false);
                if (CommonMethods.getInstance().isPremiumUser()) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        downloadVideo();
                    });
                }
            } else {
                outputImage.setVisibility(View.VISIBLE);
                videoOutputImage.setVisibility(View.GONE);
                unmute.setVisibility(View.GONE);
                unmute.setVisibility(View.GONE);
            }
        }

    }


    private void commonSharedDataForSave() {
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFromResultUserCameBack(false);
            CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);
        }

        savingImgTxt.setText(getString(R.string.savingImage));
        findViewById(R.id.phtoReplaceRootLay).setVisibility(View.GONE);
        findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
        findViewById(R.id.replaceICOn).setVisibility(View.GONE);
        findViewById(R.id.editYourAvatar).setVisibility(View.GONE);

        mFirebaseAnaytics.logEvent(AnalyticsConstants.result_save_click, null);

        resultAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Save");
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isVideoSwap()) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        downloadAndSaveVideo();
                    }
                }, 150);
            } else {

                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().getResultBitmap() != null) {
                        if (CommonMethods.getInstance().isPremiumUser()) {
                            saveImageWithoutWatermark(CommonMethods.getInstance().getResultBitmap());
                        } else {
                            if (CommonMethods.getInstance().isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen()) {
                                saveImageWithoutWatermark(CommonMethods.getInstance().getResultBitmap());
                            } else {
                                saveImageWithWatermark(CommonMethods.getInstance().getResultBitmap());
                            }
                        }
                    } else {
                        Toast.makeText(Result.this, R.string.please_wait, LENGTH_SHORT).show();
                    }
                } else {
                    Log.e("finalImageResult", "url is null.");
                }


            }
        }

    }

    private void setUserFlowValue() {
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserClickedOnVideoNotificationFromSplash(false);
            CommonMethods.getInstance().setUserClicksOnBabyPredictionNotification(false);
            CommonMethods.getInstance().setUserClicksOnFacePackNotification(false);
            CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(false);
            CommonMethods.getInstance().setUserClicksOnBackgroundRemovedNotification(false);
            CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);
        }
    }


    public void downloadAndSaveVideo() {
        new Thread(() -> {
            try {
                runOnUiThread(() -> {
                    savingImgTxt.setText("Saving...");
                    save.setClickable(false);
                    save.setForeground(new ColorDrawable(ContextCompat.getColor(Result.this, R.color.shade)));
                });

                // Build the video URL
                String videoUrl = RemoteValues.getRemoteValues().getVideoSwapNormalUserTokenUrl()
                        + CommonMethods.getInstance().getVideoWithtTokenToPlay();

                // Get the public Movies/FSVideos directory
                File videosDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "FSVideos");

                // Create directory if it doesn't exist
                if (!videosDir.exists()) {
                    videosDir.mkdirs();
                }

                // Generate unique filename using timestamp
                String fileName = "video_" + System.currentTimeMillis() + ".mp4";
                File file = new File(videosDir, fileName);

                // Download and save video
                URL url = new URL(videoUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                InputStream input = connection.getInputStream();
                FileOutputStream output = new FileOutputStream(file);

                byte[] buffer = new byte[8192];
                int len;
                while ((len = input.read(buffer)) != -1) {
                    output.write(buffer, 0, len);
                }

                output.flush();
                output.close();
                input.close();

                Log.d("SaveVideo", "Video saved to " + file.getAbsolutePath());

                // Notify media scanner to refresh gallery
                MediaScannerConnection.scanFile(
                        Result.this,
                        new String[]{file.getAbsolutePath()},
                        new String[]{"video/mp4"},
                        (path, uri) -> Log.d("SaveVideo", "Gallery refreshed: " + uri)
                );

                // Switch to Save activity on UI thread
                runOnUiThread(() -> {
                    Intent intent = new Intent(Result.this, Save.class);
                    intent.putExtra("from", "Result");
                    intent.putExtra("savedVideoPath", file.getAbsolutePath());
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                });

            } catch (Exception e) {
                Log.e("SaveVideo", "Error saving video", e);
            }
        }).start();
    }

    public void shareImage(Context context, String platformPackageName) {

        if (CommonMethods.getInstance() == null) {
            return;
        }

        boolean isVideoSwap = CommonMethods.getInstance().isVideoSwap();
        boolean isRewardAdWatched = CommonMethods.getInstance().isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen();
        Uri imageUri = null;

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
            File tempFile = StreamAndPlayTask.getLastPlayedVideoCacheFile(); // Use static method

            if (tempFile != null && tempFile.exists()) {
                Uri contentUri = FileProvider.getUriForFile(
                        context,
                        context.getPackageName() + ".fileprovider",
                        tempFile
                );

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("video/*");
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out my face-swapped video!\n" +
                        "https://play.google.com/store/apps/details?id=" + context.getPackageName());
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                if (platformPackageName != null && !platformPackageName.isEmpty()) {
                    shareIntent.setPackage(platformPackageName);
                }

                try {
                    context.startActivity(Intent.createChooser(shareIntent, "Share video via"));
                } catch (Exception e) {
                    Toast.makeText(context, "App not installed or failed to share", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        } else {
            if (isRewardAdWatched) {
                if (CommonMethods.getInstance().getResultBitmap() != null) {
                    SaveAndShareRuntimeAsyncTask.getInstance().saveAndShareBitmap(this, true, CommonMethods.getInstance().getResultBitmap(), "faceswap", platformPackageName, message);
                } else {
                    Toast.makeText(this, "No image available to share.", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (CommonMethods.getInstance().getResultBitmap() != null) {
                    SaveAndShareRuntimeAsyncTask.getInstance().saveAndShareBitmap(this, false, CommonMethods.getInstance().getResultBitmap(), "faceswap", platformPackageName, message);
                } else {
                    Toast.makeText(this, "No image available to share.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    public void setDatasetDoneForNotification() {
        if (CommonMethods.getInstance() != null) {
            findViewById(R.id.replacePhotoUIlay).setVisibility(View.GONE);
            findViewById(R.id.replaceICOn).setVisibility(View.GONE);
//            findViewById(R.id.editYourAvatar).setVisibility(View.GONE);
        }
    }

    private void uploadNewImageForFaceSwap() {
        findViewById(R.id.replacePhotoUIlay).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setChangePhotoFromResultSouceChoose(true);
                }

                Intent goInAppGal = new Intent(Result.this, InAppGalleryActivity.class);
                goInAppGal.putExtra("source", "ResultActivity");
                startActivity(goInAppGal);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);


            }
        });

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserWatchedRewardAdAndRemovedWaterMarkInResultScreen(false);

            String lastImagePath = SelectedUserLastImage.getSharePreferenceFile(Result.this);
            if (lastImagePath != null && !isFinishing() && !isDestroyed()) {
                Glide.with(this).load(lastImagePath).into(userUploadeedImage);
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


    private void downloadVideo() {
        File directory = getExternalFilesDir("MyVideos");
        if (directory != null) {
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().getVideoWithtTokenToPlay() != null) {
                    if (RemoteValues.getRemoteValues() != null) {
                        if (RemoteValues.getRemoteValues().getVideoSwapNormalUserTokenUrl() != null) {
                            new StreamAndPlayTask(Result.this, videoOutputImage, save).execute(RemoteValues.getRemoteValues().getVideoSwapNormalUserTokenUrl() + CommonMethods.getInstance().getVideoWithtTokenToPlay(), directory.getAbsolutePath());
                        } else {
                            Log.d("downloadTask", "downloadVideo: 4");
                        }
                    } else {
                        Log.d("downloadTask", "downloadVideo: 3");
                    }
                } else {
                    Log.d("downloadTask", "downloadVideo: 2");
                }
            } else {
                Log.d("downloadTask", "downloadVideo: 1");
            }
        } else {
            Toast.makeText(this, R.string.failed_to_access_storage, LENGTH_SHORT).show();
        }
    }


    private void adtoremove() {
        if (!isFinishing()) {
            watchRewaradDialog = new Dialog(this);
            watchRewaradDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            watchRewaradDialog.setContentView(R.layout.ask_to_watch_ad_watermark);
            Window window = watchRewaradDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
            watchRewaradDialog.getWindow().setGravity(Gravity.CENTER);
            watchRewaradDialog.setCancelable(true);
            watchRewaradDialog.show();
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(watchRewaradDialog);
            }
            LinearLayout watchAdandremove = watchRewaradDialog.findViewById(R.id.watchAdandremove);
            ImageView cancel_dialog = watchRewaradDialog.findViewById(R.id.cancel_dialog);
            ImageView processing = watchRewaradDialog.findViewById(R.id.processing);
            Glide.with(this).asGif().load(R.drawable.remove_watermark_gif).into(processing);

            cancel_dialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });

            watchAdandremove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    fileValue = 1;
                    watchAdtoremowatrmark();
                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });

            watchRewaradDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface dialogInterface) {

                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });
        }
    }


    private void iapUserWatermark() {
        saveWithoutWatermark();
    }


    private void watchAdtoremowatrmark() {
        if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
            showRewardAdHere(HomeActivity.homeActivity.rewardedAdloaded, Result.this);
        } else {
            rewardAdDisplayed = true;
            hdImages = true;
            saveWithoutWatermark();
            CommonMethods.getInstance().setInterstitialInCS(false);

        }
    }

    private void watchADWhileSaving() {
        if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
            forSavingRewardAd(HomeActivity.homeActivity.rewardedAdloaded, Result.this);
        } else {
            commonSharedDataForSave();

        }
    }

    public void showRewardAdHere(RewardedAd rewardedAd, Activity activity) {
        if (rewardedAd != null) {

            if (videoOutputImage != null) {
                videoOutputImage.pause();
            }
            rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdClicked() {
                            Log.d(TAG, "Ad was clicked.");
                        }

                        @Override
                        public void onAdDismissedFullScreenContent() {
                            if (HomeActivity.homeActivity != null) {
                                HomeActivity.homeActivity.rewardedAdloaded = null;
                                HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                            }
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setUserWatchedRewardAdAndRemovedWaterMarkInResultScreen(true);
                            }
                            rewardAdDisplayed = true;
                            hdImages = true;


                            saveWithoutWatermark();

                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                            rewardAdDisplayed = true;
                            hdImages = true;

                            saveWithoutWatermark();

                        }

                        @Override
                        public void onAdImpression() {

                        }

                        @Override
                        public void onAdShowedFullScreenContent() {

                        }
                    });

                }
            });
        }
    }


    public void forSavingRewardAd(RewardedAd rewardedAd, Activity activity) {
        if (rewardedAd != null) {
            if (videoOutputImage != null) {
                videoOutputImage.pause();
            }
            rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdClicked() {
                            Log.d(TAG, "Ad was clicked.");
                        }

                        @Override
                        public void onAdDismissedFullScreenContent() {
                            if (HomeActivity.homeActivity != null) {
                                HomeActivity.homeActivity.rewardedAdloaded = null;
                                HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                            }


                            commonSharedDataForSave();

                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {


                            commonSharedDataForSave();

                        }

                        @Override
                        public void onAdImpression() {

                        }

                        @Override
                        public void onAdShowedFullScreenContent() {

                        }
                    });

                }
            });
        }
    }

    private void saveWithoutWatermark() {
        if (rewardAdDisplayed) {
            watermarkClose.setVisibility(View.GONE);
        }
    }


    @Override
    public void onBackPressed() {
        homeDialog();
    }

    private void homeDialog() {

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFromResultUserCameBack(true);
        }
        if (!isFinishing()) {

            mFirebaseAnaytics.logEvent(AnalyticsConstants.result_back_click, null);

            dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_confirmation);
            Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }
            dialog.getWindow().setGravity(Gravity.BOTTOM);
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;
            final CardView yes = dialog.findViewById(R.id.yesBtn);
            final CardView no = dialog.findViewById(R.id.noBtn);
            final FrameLayout nativeAd = dialog.findViewById(R.id.native_ad_confirmation);
            final TextView textOnExitDialog = dialog.findViewById(R.id.textOnExitDialog);


            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(dialog);
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
                textOnExitDialog.setText(R.string.video_will_not_be_saved_are_you_sure_to_go_back);
            } else {
                textOnExitDialog.setText(getString(R.string.imageNotSaved));
            }

            if (CommonMethods.getInstance() != null) {
                if (!CommonMethods.getInstance().isPremiumUser()) {
                    if (RemoteValues.getRemoteValues() != null && CommonMethods.getInstance() != null && RemoteValues.getRemoteValues().isExitNative()) {
                        CommonMethods.getInstance().loadNativeAd(this, nativeAd);
                    } else {
                        nativeAd.setVisibility(View.GONE);
                    }
                } else {
                    nativeAd.setVisibility(View.GONE);
                }
            }

            if (yes != null) {
                yes.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        MyFirebaseLogEvents.logCustomEvent(Result.this, "result_screen_exit_yes_clicked");

                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                        if (yes != null) {
                            yes.setSelected(true);
                        }


                        if (CommonMethods.getInstance() != null) {

                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCsIntAdOnBackPressFromResutl()) {
                                CommonMethods.getInstance().setResultBottomItemClicked(true);
                            } else {
                                CommonMethods.getInstance().setResultBottomItemClicked(false);
                            }


                            String fromSplashIntent = getIntent().getStringExtra("resultFrom");
                            if (fromSplashIntent != null && fromSplashIntent.equals("Splash") || CommonMethods.getInstance().isUserClickedOnShowImageDialog()) {


                                CommonMethods.getInstance().setUserClicksOnBabyPredictionNotification(false);
                                CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(false);
                                CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);

                                Log.d("ResultScreenIntent", "onClick:strted home from result ");
                                Intent homeInt = new Intent(Result.this, HomeActivity.class);
                                homeInt.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(homeInt);
                                finish();
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            } else {

                                CommonMethods.getInstance().setUserClickedBackInResultScreen(true);
                                Log.d("ResultScreenIntent", "onClick:2222 ");
                                finish();
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

                            }
                        }

                    }
                });
            }

            if (no != null) {
                no.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        MyFirebaseLogEvents.logCustomEvent(Result.this, "result_screen_exit_no_clicked");

                        if (no != null) {
                            no.setSelected(true);
                        }
                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    }
                });
            }
            dialog.show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumeCount++;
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
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isPremiumUser()) {
                if (videoOutputImage != null) {
                    videoOutputImage.start();
                }
            } else {

                if (resumeCount > 1) {
                    if (videoOutputImage != null) {
                        if (!isFinishing()) {
                            if (!videoOutputImage.isPlaying()) {
                                videoOutputImage.start();
                            }
                        }
                    }
                }
            }
        }
    }


    private void saveImageWithoutWatermark(Bitmap resource) {
        if (resource == null) {
            Toast.makeText(Result.this, "Image not available to save.", Toast.LENGTH_SHORT).show();
            return;
        }


        new Thread(() -> {
            try {
                // Prepare directory
                File directory = new File(Result.pathtoSave());
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // Prepare file
                String fileName = "FSM_" + System.currentTimeMillis() + ".jpg";
                File file = new File(directory, fileName);

                // Write Bitmap to file
                FileOutputStream out = new FileOutputStream(file);
                resource.compress(Bitmap.CompressFormat.JPEG, 90, out);
                out.flush();
                out.close();

                // Refresh gallery
                MediaScannerConnection.scanFile(Result.this, new String[]{file.getAbsolutePath()}, null, (path, uri) ->
                        Log.d("ImageSaved", "Image is saved and gallery refreshed: " + path)
                );

                // Run UI updates on main thread
                runOnUiThread(() -> {
                    save.clearAnimation();

                 /*   if (CommonMethods.getInstance() != null) {
                        if (CommonMethods.getInstance().isUserClicksOnBabyPredictionNotification() ||
                                CommonMethods.getInstance().isUserClicksOnNormalFaceNotification() ||
                                CommonMethods.getInstance().isUserClickedOnShowImageDialog()) {

                            setUserFlowValue();

                            Toast.makeText(Result.this, "Photo saved successfully in gallery", Toast.LENGTH_SHORT).show();

                            Intent homeInt = new Intent(Result.this, HomeActivity.class);
                            startActivity(homeInt);
                            finish();

                            if (Splash.splashInstance != null) {
                                Splash.splashInstance.finish();
                            }
                            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            return;
                        }
                    }*/

                    // Normal flow
                    Intent intent = new Intent(Result.this, Save.class);
                    intent.putExtra("savedVideoPath", file.getAbsolutePath());
                    intent.putExtra("from", "Result");
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                });

            } catch (IOException e) {
                handleSaveError(e);
            } catch (Exception e) {
                handleSaveError(e);
            }
        }).start();
    }

    private void handleSaveError(Exception e) {
        runOnUiThread(() -> {
            save.clearAnimation();
            Toast.makeText(Result.this, "Please try again to save image", Toast.LENGTH_SHORT).show();

            if (CommonMethods.getInstance().isVideoSwap()) {
                savingImgTxt.setText(R.string.save_hd_video);
            } else {
                savingImgTxt.setText(getString(R.string.save_hd_photo));
            }

            Log.e("SaveImageError", "Error while saving image: " + e.getMessage());
        });
        e.printStackTrace();
    }


    private void saveImageWithWatermark(Bitmap resource) {
        if (resource == null) {
            Toast.makeText(Result.this, "Image not available to save", Toast.LENGTH_SHORT).show();
            save.clearAnimation();
            return;
        }

        // Run heavy operations on background thread to avoid UI freeze
        new Thread(() -> {
            try {
                // Load and scale watermark safely
                Bitmap watermark = BitmapFactory.decodeResource(getResources(), R.drawable.watermark);
                if (watermark == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(Result.this, "Watermark not found", Toast.LENGTH_SHORT).show();
                        save.clearAnimation();
                    });
                    return;
                }

                int width = 200;
                int height = 105;
                Bitmap scaledWatermark = Bitmap.createScaledBitmap(watermark, width, height, false);

                // Handle null config gracefully
                Bitmap.Config config = resource.getConfig();
                if (config == null) {
                    config = Bitmap.Config.ARGB_8888;
                }

                // Create a new bitmap and canvas
                Bitmap newBitmap = Bitmap.createBitmap(resource.getWidth(), resource.getHeight(), config);
                Canvas canvas = new Canvas(newBitmap);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setFilterBitmap(true);

                // Draw original image
                canvas.drawBitmap(resource, 0, 0, paint);

                // Calculate watermark position
                int paddingRight = (int) (20 * getResources().getDisplayMetrics().density);
                int paddingBottom = (int) (20 * getResources().getDisplayMetrics().density);
                int left = resource.getWidth() - scaledWatermark.getWidth() - paddingRight;
                int top = resource.getHeight() - scaledWatermark.getHeight() - paddingBottom;

                // Draw watermark
                canvas.drawBitmap(scaledWatermark, left, top, paint);

                // Save new image
                File directory = new File(Result.pathtoSave());
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                String fileName = "FSM_" + System.currentTimeMillis() + ".jpg";
                File file = new File(directory, fileName);
                try (FileOutputStream out = new FileOutputStream(file)) {
                    newBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    out.flush();
                }

                // Notify system gallery
                MediaScannerConnection.scanFile(Result.this, new String[]{file.getAbsolutePath()}, null, (path, uri) -> {
                    Log.d("ImageSaved", "Image saved and gallery refreshed: " + path);
                });

                // Update UI on success
                runOnUiThread(() -> {
                    save.clearAnimation();


                    Intent intent = new Intent(Result.this, Save.class);
                    intent.putExtra("savedVideoPath", file.getAbsolutePath());
                    intent.putExtra("from", "Result");
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
//                    }
                });

            } catch (IOException e) {
                handleError(e);
            } catch (Exception e) {
                handleError(e);
            }
        }).start();
    }

    // Handle errors and update UI gracefully
    private void handleError(Exception e) {
        runOnUiThread(() -> {
            save.clearAnimation();
            Toast.makeText(Result.this, "Please try again to save image", Toast.LENGTH_SHORT).show();
            if (CommonMethods.getInstance().isVideoSwap()) {
                savingImgTxt.setText(R.string.save_hd_video);
            } else {
                savingImgTxt.setText(getString(R.string.save_hd_photo));
            }
            Log.e("ImageSavingError", "Error while saving image: " + e.getMessage());
        });
        e.printStackTrace();
    }


    private boolean isAppInstalled(String packageName) {
        PackageManager packageManager = getPackageManager();
        try {
            packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private boolean isInstagramInstalled() {
        return isAppInstalled("com.instagram.android");
    }

    private boolean isFacebookInstalled() {
        return isAppInstalled("com.facebook.katana");
    }


    private boolean isWhatsappInstalled() {
        return isAppInstalled("com.whatsapp");
    }


    private boolean isBWhatsappInstalled() {
        return isAppInstalled("com.whatsapp.w4b");
    }


    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        setUserFlowValue();
        super.onDestroy();
    }


}