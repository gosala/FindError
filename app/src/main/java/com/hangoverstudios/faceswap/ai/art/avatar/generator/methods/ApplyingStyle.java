package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;

import java.util.Objects;

public class ApplyingStyle extends AsyncTask<Void, Void, Void> {

    public static ApplyingStyle applyingStyle = new ApplyingStyle();
    public Dialog progressDialog;
    private Context mContext;
    private Activity activity;

    private ApplyingStyle() {
    }

    public ApplyingStyle(Activity activity, Context context) {
        this.mContext = context;
        this.activity = activity;
    }

    public static ApplyingStyle getInstance() {
        return applyingStyle;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        if (!activity.isFinishing()) {
            progressDialog = new Dialog(mContext);
            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setContentView(R.layout.dialog_applying_style);
            Objects.requireNonNull(progressDialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            progressDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            progressDialog.getWindow().setGravity(Gravity.CENTER);
            progressDialog.setCancelable(false);
            if (!activity.isFinishing()) {
                if (progressDialog != null && !progressDialog.isShowing()) {
                    progressDialog.show();
                }

            }
        }
    }

    @Override
    protected Void doInBackground(Void... params) {
        // Your background tasks here
        return null;
    }

    @Override
    protected void onPostExecute(Void result) {
        super.onPostExecute(result);

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isPremiumUser()) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                    }
                }, 1500);


            } else {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                        incrementVisitCountAndShowAD();
                    }
                }, 3000);
            }
        }


    }

    private void incrementVisitCountAndShowAD() {
        int visitCount = HomeScreenFilterDialogCountManeger.getVisitCount(mContext);
        visitCount++;

        HomeScreenFilterDialogCountManeger.setVisitCount(mContext, visitCount);
        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getApplyFilterBottomSheetAdCount() != -1 && RemoteValues.getRemoteValues().getApplyFilterBottomSheetAdCount() > 0) {
                if (visitCount > 0 && visitCount % RemoteValues.getRemoteValues().getApplyFilterBottomSheetAdCount() == 0) {
                    if (CommonMethods.getInstance() != null) {
                        if (!CommonMethods.getInstance().isPremiumUser()) {
                            if (RemoteValues.getRemoteValues().isInterstitialAfterApplyingFilter()) {
                                if (CommonMethods.getInstance().isCreationAdVoilention()) {
                                    CommonMethods.getInstance().setCreationAdVoilention(false);
                                } else {
                                    InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                                (Activity) mContext,
                                                () -> {

                                                }
                                        );


                                }
                            }
                        }
                    }
                } else {

                }
            }
        }

    }
}
