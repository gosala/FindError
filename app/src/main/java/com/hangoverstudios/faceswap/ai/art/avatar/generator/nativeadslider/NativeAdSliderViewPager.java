package com.hangoverstudios.faceswap.ai.art.avatar.generator.nativeadslider;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.util.ArrayList;

public class NativeAdSliderViewPager extends PagerAdapter {

    private final Context mContext;
    private final ArrayList<NativeAdSliderModel> nativeAdSliderModels;

    // Constructor
    public NativeAdSliderViewPager(Context context, ArrayList<NativeAdSliderModel> nativeAdSliderModels) {
        if (context == null || nativeAdSliderModels == null) {
            throw new IllegalArgumentException("Context and nativeAdSliderModels must not be null");
        }
        this.mContext = context;
        this.nativeAdSliderModels = nativeAdSliderModels;
    }

    @Override
    public int getCount() {
        return nativeAdSliderModels.size();
    }

    @SuppressLint("InflateParams")
    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        if (position < 0 || position >= nativeAdSliderModels.size()) {
            Log.e("NativeAdSlider", "Invalid position: " + position);
            // Return an empty view to prevent crash
            return new View(mContext);
        }

        LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View sliderLayout = inflater.inflate(R.layout.native_slider_items_layout, container, false);
        ImageView featuredImage = sliderLayout.findViewById(R.id.my_featured_image);

        String imageUrl = nativeAdSliderModels.get(position).getSliderImage();

        if (imageUrl == null || imageUrl.isEmpty()) {
            Log.e("NativeAdSlider", "Image URL is null or empty at position: " + position);
            return new View(mContext); // Return an empty view to avoid potential crash
        } else {
            RequestOptions requestOptions = new RequestOptions().diskCacheStrategy(DiskCacheStrategy.DATA);

            Glide.with(mContext)
                    .load(imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .apply(requestOptions)
                    .into(new CustomTarget<Drawable>() {
                        @Override
                        public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                            featuredImage.setImageDrawable(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            // Handle clearing if necessary
                        }

                        @Override
                        public void onLoadFailed(@Nullable Drawable errorDrawable) {
                            Log.e("NativeAdSlider", "Failed to load image at position: " + position);
                        }
                    });
        }

        // Set onClick listener
        settingSetOnClickListener(mContext, featuredImage, nativeAdSliderModels.get(position).getSliderAppUrl());

        container.addView(sliderLayout);
        return sliderLayout;
    }

    private void settingSetOnClickListener(Context context, ImageView featuredImage, String url) {
        featuredImage.setOnClickListener(view -> openPlayStore(context, url));
    }

    public void openPlayStore(Context context, String url) {
        if (url == null || url.isEmpty()) {
            Log.e("NativeAdSlider", "URL is null or empty");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage("com.android.vending");
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent);
            } else {
                // Fallback if Play Store is not available
                intent.setPackage(null);
                context.startActivity(intent);
            }
        } catch (Exception e) {
            Log.e("NativeAdSlider", "Error opening Play Store: " + e.getMessage());
        }
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }
}
