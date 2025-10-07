package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class AdToRemoveWatermarkDialog {

    private final Activity activity;

    public AdToRemoveWatermarkDialog(Activity activity) {
        this.activity = activity;
    }

    public void showAdToRemoveDialog() {
        if (!activity.isFinishing()) {
            // Create BottomSheetDialog
            BottomSheetDialog watchRewaradDialog = new BottomSheetDialog(activity, R.style.TransparentBottomSheetDialogEdit);
            watchRewaradDialog.setContentView(R.layout.bottom_sheet_remove_watermark);


            // Show the dialog
            watchRewaradDialog.setCancelable(true);
            watchRewaradDialog.show();

            // Set up views and listeners
            LinearLayout watchAdandremove = watchRewaradDialog.findViewById(R.id.watchAdandremove);
            ImageView cancel_dialog = watchRewaradDialog.findViewById(R.id.cancel_dialog);
            ImageView processing = watchRewaradDialog.findViewById(R.id.processing);

            if (processing != null) {
                Glide.with(activity).asGif().load(R.drawable.remove_watermark_gif).into(processing);
            }

            if (cancel_dialog != null) {
                cancel_dialog.setOnClickListener(v -> {
                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                });
            }

            if (watchAdandremove != null) {
                watchAdandremove.setOnClickListener(view -> {
                    watchAdToRemoveWatermark();
                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                });
            }

            watchRewaradDialog.setOnCancelListener(dialogInterface -> {
                if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                    watchRewaradDialog.dismiss();
                }
            });
        }
    }

    private void watchAdToRemoveWatermark() {
        WatermarkShowRewardAd.showRewardAd(activity);
    }
}
