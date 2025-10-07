package com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.google.common.collect.ImmutableList;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Settings;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.util.List;

public class BillingSubscription implements PurchasesUpdatedListener {
    public static SharedPreferences sharedPrefs;
    public static SharedPreferences.Editor editors;
    public FirebaseAnalytics mFirebaseAnalytics;
    Activity activity;
    private BillingClient billingClient;

    private Context context;
    private BillingResult billingResult;
    private String enablePremiumFlowAndChooseAction;

    public BillingSubscription(Context context, Activity activity) {
        this.context = context;
        this.activity = activity;
        sharedPrefs = context.getSharedPreferences("FaceSwapMagic_Pref", MODE_PRIVATE);
        editors = sharedPrefs.edit();
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(activity);
    }


    public void getBillingConnection(Context mcontext, String produtID, String enablePremiumFlow) {
        context = mcontext;
        if (enablePremiumFlow != null) {
            enablePremiumFlowAndChooseAction = enablePremiumFlow;
        }


        billingClient = BillingClient.newBuilder(context)
                .setListener(new PurchasesUpdatedListener() {
                    @Override
                    public void onPurchasesUpdated(@NonNull BillingResult billingResult, List<Purchase> purchases) {
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                            for (Purchase purchase : purchases) {
                                handlePurchase(purchase);
                            }
                        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
                            Bundle params = new Bundle();
                            params.putInt("code", BillingClient.BillingResponseCode.USER_CANCELED);
                            params.putString("msg", billingResult.getDebugMessage());
                            FirebaseAnalytics mFirebaseAnayticsNew = FirebaseAnalytics.getInstance(context);
                            mFirebaseAnayticsNew.logEvent(AnalyticsConstants.confirm_purchased_fail, params);

                            // Handle an error caused by a user canceling the purchase flow.
                        } else {

                            Bundle params = new Bundle();
                            params.putInt("code", billingResult.getResponseCode());
                            params.putString("msg", billingResult.getDebugMessage());
                            FirebaseAnalytics mFirebaseAnayticsNew = FirebaseAnalytics.getInstance(context);
                            mFirebaseAnayticsNew.logEvent(AnalyticsConstants.confirm_purchased_fail, params);

                            // Handle other errors.
                        }
                    }
                })
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    showSubscriptionProducts(produtID);
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to Google Play by calling startConnection() again.
            }
        });


    }

    public void showSubscriptionProducts(String produtID) {

        QueryProductDetailsParams queryProductDetailsParams =
                QueryProductDetailsParams.newBuilder()
                        .setProductList(
                                ImmutableList.of(
                                        QueryProductDetailsParams.Product.newBuilder()
                                                .setProductId(produtID)
                                                .setProductType(BillingClient.ProductType.SUBS)
                                                .build()))
                        .build();


        billingClient.queryProductDetailsAsync(
                queryProductDetailsParams,
                new ProductDetailsResponseListener() {
                    public void onProductDetailsResponse(@NonNull BillingResult billingResult, @NonNull List<ProductDetails> productDetailsList) {
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                            for (ProductDetails productDetails : productDetailsList) {
                                initiatePurchaseForProduct(productDetails);
                            }
                        }
                    }
                });


    }

    public void initiatePurchaseForProduct(ProductDetails productDetails) {

        String offerToken = null;
        if (productDetails.getSubscriptionOfferDetails() != null) {
            if (!productDetails.getSubscriptionOfferDetails().isEmpty()) {
                offerToken = productDetails.getSubscriptionOfferDetails().get(0).getOfferToken();
            }
        }

        ImmutableList<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = null;
        if (offerToken != null) {
            productDetailsParamsList = ImmutableList.of(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .setOfferToken(offerToken)
                            .build()
            );
        }
        BillingFlowParams billingFlowParams = null;
        if (productDetailsParamsList != null) {
            billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build();
        }
        if (billingFlowParams != null) {
            billingResult = billingClient.launchBillingFlow(activity, billingFlowParams);
        }
    }


    @Override
    public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {


        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.NETWORK_ERROR) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.DEVELOPER_ERROR) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.SERVICE_DISCONNECTED) {
            // Handle any other error codes.
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_UNAVAILABLE) {
            // Handle any other error codes.
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {

            // Get current count
            SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
            int viewCount = prefs.getInt("iap_success_count", 0);

            // Increment count
            viewCount++;
            prefs.edit().putInt("iap_success_count", viewCount).apply();

            Bundle paramsSuc = new Bundle();
            paramsSuc.putInt("convert_number", viewCount);
            paramsSuc.putString("purchase_order_id", purchase.getOrderId());
            paramsSuc.putString("purchase_token_part_1", purchase.getPurchaseToken());
            paramsSuc.putString("purchase_package_id", purchase.getPackageName());
            FirebaseAnalytics mFirebaseAnayticsPurch = FirebaseAnalytics.getInstance(context);
            mFirebaseAnayticsPurch.logEvent(AnalyticsConstants.iap_successfull, paramsSuc);

            // Verify the purchase with your server first (if applicable)
            // Acknowledge the purchase if it hasn't been acknowledged yet
            if (!purchase.isAcknowledged()) {


                Bundle params = new Bundle();
                params.putString("purchase_order_id", purchase.getOrderId());
                params.putString("purchase_token_part_1", purchase.getPurchaseToken());
                params.putString("purchase_package_id", purchase.getPackageName());
                FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
                mFirebaseAnaytics.logEvent(AnalyticsConstants.confirm_purchased_with_google, params);

                AcknowledgePurchaseParams acknowledgePurchaseParams =
                        AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(purchase.getPurchaseToken())
                                .build();

                billingClient.acknowledgePurchase(acknowledgePurchaseParams, new AcknowledgePurchaseResponseListener() {
                    @Override
                    public void onAcknowledgePurchaseResponse(@NonNull BillingResult billingResult) {
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                            Log.d("BillingClass", "onAcknowledgePurchaseResponse: 1");
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().disableAds();
                                CommonMethods.getInstance().setPremiumUser(true);
                                CommonMethods.getInstance().setIapPuchasedFromBillingClassLocal(true);
                            }


                            Log.d("BillingClass", "onAcknowledgePurchaseResponse: a");

                            Log.d("BillingClass", "onAcknowledgePurchaseResponse: b");

                            // Update the SharedPreferences to reflect premium status
                            editors.putBoolean("GO_PREMIUM", true);
                            editors.apply();


                            if (enablePremiumFlowAndChooseAction != null) {

                                Log.d("BillingClass", "enablePremiumFlowAndChooseAction::::: " + enablePremiumFlowAndChooseAction);


                                switch (enablePremiumFlowAndChooseAction) {
                                    case "afterGettingResultPremium":
                                        navigateToActivity(Result.class);
                                        break;
                                    case "homeProTopRight":
                                    case "MainScreenPurchase":
                                        ((Activity) context).finish();
                                        ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                        break;
                                    case "videoOrImageFlowWithProGoWithVideoURL":
                                        navigateToActivity(Processing.class);
                                        break;
                                    case "VideoORImageGOAfterPurchaseToCommonScreen":
                                        navigateToActivity(CommonScreen.class);
                                        break;

                                    case "customDialogClickedPRO":
                                        navigateToActivity(CommonScreen.class);
                                        break;
                                    case "getImageAdapterCatFramePath":
                                    case "getCommonAdapterItemSelectedPostion":
                                        navigateToActivity(CommonScreen.class);
                                        break;
                                    case "tabpositionInnerAdapter":
                                    case "catFramePathCategoryName":
                                        navigateToActivity(CommonScreen.class);
                                        break;
                                    default:
                                        Intent intent = ((Activity) context).getIntent();
                                        String fromTutorialTo = intent.getStringExtra("from");
                                        if (fromTutorialTo != null) {
                                            Intent goHome = new Intent(context, HomeActivity.class);
                                            goHome.putExtra("from", "Splash");
                                            ((Activity) context).startActivity(goHome);
                                            ((Activity) context).finish();
                                            ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                            return;
                                        }
                                        break;
                                }
                            } else {

                                ((Activity) context).finish();
                                ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                Log.d("BillingClass", "postPurchaseActions::::: EMpty product " + enablePremiumFlowAndChooseAction);
                            }

                            Log.d("BillingClass", "onAcknowledgePurchaseResponse: c");
                            // Execute different flows based on the premium action selected
                            updatePremiumFlow();

                            // Perform additional actions based on the value of 'enablePremiumFlowAndChooseAction'
                            Log.d("BillingClass", "postPurchaseActions::::: " + enablePremiumFlowAndChooseAction);


                            Log.d("BillingClass", "onAcknowledgePurchaseResponse: asdf");

                        }
                    }
                });
            }
        }
    }


    // Helper method to navigate to the desired activity
    private void navigateToActivity(Class<?> cls) {
        Intent intent = new Intent(activity, cls);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("selectedImageUrl", CommonMethods.getInstance().getWhilePurchasingPassVIDOrIMGURLTonextAct());
        intent.putExtra("tabposition", CommonMethods.getInstance().getTabpositionInInnerAdapter());
        intent.putExtra("catFramePath", CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
        intent.putExtra("enablePremiumFlowAndChooseAction", "tabpositionInnerAdapter");
        intent.putExtra("enablePremiumFlowAndChooseAction", "catFramePathCategoryName");
        intent.putExtra("catFramePath", CommonMethods.getInstance().categoryNameInInnerAdapter());
        intent.putExtra("resultImageId", CommonMethods.getInstance().getWhilePurchasingPassTokenID());
        context.startActivity(intent);
        ((Activity) context).finish();
        ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void updatePremiumFlow() {

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().disableAds();
            CommonMethods.getInstance().setPremiumUser(true);
        }
        if (HomeActivity.homeActivity != null) {
            HomeActivity.homeActivity.proHome.clearAnimation();
            HomeActivity.homeActivity.proHome.setVisibility(View.GONE);
        }

        if (Settings.settingsInstance != null) {
            Settings.settingsInstance.pro_image_shapable.setVisibility(View.GONE);
            Settings.settingsInstance.goPro.setVisibility(View.GONE);
            Settings.settingsInstance.proCompleteLay.setVisibility(View.GONE);
            Settings.settingsInstance.app_name.setVisibility(View.VISIBLE);
            Settings.settingsInstance.normal_image_shapable.setVisibility(View.VISIBLE);
        }
//        FirebaseLogEvents.incrementLaunchCount(context, "purchase_successfull");

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getInnerAdapter() != null) {
            CommonMethods.getInstance().getInnerAdapter().notifyDataSetChanged();
        } else {

        }

        Log.d("BillingClass", "onAcknowledgePurchaseResponse: 3");
    }

    public void restorePurchases(Context contextR) {

        billingClient = BillingClient.newBuilder(contextR).enablePendingPurchases().setListener((billingResult, list) -> {

        }).build();

        final BillingClient finalBillingClient = billingClient;
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingServiceDisconnected() {
                billingClient.endConnection();
            }

            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {

                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    finalBillingClient.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(), (billingResult1, list) -> {
                        if (billingResult1.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                            if (list.size() > 0) {


                                editors.putBoolean("GO_PREMIUM", true);
                                editors.apply();
                                if (billingClient.getConnectionState() == BillingClient.ConnectionState.CONNECTED) {
                                    billingClient.endConnection();
                                } else {

                                }

                                updatePremiumFlow();

                            } else {
                                editors.putBoolean("GO_PREMIUM", false);
//                                editors.putBoolean("GO_PREMIUM", true);
//                                CommonMethods.getInstance().setPremiumUser(true);
                                editors.apply();
                                System.out.println("Restore----" + "Sucesss NO Record Found");
                                System.out.println("IAP:" + "Restore" + list);
                                System.out.println("IAP:" + "Restore" + list.size());
                                if (billingClient.getConnectionState() == BillingClient.ConnectionState.CONNECTED) {
                                    billingClient.endConnection();
                                }
                            }
                        }
                    });
                }
            }
        });
    }


    public void onResume() {
        PurchasesResponseListener purchasesResponseListener = new PurchasesResponseListener() {
            @Override
            public void onQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> purchaseList) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {


                    for (Purchase purchase : purchaseList) {
                        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged()) {
                            handlePurchase(purchase);
                        }
                    }
                }
            }
        };
    }


}
