package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.PremiumScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PhotoUploadHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialBooleanManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Context mContext;
    private final ArrayList<DataModel> imageList;
    public FirebaseAnalytics mFirebaseAnaytics;
    private Dialog rewardAd;


    public ImageAdapter(Context mContext, ArrayList<DataModel> imageList) {
        this.mContext = mContext;
        this.imageList = imageList;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(mContext);


    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView;

        itemView = inflater.inflate(R.layout.background_adapter, parent, false);
        return new ImageViewHolder(itemView, viewType);

    }


    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {


        if (imageList == null || position < 0 || position >= imageList.size()) {
            return;
        }

        DataModel item = imageList.get(position);
        if (item == null) {
            return;
        }

        if (imageList.size() > 0 && position < imageList.size()) {

/*
            imageList.stream()
                    .filter(n -> n.getUrl() != null)
                    .forEach(n -> System.out.println(n.getUrl()));*/

            Shimmer shimmer = new Shimmer.ColorHighlightBuilder()
                    .setBaseAlpha(1.0f)
                    .setBaseColor(Color.parseColor("#0E1825"))
                    .setHighlightAlpha(0.1f)
                    .setHighlightColor(Color.parseColor("#FF0C3967"))
                    .setDropoff(1.0f)
                    .setDuration(1700)
                    .build();

            ((ImageViewHolder) holder).shimmerLayout.setShimmer(shimmer);
            ((ImageViewHolder) holder).shimmerLayout.startShimmer();


            if (position >= 0 && position < imageList.size()) {
                String imageUrl = imageList.get(position).getUrl();
                String pro_tag = imageList.get(position).getUser_type();
                String new_tag = imageList.get(position).getTag();
                String ad_tag = imageList.get(position).getWatch_ad();
                String content = imageList.get(position).getContent();
                if (new_tag != null && new_tag.equals("new")) {
                    ((ImageViewHolder) holder).newIcon.setVisibility(View.VISIBLE);
                } else {
                    ((ImageViewHolder) holder).newIcon.setVisibility(View.GONE);
                }
                int visitCount = FreeVideoTrialCountManager.getVisitCount(mContext);
                if (RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                        if (FreeVideoTrialBooleanManager.isTrialUsed(mContext)) {
                            if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                                ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                            }
                            if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                            } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                ((ImageViewHolder) holder).rewardIcon.setVisibility(View.VISIBLE);
                            }
                            if (pro_tag != null && pro_tag.equals("pro")) {
                                ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                            }
                            if (pro_tag != null && pro_tag.equals("free")) {
                                ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                            }
                        } else {
                            if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                                if (visitCount >= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {

                                    if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                    }
                                    if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                    } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                        ((ImageViewHolder) holder).rewardIcon.setVisibility(View.VISIBLE);
                                    }
                                    if (pro_tag != null && pro_tag.equals("pro")) {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                    } else {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                                    }

                                    if (pro_tag != null && pro_tag.equals("free")) {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                    } else {
                                        ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                                    }

                                } else {
                                    if (CommonMethods.getInstance() != null) {
                                        if (!CommonMethods.getInstance().isPremiumUser()) {
                                            if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video") || ad_tag != null && ad_tag.equals("rewardAd")) {
                                                ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                                            } else {
                                                if (pro_tag != null && pro_tag.equals("pro")) {
                                                    ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                                } else {
                                                    ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                                                }
                                            }
                                            if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                                ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                            } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                                ((ImageViewHolder) holder).rewardIcon.setVisibility(View.VISIBLE);
                                            }

                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (CommonMethods.getInstance() != null) {
                            if (!CommonMethods.getInstance().isPremiumUser()) {
                                if (pro_tag != null && pro_tag.equals("pro")) {
                                    ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                } else {
                                    ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                                }
                            }
                            if (!CommonMethods.getInstance().isPremiumUser()) {
                                if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                    ((ImageViewHolder) holder).proIcon.setVisibility(View.VISIBLE);
                                } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                    ((ImageViewHolder) holder).rewardIcon.setVisibility(View.VISIBLE);
                                }

                                if (content != null && content.equals("app_promotion")) {
                                    ((ImageViewHolder) holder).rewardIcon.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                }

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                    ((ImageViewHolder) holder).proIcon.setVisibility(View.GONE);
                }


                if (imageUrl != null) {


                    RequestOptions requestOptions = new RequestOptions().diskCacheStrategy(DiskCacheStrategy.DATA);
                    Glide.with(mContext.getApplicationContext())
                            .load(imageUrl)
                            .transition(DrawableTransitionOptions.withCrossFade())
                            .apply(requestOptions)
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    ((ImageViewHolder) holder).shimmerLayout.stopShimmer();
                                    ((ImageViewHolder) holder).shimmerLayout.setVisibility(View.GONE);
                                    return false; // Return false to let Glide handle setting the image
                                }
                            })
                            .into(((ImageViewHolder) holder).imageView);
                }


                ((ImageViewHolder) holder).imageView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {


                        int adapterPosition = holder.getAdapterPosition();
                        if (adapterPosition == RecyclerView.NO_POSITION) {
                            return;
                        }



                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setSearchItemClicked(false);
                            CommonMethods.getInstance().setInBetweenItemsCoupleIsImageThere(content != null && content.equals("couple"));
                        }

                        Log.d("adjustedPositionnnnn", "onClick: 11111 " + adapterPosition);

                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                            if (content != null && content.equals("video")) {
                                CommonMethods.getInstance().setVideoSwap(true);
                            } else if (content != null && content.equals("app_promotion")) {
                                if (ad_tag != null) {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(ad_tag));
                                    intent.setPackage("com.android.vending");
                                    mContext.startActivity(intent);
                                }
                                CommonMethods.getInstance().setVideoSwap(false);
                            } else {
                                CommonMethods.getInstance().setVideoSwap(false);
                            }
                            CommonMethods.getInstance().setSelectedCategory(imageList);

                            Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                            navigateToCommonScreen(mContext, targetActivity, imageUrl, adapterPosition, imageList);
                            CommonMethods.getInstance().setTabpositionInInnerAdapter(adapterPosition);
                            CommonMethods.getInstance().setSetCommonInnerAdapterSelectedPostion(adapterPosition);
                            CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);

                        }
                        else {
                            if (pro_tag != null && pro_tag.equals("pro") || (pro_tag != null && pro_tag.equals("free"))) {
                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                                    if (FreeVideoTrialBooleanManager.isTrialUsed(mContext)) {
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setVideoSwap(true);
                                            if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                                mContext.startActivity(new Intent(mContext, PremiumScreen.class)
                                                        .putExtra("selectedImageUrl", imageUrl)
                                                        .putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion")
                                                        .putExtra("catFramePath", CommonMethods.getInstance().getSelectedFragmentNameAsCategory())
                                                );
                                            }
                                            CommonMethods.getInstance().setTabpositionInInnerAdapter(adapterPosition);
                                            CommonMethods.getInstance().setSetCommonInnerAdapterSelectedPostion(adapterPosition);
                                            CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);
                                        }
                                    } else if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setVideoSwap(true);
                                        }
                                        Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                                        navigateToCommonScreenForNativeAdReleted(mContext, targetActivity, imageUrl, adapterPosition, imageList);
                                    } else if ((pro_tag != null && pro_tag.equals("free")) && content != null && content.equals("video")) {
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setVideoSwap(true);
                                        }
                                        Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                                        navigateToCommonScreenForNativeAdReleted(mContext, targetActivity, imageUrl, adapterPosition, imageList);
                                    } else if (pro_tag != null && pro_tag.equals("pro")) {
                                        if (CommonMethods.getInstance() != null) {
                                            CommonMethods.getInstance().setVideoSwap(false);
                                            Intent proIntent = new Intent(mContext, PremiumScreen.class);
                                            proIntent.putExtra("selectedImageUrl", imageUrl);
                                            proIntent.putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion");
                                            ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.slide_in_right, R.anim.slide_out_left);
                                            mContext.startActivity(proIntent, options.toBundle());
                                            CommonMethods.getInstance().setTabpositionInInnerAdapter(adapterPosition);
                                            CommonMethods.getInstance().setSetCommonInnerAdapterSelectedPostion(adapterPosition);
                                            CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);
                                        }
                                    } else {
                                        Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                                        navigateToCommonScreenForNativeAdReleted(mContext, targetActivity, imageUrl, adapterPosition, imageList);
                                    }

                                } else if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setVideoSwap(true);
                                        Intent proIntent = new Intent(mContext, PremiumScreen.class);
                                        proIntent.putExtra("selectedImageUrl", imageUrl);
                                        proIntent.putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion");
                                        ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.slide_in_right, R.anim.slide_out_left);
                                        mContext.startActivity(proIntent, options.toBundle());
                                        CommonMethods.getInstance().setTabpositionInInnerAdapter(adapterPosition);
                                        CommonMethods.getInstance().setSetCommonInnerAdapterSelectedPostion(adapterPosition);
                                        CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);
                                    }
                                } else if ((pro_tag != null && pro_tag.equals("free")) && content != null && content.equals("video")) {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setVideoSwap(true);
                                    }
                                    Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                                    navigateToCommonScreenForNativeAdReleted(mContext, targetActivity, imageUrl, adapterPosition, imageList);

                                } else {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setVideoSwap(false);
                                        CommonMethods.getInstance().setVideoSwap(false);
                                        mContext.startActivity(new Intent(mContext, PremiumScreen.class)
                                                .putExtra("selectedImageUrl", imageUrl)
                                                .putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion")
                                        );
                                        CommonMethods.getInstance().setTabpositionInInnerAdapter(adapterPosition);
                                        CommonMethods.getInstance().setSetCommonInnerAdapterSelectedPostion(adapterPosition);
                                        CommonMethods.getInstance().setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);
                                    }

                                }
                            } else if (content != null && content.equals("app_promotion")) {
                                if (ad_tag != null) {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(ad_tag));
                                    intent.setPackage("com.android.vending");
                                    mContext.startActivity(intent);
                                }
                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setVideoSwap(false);
                                }
                            } else {
                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setVideoSwap(false);
                                }
                                if (HomeActivity.homeActivity != null) {
                                    int clickCount = HomeActivity.clickCount;
                                    int maxCountValue = HomeActivity.maxCountValue;
                                    if (clickCount >= maxCountValue) {
                                        if (HomeActivity.homeActivity != null) {
                                            HomeActivity.homeActivity.dailyLimitdialog(mContext);
                                        }
                                    } else {
                                        Log.d("adjustedPositionnnnn", "onClick: " + adapterPosition);
                                        Class<?> targetActivity = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded() ? InAppGalleryActivity.class : CommonScreen.class;
                                        navigateToCommonScreenForNativeAdReleted(mContext, targetActivity, imageUrl, adapterPosition, imageList);
                                    }
                                }
                            }
                        }
                    }
                });
            }
        } else {
            Log.e("ImageAdapter", "Out of box exception");

        }

    }

    // In ImageAdapter class
    @SuppressLint("NotifyDataSetChanged")
    public void clear() {
        // Clear your data list
        if (imageList != null) {
            imageList.clear();
            notifyDataSetChanged();
        }
    }


    public void navigateToCommonScreen(Context context, Class<?> targetClass, String imageUrl, int newPosition, List<DataModel> imageList) {
        if (context == null || imageList == null || imageList.isEmpty()) {
            Log.e("openCommonScreen", "Invalid input parameters.");
            return;
        }

        Intent intent = null;
        if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
            intent = new Intent(context, CommonScreen.class);
            MyFirebaseLogEvents.logCustomEvent(context, "openCommonScreen_couple_image_from_see_all");

        } else {
            MyFirebaseLogEvents.logCustomEvent(context, "open_in_app_gallery_for_normal_flow");
            intent = new Intent(context, targetClass);
        }

        // Check if the imageUrl and newPosition are valid
        if (imageUrl != null) {
            intent.putExtra("selected_image_url", imageUrl);
        } else {
            Log.e("openCommonScreen", "imageUrl is null.");
        }

        if (newPosition >= 0 && newPosition < imageList.size()) {
            CommonMethods commonMethods = CommonMethods.getInstance();
            if (commonMethods != null) {
                commonMethods.setTabpositionInInnerAdapter(newPosition);
            }
        } else {
            Log.e("openCommonScreen", "Invalid position: " + newPosition);
        }


        // Track the user flow event

        // Start the activity with animation
        ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
        context.startActivity(intent, options.toBundle());

        // Check if the context is an instance of Save and finish the activity
        if (context instanceof Save) {
            ((Save) context).finish();
        }
    }


    public void navigateToCommonScreenForNativeAdReleted(Context context, Class<?> targetClass, String imageUrl, int newPosition, List<DataModel> imageList) {
        if (context == null || imageList == null || imageList.isEmpty()) {
            Log.e("navigateToCommonScreen", "Invalid input parameters.");
            return;
        }

        if (newPosition < 0 || newPosition >= imageList.size()) {
            Log.e("navigateToCommonScreen", "Position is out of bounds: " + newPosition);
            return;
        }

        Intent intent = null;
        if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
            MyFirebaseLogEvents.logCustomEvent(context, "openCommonScreen_couple_image_from_see_all");

            intent = new Intent(context, CommonScreen.class);
        } else {
            MyFirebaseLogEvents.logCustomEvent(context, "open_in_app_gallery_for_normal_flow");
            intent = new Intent(context, targetClass);
        }

        intent.putExtra("selected_image_url", imageUrl);

        CommonMethods commonMethods = CommonMethods.getInstance();
        commonMethods.setWhilePurchasingPassVIDOrIMGURLTonextAct(imageUrl);
        RemoteValues remoteValues = RemoteValues.getRemoteValues();

        if (remoteValues != null && remoteValues.enableNativeAdInViewPagerCommonScreen()) {
            int nativeAdCount = remoteValues.getNativeAdCountInViewPager();
            int adjustedPosition = newPosition;

            if (nativeAdCount > 0 && nativeAdCount != -1) {
                int increase = (newPosition / nativeAdCount);
                adjustedPosition = newPosition + increase;
            }

            intent.putExtra("selected_position", adjustedPosition);
            intent.putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion");

            if (commonMethods != null) {
                commonMethods.setSetCommonInnerAdapterSelectedPostion(adjustedPosition);
                commonMethods.setTabpositionInInnerAdapter(adjustedPosition);
            }
        } else {
            intent.putExtra("selected_position", newPosition);
            intent.putExtra("enablePremiumFlowAndChooseAction", "getCommonAdapterItemSelectedPostion");

            if (commonMethods != null) {
                commonMethods.setSetCommonInnerAdapterSelectedPostion(newPosition);
                commonMethods.setTabpositionInInnerAdapter(newPosition);
            }
        }

        if (commonMethods != null && commonMethods.getSelectedFragmentNameAsCategory() != null) {
            intent.putExtra("catFramePath", commonMethods.getSelectedFragmentNameAsCategory());
            intent.putExtra("enablePremiumFlowAndChooseAction", "getImageAdapterCatFramePath");
            Log.d("CategorySelection", "Selected Category: " + commonMethods.getSelectedFragmentNameAsCategory());
        } else {
            Log.d("CategorySelection", "Selected Category is null.");
        }

        if (commonMethods != null) {
            commonMethods.setResultBottomItemClicked(false);
        }

        ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
        context.startActivity(intent, options.toBundle());


        if (context instanceof Save) {
            ((Save) context).finish();
        }
    }

    @Override
    public int getItemCount() {
        return imageList != null ? imageList.size() : 0;
    }


    public class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView newIcon, rewardIcon, proIcon;
        FrameLayout nativeAdFrameLay;
        CardView commonCardview;
        ShimmerFrameLayout shimmerLayout;


        public ImageViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);

            imageView = itemView.findViewById(R.id.imageView);
            newIcon = itemView.findViewById(R.id.newIcon);
            rewardIcon = itemView.findViewById(R.id.rewardIcon);
            shimmerLayout = itemView.findViewById(R.id.shimmer_layout);
            proIcon = itemView.findViewById(R.id.proIcon);
            commonCardview = itemView.findViewById(R.id.commonCardview);

        }

    }

}


