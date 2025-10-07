package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FlipTextView;

import java.util.ArrayList;
import java.util.List;

public class TutorialDialog {

    private BottomSheetDialog dialog;
    private final Context mContext;
    private ImageView help;

    public TutorialDialog(Context context) {
        this.mContext = context;
    }

    private List<String> getFlipTextData() {
        List<String> flipTexts = new ArrayList<>();
        flipTexts.add(mContext.getString(R.string.select_avatar_to_swap));
        flipTexts.add(mContext.getString(R.string.upload_photo_from_camera_or_gallery));
        flipTexts.add(mContext.getString(R.string.select_photo_from_gallery));
        flipTexts.add(mContext.getString(R.string.click_on_generate_button));
        flipTexts.add(mContext.getString(R.string.wait_1));
        flipTexts.add(mContext.getString(R.string.you_will_get_result));

        return flipTexts;
    }

    // Show dialog method
    public void showTutorialDialog() {
        if (!((Activity) mContext).isFinishing()) {
            dialog = new BottomSheetDialog(mContext);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.how_to_use_app);  // Ensure this layout exists
            // Get the dialog's window
            Window dialogWindow = dialog.getWindow();
            if (dialogWindow != null) {
                dialogWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                // Set full screen height
                View bottomSheet = dialogWindow.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet != null) {
                    BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                    behavior.setPeekHeight(ViewGroup.LayoutParams.MATCH_PARENT);
                    behavior.setHideable(true);
                    behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                }

                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().hideSystemUIForDialog(dialog);
                }
                dialogWindow.getAttributes().windowAnimations = R.style.DialogAnimations;

                // Additional setup for the dialog
                TextView gotIt = dialog.findViewById(R.id.gotIt);
                VideoView videoView = dialog.findViewById(R.id.videoView);
                FlipTextView flipTextViewStepsToUse = dialog.findViewById(R.id.flipTextViewStepsToUse);
                playVideo(videoView);

                assert flipTextViewStepsToUse != null;
                flipTextViewStepsToUse.addFlipDataLogic(mContext, getFlipTextData());
                flipTextViewStepsToUse.startFlipping();

                assert gotIt != null;
                gotIt.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    }
                });
                dialog.show();
            }
        } else {
            Log.d("tutorialDialog", "showTutorialDialog: failed");
        }
    }

    private void playVideo(VideoView videoView) {
        String videoPath = "android.resource://" + mContext.getPackageName() + "/" + R.raw.tuto_video;
        videoView.setVideoURI(Uri.parse(videoPath));
        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mediaPlayer) {
                videoView.start();
            }
        });

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                resetVideo(videoView);
            }
        });

        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mediaPlayer, int what, int extra) {
                return true;
            }
        });
    }

    private void resetVideo(VideoView videoView) {
        videoView.seekTo(0);
        videoView.start();
    }

}
