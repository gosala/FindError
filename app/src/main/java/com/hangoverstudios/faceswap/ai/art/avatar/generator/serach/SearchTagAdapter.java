package com.hangoverstudios.faceswap.ai.art.avatar.generator.serach;

import android.app.Activity;
import android.content.Context;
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
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.SearchTags;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.List;

public class SearchTagAdapter extends RecyclerView.Adapter<SearchTagAdapter.SerachAdapterViewHolder> {

    private final Context mContext;
    private final List<TagItem> tagItems;
    private final OnTagClickListener listener;
    private final FirebaseAnalytics mFirebaseAnalytics;
    private List<TagItem> filteredList;
    private boolean isLoading = false;

    public SearchTagAdapter(Context mContext, List<TagItem> tagItems, OnTagClickListener listener) {
        this.mContext = mContext;
        this.tagItems = (tagItems != null) ? tagItems : new ArrayList<>();
        this.listener = listener;
        this.mFirebaseAnalytics = FirebaseAnalytics.getInstance(mContext);
        this.filteredList = new ArrayList<>(this.tagItems);
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean load) {
        isLoading = load;
    }

    @NonNull
    @Override
    public SerachAdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tag, parent, false);
        return new SerachAdapterViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SerachAdapterViewHolder holder, int position) {
        if (position < 0 || position >= filteredList.size()) return;

        TagItem item = filteredList.get(position);
        if (item == null) return;

        holder.tag_text.setText(item.getLocalizedTag());

        holder.itemView.setOnClickListener(v -> {
            CommonMethods instance = CommonMethods.getInstance();
            if (instance != null) {
                instance.setUserSelectedTabEnglishName(item.getEnglishTag());
            }

            if (listener != null) {
                listener.onTagClick(item.getLocalizedTag());
                Log.w("SearchTagAdapter", "Localized: " + item.getLocalizedTag() + ", English: " + item.getEnglishTag());
            }
        });
    }

    public void filter(String query) {
        if (query == null || mContext == null) return;

        String searchQuery = query.toLowerCase().trim();
        List<TagItem> newFilteredList = new ArrayList<>();

        for (TagItem item : tagItems) {
            if (item == null) continue;

            String localized = item.getLocalizedTag().toLowerCase();
            String english = item.getEnglishTag().toLowerCase();

            if (localized.contains(searchQuery) || english.contains(searchQuery)) {
                newFilteredList.add(item);
            }
        }

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
            if (searchQuery.length() > 1 && newFilteredList.isEmpty()) {
                ((Activity) mContext).runOnUiThread(() -> {
                    if (SearchTags.searchTags != null) {
                        if (SearchTags.searchTags.categoryNotFoundLayout != null) {
                            SearchTags.searchTags.categoryNotFoundLayout.setVisibility(View.VISIBLE);
                        }
                    }
                    Log.d("TagFilter", "No category matched for: " + searchQuery);
                });
            } else {
                if (SearchTags.searchTags != null) {
                    if (SearchTags.searchTags.categoryNotFoundLayout != null) {
                        SearchTags.searchTags.categoryNotFoundLayout.setVisibility(View.GONE);
                    }
                }
            }
        }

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
                return filteredList.get(oldItemPosition).getLocalizedTag()
                        .equals(newFilteredList.get(newItemPosition).getLocalizedTag());
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                TagItem oldItem = filteredList.get(oldItemPosition);
                TagItem newItem = newFilteredList.get(newItemPosition);
                return oldItem.getLocalizedTag().equals(newItem.getLocalizedTag()) &&
                        oldItem.getEnglishTag().equals(newItem.getEnglishTag());
            }
        });

        ((Activity) mContext).runOnUiThread(() -> {
            filteredList = newFilteredList;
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

    public static class SerachAdapterViewHolder extends RecyclerView.ViewHolder {
        private final TextView tag_text;

        public SerachAdapterViewHolder(@NonNull View itemView) {
            super(itemView);
            tag_text = itemView.findViewById(R.id.tag_text);
        }
    }
}


