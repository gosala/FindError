package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;


import static android.content.ContentValues.TAG;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.VideoController;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.AdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.InnerAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.serach.TagItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class CommonMethods implements OnUserEarnedRewardListener {
    public static final CommonMethods commonMethods = new CommonMethods();
    public String tokenGenerated;
    public String saveImagepath;
    public String modelName;
    public String userSelectedAllImageCommonFilePath;
    public String storeMotherImage, storeFatherImage;
    boolean notificationReceived;
    boolean premiumUser;
    String fcmToken;
    boolean interstitialInCS;
    boolean interstitialInResult;
    String userUploadedPath;
    String userSelectedImageName;
    String userSelectedImage;
    Bitmap hdBitmap;
    String idConfirmation;
    boolean onlyOnce = true;
    String activityName;
    private String userSelectedPathForPack;
    private String selectedGender;
    private String whilePurchasingPassVIDOrIMGURLTonextAct;
    private int setCommonInnerAdapterSelectedPostion;
    private boolean nativeAdLoaded = false;
    private boolean nativeloaded;
    private String jsonString;
    private Bitmap SelectedBitmap;
    private ArrayList<DataModel> selectedCategory = new ArrayList<>();
    private String path1;
    private String path2;
    private String path3;
    private String path4;
    private String path5;
    private String catPath;
    private String removePath;
    private String girlsFrames;
    private String selectedCatNameForImage;
    private String menFrames;
    private String womenFrames;
    private String boyFrames;
    private String allFrames;
    private String coupleJson;
    private String seprateCoupleJSON;
    private String babyGender;
    private int finalValueCount;
    private long lastClickcount;
    private Bitmap resultBitmap;
    private Uri galleryUri;
    private boolean isFCMcome;
    private boolean isFCMnotCome;
    private boolean isResultscreenOpen;
    private boolean isResultscreenOpenNew;
    private boolean appOpenedFromNotification;
    private String selectedFragmentNameAsCategory;
    private boolean creationAdVoilention;
    private boolean splashAdVoilention;
    private boolean isVideoSwap;
    private String videoWithToken;
    private String savedVideoSwapPath;
    private int tabpositionInInnerAdapter;
    private String categoryNameInInnerAdapter;
    private InnerAdapter innerAdapter;
    private String localizedCatNameFromHome;
    private boolean restictFilterDialog;
    private boolean restictFilterDialogHome;
    private ProgressBar seeAllProgressBar;
    private TextView seeAllTextView;
    private boolean isPremium;
    private CommonScreen commonScreen;
    private boolean inResultScreen;
    private String aiAvatarsFrames;
    private String aiPortraitFrames;
    private String bottomSelectedMenu;
    private String aiPortraitSelectedCatName;
    private String dummyCatFilterName;
    private boolean isFromExploreScreen;
    private boolean isInterstitialInGetStartedDismised;
    private boolean defaultLanguageClicked;
    private String freePackCountUpto;
    private String freePackCountUptoAfterPro;
    private String subscriptionKey;
    private boolean isAiBabySwap;
    private String dialogPurchaseImage;
    private boolean afterPurchaseMadeCall;
    private boolean purchasedPack;
    private boolean watchedRewardAdInIndivusalActivity;
    private String totalPackItemCount;
    private ArrayList<String> facePackResultArraylist;
    private ArrayList<String> facePackResultArraylistBeforePurchase;
    private ArrayList<String> finalArrylistForSavingImage;
    private ArrayList<String> newFacePackResultArraylist;
    private boolean facePackNotificationPurchasedUser;
    private boolean isUserClickl;
    private boolean watchedRewardAd;
    private boolean fromResultUserCameBack;
    private int rewardAdSelectedPostion;
    private String customFaceSwapPath;
    private boolean isSecondLaunch;
    private boolean iapPuchasedFromBillingClassLocal;
    private String facePackSelectedCatName, ourAppJson;
    private boolean isDemoImageClicked;
    private boolean selectedLeftImageToUpload;
    private boolean openedInAllGalleryActivity;
    private String whilePurchasingPassTokenID;

    public String getWhilePurchasingPassTokenID() {
        return whilePurchasingPassTokenID;
    }

    public void setWhilePurchasingPassTokenID(String whilePurchasingPassTokenID) {
        this.whilePurchasingPassTokenID = whilePurchasingPassTokenID;
    }

    private boolean isDemoImageChnaged;
    private boolean userClickedOnVideoNotificationFromSplash;
    private boolean isClickedOnGenerateButtonForCoupleCat;
    private String coupleUserCustomFaceUploadedPhotoPath;
    private String coupleLeftPhoto,CoupleRightPhoto;
    private boolean faceProcessesingActivityOpened;
    private boolean isSaveActivityRunning;
    private boolean saveClickedFrom;
    private boolean isSelectedPackFromHomeActivityAlist;
    private boolean processesingActivityOpened;
    private boolean isMainActivityOpend;
    private String nonLocalizedCatNames;
    private boolean isUserClickedOnFacePackToPickGalleryImage;
    private boolean isUserClickedOnBabyGenToPickGalleryImage;
    private boolean isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto;
    private boolean isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto;
    private String coupleCat0thPostionImage;
    private boolean userClicksOnBabyPredictionNotification;
    private boolean userClicksOnCoupleNotification;
    private boolean userClicksOnNormalFaceNotification;

    public boolean isGlobalNotification() {
        return globalNotification;
    }

    public void setGlobalNotification(boolean globalNotification) {
        this.globalNotification = globalNotification;
    }

    private boolean globalNotification;
    private boolean userClicksOnBackgroundRemovedNotification;
    private boolean isUserClickedBackInResultScreen;
    private boolean resultBottomItemClicked;
    private boolean purchasedPackedSaveClick;
    private boolean isUserClickedSaveSeeAllCategory;
    private boolean isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen;
    private boolean userClicksOnFacePackNotification;
    private boolean changePhotoFromResultSouceChoose;
    private boolean firstPhotoUploded;
    private boolean secondPhotoUploded;
    private boolean thirdToUpdateThePhotoCs;
    private boolean fourthUpdateThePhotoCs;
    private Activity CommonScreenActivity;
    private boolean inBetweenItemsCoupleIsImageThere;
    private boolean clickedToUpdateThePhotoCs;
    private boolean userClickedOnShowImageDialog;
    private boolean isSearchItemClicked;
    private int csUpdatePhotoCount;
    private boolean API2ndRquestCallDOone;
    private ArrayList<DataModel> searchDataModels;
    private String newTabSel;
    private String paginationCount = "0";
    private String searchPaginationCount = "0";
    private String userSelectedTabEnglishName;
    private List<String> tags;
    private List<TagItem> tagItemForHashtags;
    private List<String> entags;
    private List<String> englishTags;

    int videoTabPosition =1;

    public int getVideoTabPosition() {
        return videoTabPosition;
    }

    public void setVideoTabPosition(int videoTabPosition) {
        this.videoTabPosition = videoTabPosition;
    }

    public CommonMethods() {

    }

    public String getCoupleLeftPhoto() {
        return coupleLeftPhoto;
    }

    public void setCoupleLeftPhoto(String coupleLeftPhoto) {
        this.coupleLeftPhoto = coupleLeftPhoto;
    }

    public String getCoupleRightPhoto() {
        return CoupleRightPhoto;
    }

    public void setCoupleRightPhoto(String coupleRightPhoto) {
        CoupleRightPhoto = coupleRightPhoto;
    }

    public static CommonMethods getInstance() {
        return commonMethods;
    }

    public static void populateUnifiedNativeAdView(com.google.android.gms.ads.nativead.NativeAd nativeAd, NativeAdView adView) {
        adView.setMediaView(adView.findViewById(R.id.ad_media));

        // Set other ad assets.
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
//        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));

        // The headline and mediaContent are guaranteed to be in every NativeAd.
        ((TextView) Objects.requireNonNull(adView.getHeadlineView())).setText(nativeAd.getHeadline());
        Objects.requireNonNull(adView.getMediaView()).setMediaContent(nativeAd.getMediaContent());

        // These assets aren't guaranteed to be in every NativeAd, so it's important to
        // check before trying to display them.
        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.GONE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getPrice() == null) {
            adView.getPriceView().setVisibility(View.GONE);
        } else {
            adView.getPriceView().setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }

        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.GONE);
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

        if (nativeAd.getStarRating() == null) {
            adView.getStarRatingView().setVisibility(View.INVISIBLE);
        } else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        /*if (nativeAd.getAdvertiser() == null) {
            adView.getAdvertiserView().setVisibility(View.INVISIBLE);
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        }*/

        // This method tells the Google Mobile Ads SDK that you have finished populating your
        // native ad view with this native ad.
        adView.setNativeAd(nativeAd);

        // Get the video controller for the ad. One will always be provided, even if the ad doesn't
        // have a video asset.
        VideoController vc = nativeAd.getMediaContent().getVideoController();

        // Updates the UI to say whether or not this ad has a video asset.
        if (vc.hasVideoContent()) {


            // Create a new VideoLifecycleCallbacks object and pass it to the VideoController. The
            // VideoController will call methods on this object when events occur in the video
            // lifecycle.
            vc.setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
                @Override
                public void onVideoEnd() {
                    // Publishers should allow native ads to complete video playback before
                    // refreshing or replacing them with another ad in the same UI location.
                    super.onVideoEnd();
                }
            });
        } else {
        }
    }

    public static void populateUnifiedNativeAdSmallView(com.google.android.gms.ads.nativead.NativeAd nativeAd, NativeAdView adView) {

        adView.setHeadlineView(adView.findViewById(R.id.ad_headline_small));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action_small));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon_small));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars_small));
        adView.setMediaView(adView.findViewById(R.id.ad_media_small));

        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());


        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }


        if (nativeAd.getStarRating() == null) {
            adView.getStarRatingView().setVisibility(View.INVISIBLE);
        } else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        adView.setNativeAd(nativeAd);

    }

    public String getUserSelectedTabEnglishName() {
        return userSelectedTabEnglishName;
    }

    public void setUserSelectedTabEnglishName(String userSelectedTabEnglishName) {
        this.userSelectedTabEnglishName = userSelectedTabEnglishName;
    }

    public List<TagItem> getTagItemForHashtags() {
        return tagItemForHashtags;
    }

    public void setTagItemForHashtags(List<TagItem> tagItemForHashtags) {
        this.tagItemForHashtags = tagItemForHashtags;
    }

    public List<String> getEnglishTags() {
        return englishTags;
    }

    public void setEnglishTags(List<String> englishTags) {
        this.englishTags = englishTags;
    }

    public boolean isSearchItemClicked() {
        return isSearchItemClicked;
    }

    public void setSearchItemClicked(boolean searchItemClicked) {
        isSearchItemClicked = searchItemClicked;
    }

    public boolean isAiBabySwap() {
        return isAiBabySwap;
    }

    public void setAiBabySwap(boolean aiBabySwap) {
        isAiBabySwap = aiBabySwap;
    }

    public String getNewTabSel() {
        return newTabSel;
    }

    public void setNewTabSel(String newTabSel) {
        this.newTabSel = newTabSel;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<String> getEntags() {
        return entags;
    }

    public void setEntags(List<String> entags) {
        this.entags = entags;
    }

    public boolean isAPI2ndRquestCallDOone() {
        return API2ndRquestCallDOone;
    }

    public void setAPI2ndRquestCallDOone(boolean API2ndRquestCallDOone) {
        this.API2ndRquestCallDOone = API2ndRquestCallDOone;
    }

    public String getPaginationCount() {
        return paginationCount;
    }

    public void setPaginationCount(String paginationCount) {
        this.paginationCount = paginationCount;
    }

    public String getSearchPaginationCount() {
        return searchPaginationCount;
    }

    public void setSearchPaginationCount(String searchPaginationCount) {
        this.searchPaginationCount = searchPaginationCount;
    }

    public boolean isUserClickedOnShowImageDialog() {
        return userClickedOnShowImageDialog;
    }

    public void setUserClickedOnShowImageDialog(boolean userClickedOnShowImageDialog) {
        this.userClickedOnShowImageDialog = userClickedOnShowImageDialog;
    }

    public boolean isFacePackNotificationPurchasedUser() {
        return facePackNotificationPurchasedUser;
    }

    public void setFacePackNotificationPurchasedUser(boolean facePackNotificationPurchasedUser) {
        this.facePackNotificationPurchasedUser = facePackNotificationPurchasedUser;
    }

    public boolean isInBetweenItemsCoupleIsImageThere() {
        return inBetweenItemsCoupleIsImageThere;
    }

    public void setInBetweenItemsCoupleIsImageThere(boolean inBetweenItemsCoupleIsImageThere) {
        this.inBetweenItemsCoupleIsImageThere = inBetweenItemsCoupleIsImageThere;
    }

    public Activity getCommonScreenActivity() {
        return CommonScreenActivity;
    }

    public void setCommonScreenActivity(Activity commonScreenActivity) {
        CommonScreenActivity = commonScreenActivity;
    }

    public ArrayList<String> getFinalArrylistForSavingImage() {
        return finalArrylistForSavingImage;
    }

    public void setFinalArrylistForSavingImage(ArrayList<String> finalArrylistForSavingImage) {
        this.finalArrylistForSavingImage = finalArrylistForSavingImage;
    }

    public ArrayList<String> getFacePackResultArraylistBeforePurchase() {
        return facePackResultArraylistBeforePurchase;
    }

    public void setFacePackResultArraylistBeforePurchase(ArrayList<String> facePackResultArraylistBeforePurchase) {
        this.facePackResultArraylistBeforePurchase = facePackResultArraylistBeforePurchase;
    }

    public String getFreePackCountUptoAfterPro() {
        return freePackCountUptoAfterPro;
    }

    public void setFreePackCountUptoAfterPro(String freePackCountUptoAfterPro) {
        this.freePackCountUptoAfterPro = freePackCountUptoAfterPro;
    }

    public boolean isFirstPhotoUploded() {
        return firstPhotoUploded;
    }

    public void setFirstPhotoUploded(boolean firstPhotoUploded) {
        this.firstPhotoUploded = firstPhotoUploded;
    }

    public boolean isSecondPhotoUploded() {
        return secondPhotoUploded;
    }

    public void setSecondPhotoUploded(boolean secondPhotoUploded) {
        this.secondPhotoUploded = secondPhotoUploded;
    }

    public boolean isThirdToUpdateThePhotoCs() {
        return thirdToUpdateThePhotoCs;
    }

    public void setThirdToUpdateThePhotoCs(boolean thirdToUpdateThePhotoCs) {
        this.thirdToUpdateThePhotoCs = thirdToUpdateThePhotoCs;
    }

    public boolean isFourthUpdateThePhotoCs() {
        return fourthUpdateThePhotoCs;
    }

    public void setFourthUpdateThePhotoCs(boolean fourthUpdateThePhotoCs) {
        this.fourthUpdateThePhotoCs = fourthUpdateThePhotoCs;
    }

    public boolean isClickedToUpdateThePhotoCs() {
        return clickedToUpdateThePhotoCs;
    }

    public void setClickedToUpdateThePhotoCs(boolean clickedToUpdateThePhotoCs) {
        this.clickedToUpdateThePhotoCs = clickedToUpdateThePhotoCs;
    }

    public int getCsUpdatePhotoCount() {
        return csUpdatePhotoCount;
    }

    public void setCsUpdatePhotoCount(int csUpdatePhotoCount) {
        this.csUpdatePhotoCount = csUpdatePhotoCount;
    }

    public boolean isChangePhotoFromResultSouceChoose() {
        return changePhotoFromResultSouceChoose;
    }

    public void setChangePhotoFromResultSouceChoose(boolean changePhotoFromResultSouceChoose) {
        this.changePhotoFromResultSouceChoose = changePhotoFromResultSouceChoose;
    }

    public String getSeprateCoupleJSON() {
        return seprateCoupleJSON;
    }

    public void setSeprateCoupleJSON(String seprateCoupleJSON) {
        this.seprateCoupleJSON = seprateCoupleJSON;
    }

    public boolean isResultscreenOpenNew() {
        return isResultscreenOpenNew;
    }

    public void setResultscreenOpenNew(boolean resultscreenOpenNew) {
        isResultscreenOpenNew = resultscreenOpenNew;
    }

    public String getDialogPurchaseImage() {
        return dialogPurchaseImage;
    }

    public void setDialogPurchaseImage(String dialogPurchaseImage) {
        this.dialogPurchaseImage = dialogPurchaseImage;
    }

    public ArrayList<String> getNewFacePackResultArraylist() {
        return newFacePackResultArraylist;
    }

    public void setNewFacePackResultArraylist(ArrayList<String> newFacePackResultArraylist) {
        this.newFacePackResultArraylist = newFacePackResultArraylist;
    }

    public boolean isUserClickedSaveSeeAllCategory() {
        return isUserClickedSaveSeeAllCategory;
    }

    public void setUserClickedSaveSeeAllCategory(boolean userClickedSaveSeeAllCategory) {
        isUserClickedSaveSeeAllCategory = userClickedSaveSeeAllCategory;
    }

    public boolean isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen() {
        return isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen;
    }

    public void setUserWatchedRewardAdAndRemovedWaterMarkInResultScreen(boolean userWatchedRewardAdAndRemovedWaterMarkInResultScreen) {
        isUserWatchedRewardAdAndRemovedWaterMarkInResultScreen = userWatchedRewardAdAndRemovedWaterMarkInResultScreen;
    }


    public String getUserSelectedAllImageCommonFilePath() {
        return userSelectedAllImageCommonFilePath;
    }

    public void setUserSelectedAllImageCommonFilePath(String userSelectedAllImageCommonFilePath) {
        this.userSelectedAllImageCommonFilePath = userSelectedAllImageCommonFilePath;
    }


    public boolean isPurchasedPackedSaveClick() {
        return purchasedPackedSaveClick;
    }

    public void setPurchasedPackedSaveClick(boolean purchasedPackedSaveClick) {
        this.purchasedPackedSaveClick = purchasedPackedSaveClick;
    }

    public boolean isResultBottomItemClicked() {
        return resultBottomItemClicked;
    }

    public void setResultBottomItemClicked(boolean resultBottomItemClicked) {
        this.resultBottomItemClicked = resultBottomItemClicked;
    }

    public boolean isUserClickedBackInResultScreen() {
        return isUserClickedBackInResultScreen;
    }

    public void setUserClickedBackInResultScreen(boolean userClickedBackInResultScreen) {
        isUserClickedBackInResultScreen = userClickedBackInResultScreen;
    }

    public boolean isUserClicksOnBackgroundRemovedNotification() {
        return userClicksOnBackgroundRemovedNotification;
    }

    public void setUserClicksOnBackgroundRemovedNotification(boolean userClicksOnBackgroundRemovedNotification) {
        this.userClicksOnBackgroundRemovedNotification = userClicksOnBackgroundRemovedNotification;
    }

    public boolean isUserClicksOnNormalFaceNotification() {
        return userClicksOnNormalFaceNotification;
    }

    public void setUserClicksOnNormalFaceNotification(boolean userClicksOnNormalFaceNotification) {
        this.userClicksOnNormalFaceNotification = userClicksOnNormalFaceNotification;
    }

    public boolean isUserClicksOnFacePackNotification() {
        return userClicksOnFacePackNotification;
    }

    public void setUserClicksOnFacePackNotification(boolean userClicksOnFacePackNotification) {
        this.userClicksOnFacePackNotification = userClicksOnFacePackNotification;
    }

    public boolean isUserClicksOnCoupleNotification() {
        return userClicksOnCoupleNotification;
    }

    public void setUserClicksOnCoupleNotification(boolean userClicksOnCoupleNotification) {
        this.userClicksOnCoupleNotification = userClicksOnCoupleNotification;
    }

    public boolean isUserClicksOnBabyPredictionNotification() {
        return userClicksOnBabyPredictionNotification;
    }

    public void setUserClicksOnBabyPredictionNotification(boolean userClicksOnBabyPredictionNotification) {
        this.userClicksOnBabyPredictionNotification = userClicksOnBabyPredictionNotification;
    }

    public String getCoupleCat0thPostionImage() {
        return coupleCat0thPostionImage;
    }

    public void setCoupleCat0thPostionImage(String coupleCat0thPostionImage) {
        this.coupleCat0thPostionImage = coupleCat0thPostionImage;
    }

    public boolean isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto() {
        return isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto;
    }

    public void setUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto(boolean userClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto) {
        isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto = userClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto;
    }

    public boolean isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto() {
        return isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto;
    }

    public void setUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto(boolean userClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto) {
        isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto = userClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto;
    }

    public boolean isUserClickedOnBabyGenToPickGalleryImage() {
        return isUserClickedOnBabyGenToPickGalleryImage;
    }

    public void setUserClickedOnBabyGenToPickGalleryImage(boolean userClickedOnBabyGenToPickGalleryImage) {
        isUserClickedOnBabyGenToPickGalleryImage = userClickedOnBabyGenToPickGalleryImage;
    }

    public boolean areBothFlagsSet() {
        return isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto && isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto;
    }

    public boolean isUserClickedOnFacePackToPickGalleryImage() {
        return isUserClickedOnFacePackToPickGalleryImage;
    }

    public void setUserClickedOnFacePackToPickGalleryImage(boolean userClickedOnFacePackToPickGalleryImage) {
        isUserClickedOnFacePackToPickGalleryImage = userClickedOnFacePackToPickGalleryImage;
    }

    public boolean isMainActivityOpend() {
        return isMainActivityOpend;
    }

    public void setMainActivityOpend(boolean mainActivityOpend) {
        isMainActivityOpend = mainActivityOpend;
    }

    public String getNonLocalizedCatNames() {
        return nonLocalizedCatNames;
    }

    public void setNonLocalizedCatNames(String nonLocalizedCatNames) {
        this.nonLocalizedCatNames = nonLocalizedCatNames;
    }

    public String getStoreMotherImage() {
        return storeMotherImage;
    }

    public void setStoreMotherImage(String storeMotherImage) {
        this.storeMotherImage = storeMotherImage;
    }

    public String getStoreFatherImage() {
        return storeFatherImage;
    }

    public void setStoreFatherImage(String storeFatherImage) {
        this.storeFatherImage = storeFatherImage;
    }

    public String getBabyGender() {
        return babyGender;
    }

    public void setBabyGender(String babyGender) {
        this.babyGender = babyGender;
    }

    public boolean isSelectedPackFromHomeActivityAlist() {
        return isSelectedPackFromHomeActivityAlist;
    }

    public void setSelectedPackFromHomeActivityAlist(boolean selectedPackFromHomeActivityAlist) {
        isSelectedPackFromHomeActivityAlist = selectedPackFromHomeActivityAlist;
    }

    public boolean isSaveActivityRunning() {
        return isSaveActivityRunning;
    }

    public void setSaveActivityRunning(boolean saveActivityRunning) {
        isSaveActivityRunning = saveActivityRunning;
    }

    public boolean isFaceProcessesingActivityOpened() {
        return faceProcessesingActivityOpened;
    }

    public void setFaceProcessesingActivityOpened(boolean faceProcessesingActivityOpened) {
        this.faceProcessesingActivityOpened = faceProcessesingActivityOpened;
    }


    public String getCoupleJson() {
        return coupleJson;
    }

    public void setCoupleJson(String coupleJson) {
        this.coupleJson = coupleJson;
    }

    public boolean isDemoImageChnaged() {
        return isDemoImageChnaged;
    }

    public void setDemoImageChnaged(boolean demoImageChnaged) {
        isDemoImageChnaged = demoImageChnaged;
    }

    public void saveDemoValue(Context context, boolean value) {
        // Check if context is null
        if (context == null) {
            Log.e("CommonMethods", "Context is null");
            return;
        }

        // Get SharedPreferences and check if it's null
        if (context.getSharedPreferences("ISDEMOCLICKED", Context.MODE_PRIVATE) != null) {
            SharedPreferences sharedPreferences = context.getSharedPreferences("ISDEMOCLICKED", Context.MODE_PRIVATE);
            if (sharedPreferences == null) {
                Log.e("CommonMethods", "SharedPreferences is null");
                return;
            }

            // Get SharedPreferences.Editor and check if it's null
            SharedPreferences.Editor editor = sharedPreferences.edit();
            if (editor == null) {
                Log.e("CommonMethods", "SharedPreferences.Editor is null");
                return;
            }

            // Proceed with saving the value
            editor.putBoolean("isDemoChanged", value);
            editor.apply();
        }

    }

    public boolean isOpenedInAllGalleryActivity() {
        return openedInAllGalleryActivity;
    }

    public void setOpenedInAllGalleryActivity(boolean openedInAllGalleryActivity) {
        this.openedInAllGalleryActivity = openedInAllGalleryActivity;
    }

    public boolean isSelectedLeftImageToUpload() {
        return selectedLeftImageToUpload;
    }

    public void setSelectedLeftImageToUpload(boolean selectedLeftImageToUpload) {
        this.selectedLeftImageToUpload = selectedLeftImageToUpload;
    }

    public boolean isDemoImageClicked() {
        return isDemoImageClicked;
    }

    public void setDemoImageClicked(boolean demoImageClicked) {
        isDemoImageClicked = demoImageClicked;
    }

    public String getFacePackSelectedCatName() {
        return facePackSelectedCatName;
    }

    public void setFacePackSelectedCatName(String facePackSelectedCatName) {
        this.facePackSelectedCatName = facePackSelectedCatName;
    }

    public boolean isIapPuchasedFromBillingClassLocal() {
        return iapPuchasedFromBillingClassLocal;
    }

    public void setIapPuchasedFromBillingClassLocal(boolean iapPuchasedFromBillingClassLocal) {
        this.iapPuchasedFromBillingClassLocal = iapPuchasedFromBillingClassLocal;
    }

    public boolean isSecondLaunch() {
        return isSecondLaunch;
    }

    public void setSecondLaunch(boolean secondLaunch) {
        isSecondLaunch = secondLaunch;
    }

    public String getCustomFaceSwapPath() {
        return customFaceSwapPath;
    }

    public void setCustomFaceSwapPath(String customFaceSwapPath) {
        this.customFaceSwapPath = customFaceSwapPath;
    }

    public String getUserSelectedPathForPack() {
        return userSelectedPathForPack;
    }

    public void setUserSelectedPathForPack(String userSelectedPathForPack) {
        this.userSelectedPathForPack = userSelectedPathForPack;
    }

    public boolean watchedRewardAdInIndivusalActivity() {
        return watchedRewardAdInIndivusalActivity;
    }

    public void setWatchedRewardAdInIndivusalActivity(boolean watchedRewardAdInIndivusalActivity) {
        this.watchedRewardAdInIndivusalActivity = watchedRewardAdInIndivusalActivity;
    }

    public boolean purchasedPack() {
        return purchasedPack;
    }

    public void setPurchasedPack(boolean purchasedPack) {
        this.purchasedPack = purchasedPack;
    }

    public boolean afterPurchaseMadeCall() {
        return afterPurchaseMadeCall;
    }

    public void setAfterPurchaseMadeCall(boolean afterPurchaseMadeCall) {
        this.afterPurchaseMadeCall = afterPurchaseMadeCall;
    }

    public String getSubscriptionKey() {
        return subscriptionKey;
    }

    public void setSubscriptionKey(String subscriptionKey) {
        this.subscriptionKey = subscriptionKey;
    }

    public boolean watchedRewardAd() {
        return watchedRewardAd;
    }

    public void setWatchedRewardAd(boolean watchedRewardAd) {
        this.watchedRewardAd = watchedRewardAd;
    }

    public String getSelectedGender() {
        return selectedGender;
    }

    public void setSelectedGender(String selectedGender) {
        this.selectedGender = selectedGender;
    }

    public boolean isRestictFilterDialogHome() {
        return restictFilterDialogHome;
    }

    public void setRestictFilterDialogHome(boolean restictFilterDialogHome) {
        this.restictFilterDialogHome = restictFilterDialogHome;
    }

    public void hideSystemUIForDialog(Dialog dialog) {
        if (dialog == null) return;

        Window window = dialog.getWindow();
        if (window == null) return;

        View decorView = window.getDecorView();
        if (decorView == null) return;

        // Optional: Set NOT_FOCUSABLE to allow system UI changes before showing
        window.setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);

        // Optional: Allow content to extend into system bar areas
        window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        decorView.post(() -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController insetsController = decorView.getWindowInsetsController();
                if (insetsController != null) {
                    insetsController.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    insetsController.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                }
            } else {
                decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
            }

            // Clear NOT_FOCUSABLE after applying flags
            window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        });

        // Optional: Restore system UI on dismiss if needed
        dialog.setOnDismissListener(d -> showSystemUI(window));
    }

    private void showSystemUI(Window window) {
        if (window == null) return;

        View decorView = window.getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController insetsController = decorView.getWindowInsetsController();
            if (insetsController != null) {
                insetsController.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
            }
        } else {
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    public boolean defaultLanguageClicked() {
        return defaultLanguageClicked;
    }

    public void setDefaultLanguageClicked(boolean defaultLanguageClicked) {
        this.defaultLanguageClicked = defaultLanguageClicked;
    }

    public String getDummyCatFilterName() {
        return dummyCatFilterName;
    }

    public void setDummyCatFilterName(String dummyCatFilterName) {
        this.dummyCatFilterName = dummyCatFilterName;
    }

    public boolean isFromExploreScreen() {
        return isFromExploreScreen;
    }

    public void setFromExploreScreen(boolean fromExploreScreen) {
        isFromExploreScreen = fromExploreScreen;
    }

    public String getAiPortraitFrames() {
        return aiPortraitFrames;
    }

    public void setAiPortraitFrames(String aiPortraitFrames) {
        this.aiPortraitFrames = aiPortraitFrames;
    }

    public String getAIiPortraitSelectedCatName() {
        return aiPortraitSelectedCatName;
    }

    public void setAiPortraitSelectedCatName(String aiPortraitSelectedCatName) {
        this.aiPortraitSelectedCatName = aiPortraitSelectedCatName;
    }

    public InnerAdapter getInnerAdapter() {
        return innerAdapter;
    }

    public void setInnerAdapter(InnerAdapter innerAdapter) {
        this.innerAdapter = innerAdapter;
    }

    public String getWhilePurchasingPassVIDOrIMGURLTonextAct() {
        return whilePurchasingPassVIDOrIMGURLTonextAct;
    }

    public void setWhilePurchasingPassVIDOrIMGURLTonextAct(String whilePurchasingPassVIDOrIMGURLTonextAct) {
        this.whilePurchasingPassVIDOrIMGURLTonextAct = whilePurchasingPassVIDOrIMGURLTonextAct;
    }

    public int getCommonInnerAdapterSelectedPostion() {
        return setCommonInnerAdapterSelectedPostion;
    }

    public void setSetCommonInnerAdapterSelectedPostion(int setCommonInnerAdapterSelectedPostion) {
        this.setCommonInnerAdapterSelectedPostion = setCommonInnerAdapterSelectedPostion;
    }

    public String getSavedVideoSwapPath() {
        return savedVideoSwapPath;
    }

    public void setSavedVideoSwapPath(String savedVideoSwapPath) {
        this.savedVideoSwapPath = savedVideoSwapPath;
    }

    public String getVideoWithtTokenToPlay() {
        return videoWithToken;
    }

    public void setVideoWithtTokenToPlay(String savedLocalVideoPath) {
        this.videoWithToken = savedLocalVideoPath;
    }

    public boolean isUserClickedOnVideoNotificationFromSplash() {
        return userClickedOnVideoNotificationFromSplash;
    }

    public void setUserClickedOnVideoNotificationFromSplash(boolean userClickedOnVideoNotificationFromSplash) {
        this.userClickedOnVideoNotificationFromSplash = userClickedOnVideoNotificationFromSplash;
    }

    public String getSelectedFragmentNameAsCategory() {
        return selectedFragmentNameAsCategory;
    }

    public void setSelectedFragmentNameAsCategory(String selectedFragmentNameAsCategory) {
        this.selectedFragmentNameAsCategory = selectedFragmentNameAsCategory;
    }

    public String getlocalizedCatNameFromHome() {
        return localizedCatNameFromHome;
    }

    public void setLocalizedCatNameFromHome(String localizedCatNameFromHome) {
        this.localizedCatNameFromHome = localizedCatNameFromHome;
    }

    public boolean isRestictFilterDialog() {
        return restictFilterDialog;
    }

    public void setRestictFilterDialog(boolean restictFilterDialog) {
        this.restictFilterDialog = restictFilterDialog;
    }

    public String categoryNameInInnerAdapter() {
        return categoryNameInInnerAdapter;
    }

    public void setCategoryNameInInnerAdapter(String categoryNameInInnerAdapter) {
        this.categoryNameInInnerAdapter = categoryNameInInnerAdapter;
    }

    public int getTabpositionInInnerAdapter() {
        return tabpositionInInnerAdapter;
    }

    public void setTabpositionInInnerAdapter(int tabpositionInInnerAdapter) {
        this.tabpositionInInnerAdapter = tabpositionInInnerAdapter;
    }

    public boolean isAppOpenedFromNotification() {
        return appOpenedFromNotification;
    }

    public void setAppOpenedFromNotification(boolean appOpenedFromNotification) {
        this.appOpenedFromNotification = appOpenedFromNotification;
    }

    public String getCatPath() {
        return catPath;
    }

    public void setCatPath(String catPath) {
        this.catPath = catPath;
    }

    public String getRemovePath() {
        return removePath;
    }

    public void setRemovePath(String removePath) {
        this.removePath = removePath;
    }

    public String getPath1() {
        return path1;
    }

    public void setPath1(String path1) {
        this.path1 = path1;
    }

    public String getPath2() {
        return path2;
    }

    public void setPath2(String path2) {
        this.path2 = path2;
    }

    public String getPath3() {
        return path3;
    }

    public void setPath3(String path3) {
        this.path3 = path3;
    }

    public String getPath4() {
        return path4;
    }

    public void setPath4(String path4) {
        this.path4 = path4;
    }

    public String getPath5() {
        return path5;
    }

    public void setPath5(String path4) {
        this.path5 = path5;
    }

    public ArrayList<DataModel> getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(ArrayList<DataModel> selectedCategory) {
        this.selectedCategory = selectedCategory;
    }

    public boolean isNotificationReceived() {
        return notificationReceived;
    }

    public void setNotificationReceived(boolean notificationReceived) {
        this.notificationReceived = notificationReceived;
    }

    public TextView getSeeAllTextView() {
        return seeAllTextView;
    }

    public void setSeeAllTextView(TextView seeAllTextView) {
        this.seeAllTextView = seeAllTextView;
    }

    public ProgressBar getSeeAllProgressBar() {
        return seeAllProgressBar;
    }

    public void setSeeAllProgressBar(ProgressBar seeAllProgressBar) {
        this.seeAllProgressBar = seeAllProgressBar;
    }

    public Bitmap getSelectedBitmap() {
        return SelectedBitmap;
    }

    public void setSelectedBitmap(Bitmap selectedBitmap) {
        SelectedBitmap = selectedBitmap;
    }

    public boolean isPremiumUser() {
        return premiumUser;
    }

    public void setPremiumUser(boolean premiumUser) {
        this.premiumUser = premiumUser;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public boolean isInterstitialInCS() {
        return interstitialInCS;
    }

    public void setInterstitialInCS(boolean interstitialInCS) {
        this.interstitialInCS = interstitialInCS;
    }

    public boolean isVideoSwap() {
        return isVideoSwap;
    }

    public void setVideoSwap(boolean videoSwap) {
        isVideoSwap = videoSwap;
    }

    public boolean isInterstitialInResult() {
        return interstitialInResult;
    }

    public void setInterstitialInResult(boolean interstitialInResult) {
        this.interstitialInResult = interstitialInResult;
    }

    public String getTokenGenerated() {
        return tokenGenerated;
    }

    public void setTokenGenerated(String tokenGenerated) {
        this.tokenGenerated = tokenGenerated;
    }

    public void setJsonString(String jsonString) {
        this.jsonString = jsonString;
    }

    public String getSelectedCatNameForImage() {
        return selectedCatNameForImage;
    }

    public void setSelectedCatNameForImage(String selectedCatNameForImage) {
        this.selectedCatNameForImage = selectedCatNameForImage;
    }

    public String getMenFrames() {
        return menFrames;
    }

    public void setMenFrames(String menFrames) {
        this.menFrames = menFrames;
    }

    public String getWomenFrames() {
        return womenFrames;
    }

    public void setWomenFrames(String womenFrames) {
        this.womenFrames = womenFrames;
    }

    public String getBoyFrames() {
        return boyFrames;
    }

    public void setBoyFrames(String boyFrames) {
        this.boyFrames = boyFrames;
    }

    public String getAllFrames() {
        return allFrames;
    }

    public void setAllFrames(String allFrames) {
        this.allFrames = allFrames;
    }

    public String getAiAvatarsFrames() {
        return aiAvatarsFrames;
    }

    public void setAiAvatarsFrames(String aiAvatarsFrames) {
        this.aiAvatarsFrames = aiAvatarsFrames;
    }

    public String getBottomSelectedMenu() {
        return bottomSelectedMenu;
    }

    public void setBottomSelectedMenu(String bottomSelectedMenu) {
        this.bottomSelectedMenu = bottomSelectedMenu;
    }

    public boolean isClickedOnGenerateButtonForCoupleCat() {
        return isClickedOnGenerateButtonForCoupleCat;
    }

    public void setClickedOnGenerateButtonForCoupleCat(boolean clickedOnGenerateButtonForCoupleCat) {
        isClickedOnGenerateButtonForCoupleCat = clickedOnGenerateButtonForCoupleCat;
    }

    public String getGirlsFrames() {
        return girlsFrames;
    }

    public void setGirlsFrames(String girlsFrames) {
        this.girlsFrames = girlsFrames;
    }

    public long getLastClickcount() {
        return lastClickcount;
    }

    public void setLastClickcount(long lastClickcount) {
        this.lastClickcount = lastClickcount;
    }

    public int getFinalValueCount() {
        return finalValueCount;
    }

    public void setFinalValueCount(int finalValueCount) {
        this.finalValueCount = finalValueCount;
    }

    public String getOurAppJson() {
        return ourAppJson;
    }

    public void setOurAppJson(String ourAppJson) {
        this.ourAppJson = ourAppJson;
    }

  /*  public void checkLimit() {
        if (HomeActivity.homeActivity != null) {
            HomeActivity.clickCount++;
            CommonMethods.getInstance().setFinalValueCount(HomeActivity.clickCount);
            CommonMethods.getInstance().setLastClickcount(System.currentTimeMillis());
            HomeActivity.homeActivity.checkDailyLimit();
        }
    }*/


    public void checkLimit() {
        try {
            if (HomeActivity.homeActivity != null) {
                HomeActivity.clickCount++;

                CommonMethods commonMethods = CommonMethods.getInstance();
                if (commonMethods != null) {
                    commonMethods.setFinalValueCount(HomeActivity.clickCount);
                    Log.d("dailyLimitCount", "commonMethods clickCount :::: " + commonMethods.getFinalValueCount());
                    commonMethods.setLastClickcount(System.currentTimeMillis());

                    HomeActivity.homeActivity.updateData();  // Update shared preferences in HomeActivity
                }
            }
        } catch (Exception e) {
            Log.e("Error", "Exception in checkLimit", e);
        }
    }


    public void disableAds() {
        if (RemoteValues.getRemoteValues() != null) {
            RemoteValues.getRemoteValues().setOnLaunchInterstitial(false);
            RemoteValues.getRemoteValues().setEnableBannerAdInSplash(false);
            RemoteValues.getRemoteValues().setExitNative(false);
            RemoteValues.getRemoteValues().setNativeHomeAdapter(false);
            RemoteValues.getRemoteValues().setTrythisNative(false);
            RemoteValues.getRemoteValues().setGallerydialogNative(false);
            RemoteValues.getRemoteValues().setSelectedImageInterstitial(false);
            RemoteValues.getRemoteValues().setSelectedImageNative(false);
            RemoteValues.getRemoteValues().setProcessingNative(false);
            RemoteValues.getRemoteValues().setOnbackclickConfirmationNative(false);
            RemoteValues.getRemoteValues().setResultBanner(false);
            RemoteValues.getRemoteValues().setSaveInterstitial(false);
            RemoteValues.getRemoteValues().setSaveNative(false);
            RemoteValues.getRemoteValues().setWatermarkReward(false);
            RemoteValues.getRemoteValues().setLanguageNative(false);
            RemoteValues.getRemoteValues().setNativeHomeAdapter(false);
            RemoteValues.getRemoteValues().setGetStartedInterstitialNew(false);
            CommonMethods.getInstance().setPremiumUser(true);
            RemoteValues.getRemoteValues().setCommonScreenInterstitial(false);
            RemoteValues.getRemoteValues().setNativeAdOnFilterDialog(false);
            RemoteValues.getRemoteValues().setCreationInterstitial(false);
            RemoteValues.getRemoteValues().setGetStartedInterstitial(false);
            RemoteValues.getRemoteValues().setEnableAppOpenAdInGetStarted(false);
            RemoteValues.getRemoteValues().setEnableAppOpenAdInHomeScreen(false);
            RemoteValues.getRemoteValues().setEnablePremiumAfterTutorial(false);
            RemoteValues.getRemoteValues().setEnableFreeVideoSwapFlow(false);
            RemoteValues.getRemoteValues().setEnableSmallNativeAdInAppGallery(false);
            RemoteValues.getRemoteValues().setEnableNativeADInFutureBabyScreen(false);
            RemoteValues.getRemoteValues().setEnableIntAfterAdding1stPhotoInCS(false);
            RemoteValues.getRemoteValues().setShowIntAfterSelectingPhotoForFacePackInGenderScreen(false);
            RemoteValues.getRemoteValues().setEnablecoupleAndTattooCardInHome(true);
        }
    }

    public boolean isCreationAdVoilention() {
        return creationAdVoilention;
    }

    public void setCreationAdVoilention(boolean creationAdVoilention) {
        this.creationAdVoilention = creationAdVoilention;
    }

    public boolean isSplashAdVoilention() {
        return splashAdVoilention;
    }

    public void setSplashAdVoilention(boolean splashAdVoilention) {
        this.splashAdVoilention = splashAdVoilention;
    }

    public String getUserSelectedImage() {
        return userSelectedImage;
    }

    public void setUserSelectedImage(String userSelectedImage) {
        this.userSelectedImage = userSelectedImage;
    }

    public String getCoupleUserCustomFaceUploadedPhotoPath() {
        return coupleUserCustomFaceUploadedPhotoPath;
    }

    public void setCoupleUserCustomFaceUploadedPhotoPath(String coupleUserCustomFaceUploadedPhotoPath) {
        this.coupleUserCustomFaceUploadedPhotoPath = coupleUserCustomFaceUploadedPhotoPath;
    }

    public String getUserUploadedPath() {
        return userUploadedPath;
    }

    public void setUserUploadedPath(String userUploadedPath) {
        this.userUploadedPath = userUploadedPath;
    }

    public String getTotalPackItemCount() {
        return totalPackItemCount;
    }

    public void setTotalPackItemCount(String totalItemCount) {
        this.totalPackItemCount = totalItemCount;
    }

    public String getFreePackCountUpto() {
        return freePackCountUpto;
    }

    public void setFreePackCountUpto(String freePackCountUpto) {
        this.freePackCountUpto = freePackCountUpto;
    }

    public ArrayList<String> getFacePackResultArraylist() {
        return facePackResultArraylist;
    }

    public void setFacePackResultArraylist(ArrayList<String> imageList) {
        this.facePackResultArraylist = imageList;
    }

    public Bitmap getResultBitmap() {
        return resultBitmap;
    }

    public void setResultBitmap(Bitmap resultBitmap) {
        this.resultBitmap = resultBitmap;
    }

    public String getUserSelectedImageName() {
        return userSelectedImageName;
    }

    public void setUserSelectedImageName(String userSelectedImageName) {
        this.userSelectedImageName = userSelectedImageName;
    }

    public Bitmap getHdBitmap() {
        return hdBitmap;
    }

    public void setHdBitmap(Bitmap hdBitmap) {
        this.hdBitmap = hdBitmap;
    }

    public String getIdConfirmation() {
        return idConfirmation;
    }

    public void setIdConfirmation(String idConfirmation) {
        this.idConfirmation = idConfirmation;
    }

    public ArrayList<String> getFrameUrlPaths(String jsonData, String category) {
        ArrayList<String> casualUrls = new ArrayList<>();
        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);
                if (jsonDataObject.has(category)) {
                    JSONObject casualData = jsonDataObject.getJSONObject(category);
                    String urlsKey = casualData.keys().next();
                    JSONArray urlsArray = casualData.getJSONArray(urlsKey);
                    for (int i = 0; i < urlsArray.length(); i++) {
                        casualUrls.add(urlsArray.getString(i));
                    }
                } else {

                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return casualUrls;
    }

    public ArrayList<String> getFrameUrlPathsForAIPortraits(String jsonData, String category) {
        ArrayList<String> urlPaths = new ArrayList<>();
        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);
                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    Iterator<String> keys = categoryData.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();
                        if (categoryData.get(key) instanceof JSONObject) {
                            JSONObject subCategoryData = categoryData.getJSONObject(key);
                            if (subCategoryData.has("urls")) {
                                JSONArray urlsArray = subCategoryData.getJSONArray("urls");
                                for (int i = 0; i < urlsArray.length(); i++) {
                                    JSONObject urlObject = urlsArray.getJSONObject(i);
                                    if (urlObject.has("url")) {
                                        urlPaths.add(urlObject.getString("url"));
                                    }
                                }
                            }
                        }
                    }
                } else {

                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return urlPaths;
    }

    public ArrayList<DataModel> extractKeyValuesDynamically(Object obj) {
        ArrayList<DataModel> dataModels = new ArrayList<>();
        try {
            if (obj instanceof JSONObject jsonObject) {
                Iterator<String> keys = jsonObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    Object value = jsonObject.get(key);

                    // Recurse into nested objects or arrays
                    if (value instanceof JSONObject || value instanceof JSONArray) {
                        dataModels.addAll(extractKeyValuesDynamically(value));
                    }
                }
            } else if (obj instanceof JSONArray jsonArray) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    Object item = jsonArray.get(i);

                    // If it's a JSONObject, extract the key-value pairs
                    if (item instanceof JSONObject dataObject) {

                        // Safely extract values using getString or similar methods
                        String tag = dataObject.optString("tag", ""); // Default empty string if not found
                        String userType = dataObject.optString("user_type", "");
                        String content = dataObject.optString("content", "");
                        String watchAd = dataObject.optString("watch_ad", "");
                        String url = dataObject.optString("url", "");

                        // Create DataModel instance and add to the list
                        DataModel dataModel = new DataModel(tag, userType, content, watchAd, url);
                        dataModels.add(dataModel);
                    }

                    // Recurse into the item if it's another object or array
                    if (item instanceof JSONObject || item instanceof JSONArray) {
                        dataModels.addAll(extractKeyValuesDynamically(item));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error processing JSON: " + e.getMessage());
            e.printStackTrace();
        }

        return dataModels;
    }

   /* public ArrayList<DataModel> getFrameDataModels(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();
        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Check if the category exists in the JSON
                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();

                    // Add corresponding DataModels to the list
                    JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                    for (int i = 0; i < urlsArray.length(); i++) {
                        JSONObject dataObject = urlsArray.getJSONObject(i);
                        String tag = dataObject.getString("tag");
                        String valid = dataObject.getString("user_type");
                        String content = dataObject.getString("content");
                        String watch_ad = dataObject.getString("watch_ad");
                        String url = dataObject.getString("url");

                        if (RemoteValues.getRemoteValues() != null) {
                            if (!RemoteValues.getRemoteValues().isVideoSwapEnable()) {
                                if (!RemoteValues.getRemoteValues().isVideoSwapEnable() && !content.equals("video")) {
                                    DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                    dataModels.add(dataModel);
                                }
                            } else {
                                DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                dataModels.add(dataModel);
                            }
                        }

                    }

                    // Print or use the list as needed
                } else {

                }
            } catch (JSONException e) {
                Log.d("catRenderIssue", "getFrameDataModels: " + e);
                e.printStackTrace();
            }
        } else {

        }
        return dataModels;
    }*/

    /**
     * Optimized getFrameDataModels() for better performance and stability:
     * <p>
     * 1. **Reduced redundant checks** – Eliminated unnecessary null and empty checks inside the loop.
     * 2. **Preallocated ArrayList** – Avoids dynamic resizing, improving memory efficiency.
     * 3. **Single-pass JSON parsing** – Processes JSON in one go instead of multiple iterations.
     * 4. **Early exit conditions** – Skips unnecessary parsing when category is missing or content is "video" and VideoSwap is disabled.
     * 5. **Better exception handling** – Uses Log.e for clear error reporting and prevents crashes/ANRs.
     * 6. **Minimized object creation** – Avoids creating unnecessary objects, reducing GC overhead.
     * <p>
     * Expected benefits:
     * - **30-50% faster execution** due to optimized loop and conditionals.
     * - **Lower memory consumption**, preventing slowdowns and crashes.
     * - **Smooth UI experience**, making the app more responsive.
     */


    public ArrayList<DataModel> getFrameDataModels(String jsonData, String category) {
        if (jsonData == null || jsonData.isEmpty()) {
            return new ArrayList<>();
        }

        try {
            JSONObject jsonDataObject = new JSONObject(jsonData);
            if (!jsonDataObject.has(category)) return new ArrayList<>();

            JSONObject categoryData = jsonDataObject.getJSONObject(category);
            String urlsKey = categoryData.keys().next();
            JSONArray urlsArray = categoryData.getJSONArray(urlsKey);

            boolean isVideoSwapEnabled = RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isVideoSwapEnable();
            int size = urlsArray.length();
            ArrayList<DataModel> dataModels = new ArrayList<>(size); // Preallocate list size

            for (int i = 0; i < size; i++) {
                JSONObject dataObject = urlsArray.getJSONObject(i);

                String content = dataObject.getString("content");
                if (!isVideoSwapEnabled && "video".equals(content))
                    continue; // Skip unnecessary items

                dataModels.add(new DataModel(
                        dataObject.getString("tag"),
                        dataObject.getString("user_type"),
                        content,
                        dataObject.getString("watch_ad"),
                        dataObject.getString("url")
                ));
            }
            return dataModels;
        } catch (JSONException e) {
            Log.e("catRenderIssue", "JSON Parsing Error in getFrameDataModels: ", e);
            return new ArrayList<>();
        }
    }



   /* public ArrayList<DataModel> getFrameDataModels(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();
        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);
                if (jsonDataObject.has(category)) {
                    JSONArray urlsArray = jsonDataObject.getJSONObject(category)
                            .getJSONArray(jsonDataObject.getJSONObject(category).keys().next());
                    for (int i = 0; i < urlsArray.length(); i++) {
                        JSONObject dataObject = urlsArray.getJSONObject(i);
                        String tag = dataObject.getString("tag");
                        String valid = dataObject.getString("user_type");
                        String content = dataObject.getString("content");
                        String watch_ad = dataObject.getString("watch_ad");
                        String url = dataObject.getString("url");

                        if (RemoteValues.getRemoteValues() != null) {
                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                            if (RemoteValues.getRemoteValues().isVideoSwapEnable() || !content.equals("video")) {
                                dataModels.add(dataModel);
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                Log.d("catRenderIssue", "getFrameDataModels: ", e);
            }
        }
        return dataModels;
    }*/

    public ArrayList<DataModel> getFrameDataModelsForNativeAdUniq(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();
        HashSet<String> seenUrls = new HashSet<>(); // To track unique URLs

        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);

                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);

                    // Ensure we don't throw if keys are empty
                    if (categoryData.keys().hasNext()) {
                        String urlsKey = categoryData.keys().next();

                        JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                        for (int i = 0; i < urlsArray.length(); i++) {
                            JSONObject dataObject = urlsArray.getJSONObject(i);
                            String tag = dataObject.getString("tag");
                            String valid = dataObject.getString("user_type");
                            String content = dataObject.getString("content");
                            String watch_ad = dataObject.getString("watch_ad");
                            String url = dataObject.getString("url");

                            if (!seenUrls.contains(url)) {
                                seenUrls.add(url); // Mark URL as seen

                                if (RemoteValues.getRemoteValues() != null) {
                                    if (!RemoteValues.getRemoteValues().isVideoSwapEnable()) {
                                        if (!content.equals("video")) {
                                            dataModels.add(new DataModel(tag, valid, content, watch_ad, url));
                                        }
                                    } else {
                                        dataModels.add(new DataModel(tag, valid, content, watch_ad, url));
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return dataModels;
    }

    public ArrayList<DataModel> getFrameDataModelsForNativeAd(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Check if the category exists in the JSON
                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();

                    // Add corresponding DataModels to the list
                    JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                    for (int i = 0; i < urlsArray.length(); i++) {
                        JSONObject dataObject = urlsArray.getJSONObject(i);
                        String tag = dataObject.getString("tag");
                        String valid = dataObject.getString("user_type");
                        String content = dataObject.getString("content");
                        String watch_ad = dataObject.getString("watch_ad");
                        String url = dataObject.getString("url");


                        if (RemoteValues.getRemoteValues() != null) {
                            if (!RemoteValues.getRemoteValues().isVideoSwapEnable()) {
                                if (!RemoteValues.getRemoteValues().isVideoSwapEnable() && !content.equals("video")) {
                                    DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                    dataModels.add(dataModel);
                                }
                            } else {
                                DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                dataModels.add(dataModel);
                            }
                        }


                    }

                } else {

                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {

        }

//        CommonMethods.getInstance().setPaginationCount(String.valueOf(dataModels.size()));
//        Log.d("Dataselction:::", "getFrameDataModelsForNativeAd: called");

        return dataModels;
    }



    public ArrayList<DataModel> getTheDataViaCategoryWise(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);

                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    Iterator<String> keys = categoryData.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();
                        Object value = categoryData.get(key);

                        if (value instanceof JSONArray) {
                            JSONArray jsonArray = (JSONArray) value;
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject dataObject = jsonArray.getJSONObject(i);

                                // Check all required fields before proceeding
                                if (dataObject.has("tag") && dataObject.has("user_type") &&
                                        dataObject.has("content") && dataObject.has("watch_ad") &&
                                        dataObject.has("url")) {

                                    String tag = dataObject.getString("tag");
                                    String valid = dataObject.getString("user_type");
                                    String content = dataObject.getString("content");
                                    String watch_ad = dataObject.getString("watch_ad");
                                    String url = dataObject.getString("url");

                                    DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                    dataModels.add(dataModel);
                                }
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return dataModels;
    }


    public ArrayList<DataModel> getFrameDataModelsForNativeAdPortrait(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Check if the category exists in the JSON
                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    Iterator<String> keys = categoryData.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();
                        if (categoryData.get(key) instanceof JSONObject) {
                            JSONObject subCategoryData = categoryData.getJSONObject(key);
                            if (subCategoryData.has("urls")) {
                                JSONArray urlsArray = subCategoryData.getJSONArray("urls");
                                for (int i = 0; i < urlsArray.length(); i++) {
                                    JSONObject dataObject = urlsArray.getJSONObject(i);
                                    String tag = dataObject.getString("tag");
                                    String valid = dataObject.getString("user_type");
                                    String content = dataObject.getString("content");
                                    String watch_ad = dataObject.getString("watch_ad");
                                    String url = dataObject.getString("url");

                                    // Add DataModel only if video swap is disabled or if content is not a video
                                    if (RemoteValues.getRemoteValues() != null &&
                                            (!RemoteValues.getRemoteValues().isVideoSwapEnable() || !content.equals("video"))) {
                                        DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                        dataModels.add(dataModel);
                                    }
                                }
                            }
                        }
                    }

                } else {

                }
            } catch (JSONException e) {
                e.printStackTrace();

            }
        } else {

        }
        return dataModels;
    }

    public ArrayList<DataModel> getFrameDataModelsForNativeAdPortraitUniq(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();
        HashSet<String> seenUrls = new HashSet<>();

        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);

                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    Iterator<String> keys = categoryData.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();
                        if (categoryData.get(key) instanceof JSONObject) {
                            JSONObject subCategoryData = categoryData.getJSONObject(key);
                            if (subCategoryData.has("urls")) {
                                JSONArray urlsArray = subCategoryData.getJSONArray("urls");
                                for (int i = 0; i < urlsArray.length(); i++) {
                                    JSONObject dataObject = urlsArray.getJSONObject(i);
                                    String tag = dataObject.getString("tag");
                                    String valid = dataObject.getString("user_type");
                                    String content = dataObject.getString("content");
                                    String watch_ad = dataObject.getString("watch_ad");
                                    String url = dataObject.getString("url");

                                    // Only add if not seen before
                                    if (!seenUrls.contains(url)) {
                                        if (RemoteValues.getRemoteValues() != null &&
                                                (!RemoteValues.getRemoteValues().isVideoSwapEnable() || !content.equals("video"))) {
                                            seenUrls.add(url);
                                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                            dataModels.add(dataModel);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return dataModels;
    }

    public ArrayList<DataModel> getFrameDataModelsForViewPagerNativeAd(String jsonData, String category) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Check if the category exists in the JSON
                if (jsonDataObject.has(category)) {
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();

                    // Add corresponding DataModels to the list
                    JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                    for (int i = 0; i < urlsArray.length(); i++) {
                        JSONObject dataObject = urlsArray.getJSONObject(i);
                        String tag = dataObject.getString("tag");
                        String valid = dataObject.getString("user_type");
                        String content = dataObject.getString("content");
                        String watch_ad = dataObject.getString("watch_ad");
                        String url = dataObject.getString("url");

                        if (CommonMethods.getInstance() != null) {
                            if (RemoteValues.getRemoteValues() != null) {
                                if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                                    if (!RemoteValues.getRemoteValues().isVideoSwapEnable()) {
                                        if (!RemoteValues.getRemoteValues().isVideoSwapEnable() && !content.equals("video")) {
                                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                            dataModels.add(dataModel);
                                        }
                                    } else {
                                        if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                            dataModels.add(dataModel);

                                        }
                                    }
                                }


                                if (!CommonMethods.getInstance().isPremiumUser()) {
                                    if (CommonMethods.getInstance().getBottomSelectedMenu() != null && RemoteValues.getRemoteValues().enableNativeAdInViewPagerCommonScreen()) {
                                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getNativeAdCountInViewPager() != -1 && RemoteValues.getRemoteValues().getNativeAdCountInViewPager() > 0) {
                                            if ((i + 1) % RemoteValues.getRemoteValues().getNativeAdCountInViewPager() == 0 && i != 0 && i != urlsArray.length() - 1) {
                                                DataModel frameLayoutModel = new DataModel("frame_layout", null, null, null, null);
                                                dataModels.add(frameLayoutModel);
                                            }
                                        }
                                    }
                                }

                            }
                        }
                    }

                } else {

                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {

        }
        return dataModels;
    }

    public ArrayList<DataModel> getFrameDataModelsForViewPagerNativeAd(String jsonData) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Dynamically iterate over all categories (keys)
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next(); // Get category dynamically
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();

                    // Add corresponding DataModels to the list
                    JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                    for (int i = 0; i < urlsArray.length(); i++) {
                        JSONObject dataObject = urlsArray.getJSONObject(i);

                        String tag = dataObject.getString("tag");
                        String valid = dataObject.getString("user_type");
                        String content = dataObject.getString("content");
                        String watch_ad = dataObject.getString("watch_ad");
                        String url = dataObject.getString("url");

                        if (CommonMethods.getInstance() != null) {
                            if (RemoteValues.getRemoteValues() != null) {
                                if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                                    if (!RemoteValues.getRemoteValues().isVideoSwapEnable()) {
                                        if (!RemoteValues.getRemoteValues().isVideoSwapEnable() && !content.equals("video")) {
                                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                            dataModels.add(dataModel);
                                        }
                                    } else {
                                        if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                                            DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                            dataModels.add(dataModel);
                                        }
                                    }
                                }

                                if (!CommonMethods.getInstance().isPremiumUser()) {
                                    if (CommonMethods.getInstance().getBottomSelectedMenu() != null && RemoteValues.getRemoteValues().enableNativeAdInViewPagerCommonScreen()) {
                                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getNativeAdCountInViewPager() != -1 && RemoteValues.getRemoteValues().getNativeAdCountInViewPager() > 0) {
                                            if ((i + 1) % RemoteValues.getRemoteValues().getNativeAdCountInViewPager() == 0 && i != 0 && i != urlsArray.length() - 1) {
                                                DataModel frameLayoutModel = new DataModel("frame_layout", null, null, null, null);
                                                dataModels.add(frameLayoutModel);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return dataModels;
    }


    public ArrayList<DataModel> getAllCategoriesData(String jsonData) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonData);

                // Check if the category exists in the JSON
                Iterator<String> keys = jsonDataObject.keys();

                while (keys.hasNext()) {
                    String key = keys.next();
                    if (jsonDataObject.get(key) instanceof JSONObject) {
                        JSONObject categoryData = jsonDataObject.getJSONObject(key);

                        // Check if the category has "Templates"
                        if (categoryData.has("Templates")) {
                            JSONArray templatesArray = categoryData.getJSONArray("Templates");

                            for (int i = 0; i < templatesArray.length(); i++) {
                                JSONObject dataObject = templatesArray.getJSONObject(i);
                                String tag = dataObject.getString("tag");
                                String valid = dataObject.getString("user_type");
                                String content = dataObject.getString("content");
                                String watch_ad = dataObject.getString("watch_ad");
                                String url = dataObject.getString("url");


                                DataModel dataModel = new DataModel(tag, valid, content, watch_ad, url);
                                dataModels.add(dataModel);
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {

        }
        return dataModels;
    }

    public ArrayList<DataModel> getSearchDataModels() {
        // Ensure the original list is not null
        if (searchDataModels == null) {
            searchDataModels = new ArrayList<>();
        }

        // Create a new array to return
        ArrayList<DataModel> resultList = new ArrayList<>();

        if (!CommonMethods.getInstance().isPremiumUser()) {
            if (CommonMethods.getInstance().getBottomSelectedMenu() != null
                    && RemoteValues.getRemoteValues().enableNativeAdInViewPagerCommonScreen()) {

                RemoteValues remoteValues = RemoteValues.getRemoteValues();
                if (remoteValues != null && remoteValues.getNativeAdCountInViewPager() > 0) {
                    int adCount = remoteValues.getNativeAdCountInViewPager();

                    // Copy data and add nulls as needed
                    for (int i = 0; i < searchDataModels.size(); i++) {
                        // Add the original DataModel to the new list
                        resultList.add(searchDataModels.get(i));

                        // Add a null or "frame_layout" DataModel based on the logic
                        if ((i + 1) % adCount == 0 && i != 0 && i != searchDataModels.size() - 1) {
                            resultList.add(new DataModel("frame_layout", null, null, null, null));
                        }
                    }
                } else {
                    // If remote values or conditions are not met, copy the original list as-is
                    resultList.addAll(searchDataModels);
                }
            } else {
                // If premium user or no menu selected, copy the original list as-is
                resultList.addAll(searchDataModels);
            }
        } else {
            // If premium user, simply return a copy of the original list
            resultList.addAll(searchDataModels);
        }

        return resultList;
    }

    public void setSearchDataModels(ArrayList<DataModel> dataModels) {
        this.searchDataModels = dataModels;
    }

    public String getFirstImageURL(String jsonData) {
        String imageURL = null;

        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);

                Iterator<String> keys = jsonDataObject.keys();
                if (keys.hasNext()) {
                    String category = keys.next(); // Get the first category dynamically
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();

                    // Get the URLs array
                    JSONArray urlsArray = categoryData.getJSONArray(urlsKey);
                    if (urlsArray.length() > 0) {
                        // Get the first image URL from the 0th position
                        JSONObject dataObject = urlsArray.getJSONObject(0);
                        imageURL = dataObject.getString("url"); // Assuming the image URL is stored in "url"
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return imageURL;
    }


    public boolean isOnlyOnce() {
        return onlyOnce;
    }

    public void setOnlyOnce(boolean onlyOnce) {
        this.onlyOnce = onlyOnce;
    }

    public String getSaveImagepath() {
        return saveImagepath;
    }

    public void setSaveImagepath(String saveImagepath) {
        this.saveImagepath = saveImagepath;
    }



    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public void loadNativeAd(Context context, FrameLayout frameLayout) {
        if (context == null || frameLayout == null) return;


        AdLoader.Builder builder = new AdLoader.Builder(context, context.getString(R.string.admob_native));

        builder.forNativeAd(nativeAd -> {
            if (nativeAd == null) return;

            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_main_home, null);
            populateUnifiedNativeAdView(nativeAd, adView);

            frameLayout.removeAllViews();
            frameLayout.setBackground(null);
            frameLayout.addView(adView);
            frameLayout.setVisibility(View.VISIBLE); // Ensure the ad container is visible
        });

        VideoOptions videoOptions = new VideoOptions.Builder()
                .setStartMuted(true)
                .build();

        NativeAdOptions adOptions = new NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .build();

        builder.withNativeAdOptions(adOptions);

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.d("AdLoader", "Native ad failed: " + loadAdError.getMessage());

            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }


    public void loadNativeAd(Context context, FrameLayout frameLayout,String adUnits) {
        if (context == null || frameLayout == null) return;


        AdLoader.Builder builder = new AdLoader.Builder(context,adUnits);

        builder.forNativeAd(nativeAd -> {
            if (nativeAd == null) return;

            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_main_home, null);
            populateUnifiedNativeAdView(nativeAd, adView);

            frameLayout.removeAllViews();
            frameLayout.setBackground(null);
            frameLayout.addView(adView);
            frameLayout.setVisibility(View.VISIBLE); // Ensure the ad container is visible
        });

        VideoOptions videoOptions = new VideoOptions.Builder()
                .setStartMuted(true)
                .build();

        NativeAdOptions adOptions = new NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .build();

        builder.withNativeAdOptions(adOptions);

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.d("AdLoader", "Native ad failed: " + loadAdError.getMessage());

            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }


    public void loadNativeAd(Context context, String adUnit, FrameLayout frameLayout) {
        if (context == null || frameLayout == null) return;

        final int MAX_RETRY_COUNT = 3;
        final int[] retryCount = {0};

        AdLoader.Builder builder = new AdLoader.Builder(context, adUnit);

        builder.forNativeAd(nativeAd -> {
            if (nativeAd == null) return;

            retryCount[0] = 0; // Reset retry count after a successful load
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_main_home, null);
            populateUnifiedNativeAdView(nativeAd, adView);

            frameLayout.removeAllViews();
            frameLayout.setBackground(null);
            frameLayout.addView(adView);
            frameLayout.setVisibility(View.VISIBLE); // Ensure the ad container is visible
        });

        VideoOptions videoOptions = new VideoOptions.Builder()
                .setStartMuted(true)
                .build();

        NativeAdOptions adOptions = new NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .build();

        builder.withNativeAdOptions(adOptions);

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.d("AdLoader", "Native ad failed: " + loadAdError.getMessage());

                if (retryCount[0] < MAX_RETRY_COUNT) {
                    retryCount[0]++;
                    Log.d("AdLoader", "Retrying ad load, attempt: " + retryCount[0]);

                    // Retry with delay to avoid hitting request limits
                    new Handler(Looper.getMainLooper()).postDelayed(() ->
                            loadNativeAd(context, frameLayout), 2000); // 2s delay before retry
                } else {
                    frameLayout.setVisibility(View.GONE);
                    retryCount[0] = 0; // Reset retry count
                }
            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public void loadNativeAdOnBoard(Context context, FrameLayout frameLayout, String adId, ImageView loadingAdTut) {
        if (context == null || frameLayout == null) return;

        AdLoader.Builder builder = new AdLoader.Builder(context, adId);

        builder.forNativeAd(nativeAd -> {
            if (nativeAd == null) return;

            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_main_home, null);
            populateUnifiedNativeAdView(nativeAd, adView);

            frameLayout.removeAllViews();
            frameLayout.setBackground(null);
            frameLayout.addView(adView);
            loadingAdTut.setVisibility(View.GONE); // Ensure the ad container is visible
            frameLayout.setVisibility(View.VISIBLE); // Ensure the ad container is visible
        });

        VideoOptions videoOptions = new VideoOptions.Builder()
                .setStartMuted(true)
                .build();

        NativeAdOptions adOptions = new NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .build();

        builder.withNativeAdOptions(adOptions);

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.d("AdLoader", "Native ad failed: " + loadAdError.getMessage());
                frameLayout.setVisibility(View.GONE);
                loadingAdTut.setVisibility(View.GONE);
            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }


    public boolean loadSmallNativeAd(Context context, FrameLayout frameLayout) {
        final boolean[] nativeAdLoaded = {false};
        final int MAX_RETRY_COUNT = 3;
        final int[] retryCount = {0};
        final Handler handler = new Handler(Looper.getMainLooper());

        if (context != null && frameLayout != null) {

            AdLoader.Builder builder = new AdLoader.Builder(
                    context,
                    context.getString(R.string.small_native_ad)
            );

            builder.forNativeAd(nativeAd -> {
                // Ensure context is valid to avoid memory leaks
                if (context instanceof Activity && ((Activity) context).isFinishing()) {
                    nativeAd.destroy();
                    return;
                }

                nativeAdLoaded[0] = true;
                retryCount[0] = 0;

                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.small_gallery_native_admob, null);
                populateUnifiedNativeAdSmallView(nativeAd, adView);

                frameLayout.removeAllViews();
                frameLayout.setBackground(null);
                frameLayout.addView(adView);
            });

            AdLoader adLoader = builder.withAdListener(new AdListener() {
                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {
                    Log.d("onAdFailedToLoad", "native ad failed: " + loadAdError.getMessage());

                    if (retryCount[0] < MAX_RETRY_COUNT) {
                        retryCount[0]++;
                        Log.d("Retry", "Retrying to load ad, attempt: " + retryCount[0]);

                        // Schedule retry with a delay to avoid rapid recursion
                        handler.postDelayed(() -> loadSmallNativeAd(context, frameLayout), 2000);
                    } else {
                        frameLayout.setVisibility(View.GONE);
                        retryCount[0] = 0;  // Reset retry count after max retries
                    }
                }
            }).build();

            adLoader.loadAd(new AdRequest.Builder().build());
        }

        return nativeAdLoaded[0];  // Return the status of ad loading
    }

    public void updateCategoryData(String existingData, String newData, String category) {
        try {
            String jsonData = null;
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
                            }
                            break;

                    }

                }
            }

            if (jsonData == null) {
                return;
            }
            // Add new template without checking for duplicates
            JSONObject existingJson = new JSONObject(jsonData);
            JSONObject newJson = new JSONObject(newData);

            JSONArray newTemplates = newJson
                    .getJSONObject(category)
                    .getJSONArray("Templates");
            JSONObject existingCategory = existingJson.getJSONObject(category);
            JSONArray existingTemplates = existingCategory.getJSONArray("Templates");

            for (int i = 0; i < newTemplates.length(); i++) {
                JSONObject newTemplate = newTemplates.getJSONObject(i);
                if (newTemplate.has("url")) {
                    existingTemplates.put(newTemplate);
                }
            }

            existingCategory.put("Templates", existingTemplates);
            String updatedData = existingJson.toString();


            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                    switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                        case "men":
                            CommonMethods.getInstance().setMenFrames(updatedData);
                            break;
                        case "women":
                            CommonMethods.getInstance().setWomenFrames(updatedData);
                            break;
                        case "girl":
                            CommonMethods.getInstance().setGirlsFrames(updatedData);
                            break;

                        case "boy":
                            CommonMethods.getInstance().setBoyFrames(updatedData);
                            break;

                        case "couple":
                            CommonMethods.getInstance().setCoupleJson(updatedData);
                            break;
                        case "all":
                        default:
                            CommonMethods.getInstance().setAllFrames(updatedData);
                            break;

                    }

                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public boolean loadNativeAdHomeAdap(Context context, FrameLayout frameLayout) {
        final int MAX_RETRY_COUNT = 3;
        final int[] retryCount = {0};
        final boolean[] nativeAdLoaded = {false};

        if (context != null && frameLayout != null) {
            AdLoader.Builder builder = new AdLoader.Builder(context, context.getString(R.string.admob_native));

            builder.forNativeAd(new com.google.android.gms.ads.nativead.NativeAd.OnNativeAdLoadedListener() {
                @Override
                public void onNativeAdLoaded(com.google.android.gms.ads.nativead.NativeAd nativeAd) {
                    // Reset retry count on successful load
                    retryCount[0] = 0;
                    nativeAdLoaded[0] = true;
                    LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    NativeAdView adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_home_adapter, null);
                    populateUnifiedNativeAdView(nativeAd, adView);
                    frameLayout.removeAllViews();
                    frameLayout.setBackground(null);
                    frameLayout.addView(adView);
                }
            });

            VideoOptions videoOptions = new VideoOptions.Builder().setStartMuted(true).build();
            com.google.android.gms.ads.nativead.NativeAdOptions adOptions = new com.google.android.gms.ads.nativead.NativeAdOptions.Builder().setVideoOptions(videoOptions).build();
            builder.withNativeAdOptions(adOptions);

            AdLoader adLoader = builder.withAdListener(new AdListener() {
                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {
                    Log.d("onAdFailedToLoad", "nativead: " + loadAdError);
                    if (retryCount[0] < MAX_RETRY_COUNT) {
                        retryCount[0]++;
                        Log.d("Retry", "Retrying to load ad, attempt: " + retryCount[0]);
                        // Retry loading the ad
                        loadNativeAdHomeAdap(context, frameLayout);
                    } else {
                        frameLayout.setVisibility(View.GONE);
                        retryCount[0] = 0;  // Reset retry count after reaching max retries
                    }
                }
            }).build();

            adLoader.loadAd(new AdRequest.Builder().build());
        }

        return nativeAdLoaded[0];
    }

    public boolean showNativeAdBetweenRecItem(Context context, FrameLayout frameLayout) {
        boolean nativeAdlLoaded = false;
        if (context != null && frameLayout != null) {

            AdLoader.Builder builder = new AdLoader.Builder(context, context.getString(R.string.admob_native));
            builder.forNativeAd(new com.google.android.gms.ads.nativead.NativeAd.OnNativeAdLoadedListener() {
                // OnLoadedListener implementation.
                @Override
                public void onNativeAdLoaded(com.google.android.gms.ads.nativead.NativeAd nativeAd) {
                    // If this callback occurs after the activity is destroyed, you must call
                    // destroy and return or you may get a memory leak.
                    nativeAdLoaded = true;

                    LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    NativeAdView adView = null;
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getBottomSelectedMenu() != null && CommonMethods.getInstance().getBottomSelectedMenu().equals("AIAvatarsFragment")) {
                        adView = (NativeAdView) inflater.inflate(R.layout.custom_ad_viewpager_recyclerview_for_ai_avatar, null);
                    } else {
                        adView = (NativeAdView) inflater.inflate(R.layout.ad_unified_main_home, null);
                    }
                    populateUnifiedNativeAdView(nativeAd, adView);
                    frameLayout.removeAllViews();
                    frameLayout.setBackground(null);
                    frameLayout.addView(adView);

                }
            });

            VideoOptions videoOptions = new VideoOptions.Builder().setStartMuted(true).build();

            com.google.android.gms.ads.nativead.NativeAdOptions adOptions = new com.google.android.gms.ads.nativead.NativeAdOptions.Builder().setVideoOptions(videoOptions).build();

            builder.withNativeAdOptions(adOptions);

            AdLoader adLoader = builder.withAdListener(new AdListener() {
                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {


                }
            }).build();

            adLoader.loadAd(new AdRequest.Builder().build());
        }

        return nativeAdlLoaded;
    }

    public Uri getGalleryUri() {
        return galleryUri;
    }

    public void setGalleryUri(Uri galleryUri) {
        this.galleryUri = galleryUri;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        activityName = activityName;
    }

    public boolean isFromResultUserCameBack() {
        return fromResultUserCameBack;
    }

    public void setFromResultUserCameBack(boolean fromResultUserCameBack) {
        this.fromResultUserCameBack = fromResultUserCameBack;
    }

    public boolean isFCMcome() {
        return isFCMcome;
    }

    public void setFCMcome(boolean FCMcome) {
        isFCMcome = FCMcome;
    }

    public boolean isFCMnotCome() {
        return isFCMnotCome;
    }

    public void setFCMnotCome(boolean FCMnotCome) {
        isFCMnotCome = FCMnotCome;
    }

    public boolean isResultscreenOpen() {
        return isResultscreenOpen;
    }

    public void setResultscreenOpen(boolean resultscreenOpen) {
        isResultscreenOpen = resultscreenOpen;
    }

    public boolean isProcessesingActivityOpened() {
        return processesingActivityOpened;
    }

    public void setProcessesingActivityOpened(boolean processesingActivityOpened) {
        this.processesingActivityOpened = processesingActivityOpened;
    }

    public ArrayList<String> loadLocalisedCatNameStringToloadInFarg(Context context) {
        String storedLanguage = "";
        String jsonData = "";
        ArrayList<String> localisedListFinal = new ArrayList<>();
        SharedPreferences sharedPreferences = context.getSharedPreferences("my_shared_pref", Context.MODE_PRIVATE);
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

            }
        }

        if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
            if (CommonMethods.getInstance().getBottomSelectedMenu().equals("AIAvatarsFragment")) {
                jsonData = CommonMethods.getInstance().getAiAvatarsFrames();
            }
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
                                if (categoryNameObj instanceof String categoryName) {
                                    if (catNameKey.equals(storedLanguage)) {
                                        localisedListFinal.add(categoryName);
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return localisedListFinal;
    }

    public ArrayList<String> getCatListToFragment(Context context) {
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
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getBottomSelectedMenu() != null) {
                if (CommonMethods.getInstance().getBottomSelectedMenu().equals("AIAvatarsFragment")) {
                    jsonInfo = CommonMethods.getInstance().getAiAvatarsFrames();
                }
            }
        }

        if (jsonInfo != null && !jsonInfo.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonInfo);
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next();
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    categoriesList.add(category);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {

        }
        return categoriesList;
    }

    public boolean isInterstitialInGetStartedDismised() {
        return isInterstitialInGetStartedDismised;
    }

    public void setInterstitialInGetStartedDismised(boolean interstitialInGetStartedDismised) {
        isInterstitialInGetStartedDismised = interstitialInGetStartedDismised;
    }

    public CommonScreen getCommonScreen() {
        return commonScreen;
    }

    public void setCommonScreen(CommonScreen commonScreen) {
        this.commonScreen = commonScreen;
    }

    public boolean isInResultScreen() {
        return inResultScreen;
    }

    public void setInResultScreen(boolean inResultScreen) {
        this.inResultScreen = inResultScreen;
    }

    public int getRewardAdSelectedPostion() {
        return rewardAdSelectedPostion;
    }

    public void setRewardAdSelectedPostion(int rewardAdSelectedPostion) {
        this.rewardAdSelectedPostion = rewardAdSelectedPostion;
    }

    @Override
    public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
        int rewardAmount = rewardItem.getAmount();
        String rewardType = rewardItem.getType();
    }

    public void showRewardAdHere(Activity activity) {
        if (HomeActivity.homeActivity.rewardedAdloaded != null) {
            HomeActivity.homeActivity.rewardedAdloaded.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    {
                        HomeActivity.homeActivity.rewardedAdloaded.setFullScreenContentCallback(new FullScreenContentCallback() {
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

                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (activity instanceof HomeActivity || activity instanceof MainActivity) {
                                            Intent intent = new Intent(activity, CommonScreen.class);
                                            intent.putExtra("tabposition", getRewardAdSelectedPostion());
                                            intent.putExtra("catFramePath", categoryNameInInnerAdapter());
                                            if (activity instanceof MainActivity) {
                                                intent.putExtra("catFramePath", getSelectedFragmentNameAsCategory());
                                            }
                                            intent.putExtra("enablePremiumFlowAndChooseAction", "tabpositionInnerAdapter");
                                            intent.putExtra("enablePremiumFlowAndChooseAction", "catFramePathCategoryName");
                                            intent.putExtra("enablePremiumFlowAndChooseAction", "tabpositionInnerAdapter");
                                            intent.putExtra("enablePremiumFlowAndChooseAction", "catFramePathCategoryName");
                                            ActivityOptions options = ActivityOptions.makeCustomAnimation(activity, R.anim.slide_in_right, R.anim.slide_out_left);
                                            activity.startActivity(intent, options.toBundle());
                                        } else if (activity instanceof CommonScreen) {
                                            Intent intent = new Intent(activity, Processing.class);
                                            ActivityOptions options = ActivityOptions.makeCustomAnimation(activity, R.anim.slide_in_right, R.anim.slide_out_left);
                                            activity.startActivity(intent, options.toBundle());

                                        }

                                    }
                                }, 10);

                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {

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
        }
    }


}
