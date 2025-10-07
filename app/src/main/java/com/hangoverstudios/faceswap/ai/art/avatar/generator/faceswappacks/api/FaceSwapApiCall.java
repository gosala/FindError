package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.api;

import android.app.Activity;
import android.os.AsyncTask;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

public class FaceSwapApiCall extends AsyncTask<Void, Void, String> {

    private FacePackApiHandler apiHandler;
    private Activity activity;

    public FaceSwapApiCall(Activity activity) {
        this.activity = activity;
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().afterPurchaseMadeCall()) {
            if (CommonMethods.getInstance().getTotalPackItemCount() != null) {
                CommonMethods.getInstance().setFreePackCountUpto(CommonMethods.getInstance().getTotalPackItemCount());
                CommonMethods.getInstance().setAfterPurchaseMadeCall(true);
            }
        }
    }

    public FaceSwapApiCall() {

    }

    @Override
    protected void onPreExecute() {

    }


    @Override
    protected String doInBackground(Void... voids) {
        apiHandler = FacePackApiHandler.getInstance();
        String sourceImgPath = "";
        String userImageName = "";
        String gender = "";
        String packName = "";
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getUserSelectedPathForPack() != null) {
                sourceImgPath = CommonMethods.getInstance().getUserSelectedPathForPack();
            }
            if (CommonMethods.getInstance().getUserSelectedImageName() != null) {
                userImageName = CommonMethods.getInstance().getUserSelectedImageName();
            }

            if (CommonMethods.getInstance().getSelectedGender() != null && CommonMethods.getInstance().getFacePackSelectedCatName() != null) {
                gender = CommonMethods.getInstance().getSelectedGender();
                packName = CommonMethods.getInstance().getFacePackSelectedCatName();
                apiHandler.makeRequest(userImageName, sourceImgPath, gender, activity);
            }

        }
        return null;
    }

    @Override
    protected void onPostExecute(String result) {
    }

}
