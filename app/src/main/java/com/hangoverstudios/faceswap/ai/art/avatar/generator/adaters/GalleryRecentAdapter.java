package com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SharedImageSelection;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;

import java.util.List;
import java.util.Objects;

public class GalleryRecentAdapter extends RecyclerView.Adapter<GalleryRecentAdapter.GalleryImageViewHolder> {

    public Context mContext;

    private List<String> imageUris;
    private PhotoData photoData;
    private Activity mActivity;

    public GalleryRecentAdapter() {
    }

    public GalleryRecentAdapter(Activity activity, Context mContext, List<String> imageUris) {
        this.mActivity = activity;
        this.imageUris = imageUris;
        this.mContext = mContext;
        photoData = new PhotoData(mContext);
    }

    @NonNull
    @Override
    public GalleryImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.gallery_item_container_recent, parent, false);
        return new GalleryImageViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryImageViewHolder holder, int position) {
        // Ensure the position is valid before proceeding
        if (position < 0 || position >= imageUris.size()) {
            Log.e("GalleryAdapter", "Invalid position: " + position);
            return;
        }

        // Clear previous text (if any)
        holder.optionNameGallery.setText("");

        // Get the image URI at the current position
        String imageUriString = imageUris.get(position);
        if (imageUriString != null) {
            Uri imageUri = Uri.parse(imageUriString);

            // Load the image using Glide
            Glide.with(holder.imageView.getContext()).load(imageUri).transition(DrawableTransitionOptions.withCrossFade()).into(holder.imageView);


            // Show or hide chosenOne tick
            // Show tick if selected
            Uri selectedUri = SharedImageSelection.getSelectedImageUri();
            boolean isDemo = SharedImageSelection.isDemoImageSelected();
            boolean isRecentImageSelected = SharedImageSelection.isIsRecentImageSelected();
            Uri currentUri = Uri.parse(imageUris.get(position));

            holder.chosenOne.setVisibility(
                    !isDemo && isRecentImageSelected && selectedUri != null && Objects.equals(selectedUri.getPath(),
                            currentUri.getPath())
                            ? View.VISIBLE : View.GONE
            );

            holder.imageView.setOnClickListener(view -> {
                Uri currentUriC = Uri.parse(imageUris.get(position));
                SharedImageSelection.setSelectedImageUri(currentUriC, false, "recent");
                SharedImageSelection.setSelectedImageUri(currentUriC);
                SharedImageSelection.setIsGalleryImageSelected(false);
                SharedImageSelection.setIsRecentImageSelected(true);
            });
        } else {
            Log.e("GalleryAdapter", "Invalid imageUriString: ");
        }
    }


    @Override
    public int getItemCount() {
        return imageUris.size();

    }


    public static class GalleryImageViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView, chosenOne;
        RelativeLayout galleryRelativeLayout;
        ProgressBar progress_bar;
        TextView optionNameGallery;

        public GalleryImageViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.imageView);
            chosenOne = itemView.findViewById(R.id.chosenOne);
            progress_bar = itemView.findViewById(R.id.progress_bar);
            optionNameGallery = itemView.findViewById(R.id.optionNameGallery);
            galleryRelativeLayout = itemView.findViewById(R.id.galleryRelativeLayout);

        }
    }


}
