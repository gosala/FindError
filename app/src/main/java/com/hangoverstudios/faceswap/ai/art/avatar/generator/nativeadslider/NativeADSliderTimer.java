package com.hangoverstudios.faceswap.ai.art.avatar.generator.nativeadslider;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.viewpager.widget.ViewPager;

import java.util.ArrayList;
import java.util.TimerTask;

public class NativeADSliderTimer extends TimerTask {

    private static final String TAG = "NativeADSliderTimer";

    private Context activity;
    private ViewPager viewPager;
    private ArrayList<NativeAdSliderModel> nativeAdSliderModels;

    // Default constructor
    public NativeADSliderTimer() {
    }

    // Parameterized constructor
    public NativeADSliderTimer(Context activity, ViewPager viewPager, ArrayList<NativeAdSliderModel> nativeAdSliderModels) {
        this.activity = activity;
        this.viewPager = viewPager;
        this.nativeAdSliderModels = nativeAdSliderModels;
    }

    @Override
    public void run() {
        if (activity == null || viewPager == null || nativeAdSliderModels == null) {
            Log.w(TAG, "One or more required components are null. Skipping execution.");
            return;
        }

        if (!(activity instanceof Activity)) {
            Log.e(TAG, "Context provided is not an instance of Activity. Skipping execution.");
            return;
        }

        ((Activity) activity).runOnUiThread(() -> {
            try {
                int currentItem = viewPager.getCurrentItem();
                int totalItems = nativeAdSliderModels.size();

                if (totalItems == 0) {
                    Log.w(TAG, "No items available in nativeAdSliderModels. Skipping execution.");
                    return;
                }

                if (currentItem < totalItems - 1) {
                    viewPager.setCurrentItem(currentItem + 1);
                } else {
                    viewPager.setCurrentItem(0);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error occurred during slider update: " + e.getMessage(), e);
            }
        });
    }
}
