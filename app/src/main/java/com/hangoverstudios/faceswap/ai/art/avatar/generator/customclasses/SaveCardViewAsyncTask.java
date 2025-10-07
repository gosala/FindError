package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.util.Log;
import android.view.Gravity;
import android.view.Window;
import android.widget.ImageView;

import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class SaveCardViewAsyncTask extends AsyncTask<CardView, Void, String> {

    private final Activity targetActivity;
    private Dialog savingImageDialog;

    // Constructor to pass the activity context
    public SaveCardViewAsyncTask(Activity targetActivity) {
        this.targetActivity = targetActivity;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        // Show the dialog before starting the task
        showSavingDialog();
    }

    @Override
    protected String doInBackground(CardView... cardViews) {
        // Call the method to save the image
        if (cardViews != null && cardViews.length > 0) {
            return saveCardViewAsImage(cardViews[0]);
        }
        return "Invalid CardView.";
    }



    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (!targetActivity.isFinishing() && savingImageDialog != null && savingImageDialog.isShowing()) {
            savingImageDialog.dismiss();
        }

        if (!targetActivity.isFinishing()) {
            Intent intent = new Intent(targetActivity, Save.class);
            Log.d("savedVideoPath", "openNextActivity: " + result);
            intent.putExtra("savedVideoPath", result);
            intent.putExtra("from", "Result");
            intent.putExtra("resultFrom", "Splash");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            targetActivity.startActivity(intent);
            targetActivity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            targetActivity.finish();
        }
    }


    private void showSavingDialog() {
        if (!targetActivity.isFinishing()) {
            savingImageDialog = new Dialog(targetActivity);
            savingImageDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            savingImageDialog.setContentView(R.layout.save_image_dialog);
            savingImageDialog.setCancelable(false);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(savingImageDialog);
            }
            Window window = savingImageDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
            savingImageDialog.getWindow().setGravity(Gravity.CENTER);
            ImageView saveSavingGif = savingImageDialog.findViewById(R.id.save_saving_gif);
            if (!targetActivity.isFinishing()) {
                Glide.with(targetActivity).asGif().load(R.drawable.saving_gif).into(saveSavingGif);
            }
            savingImageDialog.show();
        }
    }

    private String saveCardViewAsImage(CardView cardView) {
        // Null check for the CardView
        if (cardView == null) {
            return "CardView is null, cannot save image.";
        }

        // Capture the CardView as a Bitmap
        Bitmap bitmap = Bitmap.createBitmap(cardView.getWidth(), cardView.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        cardView.draw(canvas);

        // Save Bitmap to file
        FileOutputStream outputStream = null;
        try {
            // Get external storage directory for saving the image
            File directory = new File(Result.pathtoSave());
            String str2 = "FS" + System.currentTimeMillis() + ".png";
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    return "Failed to create directory for image.";
                }
            }

            // Create a new file in the directory
            File file = new File(directory, str2);

            outputStream = new FileOutputStream(file);

            // Compress the bitmap to PNG format
            boolean isCompressed = bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);

            if (!isCompressed) {
                return "Failed to compress and save the image.";
            }


            // Flush and close the output stream
            outputStream.flush();
            outputStream.close();

            refreshGallery(str2);


            // Return success message as a styled string
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return "Error while saving the image: " + e.getMessage();
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void refreshGallery(String n) {
        File file = new File(Result.pathtoSave(), n);
        if (file.exists()) {
            targetActivity.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
        }
    }
}
