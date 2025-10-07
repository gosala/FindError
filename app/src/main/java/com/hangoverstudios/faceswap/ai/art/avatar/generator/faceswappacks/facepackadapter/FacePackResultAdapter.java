package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackIndividualResultImage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;


public class FacePackResultAdapter extends RecyclerView.Adapter<FacePackResultAdapter.FacePackResultViewHolder> {

    Activity activity;
    private Context context;
    private ArrayList<String> imageList;
    private boolean[] adWatchedFlags;


    public FacePackResultAdapter(Activity activity, Context context, ArrayList<String> imageList) {
        this.context = context;
        this.imageList = imageList;
        this.activity = activity;
        this.adWatchedFlags = new boolean[imageList.size()];
    }

    public FacePackResultAdapter(Activity activity) {
        this.activity = activity;
    }

    @NonNull
    @Override
    public FacePackResultAdapter.FacePackResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.face_pack_result_rec_item, parent, false);
        return new FacePackResultAdapter.FacePackResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FacePackResultAdapter.FacePackResultViewHolder holder, int position) {
        if (position < 0 || position >= imageList.size()) {
            Log.e("FacePackResultAdapter", "Invalid position: " + position);
            return;
        }
        if (context != null && context instanceof Activity) {
            synchronized (context) {
                String imageUrl = imageList.get(position);
                int resourceId = 0;
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    resourceId = context.getResources().getIdentifier(imageUrl, "drawable", context.getPackageName());
                    setupImageView(holder, resourceId, imageUrl, context);
                }

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser() || CommonMethods.getInstance() != null && CommonMethods.getInstance().isFacePackNotificationPurchasedUser()) {
                    holder.bottomRewardAdLay.setVisibility(View.GONE);
                    holder.purchasePackContetn.setVisibility(View.GONE);
                } else {
                    if (adWatchedFlags != null && position < adWatchedFlags.length && adWatchedFlags[position]) {
                        holder.bottomRewardAdLay.setVisibility(View.GONE);
                        holder.purchasePackContetn.setVisibility(View.GONE);
                    } else {
                        if (resourceId != 0) {
                            holder.purchasePackContetn.setVisibility(View.VISIBLE);
                        } else {
                            holder.purchasePackContetn.setVisibility(View.GONE);
                        }
                    }
                }
                int finalResourceId = resourceId;
                holder.facePackCardLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (finalResourceId != 0) {
                            premiumDialogToPurchase();
                        } else {
                            if (holder.bottomRewardAdLay.getVisibility() == View.GONE && holder.purchasePackContetn.getVisibility() == View.GONE) {
                                ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
                                Intent goPackIndividualAct = new Intent(context, FacePackIndividualResultImage.class);
                                goPackIndividualAct.putStringArrayListExtra("imageList", new ArrayList<>(imageList));
                                if (imageUrl != null) {
                                    goPackIndividualAct.putExtra("selectItemUrl", imageUrl);
                                }
                                context.startActivity(goPackIndividualAct, options.toBundle());

                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().watchedRewardAdInIndivusalActivity()) {
                                    CommonMethods.getInstance().setWatchedRewardAdInIndivusalActivity(true);
                                }
                            } else {
                                Log.d("packRewardAD", "1: ");
                                if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
                                    showRewardAdHere(HomeActivity.homeActivity.rewardedAdloaded, activity, imageUrl, position);
                                } else {
                                    premiumDialogToPurchase();
                                }
                            }
                        }
                    }
                });

            }
        }

    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    private void setupImageView(FacePackResultAdapter.FacePackResultViewHolder holder, int resourceId, String imageUrl, Context context) {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().purchasedPack()) {

            Glide.with(context).load(imageUrl).into(holder.thumb_image_view_result_rc);
            holder.bottomRewardAdLay.setVisibility(View.GONE);
            holder.purchasePackContetn.setVisibility(View.GONE);
            holder.not_gen_images_pro.setVisibility(View.GONE);
            holder.bottomRewardAdLay.setVisibility(View.GONE);

            Log.d("ROHITHCHECKPOINTS", "000000000000000000: ");
        } else {
            if (resourceId != 0) {
                holder.thumb_image_view_result_rc.setImageResource(resourceId);
                holder.not_gen_images_pro.setVisibility(View.VISIBLE);
                holder.purchasePackContetn.setVisibility(View.VISIBLE);
                holder.bottomRewardAdLay.setVisibility(View.GONE);

                Log.d("ROHITHCHECKPOINTS", "222222222222222222222222222: ");

            } else {
                holder.bottomRewardAdLay.setVisibility(View.VISIBLE);
                holder.purchasePackContetn.setVisibility(View.GONE);
                holder.not_gen_images_pro.setVisibility(View.GONE);
                Glide.with(context).load(imageUrl).into(holder.thumb_image_view_result_rc);

                Log.d("ROHITHCHECKPOINTS", "4444444444444444444: ");

            }

            Log.d("ROHITHCHECKPOINTS", "11111111111111111111111: ");
        }
    }

    @SuppressLint("SetTextI18n")
    public void premiumDialogToPurchase() {
        if (context instanceof FacePackResultActivity && !((Activity) context).isFinishing()) {
            Dialog premiumDialog = new Dialog(context);
            premiumDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            premiumDialog.setContentView(R.layout.dialog_premium_to_purchase);
            Objects.requireNonNull(premiumDialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            premiumDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            premiumDialog.getWindow().setGravity(Gravity.BOTTOM);
            premiumDialog.setCancelable(true);
            premiumDialog.getWindow().getAttributes().windowAnimations = R.style.PremiumInResultBottomDialog;

            if (premiumDialog != null && !premiumDialog.isShowing()) {
                try {
                    premiumDialog.show();
                } catch (WindowManager.BadTokenException e) {
                    e.printStackTrace();
                }
            }


            final TextView purchaseFPIap = premiumDialog.findViewById(R.id.purchaseFPIap);
            final ImageView facePackPremiumImageView = premiumDialog.findViewById(R.id.facePackPremiumImageView);
            final ImageView dismissPremiumDialog = premiumDialog.findViewById(R.id.dismissPremiumDialog);
            if (FacePackResultActivity.facePackResultActivityInstance != null) {
                for (int i = 0; i < FacePackResultActivity.facePackResultActivityInstance.productDetailsList.size(); i++) {
                    if (FacePackResultActivity.facePackResultActivityInstance.productDetailsList.get(i).getName().equals(CommonMethods.getInstance().getSubscriptionKey())) {
                        purchaseFPIap.setText(context.getString(R.string.purchase_pack_at) + Objects.requireNonNull(FacePackResultActivity.facePackResultActivityInstance.productDetailsList.get(i).getOneTimePurchaseOfferDetails()).getFormattedPrice());
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getDialogPurchaseImage() != null) {
                            Glide.with(context)
                                    .load(CommonMethods.getInstance().getDialogPurchaseImage())
                                    .transition(DrawableTransitionOptions.withCrossFade())
                                    .into(facePackPremiumImageView);
                        } else {
                            facePackPremiumImageView.setImageResource(R.drawable.iap_fashion);
                        }
                        break;
                    }
                }
            }
            dismissPremiumDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (premiumDialog != null && premiumDialog.isShowing()) {
                        premiumDialog.dismiss();
                    }
                }
            });

            purchaseFPIap.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (FacePackResultActivity.facePackResultActivityInstance != null) {
                        for (int i = 0; i < FacePackResultActivity.facePackResultActivityInstance.productDetailsList.size(); i++) {
                            if (FacePackResultActivity.facePackResultActivityInstance.productDetailsList.get(i).getName().equals(CommonMethods.getInstance().getSubscriptionKey())) {
                                FacePackResultActivity.facePackResultActivityInstance.launchPurchaseFlow(FacePackResultActivity.facePackResultActivityInstance.productDetailsList.get(i));
                                break;
                            }
                        }
                    }

                    if (premiumDialog.isShowing() && premiumDialog != null) {
                        try {
                            premiumDialog.dismiss();
                        } catch (WindowManager.BadTokenException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        }
    }


    public void showRewardAdHere(RewardedAd rewardedAd, Activity activity, String selectedImagePostion, int position) {
        if (rewardedAd != null) {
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
                            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setWatchedRewardAd(true);
                                    }
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setWatchedRewardAdInIndivusalActivity(false);
                                    }
                                    adWatchedFlags[position] = true;
                                    notifyItemChanged(position);
                                    ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
                                    Intent goPackIndividualAct = new Intent(context, FacePackIndividualResultImage.class);
                                    goPackIndividualAct.putStringArrayListExtra("imageList", new ArrayList<>(imageList));
                                    goPackIndividualAct.putExtra("selectItemUrl", selectedImagePostion);
                                    context.startActivity(goPackIndividualAct, options.toBundle());
                                }
                            }, 10);

                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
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



    private void saveImage(String imageUrl) {
        Glide.with(context).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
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

    public class FacePackResultViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumb_image_view_result_rc;
        private final ImageView not_gen_images_pro;
        private final TextView purchasePackContetn;
        private final LinearLayout bottomRewardAdLay;
        private final CardView facePackCardLay;

        public FacePackResultViewHolder(@NonNull View itemView) {
            super(itemView);
            thumb_image_view_result_rc = itemView.findViewById(R.id.thumb_image_view_result_rc);
            not_gen_images_pro = itemView.findViewById(R.id.not_gen_images_pro);
            facePackCardLay = itemView.findViewById(R.id.facePackCardLay);
            purchasePackContetn = itemView.findViewById(R.id.purchasePackContetn);
            bottomRewardAdLay = itemView.findViewById(R.id.bottomRewardAdLay);
        }
    }
}