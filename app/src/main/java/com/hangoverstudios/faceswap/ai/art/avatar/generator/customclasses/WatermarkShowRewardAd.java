package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;


import android.app.Activity;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;

public class WatermarkShowRewardAd {

    public static void showRewardAd(Activity activity) {
        if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
            HomeActivity.homeActivity.rewardedAdloaded.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    HomeActivity.homeActivity.rewardedAdloaded.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdClicked() {
                            Log.d("RewardAd", "Ad was clicked.");
                        }

                        @Override
                        public void onAdDismissedFullScreenContent() {
                            if (HomeActivity.homeActivity != null) {
                                HomeActivity.homeActivity.rewardedAdloaded = null;
                                HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                                activity.findViewById(R.id.watermarkClose).setVisibility(View.GONE);
                            }
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                            // Handle the error
                        }

                        @Override
                        public void onAdImpression() {
                            // Handle impression
                        }

                        @Override
                        public void onAdShowedFullScreenContent() {
                            // Handle ad show
                        }
                    });
                }
            });
        }
    }
}
