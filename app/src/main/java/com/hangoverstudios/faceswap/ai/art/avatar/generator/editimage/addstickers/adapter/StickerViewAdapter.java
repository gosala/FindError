package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.adapter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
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
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity.EditImageActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.frag_act.StickFrag;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditBackgroundsCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;

public class StickerViewAdapter extends RecyclerView.Adapter<StickerViewAdapter.StickerViewHolder> {


    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private final ArrayList<String> imageList;
    private final Context mcontext;
    private final Fragment fragment;


    public StickerViewAdapter(Fragment fragment, ArrayList<String> imageList, Context mcontext) {
        this.imageList = imageList;
        this.fragment = fragment;
        this.mcontext = mcontext;


    }

    @NonNull
    @Override
    public StickerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = null;

        itemView = inflater.inflate(R.layout.sticker_item, parent, false);


        return new StickerViewHolder(itemView, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull StickerViewHolder holder, int position) {

        if (imageList.size() > 0 && position < imageList.size()) {

            String imageUrl = imageList.get(position);

            if (imageUrl != null) {
                Glide.with(mcontext).load(imageUrl).placeholder(R.drawable.sticker_placeholder).into(holder.sticker_item);

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        Glide.with(mcontext)
                                .asBitmap()
                                .load(imageList.get(position))
                                .into(new CustomTarget<Bitmap>() {
                                    @Override
                                    public void onResourceReady(@NonNull Bitmap bitmap, @Nullable Transition<? super Bitmap> transition) {
                                        if (bitmap != null) {
                                            if (mcontext instanceof EditImageActivity) {


                                                // Ensure EditImageActivity instance is valid
                                                if (EditImageActivity.getInstance() != null) {
                                                    EditImageActivity.getInstance().addStickerView(bitmap);

                                                    // Safely post on the main thread
                                                    if (fragment != null && fragment.isAdded() && !fragment.isRemoving()
                                                            && !fragment.isDetached() && !fragment.isStateSaved()) {

                                                        new Handler(Looper.getMainLooper()).post(() -> {
                                                            if (fragment instanceof StickFrag) {
                                                                ((StickFrag) fragment).dismissAllowingStateLoss();
                                                            } else {
                                                                Log.e("FragmentError", "Fragment is not of type StickFrag");
                                                            }
                                                        });

                                                    } else {
                                                        Log.e("FragmentError", "Fragment is not in a valid state to dismiss");
                                                    }
                                                } else {
                                                    Log.e("EditImageActivityError", "EditImageActivity instance is null");
                                                }
                                            } else {
                                                Log.e("ContextError", "Context is not of type EditImageActivity");
                                            }
                                        } else {
                                            Log.d("StickerViewData", "onResourceReady: Glide bitmap is null");
                                        }
                                    }

                                    @Override
                                    public void onLoadCleared(@Nullable Drawable placeholder) {
                                        // Optionally handle clearing resources
                                    }
                                });

                    }
                });
            }
        }


    }


    @Override
    public int getItemCount() {

        return imageList.size();

    }


    public static class StickerViewHolder extends RecyclerView.ViewHolder {

        ImageView sticker_item;

        public StickerViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);

            sticker_item = itemView.findViewById(R.id.sticker_item);

        }
    }

}
