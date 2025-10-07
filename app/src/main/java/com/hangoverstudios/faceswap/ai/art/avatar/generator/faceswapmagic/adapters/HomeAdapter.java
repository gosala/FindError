package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.LoadCategoryImagesTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePacksHomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.ViewHolder> {

    private static final int VIEW_TYPE_NORMAL = 1;
    private static final int VIEW_TYPE_SPECIAL = 2;
    private static final int VIEW_FRIST_CARDS = 0;

    private final List<String> localName;
    private final Context context;
    private List<String> categoryList;
    private String category;
    private int currentPosition = 7; // Start from the 6th item (index 5)


    public HomeAdapter(Context context, List<String> categoryList, List<String> localName) {
        this.context = context;
        this.categoryList = categoryList != null ? categoryList : new ArrayList<>();
        this.localName = localName != null ? localName : new ArrayList<>();
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View itemView;

        if (viewType == VIEW_TYPE_SPECIAL) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter()) {
                itemView = inflater.inflate(R.layout.native_ad_home_adap, parent, false);
            } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome()) {
                itemView = inflater.inflate(R.layout.app_promotion_in_home, parent, false);
            } else {
                itemView = inflater.inflate(R.layout.recyclerview_item, parent, false);
            }
        } else if (viewType == VIEW_FRIST_CARDS) {
            itemView = inflater.inflate(R.layout.home_screen_cards_arrylist, parent, false);
        } else {
            itemView = inflater.inflate(R.layout.new_recyclerview_item, parent, false);
        }
        return new ViewHolder(itemView, viewType);
    }

    @Override
    public int getItemCount() {
        int count = categoryList != null ? categoryList.size() : 0;
        Log.d("HomeAdapter", "getItemCount: " + count +
                " | categoryList: " + (categoryList != null) +
                " | localName: " + (localName != null));
        return count;
    }


    @Override
    public int getItemViewType(int position) {

        try {
            if (position < 0 || position >= getItemCount()) {
                return VIEW_TYPE_NORMAL; // Default type for invalid positions
            }

            if (context instanceof Activity && context instanceof Save) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableNativeADinSaveScreenBetweenItem()) {
                    return position == 0 ? VIEW_TYPE_SPECIAL : VIEW_TYPE_NORMAL;
                } else {
                    return VIEW_TYPE_NORMAL;
                }
            } else {
                if (position == 0) {
                    return VIEW_FRIST_CARDS;
                } else {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                        return position == 1 ? VIEW_TYPE_SPECIAL : VIEW_TYPE_NORMAL;
                    } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                        return position == 1 ? VIEW_TYPE_SPECIAL : VIEW_TYPE_NORMAL;
                    } else {
                        return VIEW_TYPE_NORMAL;
                    }
                }
            }

        } catch (Exception e) {
            return VIEW_TYPE_NORMAL; // Fallback
        }


    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        try {
            if (position < 0 || position >= categoryList.size()) {
                return;
            }

            int adjustedPosition = position;


            if (adjustedPosition < 0 || adjustedPosition >= categoryList.size()) {
                return; // Early return to prevent further processing
            }

            if (adjustedPosition >= 0 && adjustedPosition < categoryList.size()) {

                if (getItemViewType(position) == VIEW_TYPE_NORMAL) {

                    category = categoryList.get(adjustedPosition);
                    String lowerCaseCategory = category.toLowerCase();

                    if (localName != null && !localName.isEmpty() && adjustedPosition < localName.size()) {
                        holder.categoryNameTextView.setText(localName.get(adjustedPosition));
                    }

                    int finalPosition = adjustedPosition;


                    LoadCategoryImagesTask loadCategoryImagesTask = LoadCategoryImagesTask.getInstance(context);
                    loadCategoryImagesTask.setParameters(categoryList, localName, holder.innerRec, adjustedPosition);
                    loadCategoryImagesTask.execute();


                    holder.categoryNameTextView.setOnClickListener(v -> ((Activity) context).runOnUiThread(() -> {
                        int passingPostionForCategory = 0;

                        if (context instanceof Activity && context instanceof Save) {
                            CommonMethods.getInstance().setSearchItemClicked(false);
                            passingPostionForCategory = finalPosition;
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setUserClickedSaveSeeAllCategory(true);
                            }
                        } else {
                            CommonMethods.getInstance().setSearchItemClicked(false);
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setUserClickedSaveSeeAllCategory(false);
                            }
                            if (finalPosition > 0) {
                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                    passingPostionForCategory = finalPosition - 2;
                                } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                    passingPostionForCategory = finalPosition - 2;
                                } else if (RemoteValues.getRemoteValues() != null && !RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                    passingPostionForCategory = finalPosition - 1;
                                } else {
                                    passingPostionForCategory = finalPosition;
                                }
                            }
                        }


                        FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
                        mFirebaseAnaytics.logEvent(AnalyticsConstants.home_seeall_click, null);

                        if (CommonMethods.getInstance() != null) {
                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                                CommonMethods.getInstance().setSelectedFragmentNameAsCategory(categoryList.get(finalPosition - 1));
                            } else {
                                CommonMethods.getInstance().setSelectedFragmentNameAsCategory(categoryList.get(finalPosition));
                            }
                        }


                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                            context.startActivity(new Intent(context, MainActivity.class).putExtra("tabposition", passingPostionForCategory - 1));
                            CommonMethods.getInstance().setCategoryNameInInnerAdapter(categoryList.get(finalPosition));
                            ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        } else {


                            if (HomeActivity.homeActivity != null) {
                                int clickCount = HomeActivity.clickCount;
                                int maxCountValue = HomeActivity.maxCountValue;
                                if (clickCount >= maxCountValue) {
                                    handleDailyLimitDialog(v);
                                } else {
                                    if (CommonMethods.getInstance() != null) {
                                        CommonMethods.getInstance().setCategoryNameInInnerAdapter(categoryList.get(finalPosition));
                                    }
                                    MyFirebaseLogEvents.logCustomEvent(context, "home_cat_selected_" + categoryList.get(finalPosition));
                                    context.startActivity(new Intent(context, MainActivity.class).putExtra("tabposition", passingPostionForCategory));
                                    ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                }
                            }
                        }
                    }));


                } else if (getItemViewType(position) == VIEW_TYPE_SPECIAL) {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter()) {


                        if (context != null && context instanceof Activity) {
                            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                CommonMethods.getInstance().loadNativeAd(this.context, holder.native_ad_Home);
                            }

                        }
                    } else {
                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getPromotionBannerUrl() != null) {
                            Glide.with(this.context).load(RemoteValues.getRemoteValues().getPromotionBannerUrl()).into(holder.nativeAdHomeGif);
                        }
                        holder.promotedCardView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {

                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getPromotionAppUrl() != null) {
                                    Intent intent = new Intent(Intent.ACTION_VIEW);
                                    intent.setData(Uri.parse(RemoteValues.getRemoteValues().getPromotionAppUrl()));
                                    intent.setPackage("com.android.vending");
                                    context.startActivity(intent);
                                }
                            }
                        });
                    }
                } else if (getItemViewType(position) == VIEW_FRIST_CARDS) {


                    if (CommonMethods.getInstance() != null) {
                        if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                            if (CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance().getSelectedCatNameForImage().equals("girl") || CommonMethods.getInstance().getSelectedCatNameForImage().equals("boy")) {
                                holder.itemView.findViewById(R.id.babyGenCard).setVisibility(View.GONE);
                                holder.itemView.findViewById(R.id.saveHeadText).setVisibility(View.GONE);
                            }
                        }
                    }

                    TextView textView = holder.itemView.findViewById(R.id.videoSwapText);
