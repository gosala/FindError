package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

import java.util.Objects;

public class LoadingDataDialog {

    private static LoadingDataDialog instance;
    private Dialog progressDialog;
    private Context mContext;
    private Activity activity;

    private LoadingDataDialog() {
        // Private constructor to enforce singleton pattern
    }

    public static synchronized LoadingDataDialog getInstance() {
        if (instance == null) {
            instance = new LoadingDataDialog();
        }
        return instance;
    }

    public void showDialog(Activity activity, Context context) {
        this.mContext = context;
        this.activity = activity;

        if (progressDialog == null || !progressDialog.isShowing()) {
            progressDialog = new Dialog(mContext);
            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setContentView(R.layout.loading_api_data);
            Objects.requireNonNull(progressDialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            progressDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            progressDialog.getWindow().setGravity(Gravity.CENTER);
            progressDialog.setCancelable(true);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(progressDialog);
            }
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                try {
                    progressDialog.show();
                } catch (Exception e) {
                    Log.e("LoadingDataDialog", "Error showing dialog", e);
                }
            }
        }
    }

    public void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            try {
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    progressDialog.dismiss();
                }
            } catch (final IllegalArgumentException e) {
                Log.e("LoadingDataDialog", "Error dismissing dialog", e);
            } finally {
                progressDialog = null;
                Log.d("LoadingDataDialog", "Dialog dismissed.");
            }
        } else {
            Log.d("LoadingDataDialog", "Dialog is not showing.");
        }
    }
}
