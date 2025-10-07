package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

public class UploadPhotoWarningDialog {

    private final Context mContext;
    private BottomSheetDialog dialog;

    public UploadPhotoWarningDialog(Context context) {
        this.mContext = context;
    }


    // Show dialog method
    public void showTutorialDialog() {
        if (!((Activity) mContext).isFinishing()) {
            dialog = new BottomSheetDialog(mContext);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_bottomsheet_user_photo_upload_warning);  // Ensure this layout exists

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

                TextView gotIt = dialog.findViewById(R.id.gotIt);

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


}
