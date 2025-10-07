package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class FaceCasesWarningDialog {

    private final Context mContext;
    private final String dialogHeading;
    private final String headingDialogDes;
    private BottomSheetDialog dialog;

    public FaceCasesWarningDialog(Context context, String dialogHeading,String headingDialogDes) {
        this.mContext = context;
        this.dialogHeading = dialogHeading;
        this.headingDialogDes = headingDialogDes;
    }

    // Show dialog method
    public void showFaceDialog() {
        // Check if context is an Activity and is not finishing
        if (mContext instanceof Activity && !((Activity) mContext).isFinishing()) {
            dialog = new BottomSheetDialog(mContext);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_upload_photo_single_img);  // Ensure this layout exists


            // Log the dialog event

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

                dialogWindow.getAttributes().windowAnimations = R.style.DialogAnimations;

                TextView gotIt = dialog.findViewById(R.id.gotIt);
                TextView headingDialog = dialog.findViewById(R.id.headingDialog);
                TextView headDes = dialog.findViewById(R.id.headingDialogDes);
                if (headingDialog != null) {
                    headingDialog.setText(dialogHeading);
                }

                if (headDes != null) {
                    headDes.setText(headingDialogDes);
                }

                if (gotIt != null) {
                    gotIt.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (dialog != null && dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        }
                    });
                }

                dialog.show();
            }
        } else {
            Log.d("FaceCasesWarningDialog", "showFaceDialog: context is not an Activity or the Activity is finishing");
        }
    }
}
