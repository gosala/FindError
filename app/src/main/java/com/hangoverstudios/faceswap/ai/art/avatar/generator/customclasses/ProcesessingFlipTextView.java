package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.core.content.res.ResourcesCompat;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Let's extend the ViewFlipper class. This class normally animates between two
 * or more views that have been added to it.
 * created by rohith 21/08/2024
 */

public class ProcesessingFlipTextView extends ViewFlipper {

    private Context mContext;
    private List<String> mflipData;

    /**
     * Let's supply two overrides of our constructor
     *
     * @param context
     */
    public ProcesessingFlipTextView(Context context) {
        super(context);
    }

    public ProcesessingFlipTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    /**
     * Let's receive context, set flip interval,padding then set in and
     * out animation
     *
     * @param context
     */


    private void init(Context context) {
        this.mContext = context;
        setFlipInterval(1605);
        setPadding(dp2px(5f), dp2px(0f), dp2px(5f), dp2px(0f));
        setInAnimation(AnimationUtils.loadAnimation(mContext, R.anim.in));
        setOutAnimation(AnimationUtils.loadAnimation(mContext, R.anim.out));
        addFlipDataLogic(getFlipTextData());
    }

    /**
     * Next thing is for us to create a method that will first receive a list
     * of flipData then flip through them via our FlipTextView.
     */


    private List<String> getFlipTextData() {
        List<String> flipTexts = new ArrayList<>();
        flipTexts.add(getContext().getString(R.string.generating_magic));
        flipTexts.add(getContext().getString(R.string.pixels_taking_shape));
        flipTexts.add(getContext().getString(R.string.ai_is_painting));
        flipTexts.add(getContext().getString(R.string.bringing_vision_to_life));
        flipTexts.add(getContext().getString(R.string.crafting_your_masterpiece));
        flipTexts.add(getContext().getString(R.string.smart_creativity_loading));
        flipTexts.add(getContext().getString(R.string.art_in_progress));
        flipTexts.add(getContext().getString(R.string.unleashing_imagination));
        flipTexts.add(getContext().getString(R.string.almost_there));
        flipTexts.add(getContext().getString(R.string.creating_brilliance));
        flipTexts.add(getContext().getString(R.string.sketching_innovation));
        flipTexts.add(getContext().getString(R.string.shaping_perfection));
        flipTexts.add(getContext().getString(R.string.building_beauty));
        flipTexts.add(getContext().getString(R.string.ai_is_at_work));
        flipTexts.add(getContext().getString(R.string.brushing_up_details));
        flipTexts.add(getContext().getString(R.string.crafting_creativity));
        flipTexts.add(getContext().getString(R.string.transforming_ideas));
        flipTexts.add(getContext().getString(R.string.imagination_in_motion));
        flipTexts.add(getContext().getString(R.string.weaving_digital_magic));
        flipTexts.add(getContext().getString(R.string.masterpiece_loading));
        flipTexts.add(getContext().getString(R.string.ai_strokes_in_progress));
        flipTexts.add(getContext().getString(R.string.turning_data_into_art));
        flipTexts.add(getContext().getString(R.string.neural_networks_designing));
        flipTexts.add(getContext().getString(R.string.shaping_digital_wonder));
        flipTexts.add(getContext().getString(R.string.pixel_perfection_coming));
        flipTexts.add(getContext().getString(R.string.crafting_perfection));
        flipTexts.add(getContext().getString(R.string.almost_ready_to_reveal));
        flipTexts.add(getContext().getString(R.string.ai_is_working_for_you));
        flipTexts.add(getContext().getString(R.string.ai_generated_beauty_unfolding));

        // Shuffle the list to randomize order
        Collections.shuffle(flipTexts);

        return flipTexts;
    }


    public void addFlipDataLogic(List<String> flipData) {
        // Remove all child views from the ViewFlipper
        removeAllViews();
        mflipData = flipData;

        for (int i = 0; i < flipData.size(); i++) {
            String currentFlipData = flipData.get(i);
            TextView textView = new TextView(mContext);
            textView.setMaxLines(3);
            textView.setText(currentFlipData);
            textView.setTextSize(18f);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            Typeface typeface = ResourcesCompat.getFont(mContext, R.font.nunito_semibold);
            textView.setTypeface(typeface);
            textView.setTextColor(Color.parseColor("#ffffff"));
            textView.setGravity(Gravity.CENTER);
            textView.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            textView.setTag(i);


            // Ensure the TextView takes full width
            ProcesessingFlipTextView.this.addView(textView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
    }


    private int dp2px(float dpValue) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpValue, mContext.getResources().getDisplayMetrics());
    }
}