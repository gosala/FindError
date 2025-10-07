package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.mlkit.vision.face.Face;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.PremiumScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FaceBitmapSaver;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FaceDetectionHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ImageMerger;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastImage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SharedImageSelection;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UserImagePreferences;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UserImageSavePreferences;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.CommonScreenArrayListPosition;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.isCouplePhotoUploaded;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManagerForBottomReward;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoLeftTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialBooleanManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public class CommonScreen extends AppCompatActivity implements CommonScreenArrayListPosition, isCouplePhotoUploaded {
    private static final String PREFS_NAME = "demoImagePrefs";
    private static final String DEMO_IMAGE_CHANGE_COUNT_KEY = "demoImageChangeCount";
    private static final int MAX_CHANGE_COUNT = 2;
    private final ArrayList<DataModel> imageList = new ArrayList<>();
    private final Bundle commonScreenAnlyticsBundle = new Bundle();
    public PhotoData photoData;
    public FirebaseAnalytics mFirebaseAnaytics;
    boolean isfirstImageUploaded = false;
    private boolean isSwappedPosition = false;
    private TextView videoFreeTrialTextV;
    private boolean isLeftCoupleImageUpload = false, isRightCoupleImageUploadload = false;
    private LinearLayout generatedImage_color_btn;
    private ImageView backCs;
    private CardView generateImage;
    private ImageView aiGenerate;
    private Dialog serverHigh;
    private String userSelectedImage;
    private int position;
    private boolean iapUser;
    private TextView headCs, rewardAdCs, trythisText;
    private File imagesDirectory;
    private ImageView rewardIconCs;
    private InterstitialAd csInterstitialAd;
    private Dialog rewardAd;
    private String catFramePath;
    private isCouplePhotoUploaded isCouplePhotoUploaded;
    private int addedImageRuntimeCount;

    private RelativeLayout viewPagerWithCustomCountRel;
    private LinearLayout coupleLayout, uploadInaAppLinL;
    private ImageView uploadDemoOrUserImageLay, addCamGalleryImageView, demoImageDummyImg;
    private ImageView temp1_face, temp2_face, coupleImageView1, coupleImageView2, swapPostionCouple;
    private String coupleFaceSwapRightPath, coupleFaceSwapLeftPath;
    private FirebaseAnalytics mFirebaseAnalytics;


    @SuppressLint({"SetTextI18n", "UseCompatLoadingForDrawables"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_common_screen);

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(CommonScreen.this);
        mFirebaseAnalytics.logEvent(AnalyticsConstants.COMMON_SCREEN, null);

        isCouplePhotoUploaded = this;
        setStatusBarBackground();
        aiGenerate = findViewById(R.id.aiGenerate);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setCommonScreenActivity(CommonScreen.this);
            if (CommonMethods.getInstance().categoryNameInInnerAdapter() != null) {
                catFramePath = CommonMethods.getInstance().categoryNameInInnerAdapter();
            }
            if (CommonMethods.getInstance().getTabpositionInInnerAdapter() != -1) {
                position = CommonMethods.getInstance().getTabpositionInInnerAdapter();
            }
            CommonMethods.getInstance().setDefaultLanguageClicked(false);
            CommonMethods.getInstance().setCommonScreen(this);
            if (CommonMethods.getInstance().isPremiumUser()) {
                iapUser = CommonMethods.getInstance().isPremiumUser();
            }
        }


        demoImageDummyImg = findViewById(R.id.demoImageDummyImg);
        uploadInaAppLinL = findViewById(R.id.uploadInaAppLinL);
        uploadDemoOrUserImageLay = findViewById(R.id.uploadDemoOrUserImageLay);
        addCamGalleryImageView = findViewById(R.id.addCamGalleryImage);


        SharedPreferences sharedPreferences = getSharedPreferences("ISDEMOCLICKED", Context.MODE_PRIVATE);
        isfirstImageUploaded = sharedPreferences.getBoolean("isDemoChanged", false);
        if (isfirstImageUploaded) {
            demoImageDummyImg.setImageDrawable(getDrawable(R.drawable.selected_circle));
            uploadDemoOrUserImageLay.setClickable(true);
            findViewById(R.id.addCamGalleryImage).setVisibility(View.GONE);
        }

        temp1_face = findViewById(R.id.temp1_face);
        temp2_face = findViewById(R.id.temp2_face);
        coupleImageView1 = findViewById(R.id.coupleImageView1);
        coupleImageView2 = findViewById(R.id.coupleImageView2);
        swapPostionCouple = findViewById(R.id.swapPostionCouple);


        ImageView aiGenerateImage = findViewById(R.id.aiGenerateImage);

        aiGenerateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCustomTooltip(v, "This image is AI generated");
            }
        });

        setCardViewForegroundImage(findViewById(R.id.cardPhoto1), findViewById(R.id.addPhoto1));


        coupleImageView1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedLeftImageToUpload(true);
                }
                if (RemoteValues.getRemoteValues().isEnableInAppGalleryFlow()) {
                    SharedImageSelection.setIsRecentImageSelected(false);
                    Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                    startActivity(goInAppGal);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
            }
        });

        coupleImageView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setSelectedLeftImageToUpload(false);
                }
                if (RemoteValues.getRemoteValues().isEnableInAppGalleryFlow()) {
                    SharedImageSelection.setIsRecentImageSelected(false);
                    Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                    startActivity(goInAppGal);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
            }
        });


        swapPostionCouple.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isSwappedPosition) {
                    if (coupleFaceSwapLeftPath != null && coupleFaceSwapRightPath != null) {
                        Glide.with(CommonScreen.this).load(coupleFaceSwapLeftPath).into(coupleImageView1);
                        Glide.with(CommonScreen.this).load(coupleFaceSwapRightPath).into(coupleImageView2);
                        Log.d("checkValidation", "3: ");
                    }
                } else {
                    if (coupleFaceSwapLeftPath != null && coupleFaceSwapRightPath != null) {
                        Glide.with(CommonScreen.this).load(coupleFaceSwapLeftPath).into(coupleImageView2);
                        Glide.with(CommonScreen.this).load(coupleFaceSwapRightPath).into(coupleImageView1);
                        Log.d("checkValidation", "4: ");
                    }
                }
                isSwappedPosition = !isSwappedPosition;
            }
        });

        defaultSelectionForImages();
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        commonScreenAnlyticsBundle.putString("Activity", "CommonScreen");


        coupleLayout = findViewById(R.id.coupleLayout);

        incrementVisitCountAndShowAD();
        showBottomDialogDepedsUponCount();

        headCs = findViewById(R.id.headCs);
        videoFreeTrialTextV = findViewById(R.id.videoFreeTrialTextV);

        trythisText = findViewById(R.id.trythisTextCs);
        viewPagerWithCustomCountRel = findViewById(R.id.viewPagerWithCustomCountRel);

        viewPagerWithCustomCountRel.setVisibility(View.VISIBLE);
        generateImage = findViewById(R.id.generateImage);


        ImageView userSelectedImage = findViewById(R.id.userSelectedImage);
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct() != null) {

            String imageUrl = CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct();

            if (isGif(imageUrl)) {
                // Load GIF
                Glide.with(CommonScreen.this)
                        .asGif()
                        .load(CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct()) // Your fallback gif resource
                        .into(userSelectedImage);
            } else {
                // Load image (Bitmap)
                Glide.with(CommonScreen.this)
                        .asBitmap()
                        .load(imageUrl) // Load from URL (could also use a fallback if URL is null or empty)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                userSelectedImage.setImageBitmap(resource);
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                // Optionally clear resources to avoid memory leaks
                                userSelectedImage.setImageBitmap(null);
                            }
                        });
            }

        }
        // couple face swap code for detect face and set to imageview.
        if (RemoteValues.getRemoteValues() != null) {
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                CommonMethods.getInstance().setCoupleUserCustomFaceUploadedPhotoPath(null);
                Log.e("DemoFlow", "Called here");
                generateImage.setForeground(new ColorDrawable(ContextCompat.getColor(CommonScreen.this, R.color.shade)));
                uploadInaAppLinL.setVisibility(View.GONE);
                coupleLayout.setVisibility(View.VISIBLE);
                // Check if the URL is not null
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct() != null) {
                    detectFacFromUserImage(CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct());
                } else {
                    Log.e("ActivityName", "Selected Image URL is null");
                }
            }
        }


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getBottomSelectedMenu() != null) {
            switch (CommonMethods.getInstance().getBottomSelectedMenu()) {
                case "FaceMagicFragment":
                    headCs.setText(getResources().getString(R.string.face_magic));
                    break;
                default:
                    headCs.setText(getResources().getString(R.string.modelText));
                    break;
            }
        }

        addCamGalleryImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                startActivity(goInAppGal);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        uploadDemoOrUserImageLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                startActivity(goInAppGal);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });


        backCs = findViewById(R.id.backCs);
        generatedImage_color_btn = findViewById(R.id.generatedImage_color_btn);


        rewardAdCs = findViewById(R.id.rewardAdCs);
        photoData = new PhotoData(this);
        rewardIconCs = findViewById(R.id.rewardIconCs);
        headCs.setSelected(true);
        rewardAdCs.setSelected(true);
        trythisText.setSelected(true);

        imagesDirectory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MyAppImage");
        if (!imagesDirectory.exists()) {
            imagesDirectory.mkdirs();
        }

        imagePathsofFour(imagesDirectory);

        backCs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedImageSelection.setIsRecentImageSelected(false);
                onBackPressed();
            }
        });

        generateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check is valid installation or not
                if (!checkIsItInstallFromValidSource()) {
                    logCartoonEditLogEvents("installed_from_unknown_source");
                }


                // Check internet on clicking
                if (!checkInternetConnection()) {
                    Snackbar snackbar = Snackbar.make(generateImage, getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE);
                    View snackbarView = snackbar.getView();
                    snackbarView.setBackgroundColor(Color.RED);
                    TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                    textView.setTextColor(Color.WHITE);
                    snackbar.show();

                    // Dismiss the Snackbar after 2 seconds
                    new Handler(Looper.getMainLooper()).postDelayed(snackbar::dismiss, 2000);
                    return;
                }


                //check daily limit with restriction
                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
                        if (FreeVideoTrialBooleanManager.isTrialUsed(CommonScreen.this)) {
                            if (HomeActivity.homeActivity != null) {
                                if (HomeActivity.clickCount >= HomeActivity.maxCountValue) {
                                    handleDailyLimitDialog(v);
                                    return;
                                }
                            }
                        }
                    } else {
                        if (HomeActivity.homeActivity != null) {
                            if (HomeActivity.clickCount >= HomeActivity.maxCountValue) {
                                handleDailyLimitDialog(v);
                                return;
                            }
                        }
                    }
                }


                // for to check is it couple swap and photo not upload
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                    if (coupleImageView1.getDrawable() != null && coupleImageView2.getDrawable() != null) {
                        CommonMethods.getInstance().setClickedOnGenerateButtonForCoupleCat(true);
                        Bitmap coupleMargedBitmap = ImageMerger.mergeTwoImages(coupleImageView1, coupleImageView2);

                        if (CommonMethods.getInstance().isPremiumUser()) {
                            FaceBitmapSaver.saveBitmap(coupleMargedBitmap, 0, CommonScreen.this);
                            CommonMethods.getInstance().setVideoSwap(false);
                            generateImage.setClickable(true);
                            processToNext();
                            return;
                        }

                        if (CommonMethods.getInstance().isOnlyOnce()) {
                            FaceBitmapSaver.saveBitmap(coupleMargedBitmap, 0, CommonScreen.this);
                            CommonMethods.getInstance().setVideoSwap(false);
                            generateImage.setClickable(true);
                            processToNext();
                            return;
                        } else {
                            FaceBitmapSaver.saveBitmap(coupleMargedBitmap, 0, CommonScreen.this);
                            CommonMethods.getInstance().setVideoSwap(false);
                            generateImage.setClickable(true);
                            rewardAdDialog();
                            return;
                        }

                    } else {
                        Snackbar snackbar = Snackbar.make(v, "Please upload both photo", Snackbar.LENGTH_SHORT);
                        View snackbarView = snackbar.getView();
                        snackbarView.setBackgroundColor(ContextCompat.getColor(CommonScreen.this, R.color.red));
                        snackbar.show();
                        return;
                    }

                }


                //normal test cases
                int commonPosition = -1;
                if (CommonMethods.getInstance() != null) {
                    commonPosition = CommonMethods.getInstance().getCommonInnerAdapterSelectedPostion();
                }

                if (commonPosition >= 0) {
                    Log.d("CommonPosition", "onClick: " + commonPosition);
                    if (commonPosition >= 0 && commonPosition < imageList.size()) {
                        String pro_tag = imageList.get(commonPosition).getUser_type();
                        String new_tag = imageList.get(commonPosition).getTag();
                        String ad_tag = imageList.get(commonPosition).getWatch_ad();
                        String content = imageList.get(commonPosition).getContent();


                        if (CommonMethods.getInstance() != null) {
                            if (CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getFcmToken() != null) {
                                // pro user
                                if (CommonMethods.getInstance().isPremiumUser()) {
                                    processToNext();
                                } else {
                                    //normal user
                                    if (CommonMethods.getInstance().isOnlyOnce()) {
                                        //do not show the bottom dialog when this is thre
                                        //free trail video flow
                                        if (RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                                            //is the free trail is not completed then give the free
                                            if (!FreeVideoTrialBooleanManager.isTrialUsed(CommonScreen.this)) {
                                                if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video") || pro_tag != null && pro_tag.equals("free") && content != null && content.equals("video")) {
                                                    CommonMethods.getInstance().setVideoSwap(true);
                                                    processToNext();
                                                } else if (pro_tag != null && pro_tag.equals("pro")) {
                                                    CommonMethods.getInstance().setVideoSwap(false);
                                                    Log.d("wrongFlow", "onClick: 1");
                                                    startActivity(new Intent(CommonScreen.this, PremiumScreen.class).putExtra("enablePremiumFlowAndChooseAction", "videoOrImageFlowWithProGoWithVideoURL").putExtra("selectedImageUrl", imageList.get(commonPosition).getUrl()));
                                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                                                    CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageList.get(commonPosition).getUrl());

                                                } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                                    CommonMethods.getInstance().setVideoSwap(true);
                                                    rewardAdDialog();
                                                } else {
                                                    Log.d("CommonScreenPremiumClick", "onClick:::::::::: 5 ");
                                                    CommonMethods.getInstance().setVideoSwap(false);
                                                    processToNext();
                                                }

                                            } else {
                                                //trail done now making them as pro as pro
                                                if ((pro_tag != null && pro_tag.equals("pro"))) {
                                                    if (content != null && content.equals("video")) {
                                                        CommonMethods.getInstance().setVideoSwap(true);
                                                        Log.d("CommonScreenPremiumClick", "onClick:::::::::: 2 ");
                                                        Log.d("startActivity", "4");
                                                        Log.d("wrongFlow", "onClick: 2");
                                                        // need to add activity animation over here
                                                        startActivity(new Intent(CommonScreen.this, PremiumScreen.class).putExtra("enablePremiumFlowAndChooseAction", "videoOrImageFlowWithProGoWithVideoURL").putExtra("selectedImageUrl", imageList.get(commonPosition).getUrl()));
                                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                                        CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageList.get(commonPosition).getUrl());
                                                    }
                                                } else if (content != null && content.equals("video") && (ad_tag != null && ad_tag.equals("rewardAd"))) {
                                                    CommonMethods.getInstance().setVideoSwap(true);
                                                    rewardAdDialog();
                                                } else if (content != null && content.equals("video")) {
                                                    Log.d("CommonScreenPremiumClick", "onClick:::::::::: 4 ");
                                                    CommonMethods.getInstance().setVideoSwap(true);
                                                    processToNext();
                                                } else if (content != null && content.equals("app_promotion")) {
                                                    if (ad_tag != null) {
                                                        CommonMethods.getInstance().setVideoSwap(false);
                                                        Intent intent = new Intent(Intent.ACTION_VIEW);
                                                        intent.setData(Uri.parse(ad_tag));
                                                        intent.setPackage("com.android.vending");
                                                        startActivity(intent);
                                                    }

                                                } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                                    CommonMethods.getInstance().setVideoSwap(CommonMethods.getInstance().isVideoSwap());
                                                    rewardAdDialog();
                                                } else {
                                                    Log.d("CommonScreenPremiumClick", "onClick:::::::::: 5 ");
                                                    CommonMethods.getInstance().setVideoSwap(false);
                                                    processToNext();
                                                }
                                            }
                                        } else {
                                            if ((pro_tag != null && pro_tag.equals("pro"))) {
                                                if (content != null && content.equals("video")) {
                                                    CommonMethods.getInstance().setVideoSwap(true);
                                                    Log.d("CommonScreenPremiumClick", "onClick:::::::::: 2 ");
                                                    Log.d("startActivity", "4");
                                                    Log.d("wrongFlow", "onClick: 3");
                                                    // need to add activity animation over here
                                                    startActivity(new Intent(CommonScreen.this, PremiumScreen.class).putExtra("enablePremiumFlowAndChooseAction", "videoOrImageFlowWithProGoWithVideoURL").putExtra("selectedImageUrl", imageList.get(commonPosition).getUrl()));
                                                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                                    CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageList.get(commonPosition).getUrl());
                                                }
                                            } else if (content != null && content.equals("video") && (ad_tag != null && ad_tag.equals("rewardAd"))) {
                                                CommonMethods.getInstance().setVideoSwap(true);
                                                rewardAdDialog();
                                            } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                                CommonMethods.getInstance().setVideoSwap(false);
                                                rewardAdDialog();
                                            } else if (content != null && content.equals("video")) {
                                                Log.d("CommonScreenPremiumClick", "onClick:::::::::: 4 ");
                                                CommonMethods.getInstance().setVideoSwap(true);
                                                processToNext();
                                            } else if (content != null && content.equals("app_promotion")) {
                                                if (ad_tag != null) {
                                                    CommonMethods.getInstance().setVideoSwap(false);
                                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                                    intent.setData(Uri.parse(ad_tag));
                                                    intent.setPackage("com.android.vending");
                                                    startActivity(intent);
                                                }
                                            } else {
                                                Log.d("CommonScreenPremiumClick", "onClick:::::::::: 5 ");
                                                CommonMethods.getInstance().setVideoSwap(false);
                                                processToNext();
                                            }
                                        }

                                    } else {
                                        // quota is done now ask to watch reward ad
                                        if (content != null && content.equals("video")) {
                                            Log.d("generateImageClick", "xyzabc111222233311");
                                            CommonMethods.getInstance().setVideoSwap(true);
                                            rewardAdDialog();
                                        } else {
                                            Log.d("generateImageClick", "xyzabc2222222211112");
                                            CommonMethods.getInstance().setVideoSwap(false);
                                            rewardAdDialog();
                                        }
                                    }
                                }
                            } else {
                                serverHigh();
                            }
                        }


                    } else {
                    }
                } else {
                }


            }

        });


        if (!CommonMethods.getInstance().isSearchItemClicked()) {
            if (catFramePath != null) {
                if (imageList != null) {
                    imageList.clear();
                    Log.d("WORKINGAA", "onCreate: 11");
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && catFramePath != null) {
                        switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                            case "men":
                                if (CommonMethods.getInstance().getMenFrames() != null) {
                                    imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getMenFrames(), catFramePath));
                                }
                                break;
                            case "women":
                                if (CommonMethods.getInstance().getWomenFrames() != null) {
                                    imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getWomenFrames(), catFramePath));
                                }
                                break;
                            case "girl":
                                if (catFramePath.equals("Tattoos")) {
                                    if (CommonMethods.getInstance().getAllFrames() != null) {
                                        Log.d("tattoJSON", "onCreate: 22");
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getAllFrames(), "Tattoos"));
                                    } else {
                                        Log.d("tattoJSON", "onCreate:  all data null");
                                    }
                                } else {
                                    if (CommonMethods.getInstance().getGirlsFrames() != null) {
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getGirlsFrames(), catFramePath));
                                    }
                                }
                                break;

                            case "boy":
                                if (catFramePath.equals("Tattoos")) {
                                    if (CommonMethods.getInstance().getAllFrames() != null) {
                                        Log.d("tattoJSON", "onCreate: 22");
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getAllFrames(), "Tattoos"));
                                    } else {
                                        Log.d("tattoJSON", "onCreate:  all data null");
                                    }
                                } else {
                                    if (CommonMethods.getInstance().getBoyFrames() != null) {
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getBoyFrames(), catFramePath));
                                    }
                                }
                                break;

                            case "couple":
                                if (catFramePath.equals("Tattoos")) {
                                    if (CommonMethods.getInstance().getAllFrames() != null) {
                                        Log.d("tattoJSON", "onCreate: 22");
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getAllFrames(), "Tattoos"));
                                    } else {
                                        Log.d("tattoJSON", "onCreate:  all data null");
                                    }
                                } else {
                                    if (CommonMethods.getInstance().getCoupleJson() != null) {
                                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getCoupleJson(), catFramePath));
                                    }
                                }
                                break;

                            case "all":
                            default:

                                if (CommonMethods.getInstance().getAllFrames() != null) {
                                    Log.d("WORKINGAA", "onCreate: 22");
                                    imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getAllFrames(), catFramePath));
                                } else {
                                    Log.d("WORKINGAA", "onCreate:  all data null");
                                }

                                break;

                        }

                    }


                }
            } else {
                Log.d("catFramePathCheck", "catFramePath  :::: NULLLL: ");
                imageList.addAll(CommonMethods.getInstance().getSearchDataModels());
            }
        } else {
            imageList.addAll(CommonMethods.getInstance().getSearchDataModels());
        }


        //overall all category have added this code.
        if (catFramePath != null && catFramePath.equals("Couple")) {
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSeprateCoupleJSON() != null) {
                if (imageList != null) {
                    imageList.clear();
                    imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForViewPagerNativeAd(CommonMethods.getInstance().getSeprateCoupleJSON()));
                }
            }
        }


        if (iapUser) {
            rewardIconCs.setVisibility(View.GONE);
            rewardAdCs.setVisibility(View.GONE);
        }


        saveDefaultDemoImage(uploadDemoOrUserImageLay);


        FrameLayout ad_view_frames_list = findViewById(R.id.ad_view_frames_list);
        View layoutShimmer = findViewById(R.id.layoutShimmer);

        new Handler(Looper.getMainLooper()).post(() -> {
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (Splash.splashInstance != null) {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableBannerInCommonScreen()) {
                        Splash.splashInstance.bannerAdShowAdUnit(ad_view_frames_list, "ca-app-pub-9569880823887785/2327599645", layoutShimmer);
                    } else {
                        ad_view_frames_list.setVisibility(View.GONE);
                    }
                }
            } else {
                ad_view_frames_list.setVisibility(View.GONE);
            }
        });


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
            videoFreeTrialTextV.setVisibility(View.GONE);
        }

    }

    protected void handleDailyLimitDialog(View v) {
        if (HomeActivity.homeActivity != null) {
            Context context = v.getContext();
            if (context != null) {
                ((Activity) (context)).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        HomeActivity.homeActivity.dailyLimitdialog(context);
                    }
                });
            } else {

            }
        } else {

        }
    }

    private boolean isGif(String url) {
        return url != null && url.toLowerCase().endsWith(".gif");
    }


    private void detectFacFromUserImage(String selectedImageUrl) {
        Glide.with(CommonScreen.this).asBitmap().load(selectedImageUrl).into(new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                if (resource != null) {
                    FaceDetectionHelper.detectFaces(CommonScreen.this, resource, isDetected -> {
                        if (isDetected) {
                            // do nothing this scope for single face swap.]
                            Log.e("BitmapSaver", "onceFaceOnlyFromGallery.");
                        }
                    }, paddedFaceRects -> {
                        Log.e("BitmapSaver", "Detected faces with padding.");
                        // Handle the padded face rectangles here
                        temp1_face.setImageBitmap(getFaceAndAddPadding(paddedFaceRects, resource, 0));
                        temp2_face.setImageBitmap(getFaceAndAddPadding(paddedFaceRects, resource, 1));
                    });
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        });
    }


    private void showCustomTooltip(View anchorView, String message) {
        View tooltipView = LayoutInflater.from(this).inflate(R.layout.custom_tooltip, null);
        TextView tooltipText = tooltipView.findViewById(R.id.tooltip_text);
        tooltipText.setText(message);

        PopupWindow tooltipPopup = new PopupWindow(
                tooltipView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        tooltipPopup.setOutsideTouchable(true);
        tooltipPopup.setFocusable(false);

        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);

        int x = location[0];
        int y = location[1] + anchorView.getHeight() + 10; // 10px below

        tooltipPopup.showAtLocation(anchorView, Gravity.NO_GRAVITY, x, y);

        new Handler().postDelayed(() -> {
            if (tooltipPopup != null && tooltipPopup.isShowing()) {
                tooltipPopup.dismiss();
            }
        }, 4000);
    }


    private Bitmap getFaceAndAddPadding(List<Face> faces, Bitmap bitmap, int position) {
        if (bitmap == null) {
            Log.e("getFaceAndAddPadding", "Bitmap is null");
            return null;
        }

        if (faces == null || faces.isEmpty()) {
            Log.e("getFaceAndAddPadding", "Face list is null or empty");
            return null;
        }

        if (position < faces.size()) {
            Face firstFace = faces.get(position);
            if (firstFace == null) {
                Log.e("getFaceAndAddPadding", "Face at position " + position + " is null");
                return null;
            }

            Rect boundingBox = firstFace.getBoundingBox();
            int left = Math.max(boundingBox.left - 30, 0);
            int top = Math.max(boundingBox.top - 50, 0);
            int right = Math.min(boundingBox.right + 30, bitmap.getWidth());
            int bottom = Math.min(boundingBox.bottom + 40, bitmap.getHeight());

            // Calculate the width and height with padding
            int width = right - left;
            int height = bottom - top;

            if (width <= 0 || height <= 0) {
                Log.e("getFaceAndAddPadding", "Invalid crop dimensions: width=" + width + ", height=" + height);
                return null;
            }

            return Bitmap.createBitmap(bitmap, left, top, width, height);
        }

        Log.e("getFaceAndAddPadding", "Invalid position: " + position);
        return null;
    }

    //when activity created shows default selected image
    private void defaultSelectionForImages() {
        String lastImageSaved = SelectedUserLastImage.getSharePreferenceFile(CommonScreen.this);
        if (lastImageSaved != null) {
            CommonMethods.getInstance().setUserUploadedPath(lastImageSaved);
            Log.d("issueCOde", "defaultSelectionForImages: true");
            Glide.with(this).load(lastImageSaved).into(uploadDemoOrUserImageLay);
        } else {
            uploadDemoOrUserImageLay.setImageDrawable(getDrawable(R.drawable.demo_1));
        }
    }


    //face swap free trial code
    private void videoSwapFreeTrailFLow() {
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isVideoSwap()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                    videoFreeTrialTextV.setVisibility(View.VISIBLE);
                    int visitCount = FreeVideoLeftTrialCountManager.getVisitCount(CommonScreen.this);
                    if (visitCount != 0) {
                        Log.d("FREEVIDEOCOUNT", "freeVI: " + visitCount);
                        videoFreeTrialTextV.setText(visitCount + getString(R.string.free_trial_1));
                    } else {
                        if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1) {
                            int totalCount = RemoteValues.getRemoteValues().getFreeVideoTrialCount();
                            videoFreeTrialTextV.setText(totalCount + getString(R.string.free_trial_1));
                            Log.d("FREEVIDEOCOUNT", "freeVIdeo: " + visitCount);
                        }
                    }
                } else {
                    videoFreeTrialTextV.setVisibility(View.GONE);
                }
            } else {
                Log.d("FREEVIDEOCOUNT", "false");
            }
        }
    }


    // check DNS


    //check Internet
    public boolean checkInternetConnection() {
        boolean isConnected = false;
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null) {
                isConnected = activeNetworkInfo.isConnected();
            }
        }
        return isConnected;
    }


    //show SET STATUSBAR COLOR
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

    private void incrementVisitCountAndShowAD() {
        int visitCount = CommonScreenAdCountManager.getVisitCount(this);

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getCommonScreenCountOfInterstitial() != -1 && RemoteValues.getRemoteValues().getCommonScreenCountOfInterstitial() > 0) {
                if (visitCount > 0 && visitCount % RemoteValues.getRemoteValues().getCommonScreenCountOfInterstitial() == 0) {
                    if (CommonMethods.getInstance() != null) {
                        if (!CommonMethods.getInstance().isPremiumUser()) {
                            if (RemoteValues.getRemoteValues().isCommonScreenInterstitial()) {
                               /* if (CommonMethods.getInstance().isCreationAdVoilention()) {
                                    CommonMethods.getInstance().setCreationAdVoilention(false);
                                } else {*/
                                if (!CommonMethods.getInstance().isResultBottomItemClicked()) {
                                    InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                            this,
                                            () -> {

                                            }
                                    );

                                    CommonScreenAdCountManager.setVisitCount(CommonScreen.this, 0);
                                    Log.d("RDDDDDDDDDD", "isResultBottomItemClicked is false .");
                                } else {
                                    Log.d("RDDDDDDDDDD", "isResultBottomItemClicked is true .");
                                }
//                                }
                            } else {
                                Log.d("RDDDDDDDDDD", "Interstitial ads are disabled.");
                            }
                        } else {
                            Log.d("RDDDDDDDDDD", "User is a premium user. Skipping interstitial ads.");
                        }
                    } else {
                        Log.d("RDDDDDDDDDD", "CommonMethods instance is null.");
                    }
                } else {
                    Log.d("RDDDDDDDDDD", "Visit count is not eligible for interstitial ad.");
                }
            } else {
                Log.d("RDDDDDDDDDD", "Invalid interstitial ad count configuration.");
            }
        } else {
            Log.d("RDDDDDDDDDD", "Remote values are null.");
        }
    }

    private void showBottomDialogDepedsUponCount() {

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            int visitCount = CommonScreenAdCountManagerForBottomReward.getVisitCount(this);
            if (RemoteValues.getRemoteValues() != null) {
                boolean fr = visitCount < RemoteValues.getRemoteValues().getCommonScreenCountToShowRewardDialog();
                Log.d("showBottomDialogDepedsUponCount", "1: " + fr);
                if (RemoteValues.getRemoteValues().getCommonScreenCountToShowRewardDialog() != -1 && RemoteValues.getRemoteValues().getCommonScreenCountToShowRewardDialog() > 0) {
                    CommonMethods.getInstance().setOnlyOnce(visitCount < RemoteValues.getRemoteValues().getCommonScreenCountToShowRewardDialog());
                }
            }
        } else {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setOnlyOnce(false);
            }
        }


    }

    private boolean checkIsItInstallFromValidSource() {
        List<String> validInstallers = new ArrayList<>(Arrays.asList("com.android.vending", "com.google.android.feedback"));
        final String installer = getPackageManager().getInstallerPackageName(getPackageName());
        return installer != null && validInstallers.contains(installer);
    }

    private void logCartoonEditLogEvents(String eventaName) {
        if (mFirebaseAnaytics != null) {
            Bundle eventParams = new Bundle();
            mFirebaseAnaytics.logEvent(eventaName, eventParams);
        }
    }

    public void rewardAdDialog() {
        if (!isFinishing()) {
            rewardAd = new Dialog(this);
            rewardAd.setContentView(R.layout.bottom_reward_ad_dialog);
            rewardAd.setCancelable(true);
            Objects.requireNonNull(rewardAd.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            rewardAd.getWindow().setGravity(Gravity.BOTTOM);
            rewardAd.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            final RelativeLayout watchAd = rewardAd.findViewById(R.id.watch_reward_ad);
            final LinearLayout goPro = rewardAd.findViewById(R.id.go_premium);
            if (!isFinishing()) {
                rewardAd.show();
            }
            Window window = rewardAd.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.DialogAnimations);
            }

            watchAd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
                        if (rewardAd != null && rewardAd.isShowing()) {
                            rewardAd.dismiss();
                        }
                        showRewardAdHere(HomeActivity.homeActivity.rewardedAdloaded, CommonScreen.this);
                    } else {
                        if (rewardAd != null && rewardAd.isShowing()) {
                            rewardAd.dismiss();
                        }
                        processToNext();
                    }
                }
            });

            goPro.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (rewardAd.isShowing() && rewardAd != null) {
                        rewardAd.dismiss();
                    }
                    int commonPosition = -1;
                    if (CommonMethods.getInstance() != null) {
                        commonPosition = CommonMethods.getInstance().getCommonInnerAdapterSelectedPostion();
                    }

                    startActivity(new Intent(CommonScreen.this, PremiumScreen.class).putExtra(
                            "enablePremiumFlowAndChooseAction", "videoOrImageFlowWithProGoWithVideoURL").putExtra("selectedImageUrl", imageList.get(commonPosition).getUrl()));
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageList.get(commonPosition).getUrl());
                }
            });
        }
    }


 
    private void imagePathsofFour(File imagesDirectory) {
        if (imagesDirectory != null && imagesDirectory.exists()) {
            File[] files = imagesDirectory.listFiles();
            if (files != null) {
                List<String> imagePaths = new ArrayList<>();
                for (File file : files) {
                    if (file.isFile()) {
                        imagePaths.add(file.getAbsolutePath());
                    }
                }
                int totalImages = imagePaths.size();
                if (CommonMethods.getInstance() != null) {
                    if (!imagePaths.isEmpty()) {
                        if (imagePaths.size() > 0) {
                            switch (totalImages) {
                                case 1:
                                    addedImageRuntimeCount = 1;
                                    CommonMethods.getInstance().setPath1(imagePaths.get(0));
                                    CommonMethods.getInstance().setPath2(null);
                                    CommonMethods.getInstance().setPath3(null);
                                    CommonMethods.getInstance().setPath4(null);
                                    CommonMethods.getInstance().setPath5(null);
                                    break;

                            }
                        }
                    }
                }
            } else {
                Log.e("imagePathsofFour", "No files found in the directory");
            }
        } else {
            Log.e("imagePathsofFour", "imagesDirectory is null or does not exist");
        }
    }

    public boolean isFirstUploadedPhotoTime() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        boolean ranBefore = preferences.getBoolean("userUploadedFistTimePhoto", false);
        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("userUploadedFistTimePhoto", true);
            editor.apply();
            return true;
        }

        return false;
    }

    private void handleImageChange() {
        // Get the shared preferences instance
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        // Retrieve the stored count, default to 0 if not found
        int demoImageChangeCount = sharedPreferences.getInt(DEMO_IMAGE_CHANGE_COUNT_KEY, 0);
        // Check if the instance is valid and if the image is changed
        if (isfirstImageUploaded) {

            if (demoImageChangeCount < MAX_CHANGE_COUNT) {
                // Show new flow and hide the gallery image
                findViewById(R.id.addCamGalleryImage).setVisibility(View.GONE);
                // Start animation


                demoImageChangeCount++;
                // Store the updated count in SharedPreferences
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt(DEMO_IMAGE_CHANGE_COUNT_KEY, demoImageChangeCount);
                editor.apply();
                Log.d("handleImageChange", "handleImageChange: xxxxxxxxxxxxxxxxx");
            } else {
                // Disable further visibility changes after reaching the max count
                findViewById(R.id.addCamGalleryImage).setVisibility(View.GONE);
                Log.d("handleImageChange", "handleImageChange: asdasdasasdasdasdaSD");
            }
        }
    }


    public void showRewardAdHere(RewardedAd rewardedAd, Activity activity) {
        if (rewardedAd != null) {
            rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    {
                        // Handle the reward.
                        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdClicked() {
                                // Called when a click is recorded for an ad.
                            }

                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (HomeActivity.homeActivity != null) {
                                    HomeActivity.homeActivity.rewardedAdloaded = null;
                                    HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                                }
                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        processToNext();
                                    }
                                }, 10);
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                Log.e(TAG, "Ad failed to show fullscreen content.");

                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        processToNext();
                                    }
                                }, 10);
                            }

                            @Override
                            public void onAdImpression() {

                            }

                            @Override
                            public void onAdShowedFullScreenContent() {

                            }
                        });

                    }
                }
            });
        } else {
            if (HomeActivity.homeActivity != null) {
                if (HomeActivity.homeActivity.rewardedAdloaded == null) {
                    HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                    if (csInterstitialAd != null) {
                        csInterstitialAd.show(this);
                    } else {
                        processToNext();
                    }
                }
            }
        }
    }

    private void processToNext() {

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct() != null) {
            String imageUrl = CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct();
            String userSelectedImage = "";
            if (imageUrl != null) {
                if (CommonMethods.getInstance() != null) {

                    mFirebaseAnalytics.logEvent(AnalyticsConstants.cs_gen_click, null);

                    CommonMethods.getInstance().setUserSelectedImage(imageUrl);
                    String[] paths = imageUrl.split("/");
                    userSelectedImage = paths[paths.length - 2] + "/" + paths[paths.length - 1];
                    CommonMethods.getInstance().setUserSelectedImageName(userSelectedImage);
                    Intent intent = new Intent(CommonScreen.this, Processing.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    ActivityOptions options = ActivityOptions.makeCustomAnimation(CommonScreen.this, R.anim.slide_in_right, R.anim.slide_out_left);
                    startActivity(intent, options.toBundle());


                }
            }
        } else {
            //for custom face swap dummy params
            if (CommonMethods.getInstance() != null) {

                mFirebaseAnalytics.logEvent(AnalyticsConstants.cs_gen_click, null);
                CommonMethods.getInstance().setUserSelectedImageName("bike/bike_1.png");
                Intent intent = new Intent(CommonScreen.this, Processing.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(CommonScreen.this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
//                finish();


            }
        }

    }

    private void serverHigh() {
        if (CommonScreen.this == null || isFinishing()) {
            return;
        }

        if (serverHigh != null) {
            serverHigh.dismiss();
            serverHigh = null;
        }

        try {
            serverHigh = new Dialog(CommonScreen.this);
            serverHigh.requestWindowFeature(Window.FEATURE_NO_TITLE);
            serverHigh.setContentView(R.layout.dialog_server_high);
            Objects.requireNonNull(serverHigh.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            serverHigh.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            serverHigh.getWindow().setGravity(Gravity.CENTER);
            serverHigh.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(serverHigh);
            }
            TextView ok = serverHigh.findViewById(R.id.ok_server_high);
            if (ok != null) {
                ok.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ok.setSelected(true);
                        if (serverHigh != null && serverHigh.isShowing()) {
                            serverHigh.dismiss();
                            onBackPressed();
                        }
                    }
                });
            } else {
                return;
            }

            if (!serverHigh.isShowing()) {
                serverHigh.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();


        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isAppOpenedFromNotification()) {
            Intent homeInt = new Intent(CommonScreen.this, HomeActivity.class);
            startActivity(homeInt);
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            finish();
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isMainActivityOpend()) {
                CommonMethods.getInstance().setMainActivityOpend(false);
            } else {

            }
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }

    //save default demo image in file directory
    private void saveDefaultDemoImage(ImageView demoImageView) {
        // Check if the ImageView has a drawable set
        if (demoImageView.getDrawable() != null && demoImageView.getDrawable() instanceof BitmapDrawable) {
            Bitmap bitmap = ((BitmapDrawable) demoImageView.getDrawable()).getBitmap();
            if (bitmap != null) {
                File directory = new File(CommonScreen.this.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "FaceSwapAppDemoImage");
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // Primary image file name
                String fileName = "primary_demo_image.png";
                File file = new File(directory, fileName);

                // Check if the image already exists
                if (file.exists()) {
                    if (CommonMethods.getInstance() != null) {
                        SelectedUserLastImage.saveSharePreferenceFile(CommonScreen.this, file.getAbsolutePath());
                        CommonMethods.getInstance().setUserUploadedPath(file.getAbsolutePath());
                    }
                } else {
                    // If the image does not exist, save the new image
                    try {
                        FileOutputStream fos = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                        fos.flush();
                        fos.close();

                        // Set the path of the newly saved image
                        if (CommonMethods.getInstance() != null) {
                            SelectedUserLastImage.saveSharePreferenceFile(CommonScreen.this, file.getAbsolutePath());
                            CommonMethods.getInstance().setUserUploadedPath(file.getAbsolutePath());
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else {
            // Handle case where the drawable is null or not a BitmapDrawable
            Log.e("saveDefaultDemoImage", "ImageView does not contain a valid bitmap.");
        }
    }

    public void highlightCard(CardView selectedCard, CardView... allCards) {
        for (CardView card : allCards) {
            card.setForeground(null);
        }
        selectedCard.setForeground(ContextCompat.getDrawable(CommonScreen.this, R.drawable.selected_img));
    }


    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onResume() {
        super.onResume();

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser() && findViewById(R.id.proView) != null) {
            findViewById(R.id.proView).setVisibility(View.GONE);
        }

        videoSwapFreeTrailFLow();
        showBottomDialogDepedsUponCount();

        if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null) {


            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                if (coupleImageView1.getDrawable() == null && coupleImageView2.getDrawable() == null) {
                    generateImage.setForeground(new ColorDrawable(ContextCompat.getColor(CommonScreen.this, R.color.shade)));
                } else {
                    generateImage.setForeground(null);
                }
            } else {
                generateImage.setForeground(null);
            }

            if (CommonMethods.getInstance().isOpenedInAllGalleryActivity()) {
                if (CommonMethods.getInstance().isDemoImageClicked()) {
                    if (CommonMethods.getInstance().getUserUploadedPath() != null) {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {


                            // for couple
                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isSelectedLeftImageToUpload()) {
                                if (CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() != null) {
                                    coupleFaceSwapLeftPath = CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath();
                                    Glide.with(this).load(coupleFaceSwapLeftPath).into(coupleImageView1);
                                    Log.d("DemoFlow", "14 :working ");
                                } else {
                                    Log.d("DemoFlow", "15 :working ");
                                }
                                isLeftCoupleImageUpload = true;
                                isCouplePhotoUploaded.uploadedCoupleLeftPhoto(true);
                            } else {
                                Log.d("DemoFlow", "13 :working ");
                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() != null) {
                                    coupleFaceSwapRightPath = CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath();
                                    Glide.with(this).load(coupleFaceSwapRightPath).into(coupleImageView2);
                                }
                                isRightCoupleImageUploadload = true;
                                isCouplePhotoUploaded.uploadedCoupleRightPhoto(true);
                            }
                        } else {
                            // for normal
                            Log.d("DemoFlow", "2:working ");
                            Glide.with(this).load(CommonMethods.getInstance().getUserUploadedPath()).into(uploadDemoOrUserImageLay);
                        }
                    } else {
                        Log.d("DemoFlow", "1:working ");
                        uploadDemoOrUserImageLay.setImageDrawable(getDrawable(R.drawable.demo_1));
                    }
                } else {
                    if (CommonMethods.getInstance().getUserUploadedPath() != null) {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isSelectedLeftImageToUpload()) {
                                if (CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() != null) {
                                    coupleFaceSwapLeftPath = CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath();
                                    Glide.with(this).load(coupleFaceSwapLeftPath).into(coupleImageView1);
                                    Log.d("DemoFlow", "dataaa ::: " + coupleFaceSwapLeftPath);
                                }
                                Log.d("DemoFlow", "4 :working ");
                                isLeftCoupleImageUpload = true;
                                isCouplePhotoUploaded.uploadedCoupleLeftPhoto(true);
                            } else {
                                Log.d("DemoFlow", "3 :working ");
                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() != null) {
                                    coupleFaceSwapRightPath = CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath();
                                    Glide.with(this).load(coupleFaceSwapRightPath).into(coupleImageView2);
                                }
                                isRightCoupleImageUploadload = true;
                                isCouplePhotoUploaded.uploadedCoupleRightPhoto(true);
                            }

                        } else {
                            Log.d("coupleTattoCat", "6: ");
                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getUserUploadedPath() != null) {
                                Glide.with(this).load(CommonMethods.getInstance().getUserUploadedPath()).into(uploadDemoOrUserImageLay);
                            }
                        }
                    } else {
                        Log.d("coupleTattoCat", "5: ");
                        uploadDemoOrUserImageLay.setImageDrawable(getDrawable(R.drawable.demo_1));
                    }
                }
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setOpenedInAllGalleryActivity(false);
                }
            } else {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                    if (CommonMethods.getInstance().getUserUploadedPath() != null) {
                        Glide.with(this).load(CommonMethods.getInstance().getUserUploadedPath()).into(uploadDemoOrUserImageLay);
                        Log.d("asdasdasda", "onResume: 222222");
                    }
                }
            }
