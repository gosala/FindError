package com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.google.common.collect.ImmutableList;

import java.util.ArrayList;
import java.util.List;

public class ProductPrice implements PurchasesUpdatedListener {

    public static ProductPrice productPrice = new ProductPrice();
    private BillingClient billingClient;
    private Context context;
    private Activity activity;
    private String weekprice;
    private String yearprice;
    private String montlyprice;

    public ProductPrice() {
    }

    public ProductPrice(Context context) {
        this.context = context;
    }

    public ProductPrice getProductPrice() {
        return productPrice;
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> list) {

    }

    public void establishConnection(Context mcontext, ArrayList<String> produtIdList) {
        context = mcontext;
        billingClient = BillingClient.newBuilder(mcontext).setListener(this).enablePendingPurchases().build();
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {

                    showSubscriptionProducts(produtIdList);
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Handle disconnection
                billingClient.endConnection();
            }
        });
    }

    private void showSubscriptionProducts(ArrayList<String> produtIdList) {
        for (String productID : produtIdList) {
            QueryProductDetailsParams queryProductDetailsParams = QueryProductDetailsParams.newBuilder().setProductList(ImmutableList.of(QueryProductDetailsParams.Product.newBuilder().setProductId(productID).setProductType(BillingClient.ProductType.SUBS).build())).build();

            billingClient.queryProductDetailsAsync(queryProductDetailsParams, new ProductDetailsResponseListener() {
                public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                        if (!productDetailsList.isEmpty()) {
                            switch (productID) {
                                case "weekly_subscription":
                                    assert productDetailsList.get(0).getSubscriptionOfferDetails() != null;
                                    String weekly_subscription_price = productDetailsList.get(0).getSubscriptionOfferDetails().get(0).getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice();
                                    System.out.println("Price Splash " + productID + weekly_subscription_price);
                                    ProductPrice.productPrice.setWeekprice(weekly_subscription_price);
                                    break;
                                case "monthly_subscription":
                                    assert productDetailsList.get(0).getSubscriptionOfferDetails() != null;
                                    String monthly_subscription_price = productDetailsList.get(0).getSubscriptionOfferDetails().get(0).getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice();
                                    System.out.println("Price Splash " + productID + monthly_subscription_price);
                                    ProductPrice.productPrice.setMontlyprice(monthly_subscription_price);
                                    break;
                                case "yearly_subscription":
                                    assert productDetailsList.get(0).getSubscriptionOfferDetails() != null;
                                    String yearly_subscription_price = productDetailsList.get(0).getSubscriptionOfferDetails().get(0).getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice();
                                    System.out.println("Price Splash " + productID + yearly_subscription_price);
                                    ProductPrice.productPrice.setYearprice(yearly_subscription_price);
                                    break;
                            }
                        }
                    }
                }
            });


        }
    }


    public String getWeekprice() {
        return weekprice;
    }

    public void setWeekprice(String weekprice) {
        this.weekprice = weekprice;
    }

    public String getYearprice() {
        return yearprice;
    }

    public void setYearprice(String yearprice) {
        this.yearprice = yearprice;
    }

    public String getMontlyprice() {
        return montlyprice;
    }

    public void setMontlyprice(String montlyprice) {
        this.montlyprice = montlyprice;
    }

    public void endBilling() {
        if (billingClient != null)
            if (billingClient.getConnectionState() == BillingClient.ConnectionState.CONNECTED) {
                billingClient.endConnection();
            }
    }
}
