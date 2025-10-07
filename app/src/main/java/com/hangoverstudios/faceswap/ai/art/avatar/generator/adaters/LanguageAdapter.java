package com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.LanguageSelection;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.OnLanguageSelectedListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.model.Language;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> implements OnLanguageSelectedListener {

    public static final String SHARED_PREF_NAME = "my_shared_pref";
    public static final String KEY_LANGUAGE = "chosen_language";
    public static final String KEY_LANGUAGE_CHANGED = "chosen_language_changed";
    private final List<Language> languageList; // Filtered list
    private final List<Language> fullLanguageList; // Full list for restoring after search
    private final Context context;
    private final OnLanguageSelectedListener languageSelectedListener;
    String selectedLanguageCode = "en";
    private int selectedPosition;

    public LanguageAdapter(List<Language> languageList, Context context, int defaultPosition, OnLanguageSelectedListener listener) {
        this.languageList = languageList;
        this.fullLanguageList = new ArrayList<>(languageList); // Store the original list
        this.context = context;
        this.selectedPosition = defaultPosition;
        this.languageSelectedListener = listener;
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        selectedLanguageCode = sharedPreferences.getString(KEY_LANGUAGE, "en");
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.language_select_item, parent, false);
        return new LanguageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LanguageViewHolder holder, int position) {
        if (position < 0 || position >= languageList.size()) {
            return; // Out of bounds, do nothing
        }


        Language language = languageList.get(position);


        holder.languageConvertedName.setText(language.getConvertedName());
        holder.languageEnglishName.setText(language.getEnglishName());

        String imageName = language.getLaunguageCountryIcon();

        if (imageName != null && !imageName.isEmpty()) {
            int imageResId = holder.itemView.getContext().getResources()
                    .getIdentifier(imageName, "drawable", holder.itemView.getContext().getPackageName());

            if (imageResId != 0) {
                holder.flag.setImageResource(imageResId);
            } else {
                // If drawable not found, set a default placeholder
//                holder.flag.setImageResource(R.drawable.ic_default_flag);
            }
        } else {
            // If image name is null or empty, set a default flag
//            holder.flag.setImageResource(R.drawable.ic_default_flag);
        }



        // Update the background and radio button state based on selection
        String defaultLang = selectedLanguageCode;
        if (defaultLang != null && languageList.get(position).getCode() != null) {
            if (defaultLang.equals(languageList.get(position).getCode())) {
                holder.linearLayoutOfLanguage.setBackground(ContextCompat.getDrawable(context,
                        R.drawable.search_edit_text_bg));
                holder.languageSelectRadioButton.setChecked(true);
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableAnimationInLanguageScreen()) {
                    startZoomAnimation(holder);
                }
            } else {
                holder.linearLayoutOfLanguage.setBackground(ContextCompat.getDrawable(context, R.drawable.lang_bg_def));
                holder.languageSelectRadioButton.setChecked(false);
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableAnimationInLanguageScreen()) {
                    stopZoomAnimation(holder);
                }
            }
        }

        // Click functionality for both LinearLayout and RadioButton
        holder.linearLayoutOfLanguage.setOnClickListener(v -> updateSelection(position));
        holder.languageSelectRadioButton.setOnClickListener(v -> updateSelection(position));
    }

    @Override
    public int getItemCount() {
        return languageList != null ? languageList.size() : 0;
    }

    // Method to filter and search for a language based on input
    public void filterLanguageList(String query) {
        query = query.toLowerCase(Locale.getDefault());
        languageList.clear();
        if (query.isEmpty()) {
            languageList.addAll(fullLanguageList);
        } else {
            for (Language language : fullLanguageList) {
                if (language.getConvertedName().toLowerCase(Locale.getDefault()).contains(query) || language.getEnglishName().toLowerCase(Locale.getDefault()).contains(query)) {
                    languageList.add(language); // Add matching item
                    if (LanguageSelection.languageSelection != null) {
                        LanguageSelection.languageSelection.languageNotFoundLayout.setVisibility(View.GONE);
                    }
                }

            }
        }

        if (languageList.isEmpty()) {
            if (LanguageSelection.languageSelection != null) {
                LanguageSelection.languageSelection.languageNotFoundLayout.setVisibility(View.VISIBLE);
            }
        }
        notifyDataSetChanged();
    }

    private void startZoomAnimation(LanguageViewHolder holder) {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(holder.linearLayoutOfLanguage, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(holder.linearLayoutOfLanguage, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(holder.linearLayoutOfLanguage, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(holder.linearLayoutOfLanguage, "scaleY", 1.0f, 0.9f);
        zoomOutX.setDuration(1000);
        zoomOutY.setDuration(1000);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                // Continuously loop the animation
                if (holder.getAdapterPosition() == selectedPosition) {
                    zoomAnimatorSet.start();
                }
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                // Reset the animation to default state if cancelled
                holder.linearLayoutOfLanguage.setScaleX(1.0f);
                holder.linearLayoutOfLanguage.setScaleY(1.0f);
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
                // Do nothing
            }
        });
        zoomAnimatorSet.start();
    }

    private void stopZoomAnimation(LanguageViewHolder holder) {
        holder.linearLayoutOfLanguage.animate().cancel();
        holder.linearLayoutOfLanguage.setScaleX(1.0f);
        holder.linearLayoutOfLanguage.setScaleY(1.0f);
    }

    private void updateSelection(int position) {
        if (position == selectedPosition) {
            return; // No change if the same item is clicked
        }

        int previousSelectedPosition = selectedPosition;
        selectedPosition = position;
        String selectedLanguageCode = languageList.get(selectedPosition).getCode();
        this.selectedLanguageCode = selectedLanguageCode;
        // Notify the activity
        if (languageSelectedListener != null) {
            languageSelectedListener.onLanguageSelected(selectedLanguageCode);
        }


        // Notify the LanguageSelection activity to update text
        if (LanguageSelection.languageSelection != null) {
            LanguageSelection.languageSelection.updateTextViews(selectedLanguageCode);
        }

        // Update the previous and new selected item
        notifyItemChanged(previousSelectedPosition);
        notifyItemChanged(selectedPosition);
    }


    @Override
    public void onLanguageSelected(String selectedLanguageCode) {

    }

    public static class LanguageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout linearLayoutOfLanguage;
        TextView languageConvertedName, languageEnglishName;
        RadioButton languageSelectRadioButton;
        private ImageView flag;

        public LanguageViewHolder(View itemView) {
            super(itemView);
            linearLayoutOfLanguage = itemView.findViewById(R.id.linearLayoutOfLanguage);
            languageConvertedName = itemView.findViewById(R.id.languageConvertedName);
            languageEnglishName = itemView.findViewById(R.id.languageEnglishName);
            flag = itemView.findViewById(R.id.flag);
            languageSelectRadioButton = itemView.findViewById(R.id.languageSelectRadioButton);
        }
    }
}