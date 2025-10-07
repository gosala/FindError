package com.hangoverstudios.faceswap.ai.art.avatar.generator.serach;


import android.content.Context;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.util.ArrayList;
import java.util.List;

public class SearchTagOfflineAdapter extends RecyclerView.Adapter<SearchTagOfflineAdapter.SerachAdapterViewHolder> {

    private final Context mContext;
    private final List<String> imageList;
    private final List<String> englishNameTags;
    private final OnTagClickListener listener;
    public FirebaseAnalytics mFirebaseAnaytics;
    int adjustedPosition;
    private List<String> filteredList;
    private boolean isLoading = false;


    public SearchTagOfflineAdapter(Context mContext, List<String> imageList, List<String> englishNameTags, OnTagClickListener listener) {
        this.mContext = mContext;
        this.imageList = (imageList != null) ? imageList : new ArrayList<>();
        this.englishNameTags = (englishNameTags != null) ? englishNameTags : new ArrayList<>();
        this.listener = listener;
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(mContext);
        this.filteredList = new ArrayList<>(imageList);
    }

    // Getter for isLoading
    public boolean isLoading() {
        return isLoading;
    }

    // Getter for isLoading
    public void setLoading(boolean load) {
        isLoading = load;
    }


    @NonNull
    @Override
    public SerachAdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView;
        itemView = inflater.inflate(R.layout.item_tag, parent, false);
        return new SerachAdapterViewHolder(itemView, viewType);
    }


    @Override
    public void onBindViewHolder(@NonNull SerachAdapterViewHolder holder, int position) {
        if (filteredList == null || englishNameTags == null) {
            Log.e("SearchTagOfflineAdapter", "Data lists are null");
            return;
        }

        if (position < 0 || position >= filteredList.size() || position >= englishNameTags.size()) {
            Log.e("SearchTagOfflineAdapter", "Invalid position access: " + position + ", filteredList size: "
                    + filteredList.size() + ", englishNameTags size: " + englishNameTags.size());
            return;
        }

        String item = filteredList.get(position);
        String englishTabName = englishNameTags.get(position);

        if (item != null) {
            holder.tag_text.setText(item);
            holder.itemView.setOnClickListener(v -> {
                CommonMethods instance = CommonMethods.getInstance();
                if (instance != null) {
                    instance.setUserSelectedTabEnglishName(englishTabName);
                }
                if (listener != null) {
                    listener.onTagClick(item);
                    Log.w("SearchTagOfflineAdapter:::   item :: ", item);
                    Log.w("SearchTagOfflineAdapter:::   eng :::", englishTabName);
                }
            });
        } else {
            Log.w("SearchTagOfflineAdapter", "Item at position " + position + " is null");
        }
    }


    public void filter(String query) {
        if (imageList == null || filteredList == null) return;

        final String searchQuery = query.toLowerCase().trim(); // Trim spaces
        List<String> newFilteredList = new ArrayList<>();

        if (!searchQuery.isEmpty()) {
            for (String item : imageList) {
                if (item != null && item.toLowerCase().contains(searchQuery)) {
                    newFilteredList.add(item);
                }
            }


        } else {
            newFilteredList.addAll(imageList);
        }

        // Smooth updates using DiffUtil
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return filteredList.size();
            }

            @Override
            public int getNewListSize() {
                return newFilteredList.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return filteredList.get(oldItemPosition).equals(newFilteredList.get(newItemPosition));
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                return filteredList.get(oldItemPosition).equals(newFilteredList.get(newItemPosition));
            }
        });

        // Update on the main thread to prevent crashes
        new Handler().post(() -> {
            filteredList.clear();
            filteredList.addAll(newFilteredList);
            diffResult.dispatchUpdatesTo(this);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }


    public interface OnTagClickListener {
        void onTagClick(String tag);
    }

    public class SerachAdapterViewHolder extends RecyclerView.ViewHolder {

        private TextView tag_text;

        public SerachAdapterViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);

            tag_text = itemView.findViewById(R.id.tag_text);
        }
    }

}


