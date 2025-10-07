package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentManager;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter.FacePackResultAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackapibprocessing.FacePackBottomProcessesing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;


public class PurchaseSuccessDialog {

    private final Activity activity;
    private final FragmentManager fragmentManager;
    private Dialog dialog;
    private FacePackResultAdapter facePackResultAdapter;

    public PurchaseSuccessDialog(Activity activity, FragmentManager fragmentManager, FacePackResultAdapter facePackResultAdapter) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null");
        }
        if (fragmentManager == null) {
            throw new IllegalArgumentException("FragmentManager cannot be null");
        }

        if (facePackResultAdapter == null) {
            throw new IllegalArgumentException("Adapter cannot be null");
        }
        this.activity = activity;
        this.fragmentManager = fragmentManager;
        this.facePackResultAdapter = facePackResultAdapter;
    }

    public void show() {
        if (activity != null && !activity.isFinishing()) {
            activity.runOnUiThread(() -> {
                dialog = new Dialog(activity);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.dialog_purchase_success);
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    dialog.getWindow().setGravity(Gravity.CENTER);
                    dialog.getWindow().setWindowAnimations(R.style.RatingDialogAnimation);
                }
                final CardView viewCollectionID = dialog.findViewById(R.id.viewCollection);
                if (viewCollectionID != null) {
                    setupYesButton(viewCollectionID);
                }
                dialog.setCancelable(false);
                dialog.show();
            });
        }
    }

    private void setupYesButton(CardView yesBtn) {
        if (yesBtn != null) {
            yesBtn.setOnClickListener(v -> {
                if (activity != null && !activity.isFinishing()) {
                    if (dialog != null && dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }
                if (fragmentManager != null) {

                    PackRuntimePurchaseHandler.getInstance(activity).setPackRuntimePurchased(activity, true);

                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTotalPackItemCount() != null) {
                        CommonMethods.getInstance().setFreePackCountUpto(CommonMethods.getInstance().getTotalPackItemCount());
                        CommonMethods.getInstance().setAfterPurchaseMadeCall(true);
                        CommonMethods.getInstance().setPurchasedPack(true);
                        if (FacePackResultActivity.facePackResultActivityInstance != null && FacePackResultActivity.facePackResultActivityInstance.facePackRec != null) {
                            FacePackResultActivity.facePackResultActivityInstance.facePackRec.setVisibility(View.GONE);
                            FacePackResultActivity.facePackResultActivityInstance.linLayPack.setVisibility(View.VISIBLE);
                        }
                        Log.d("ROHITHCHECKPOINTS", "yyyyyyyyyyyy: ");


                    } else {
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setAfterPurchaseMadeCall(true);
                            CommonMethods.getInstance().setPurchasedPack(true);
                        }
                        Log.d("ROHITHCHECKPOINTS", "xxxx: ");
                    }


                    String tag = "packProcessesingForPremiumUser";
                    FacePackBottomProcessesing facePackBottomProcessesing = new FacePackBottomProcessesing();
                    facePackBottomProcessesing.show(fragmentManager, tag);


                } else {

                    Log.d("ROHITHCHECKPOINTS", "zzzzzzzzzzzzzz: ");
                }
            });
        }
    }
}