//                    textView.setText("Video\nSwap");

                    holder.itemView.findViewById(R.id.babyGenCard).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                            MyFirebaseLogEvents.logCustomEvent(context, "home_baby_gen_click_from_rec_view");

                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setCategoryNameInInnerAdapter("Videos");
                            }
                            if (CommonMethods.getInstance() != null) {
                                if (CommonMethods.getInstance().getVideoTabPosition() > 0) {
                                    int finalPositionV = CommonMethods.getInstance().getVideoTabPosition();
                                    int passingPostionForCategoryV = 0;
                                    if (finalPositionV > 0) {
                                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                            passingPostionForCategoryV = finalPositionV - 2;
                                        } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                            passingPostionForCategoryV = finalPositionV - 2;
                                        } else {
                                            passingPostionForCategoryV = finalPositionV - 1;
                                        }
                                    }
                                    context.startActivity(new Intent(context, MainActivity.class).putExtra("tabposition", passingPostionForCategoryV));
                                } else {
                                    context.startActivity(new Intent(context, MainActivity.class).putExtra("tabposition", 1));
                                }
                            } else {
                                context.startActivity(new Intent(context, MainActivity.class).putExtra("tabposition", 1));
                            }
                            if (CommonMethods.getInstance() != null) {

                                CommonMethods.getInstance().setVideoSwap(false);
                            }
                        }
                    });

                    holder.itemView.findViewById(R.id.facePacksCard).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                            MyFirebaseLogEvents.logCustomEvent(context, "home_face_pack_click_from_rec_view");

                            FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(context);
                            mFirebaseAnaytics.logEvent(AnalyticsConstants.home_pack_click, null);
                            Intent intent = new Intent(context, FacePacksHomeActivity.class);
                            ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
                            context.startActivity(intent, options.toBundle());
                            if (CommonMethods.getInstance() != null) {

                                CommonMethods.getInstance().setVideoSwap(false);
                            }
                        }
                    });


                }
            }

        } catch (IndexOutOfBoundsException e) {
            Log.e("HomeAdapter", "Binding error at position: " + position, e);
            notifyDataSetChanged();
        }


    }


    protected void handleDailyLimitDialog(View v) {
        if (HomeActivity.homeActivity != null) {
            Context context = this.context;
            if (context != null) {
                ((Activity) context).runOnUiThread(() -> HomeActivity.homeActivity.dailyLimitdialog(context));
            } else {
            }
        } else {
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public RecyclerView innerRec;
        LinearLayout seprateForOnClick;
        private TextView categoryNameTextView;
        private CardView promotedCardView;
        private TextView seeAll;
        private FrameLayout native_ad_Home;
        private ImageView nativeAdHomeGif;


        public ViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            if (viewType == VIEW_TYPE_NORMAL) {
                categoryNameTextView = itemView.findViewById(R.id.categoryNameTextView);
                seeAll = itemView.findViewById(R.id.seeAll);
                innerRec = itemView.findViewById(R.id.innerRec);

            } else if (viewType == VIEW_FRIST_CARDS) {

            } else {
                nativeAdHomeGif = itemView.findViewById(R.id.nativeAdExitGifHome);
                native_ad_Home = itemView.findViewById(R.id.nativeAdHomeAdap);
                promotedCardView = itemView.findViewById(R.id.promotedCardView);

            }
        }
    }
}

