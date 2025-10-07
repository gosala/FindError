package com.hangoverstudios.faceswap.ai.art.avatar.generator.serach;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.util.List;

public class TagAdapter extends RecyclerView.Adapter<TagAdapter.TagViewHolder> {

    private final Context context;
    private final List<String> tags;
    private final List<String> entags;
    private final OnTagClickListener listener;

    public interface OnTagClickListener {
        void onTagClick(String tag);
    }

    public TagAdapter(Context context, List<String> tags, List<String> entags, OnTagClickListener listener) {
        this.context = context;
        this.tags = tags;
        this.entags = entags;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tag, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        String tag = tags.get(position);
        String entag = entags.get(position);

        holder.tagView.setText(tag);
        holder.tagView.setBackgroundResource(R.drawable.rounded_border_text_view);
        holder.tagView.setPadding(20, 16, 20, 16);
        holder.tagView.setTextColor(Color.WHITE);
        holder.tagView.setTextSize(16);
        Typeface typeface = ResourcesCompat.getFont(context, R.font.nunito_semibold);
        holder.tagView.setTypeface(typeface, Typeface.NORMAL);

        holder.itemView.setOnClickListener(v -> listener.onTagClick(entag));
    }

    @Override
    public int getItemCount() {
        return tags.size();
    }

    static class TagViewHolder extends RecyclerView.ViewHolder {
        TextView tagView;

        public TagViewHolder(@NonNull View itemView) {
            super(itemView);
            tagView = itemView.findViewById(R.id.tag_text);
        }
    }
}
