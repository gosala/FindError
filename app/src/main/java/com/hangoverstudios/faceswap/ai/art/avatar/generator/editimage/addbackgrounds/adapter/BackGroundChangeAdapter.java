package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.adapter;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity.EditImageActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act.BackgroundFragEdit;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditBackgroundsCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;

public class BackGroundChangeAdapter extends RecyclerView.Adapter<BackGroundChangeAdapter.ImageViewHolder> {

    FirebaseAnalytics firebaseAnalytics;
    Bundle bundle = new Bundle();
    ProgressDialog progressDialog;

    private ArrayList<DataModel> imageList;
    private Context mcontext;
    private Fragment fragment;

    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    public BackGroundChangeAdapter(Fragment fragment, ArrayList<DataModel> imageList, Context mcontext, FirebaseAnalytics firebaseAnalytics, Bundle bundle) {
        this.imageList = imageList;
        this.fragment = fragment;
        progressDialog = new ProgressDialog(mcontext);
        this.mcontext = mcontext;
        this.bundle = bundle;
        this.firebaseAnalytics = firebaseAnalytics;

    }

    public BackGroundChangeAdapter() {
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = null;

        itemView = inflater.inflate(R.layout.bg_item, parent, false);

        return new ImageViewHolder(itemView, viewType);
    }


    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {

        if (imageList.size() > 0 && position < imageList.size()) {

            String imageUrl = imageList.get(position).getUrl();
            if (imageUrl != null) {
                Glide.with(mcontext).load(imageUrl).into(holder.imageView);
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        addBackgroundToImage(imageList.get(position).getUrl());
                    }
                });
            }

        }

    }

    public void addBackgroundToImage(String imageUrl) {
        if (imageUrl != null) {
            Glide.with(mcontext).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap bitmap, @Nullable Transition<? super Bitmap> transition) {
                    if (bitmap != null) {
                        if (mcontext != null && mcontext instanceof EditImageActivity) {



                            ((EditImageActivity) mcontext).setBackgroundToImage(bitmap);


                            new Handler(fragment.requireActivity().getMainLooper()).post(() -> {
                                if (fragment != null && fragment.isAdded() && !fragment.isRemoving() && !fragment.isDetached() && !fragment.isStateSaved()) {
                                    if (fragment instanceof BackgroundFragEdit) {
                                        ((BackgroundFragEdit) fragment).dismissAllowingStateLoss();
                                    } else {
                                        Log.e("FragmentError", "Fragment is not of type BackgroundFragEdit");
                                    }
                                } else {
                                    Log.e("FragmentError", "Fragment is not in a valid state to dismiss");
                                }
                            });


                           /* BackgroundFragEdit backgroundFragEdit = new BackgroundFragEdit();
                            if (backgroundFragEdit.getDialog() != null && backgroundFragEdit.getDialog().isShowing()) {
                                backgroundFragEdit.dismiss();
                            }*/
                            Log.d("SuccessListener", "onPostExecute: bitmap seted");
                        } else {
                            Log.d("SuccessListener", "onPostExecute: context null ");
                        }

                    } else {
                        Log.d("Addingbackground view data ", "onResourceReady: " + "glide bitmap is null");
                    }
                }

                @Override
                public void onLoadFailed(@Nullable Drawable errorDrawable) {
                    super.onLoadFailed(errorDrawable);
                    Log.d("Addingbackground view errorDrawable ", " Glide errorDrawable: " + errorDrawable);
                }

                @Override
                public void onLoadCleared(@Nullable Drawable placeholder) {
                }
            });

        } else {
            Log.d("Addingbackground Failed   :", "addBackgroundToImage: url Empty " + imageUrl);
        }
    }


    @Override
    public int getItemCount() {

        return imageList.size();

    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView tag_image;
        ImageView watchAd_tag;
        ImageView new_tag_imag;

        public ImageViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);


            imageView = itemView.findViewById(R.id.inner_imageView);
            tag_image = itemView.findViewById(R.id.proIcon1);
            watchAd_tag = itemView.findViewById(R.id.rewardIcon1);
            new_tag_imag = itemView.findViewById(R.id.newIcon1);

        }
    }
}