/*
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
            }*/

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                if (isLeftCoupleImageUpload && isRightCoupleImageUploadload) {


                    findViewById(R.id.uploadCoupleOrFaceSwapLayCardView).setForeground(null);
                    if (findViewById(R.id.generateImage) != null) {
                        findViewById(R.id.generateImage).setForeground(null);
                    }
                    findViewById(R.id.swapPostionCouple).setVisibility(View.VISIBLE);

                    Log.d("UpdatingUI", "onResume: working");
                } else {
                    Log.d("UpdatingUI", "onResume: !working");
                }
            } else {
                SharedPreferences sharedPreferences = getSharedPreferences("ISDEMOCLICKED", Context.MODE_PRIVATE);
                isfirstImageUploaded = sharedPreferences.getBoolean("isDemoChanged", false);

                if (isfirstImageUploaded) {
                    uploadDemoOrUserImageLay.setClickable(true);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            handleImageChange();
                        }
                    }, 100);

                    demoImageDummyImg.setImageResource(R.drawable.selected_img);

                }

                int hilightCount = UserImageSavePreferences.getUserVisitCount(CommonScreen.this);
                switch (hilightCount) {
                    case 0:
                        findViewById(R.id.addPhoto1).setVisibility(View.VISIBLE);

                        highlightCard(findViewById(R.id.cardPhoto1));
                        break;

                }

            }


            updateUserImages();


            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableIntAfterAdding1stPhotoInCS()) {
                SharedPreferences sharedPreferences = getSharedPreferences("ISDEMOCLICKED", Context.MODE_PRIVATE);
                isfirstImageUploaded = sharedPreferences.getBoolean("isDemoChanged", false);
                if (isfirstImageUploaded) {
                    if (isFirstUploadedPhotoTime()) {
                        if (CommonMethods.getInstance() != null) {
                            if (!CommonMethods.getInstance().isPremiumUser()) {
                                InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                        this,
                                        () -> {

                                        }
                                );

                            }
                        }
                    }
                }
            }

        }


        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (CommonMethods.getInstance().isVideoSwap()) {
                if (FreeVideoTrialBooleanManager.isTrialUsed(CommonScreen.this)) {
                    rewardIconCs.setVisibility(View.VISIBLE);
                    generatedImage_color_btn.setBackground(ContextCompat.getDrawable(CommonScreen.this, R.drawable.go_pro_home_btn_gradient));
                    generateImage.setClickable(true);
                    CommonMethods.getInstance().setVideoSwap(false);
                    videoFreeTrialTextV.setVisibility(View.GONE);
                    trythisText.setText(getString(R.string.generate));
                }
            }
        }


        incrementVisitCountAndShowAD();


    }


    private void updateUserImages() {
        int maxPhotos = 4;
        String[] imagePaths = new String[maxPhotos];
        int[] photoImageIds = {R.id.photo1, R.id.photo2, R.id.photo3, R.id.photo4};
        int[] addImageLayout = {R.id.addPhoto1, R.id.addPhoto2, R.id.addPhoto3, R.id.addPhoto4};

        if (UserImagePreferences.getFirstImagePath(this) != null) {
            imagePaths[0] = UserImagePreferences.getFirstImagePath(this);
        }

        for (int i = 0; i < maxPhotos; i++) {
            if (imagePaths[i] != null && !imagePaths[i].isEmpty()) {
                Glide.with(this).load(imagePaths[i]).into((ImageView) findViewById(photoImageIds[i]));
            } else {
                findViewById(addImageLayout[i]).setVisibility(View.GONE);
            }
        }
        // Hide unused layouts
        findViewById(R.id.demoImageToUpload).setVisibility(View.GONE);
        uploadDemoOrUserImageLay.setVisibility(View.GONE);
    }


    public void setCardViewForegroundImage(CardView card1, LinearLayout layout1) {
        card1.setForeground(null);


        Map<CardView, Long> lastTapTimes = new HashMap<>();
        lastTapTimes.put(card1, 0L);

        // Add the card to photo count mapping
        Map<CardView, Integer> cardToPhotoCount = new HashMap<>();
        cardToPhotoCount.put(card1, 0);


        Map<LinearLayout, Integer> linearLayoutCount = new HashMap<>();
        linearLayoutCount.put(layout1, 0);


        // to add photo on top layout of circle
        View.OnClickListener linearLayoutClickListner = v -> {
            if (!(v instanceof LinearLayout)) return;

            LinearLayout linearLayout = (LinearLayout) v;

            if (linearLayout == null) return;

            Integer photoCount = linearLayoutCount.get(linearLayout);
            if (photoCount != null) {
                if (CommonMethods.getInstance() != null) {

                    mFirebaseAnalytics.logEvent(AnalyticsConstants.cs_add_photo, null);
                    SharedImageSelection.setIsRecentImageSelected(false);
                    UserImagePreferences.setUserVisitCount(CommonScreen.this, photoCount);
                    UserImageSavePreferences.saveUserVisitCount(CommonScreen.this, photoCount);
                    Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                    startActivity(goInAppGal);
                    CommonMethods.getInstance().setClickedToUpdateThePhotoCs(true);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }

            }
        };

        // to add photo on top this is for card view
        View.OnClickListener cardClickListener = v -> {
            if (!(v instanceof CardView)) return;

            CardView clickedCard = (CardView) v;

            if (clickedCard == null) return;

            long currentTime = System.currentTimeMillis();


            Map<CardView, String> cardValues = new HashMap<>();

            if (UserImagePreferences.getFirstImagePath(this) != null) {
                cardValues.put(card1, UserImagePreferences.getFirstImagePath(CommonScreen.this));
            }


            String value = cardValues.get(clickedCard);
            if (value != null) {
                CommonMethods.getInstance().setUserUploadedPath(value);
                CommonMethods.getInstance().setUserSelectedAllImageCommonFilePath(value);
                SelectedUserLastImage.saveSharePreferenceFile(CommonScreen.this, value);
            }

            // Get the photo count from the map and update it
            Integer photoCount = cardToPhotoCount.get(clickedCard);


            card1.setForeground(null);


            Log.d("UserUploadProcess", "photo count is : " + photoCount);
            if (photoCount != null) {
                if (CommonMethods.getInstance() != null) {

                    switch (photoCount) {
                        case 0:
                            if (CommonMethods.getInstance().isFirstPhotoUploded()) {
                                UserImagePreferences.setUserVisitCount(CommonScreen.this, photoCount);
                                UserImageSavePreferences.saveUserVisitCount(CommonScreen.this, photoCount);
                                clickedCard.setForeground(ContextCompat.getDrawable(CommonScreen.this, R.drawable.selected_img));

                            } else {
                                SharedImageSelection.setIsRecentImageSelected(false);
                                UserImagePreferences.setUserVisitCount(CommonScreen.this, photoCount);
                                UserImageSavePreferences.saveUserVisitCount(CommonScreen.this, photoCount);
                                Intent goInAppGal = new Intent(CommonScreen.this, InAppGalleryActivity.class);
                                startActivity(goInAppGal);
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            }
                            break;

                    }

                    CommonMethods.getInstance().setCsUpdatePhotoCount(photoCount);
                }
            }
//            }

            lastTapTimes.put(clickedCard, currentTime);
        };

        card1.setOnClickListener(cardClickListener);

        layout1.setOnClickListener(linearLayoutClickListner);

    }

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    @Override
    protected void onDestroy() {
        SharedImageSelection.setIsRecentImageSelected(false);
        if (rewardAd != null && rewardAd.isShowing()) {
            rewardAd.dismiss();
        }
        super.onDestroy();
    }


    @Override
    public int getCommonScreenArrayListPosition(int positions) {
        return positions;
    }

    @Override
    public void uploadedCoupleLeftPhoto(boolean isUploaded) {
        if (isUploaded) {
            isLeftCoupleImageUpload = isUploaded;
            Log.d("Interfacecalled", "Left photo uploaded successfully.");
        } else {
            Log.d("Interfacecalled", "Left photo upload failed.");
        }
    }

    @Override
    public void uploadedCoupleRightPhoto(boolean isUploaded) {
        if (isUploaded) {
            isRightCoupleImageUploadload = isUploaded;
            Log.d("Interfacecalled", "Right photo uploaded successfully.");
        } else {
            Log.d("Interfacecalled", "Right photo upload failed.");
        }
    }

}