package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackDescActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackmodel.FacePackDataModel;

import java.util.List;

public class FacePackHomeAdapter extends RecyclerView.Adapter<FacePackHomeAdapter.FacePackHomeViewHolder> {

    public static final int VIEW_TYPE_NORMAL = 0;
    public static final int VIEW_TYPE_SPECIAL = 1;
    public FirebaseAnalytics mFirebaseAnaytics;
    private final List<FacePackDataModel> facePackDataModelList;
    private final Context mContext;

    public FacePackHomeAdapter(Context mContext, List<FacePackDataModel> facePackDataModelList) {
        this.mContext = mContext;
        this.facePackDataModelList = facePackDataModelList;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(mContext);
    }


    @Override
    public int getItemViewType(int position) {
        return (position == 0) ? VIEW_TYPE_SPECIAL : VIEW_TYPE_NORMAL;
    }

    @NonNull
    @Override
    public FacePackHomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView;
        if (viewType == VIEW_TYPE_SPECIAL) {
            itemView = inflater.inflate(R.layout.item_custom_face_pack_0th_postion, parent, false);
        } else {
            itemView = inflater.inflate(R.layout.item_home_face_pack, parent, false);
        }
        return new FacePackHomeViewHolder(itemView, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull FacePackHomeViewHolder holder, int position) {
        if (position < 0 || position >= facePackDataModelList.size()) {
            Log.e("FacePackHomeAdapter", "Invalid position: " + position);
            return;
        }

        FacePackDataModel facePackDataModel = facePackDataModelList.get(position);
        if (facePackDataModel == null) {
            Log.e("FacePackHomeAdapter", "Null FacePackDataModel at position: " + position);
            return;
        }

        if (getItemViewType(position) == VIEW_TYPE_SPECIAL) {
            holder.category_name_text_view_special.setText(facePackDataModel.getCategoryName());

            Glide.with(mContext)
                    .load(facePackDataModel.getThumbImage())
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.packImage);

            holder.packImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    if(facePackDataModel.getCategoryName()!=null){
                        Bundle params = new Bundle();
                        params.putString("category_name", facePackDataModel.getCategoryName());
                        mFirebaseAnaytics.logEvent(AnalyticsConstants.pack_single_cat_sel, params);
                    }
                    MyFirebaseLogEvents.logCustomEvent(mContext,"pack_selected_"+facePackDataModel.getCategoryName());


                    String packInfoImage = facePackDataModel.getPackInfoImage();
                    String packDesc = facePackDataModel.getPackDesc();
                    String packCatName = facePackDataModel.getCategoryName();
                    String dialogPurchaseImage = facePackDataModel.getDialogPurchaseImage() != null ? facePackDataModel.getDialogPurchaseImage() : "";


                    Intent goPackAct = new Intent(mContext, FacePackDescActivity.class);
                    goPackAct.putExtra("packInfoImage", packInfoImage != null ? packInfoImage : "");
                    goPackAct.putExtra("packCatName", packCatName != null ? packCatName : "");
                    goPackAct.putExtra("packDesc", packDesc != null ? packDesc : "");
                    goPackAct.putExtra("freePackCountUpto", facePackDataModel.getFreePackCountUpto() != null ? facePackDataModel.getFreePackCountUpto() : "");
                    goPackAct.putExtra("totalItemCount", facePackDataModel.getTotalItemCount() != null ? facePackDataModel.getTotalItemCount() : "");
                    goPackAct.putExtra("subscriptionKey", facePackDataModel.getSubscriptionKey() != null ? facePackDataModel.getSubscriptionKey() : "");
                    goPackAct.putExtra("dialogPurchaseImage", dialogPurchaseImage);
                    ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.slide_in_right, R.anim.slide_out_left);
                    mContext.startActivity(goPackAct, options.toBundle());

                }
            });
        } else {
            holder.categoryNameTextView.setText(facePackDataModel.getCategoryName());

            Glide.with(mContext)
                    .load(facePackDataModel.getThumbImage())
                    .into(holder.thumbImageView);

            holder.thumbImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String packInfoImage = facePackDataModel.getPackInfoImage() != null ? facePackDataModel.getPackInfoImage() : "";
                    String packDesc = facePackDataModel.getPackDesc() != null ? facePackDataModel.getPackDesc() : "";
                    String packCatName = facePackDataModel.getCategoryName() != null ? facePackDataModel.getCategoryName() : "";
                    String freePackCountUpto = facePackDataModel.getFreePackCountUpto() != null ? facePackDataModel.getFreePackCountUpto() : "";
                    String totalItemCount = facePackDataModel.getTotalItemCount() != null ? facePackDataModel.getTotalItemCount() : "";
                    String subscriptionKey = facePackDataModel.getSubscriptionKey() != null ? facePackDataModel.getSubscriptionKey() : "";
                    String dialogPurchaseImage = facePackDataModel.getDialogPurchaseImage() != null ? facePackDataModel.getDialogPurchaseImage() : "";


                    ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.slide_in_right, R.anim.slide_out_left);
                    Intent goPackAct = new Intent(mContext, FacePackDescActivity.class);
                    goPackAct.putExtra("packInfoImage", packInfoImage);
                    goPackAct.putExtra("dialogPurchaseImage", dialogPurchaseImage);
                    goPackAct.putExtra("packCatName", packCatName);
                    goPackAct.putExtra("packDesc", packDesc);
                    goPackAct.putExtra("freePackCountUpto", freePackCountUpto);
                    goPackAct.putExtra("totalItemCount", totalItemCount);
                    goPackAct.putExtra("subscriptionKey", subscriptionKey);
                    mContext.startActivity(goPackAct, options.toBundle());

                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return facePackDataModelList != null ? facePackDataModelList.size() : 0;
    }

    public static class FacePackHomeViewHolder extends RecyclerView.ViewHolder {
        public TextView categoryNameTextView, category_name_text_view_special;
        public ImageView thumbImageView, packImage;

        public FacePackHomeViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            if (viewType == VIEW_TYPE_NORMAL) {
                categoryNameTextView = itemView.findViewById(R.id.category_name_text_view);
                thumbImageView = itemView.findViewById(R.id.thumb_image_view);
            } else {
                packImage = itemView.findViewById(R.id.packImage);
                category_name_text_view_special = itemView.findViewById(R.id.category_name_text_view_special);
            }
        }
    }
}
