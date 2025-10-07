package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.core.content.res.ResourcesCompat;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Tutorial;

import java.util.List;

/**
 * Let's extend the ViewFlipper class. This class normally animates between two
 * or more views that have been added to it.
 * created by rohith 21/08/2024
 */
public class FlipTextView extends ViewFlipper {

    private Context mContext;
    private List<String> mflipData;

    /**
     * Let's supply two overrides of our constructor
     *
     * @param context
     */
    public FlipTextView(Context context) {
        super(context);
    }

    public FlipTextView(Context context, AttributeSet attrs) {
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
    }

    /**
     * Next thing is for us to create a method that will first receive a list
     * of flipData then flip through them via our FlipTextView.
     *
     * @param flipData
     */
    public void addFlipDataLogic(List<String> flipData) {
        //let's remove all child views from the ViewGroup.
        removeAllViews();
        mflipData = flipData;
        for (int i = 0; i < flipData.size(); i++) {
            String currentFlipData = flipData.get(i);
            // Let's Build a Tetview based on the content of the announcement
            TextView textView = new TextView(mContext);
            textView.setMaxLines(3);
            textView.setText(currentFlipData);
            if (this.mContext != null && this.mContext instanceof Tutorial || this.mContext != null && this.mContext instanceof Processing) {
                textView.setTextSize(20f);
            } else {
                textView.setTextSize(13f);
            }
            textView.setEllipsize(TextUtils.TruncateAt.END);
            Typeface typeface = ResourcesCompat.getFont(mContext, R.font.nunito_semibold);
            textView.setTypeface(typeface);
            textView.setTextColor(Color.parseColor("#ffffff"));
            textView.setGravity(Gravity.CENTER);
            textView.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            // Let's set the location of the announcement to the textView tag.
            textView.setTag(i);
            // Let's add the announcement to the ViewFlipper

            Log.d("checkDefault", "addFlipDataLogic: 222");
            FlipTextView.this.addView(textView, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));


        }
    }


    public void addFlipDataLogic(List<String> flipData, Context mContext) {
        //let's remove all child views from the ViewGroup.
        removeAllViews();
        mflipData = flipData;
        for (int i = 0; i < flipData.size(); i++) {
            String currentFlipData = flipData.get(i);
            // Let's Build a Tetview based on the content of the announcement
            TextView textView = new TextView(mContext);
            textView.setMaxLines(3);
            textView.setText(currentFlipData);
            if (this.mContext != null && this.mContext instanceof Tutorial || this.mContext != null && this.mContext instanceof Processing) {
                textView.setTextSize(20f);
            } else {
                textView.setTextSize(13f);
            }
            textView.setEllipsize(TextUtils.TruncateAt.END);
            Typeface typeface = ResourcesCompat.getFont(mContext, R.font.nunito_semibold);
            textView.setTypeface(typeface);
            textView.setTextColor(Color.parseColor("#ffffff"));
            textView.setGravity(Gravity.CENTER);
            textView.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            // Let's set the location of the announcement to the textView tag.
            textView.setTag(i);
            // Let's add the announcement to the ViewFlipper
            FlipTextView.this.addView(textView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            Log.d("checkDefault", "addFlipDataLogic: 1111");

        }
    }

    public void addFlipDataLogic(Context mContext, List<String> flipData) {
        //let's remove all child views from the ViewGroup.
        removeAllViews();
        mflipData = flipData;
        for (int i = 0; i < flipData.size(); i++) {
            String currentFlipData = flipData.get(i);
            // Let's Build a Tetview based on the content of the announcement
            TextView textView = new TextView(mContext);
            textView.setMaxLines(3);
            textView.setText(currentFlipData);
            textView.setTextSize(20f);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            Typeface typeface = ResourcesCompat.getFont(mContext, R.font.nunito_semibold);
            textView.setTypeface(typeface);
            textView.setTextColor(Color.parseColor("#ffffff"));
            textView.setGravity(Gravity.CENTER);
            textView.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            // Let's set the location of the announcement to the textView tag.
            textView.setTag(i);
            // Let's add the announcement to the ViewFlipper
            FlipTextView.this.addView(textView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            Log.d("checkDefault", "addFlipDataLogic: 1111");

        }
    }


    private int dp2px(float dpValue) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpValue, mContext.getResources().getDisplayMetrics());
    }
}
