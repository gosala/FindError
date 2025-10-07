package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ConsumeResponseListener;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.common.collect.ImmutableList;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ArrayListPreferenceHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PurchaseFailedDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PurchaseSuccessDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter.FacePackResultAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter.FacePackResultPremiumAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FacePackResultActivity extends AppCompatActivity implements PurchasesUpdatedListener {

    private static final int MAX_RETRIES = 3;
    public static FacePackResultActivity facePackResultActivityInstance;
    public List<ProductDetails> productDetailsList;
    public ImageView savePacks;
    public FirebaseAnalytics mFirebaseAnaytics;
    public RecyclerView facePackRec, facePackRecPremium;
    public LinearLayout linLayPack;
    public ProgressBar progress_bar_premium;
    public FacePackResultAdapter facePackResultAdapter;
    Dialog dialog;
    FrameLayout ad_view_banner_face_res;
    private ArrayList<String> productIds;
    private int retryCount = 0;
    private CardView savePackImage;
    private ImageView backFpackresult;
    private ImageView outputImage;
    private BillingClient billingClient;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_face_swap_result);

        facePackResultActivityInstance = this;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.pack_result, null);

        outputImage = findViewById(R.id.outputImage);
        facePackRec = findViewById(R.id.facePackRec);
        facePackRecPremium = findViewById(R.id.facePackRecPremium);
        savePacks = findViewById(R.id.savePacks);
        progress_bar_premium = findViewById(R.id.progress_bar_premium);
        linLayPack = findViewById(R.id.linLayPack);
        ad_view_banner_face_res = findViewById(R.id.ad_view_banner_face_res);

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (Splash.splashInstance != null) {
                Splash.splashInstance.bannerAdShowNormal(ad_view_banner_face_res);
            }
        } else {
            ad_view_banner_face_res.setVisibility(View.GONE);
        }


        if (FacePackProcessingActivity.facePackProcessingActivityInstance != null) {
            FacePackProcessingActivity.facePackProcessingActivityInstance.finish();
        }

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setActivityName("FacePackResultActivity");
            if (CommonMethods.getInstance().isPurchasedPackedSaveClick()) {
                savePacks.setVisibility(View.GONE);
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isFacePackNotificationPurchasedUser()) {
                savePacks.setVisibility(View.VISIBLE);
            }
        }
        if (FacePackIndividualResultImage.watchAdArray != null) {
            FacePackIndividualResultImage.watchAdArray.clear();
        }

        setStatusBarBackground();
        if (RemoteValues.getRemoteValues() != null) {
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues().isSaveInterstitial()) {
                    CommonMethods.getInstance().setInResultScreen(true);
                    if (!CommonMethods.getInstance().purchasedPack()) {
                        InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                    this,
                                    () -> {

                                    }
                            );

                    }
                }
            }
        }
        productDetailsList = new ArrayList<>();
        handler = new Handler();
        billingClient = BillingClient.newBuilder(this)
                .enablePendingPurchases()
                .setListener(
                        (billingResult, list) -> {
                            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && list != null) {
                                for (Purchase purchase : list) {
                                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged()) {
                                        verifyPurchase(purchase);
                                    } else if (purchase.getPurchaseState() == Purchase.PurchaseState.PENDING) {
                                        Toast.makeText(this, R.string.after_get_approved_mail_click_same_item, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                                billingClient.queryPurchasesAsync(BillingClient.SkuType.INAPP, (result, ownedPurchases) -> {
                                    if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                        for (Purchase purchase : ownedPurchases) {
                                            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                                verifyPurchase(purchase); // Consume it
                                            } else if (purchase.getPurchaseState() == Purchase.PurchaseState.PENDING) {
                                                Toast.makeText(this, R.string.after_get_approved_mail_click_same_item, Toast.LENGTH_SHORT).show();
                                            }
                                            //  verifyPurchase(purchase);
                                        }
                                    }
                                });
                            }
                        }
                ).build();

        connectGooglePlayBilling();

        productIds = new ArrayList<>();

        savePackImage = findViewById(R.id.savePackImage);
        backFpackresult = findViewById(R.id.backFpackresult);

        backFpackresult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getResultBitmap() != null) {
            outputImage.setImageBitmap(CommonMethods.getInstance().getResultBitmap());
        }

        setResultImageAdapter();
    }


    public void setResultImageAdapter() {
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getFacePackResultArraylist() != null) {
                GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
                facePackRec.setLayoutManager(layoutManager);
                facePackResultAdapter = new FacePackResultAdapter(FacePackResultActivity.this, this, CommonMethods.getInstance().getFacePackResultArraylist());
                facePackRec.setAdapter(facePackResultAdapter);

                final boolean[] isDialogShown = {false};


                savePacks.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        savePacks.setEnabled(false);
                        savePacks.setVisibility(View.GONE);

                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setPurchasedPackedSaveClick(true);
                        }
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isFacePackNotificationPurchasedUser()) {
                            if (CommonMethods.getInstance().getFacePackResultArraylist() != null) {
                                for (String imageUrl : CommonMethods.getInstance().getFacePackResultArraylist()) {
                                    saveImage(imageUrl);
                                }
                            }
                            Toast.makeText(FacePackResultActivity.this, R.string.pack_saved_successfully, Toast.LENGTH_SHORT).show();
                        } else {
                            FacePackResultPremiumAdapter facePackResultPremiumAdapter = new FacePackResultPremiumAdapter(FacePackResultActivity.this);
                            facePackResultPremiumAdapter.saveImages();
                        }


                    }
                });
            } else {
                // Handle the case where the result array list is null
                Log.d("sizeOfResultArray", "FacePackResultArraylist is null");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase() != null && !CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase().isEmpty()) {
            CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase().clear();
        }

        ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(this);
        handler.clearStringArrayList();
        Log.d("checkFacePackBagroundnoti", "onDestroy: called");

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFinalArrylistForSavingImage() != null && !CommonMethods.getInstance().getFinalArrylistForSavingImage().isEmpty()) {
            CommonMethods.getInstance().getFinalArrylistForSavingImage().clear();
        }
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserClicksOnNormalFaceNotification(false);
            CommonMethods.getInstance().setFacePackNotificationPurchasedUser(false);

        }
    }


    private void saveImage(String imageUrl) {
        Glide.with(FacePackResultActivity.this).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                try {
                    File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "FacePack");
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }

                    String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
                    File file = new File(directory, fileName);
                    FileOutputStream out = new FileOutputStream(file);
                    resource.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    out.flush();
                    out.close();
                } catch (IOException e) {
                    Log.d("whileSavingGotAnIssue", "onResourceReady: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        });
    }


    void verifyPurchase(Purchase purchase) {
        if (purchase == null) {
            Log.e("VerifyPurchase", "Purchase object is null. Cannot verify.");
            return;
        }

        String purchaseToken = purchase.getPurchaseToken();
        if (purchaseToken == null || purchaseToken.isEmpty()) {
            Log.e("VerifyPurchase", "Purchase token is null or empty. Cannot consume.");
            return;
        }

        if (!billingClient.isReady()) {
            Log.e("VerifyPurchase", "BillingClient is not ready. Please initialize BillingClient before calling this method.");
            return;
        }

        ConsumeParams consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();

        ConsumeResponseListener listener = (billingResult, token) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                Log.i("VerifyPurchase", "Purchase consumed successfully. Purchase token: " + token);
                runOnUiThread(() -> {
                    try {
                        afterPurchaseSendRequest(purchase);
                    } catch (Exception e) {
                        Log.e("VerifyPurchase", "Error in afterPurchaseSendRequest: " + e.getMessage(), e);
                    }
                });
            } else {
                callFialedPurchaseAcknowledgment();
                Log.e("VerifyPurchase", "Failed to consume purchase. Response code: " + billingResult.getResponseCode() +
                        ", Message: " + billingResult.getDebugMessage());
            }
        };

        try {
            billingClient.consumeAsync(consumeParams, listener);
            Log.i("VerifyPurchase", "Consume async request sent for purchase token: " + purchaseToken);
        } catch (Exception e) {
            Log.e("VerifyPurchase", "Error calling consumeAsync: " + e.getMessage(), e);
        }
    }


    private void exitDialog() {
        if (!isFinishing()) {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setPurchasedPack(false);
                CommonMethods.getInstance().setAfterPurchaseMadeCall(false);
            }

            dialog = new Dialog(FacePackResultActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_confirmation);
            Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;
            final CardView yes = dialog.findViewById(R.id.yesBtn);
            final CardView no = dialog.findViewById(R.id.noBtn);
            final FrameLayout nativeAd = dialog.findViewById(R.id.native_ad_confirmation);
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
                        if (dialog != null && dialog.isShowing()) {
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setPurchasedPackedSaveClick(false);
                            }

                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnShowImageDialog()) {
                                Intent homeInt = new Intent(FacePackResultActivity.this, HomeActivity.class);
                                startActivity(homeInt);
                                finish();
                                if (Splash.splashInstance != null) {
                                    Splash.splashInstance.finish();
                                }
                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setUserClickedOnShowImageDialog(false);
                                }
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            } else {
                                String fromSplashIntent = getIntent().getStringExtra("resultFrom");
                                if (fromSplashIntent != null) {
                                    if (fromSplashIntent.equals("Splash")) {
                                        Intent homeInt = new Intent(FacePackResultActivity.this, HomeActivity.class);
                                        startActivity(homeInt);
                                        finish();
                                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                    } else {
                                        finish();
                                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                    }
                                } else {
                                    finish();
                                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                }
                            }
                            dialog.dismiss();
                        }

                    }

                });
            }

            if (no != null) {
                no.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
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
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @NonNull List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                    consumePurchaseWithRetry(purchase, 3);

                }
            }
        } else {
            // Handle purchase error (show error Toast if needed)
            Toast.makeText(this, "Purchase failed: " + billingResult.getResponseCode(), Toast.LENGTH_SHORT).show();
        }
    }


    private void consumePurchaseWithRetry(Purchase purchase, int retryCount) {
        ConsumeParams consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();

        billingClient.consumeAsync(consumeParams, (billingResult, purchaseToken) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
//                Toast.makeText(this, "Purchase consumed successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Log.e("BillingDebug", "Failed to consume purchase: " + billingResult.getDebugMessage());
                if (retryCount > 0) {
                    new Handler().postDelayed(() -> consumePurchaseWithRetry(purchase, retryCount - 1), 2000);
                } else {
//                    Toast.makeText(this, "Failed to consume purchase after retries.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    void afterPurchaseSendRequest(Purchase purchase) {
        if (productIds.size() > 0 && productDetailsList.size() > 0 && !productDetailsList.isEmpty()) {
            for (int i = 0; i < productIds.size(); i++) {
                if (purchase.getProducts().get(0).equals(productIds.get(i))) {
                    new Thread(() -> {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFacePackSelectedCatName() != null) {
//                            FirebaseLogEvents.incrementLaunchCount(FacePackResultActivity.this, "face_pack_result_" + CommonMethods.getInstance().getFacePackSelectedCatName().toLowerCase() + "_pack_purchased");
                        }
                        callPurchaseAcknowledgment();
                    }).start();
                }
            }
        }
    }


    private void callPurchaseAcknowledgment() {
        if (getSupportFragmentManager() != null && facePackResultAdapter != null) {
            PurchaseSuccessDialog purchaseSuccessDialog = new PurchaseSuccessDialog(this, getSupportFragmentManager(), facePackResultAdapter);
            purchaseSuccessDialog.show();
        } else {
            Log.e("PurchaseSuccessDialog", "FragmentManager is null");
        }
    }


    private void callFialedPurchaseAcknowledgment() {
        if (getSupportFragmentManager() != null && facePackResultAdapter != null) {
            PurchaseFailedDialog purchaseFailedDialog = new PurchaseFailedDialog(this, getSupportFragmentManager(), facePackResultAdapter);
            purchaseFailedDialog.show();
        } else {
            Log.e("PurchaseSuccessDialog", "FragmentManager is null");
        }
    }


    void connectGooglePlayBilling() {
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingServiceDisconnected() {
                if (retryCount < MAX_RETRIES) {
                    retryCount++;
                    long delayMillis = (long) Math.pow(2, retryCount) * 1000;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> connectGooglePlayBilling(), delayMillis);
                } else {

                }
            }

            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    showProducts();
                    retryCount = 0;
                } else {

                }
            }
        });
    }


    void showProducts() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSubscriptionKey() != null) {

            Log.d("showProductsFromValue", "original value from key:::" + CommonMethods.getInstance().getSubscriptionKey());
            ImmutableList<QueryProductDetailsParams.Product> productList = ImmutableList.of(

                    QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(CommonMethods.getInstance().getSubscriptionKey())
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()

            );

            QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                    .setProductList(productList)
                    .build();

            billingClient.queryProductDetailsAsync(params, (billingResult, list) -> {
                handler.post(() -> {
                    productDetailsList.clear();
                    productDetailsList.addAll(list);
                    productIds.clear();
                    for (ProductDetails productDetails : list) {
                        productIds.add(productDetails.getProductId());
                        Log.d("productIds", "showProducts: " + productDetails);
                    }

                    if (productDetailsList.size() > 0) {

                    } else {
                        finish();
                    }
                });
            });


        } else {
            Log.d("showProductsFromValue", "showProducts: having null values in subscription key");
        }
    }


    public void launchPurchaseFlow(ProductDetails productDetails) {
        if (billingClient != null) {
            ImmutableList<BillingFlowParams.ProductDetailsParams> productDetailsParamsList =
                    ImmutableList.of(
                            BillingFlowParams.ProductDetailsParams.newBuilder()
                                    .setProductDetails(productDetails)
                                    .build()
                    );

            BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build();

            billingClient.launchBillingFlow(FacePackResultActivity.this, billingFlowParams);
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

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (CommonMethods.getInstance().isPurchasedPackedSaveClick()) {
            savePacks.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPurchasedPackedSaveClick()) {
            String fromSplashIntent = getIntent().getStringExtra("resultFrom");
            if (fromSplashIntent != null) {
                if (fromSplashIntent.equals("Splash")) {
                    Intent homeInt = new Intent(FacePackResultActivity.this, HomeActivity.class);
                    startActivity(homeInt);
                    finish();
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setPurchasedPackedSaveClick(false);
                    }
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                } else {
                    finish();
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setPurchasedPackedSaveClick(false);
                    }
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                }
            } else {
                finish();
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setPurchasedPackedSaveClick(false);
                }
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        } else {
            exitDialog();
        }


    }


}