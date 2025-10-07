package com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.model.AppModel;

import java.util.List;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.AppViewHolder> {
    private final List<AppModel> appList;
    private final Context context;

    public AppAdapter(List<AppModel> appList, Context context) {
        this.appList = appList;
        this.context = context;
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false);
        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {

        if (position < 0 || position >= appList.size()) {
            return; // Out of bounds, do nothing
        }
        AppModel app = appList.get(position);

        // Load image using Glide
        if (app != null && app.getApp_icon() != null) {
            Glide.with(context)
                    .load(app.getApp_icon())
                    .into(holder.imageViewAppIcon);
        }

        // Set click listener to navigate to Play Store
        holder.itemView.setOnClickListener(v -> {
            if (app != null) {
                String appUrl = app.getApp_url();
                String appName = app.getApp_name();
                if (appName != null && appUrl != null) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(appUrl));
                    context.startActivity(intent);
                }
            }
        });

        setSlideInAnimation(holder.itemView);

    }


    private void setSlideInAnimation(View view) {
        Animation animation = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, 1.0f, // Start point (from right)
                Animation.RELATIVE_TO_PARENT, 0.0f, // End point (to original position)
                Animation.RELATIVE_TO_PARENT, 0.0f, // No vertical translation
                Animation.RELATIVE_TO_PARENT, 0.0f
        );
        animation.setDuration(500); // Animation duration in milliseconds
        view.startAnimation(animation);
    }

    @Override
    public int getItemCount() {
        return appList.size();
    }

    public static class AppViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewAppIcon;

        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewAppIcon = itemView.findViewById(R.id.imageViewAppIcon);
        }
    }
}

