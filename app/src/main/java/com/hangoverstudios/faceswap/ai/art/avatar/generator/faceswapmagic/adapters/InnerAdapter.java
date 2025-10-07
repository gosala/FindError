package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialBooleanManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;

public class InnerAdapter extends RecyclerView.Adapter<InnerAdapter.InnerViewHolder> {
    private final Context context;
    private final ArrayList<DataModel> categoryImageUrl;
    private final String localizeName;
    public FirebaseAnalytics mFirebaseAnaytics;
    String catName;
    private String category;



    public InnerAdapter(Context context, ArrayList<DataModel> categoryImageUrl, String catName, String localizeName) {
        this.context = context;
        this.categoryImageUrl = categoryImageUrl;
        this.catName = catName;
        this.localizeName = localizeName;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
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

    @NonNull
    @Override
    public InnerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.new_inner_recyclerview_item, parent, false);
        return new InnerViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull InnerViewHolder holder, int position) {
        category = catName;
        if (categoryImageUrl.size() > 0 && position < categoryImageUrl.size()) {
            category = catName;
            String imageUrl = categoryImageUrl.get(position).getUrl();
            String pro_tag = categoryImageUrl.get(position).getUser_type();
            String new_tag = categoryImageUrl.get(position).getTag();
            String ad_tag = categoryImageUrl.get(position).getWatch_ad();
            String content = categoryImageUrl.get(position).getContent();


            Log.d("checkHomeAdapterData", "inneradapter ::: " + categoryImageUrl.size());


            if (new_tag != null) {
                if (new_tag.equals("new")) {
                    holder.newIcon1.setVisibility(View.VISIBLE);
                } else {
                    holder.newIcon1.setVisibility(View.GONE);
                }
            }

            int visitCount = FreeVideoTrialCountManager.getVisitCount(context);
            if (RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                    if (FreeVideoTrialBooleanManager.isTrialUsed(context)) {
                        if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                            holder.proIcon1.setVisibility(View.VISIBLE);
                        }
                        if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                            holder.proIcon1.setVisibility(View.VISIBLE);
                        } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                            holder.rewardIcon1.setVisibility(View.VISIBLE);
                        }
                        if (pro_tag != null && pro_tag.equals("pro")) {
                            holder.proIcon1.setVisibility(View.VISIBLE);
                        }
                        if (pro_tag != null && pro_tag.equals("free")) {
                            holder.proIcon1.setVisibility(View.VISIBLE);
                        }
                        Log.d("workingBlock", "onBindViewHolder: 1");
                    } else {
                        if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 && RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                            if (visitCount >= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                                FreeVideoTrialBooleanManager.setTrialUsed(context, true);
                                if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video")) {
                                    holder.proIcon1.setVisibility(View.VISIBLE);
                                }
                                if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                    holder.proIcon1.setVisibility(View.VISIBLE);
                                } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                    holder.rewardIcon1.setVisibility(View.VISIBLE);
                                }
                                if (pro_tag != null && pro_tag.equals("pro")) {
                                    holder.proIcon1.setVisibility(View.VISIBLE);
                                } else {
                                    holder.proIcon1.setVisibility(View.GONE);
                                }

                                if (pro_tag != null && pro_tag.equals("free")) {
                                    holder.proIcon1.setVisibility(View.VISIBLE);
                                } else {
                                    holder.proIcon1.setVisibility(View.GONE);
                                }
                                Log.d("workingBlock", "onBindViewHolder: 2");
                            } else {
                                if (CommonMethods.getInstance() != null) {
                                    if (!CommonMethods.getInstance().isPremiumUser()) {
                                        if (pro_tag != null && pro_tag.equals("pro") && content != null && content.equals("video") || ad_tag != null && ad_tag.equals("rewardAd")) {
                                            holder.proIcon1.setVisibility(View.GONE);
                                        } else {
                                            if (pro_tag != null && pro_tag.equals("pro")) {
                                                holder.proIcon1.setVisibility(View.VISIBLE);
                                            } else {
                                                holder.proIcon1.setVisibility(View.GONE);
                                            }
                                        }
                                        if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                            holder.proIcon1.setVisibility(View.VISIBLE);
                                        } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                            holder.rewardIcon1.setVisibility(View.VISIBLE);
                                        }
                                        Log.d("workingBlock", "onBindViewHolder: 3");
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (CommonMethods.getInstance() != null) {
                        if (!CommonMethods.getInstance().isPremiumUser()) {
                            if (pro_tag != null && pro_tag.equals("pro")) {
                                holder.proIcon1.setVisibility(View.VISIBLE);
                            } else {
                                holder.proIcon1.setVisibility(View.GONE);
                            }
                        }
                        if (!CommonMethods.getInstance().isPremiumUser()) {
                            if (content != null && content.equals("video") && ad_tag != null && ad_tag.equals("rewardAd")) {
                                holder.proIcon1.setVisibility(View.VISIBLE);
                            } else if (ad_tag != null && ad_tag.equals("rewardAd")) {
                                holder.rewardIcon1.setVisibility(View.VISIBLE);
                            }

                            if (content != null && content.equals("app_promotion")) {
                                holder.rewardIcon1.setVisibility(View.VISIBLE);
                            }
                        }
                        Log.d("workingBlock", "onBindViewHolder: 4");
                    }
                }
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                holder.proIcon1.setVisibility(View.GONE);
            }


            new Handler(Looper.getMainLooper()).post(() -> {

                Shimmer shimmer = new Shimmer.ColorHighlightBuilder()
                        .setBaseAlpha(1.0f)
                        .setBaseColor(Color.parseColor("#0E1825"))
                        .setHighlightAlpha(0.1f)
                        .setHighlightColor(Color.parseColor("#FF0C3967"))
                        .setDropoff(1.0f)
                        .setDuration(1700)
                        .build();

                holder.shimmerLayout.setShimmer(shimmer);
                holder.shimmerLayout.startShimmer();


                RequestOptions requestOptions1 = new RequestOptions().diskCacheStrategy(DiskCacheStrategy.DATA);
                if (categoryImageUrl.get(position).getUrl() != null) {
                    Glide.with(context)
                            .load(categoryImageUrl.get(position).getUrl())
                            .transition(DrawableTransitionOptions.withCrossFade())
                            .apply(requestOptions1)
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    holder.shimmerLayout.stopShimmer();
                                    holder.shimmerLayout.setVisibility(View.GONE);
                                    return false; // Return false to let Glide handle setting the image
                                }
                            })
                            .into(holder.innerImageView);


                }


            });


            holder.innerImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });
        }
    }


    @Override
    public int getItemCount() {
        Log.d("counttttt", "getItemCount: " + categoryImageUrl.size());
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getMainscreenSrollerCount() != -1 && RemoteValues.getRemoteValues().getMainscreenSrollerCount() > 0) {
            Log.d("HomeInner", "true case ");
            return RemoteValues.getRemoteValues().getMainscreenSrollerCount();
        } else {
            Log.d("HomeInner", "false case ");
            return categoryImageUrl.size();
        }
    }

    public static class InnerViewHolder extends RecyclerView.ViewHolder {
        private final ImageView innerImageView;
        //        private final ProgressBar progress_bar;
        public ImageView rewardIcon1;
        public ImageView proIcon1;
        public ImageView newIcon1;
        ShimmerFrameLayout shimmerLayout;


        InnerViewHolder(@NonNull View itemView) {
            super(itemView);
            shimmerLayout = itemView.findViewById(R.id.shimmer_layout);
            innerImageView = itemView.findViewById(R.id.inner_imageView);
            rewardIcon1 = itemView.findViewById(R.id.rewardIcon1);
            proIcon1 = itemView.findViewById(R.id.proIcon1);
            newIcon1 = itemView.findViewById(R.id.newIcon1);
        }
    }

}

