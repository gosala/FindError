package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ArrayListPreferenceHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PackRuntimePurchaseHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoLeftTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class NotifyDialogActivity extends AppCompatActivity {
    private CardView yesButton;
    private ImageView noButton;
    private TextView textOfNotifyDialog;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_notify_dialog);



        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        setFinishOnTouchOutside(false);

        if (android.os.Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        }

        yesButton = findViewById(R.id.yesBtn);
        noButton = findViewById(R.id.noBtn);
        textOfNotifyDialog = findViewById(R.id.textOfNotifyDialog);

        // Retrieve the intent
        Intent intent = getIntent();

        // Check if the intent or extras are null and retrieve the value safely
        String imageID = null;
        if (intent != null && intent.hasExtra("imageID")) {
            imageID = intent.getStringExtra("imageID");

            String finalImageID = imageID;
            yesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setUserClickedOnShowImageDialog(true);
                    }
                    Intent msgIntnet = getIntent();
                    String msgFrom = null;
                    if (msgIntnet != null && msgIntnet.hasExtra("msgFromFCM")) {
                        msgFrom = msgIntnet.getStringExtra("msgFromFCM");

                        Log.d("NotifyDialogActivity", "onCreate: " + msgFrom);
                        if (msgFrom != null && msgFrom.contains("The video processing is completed successfully")
                                || msgFrom != null && msgFrom.contains("The image processing is completed successfully")
                                || msgFrom != null && msgFrom.contains("The baby prediction is completed successfully")) {

                            if (msgFrom!=null && msgFrom.contains("The baby prediction is completed successfully")){
                                if (CommonMethods.getInstance()!=null){
                                    CommonMethods.getInstance().setAiBabySwap(true);
                                }
                            }else{
                                if (CommonMethods.getInstance()!=null){
                                    CommonMethods.getInstance().setAiBabySwap(false);
                                }
                            }
                            if (Splash.splashInstance != null) {
                                Splash.splashInstance.finish();
                            }
                            Intent intent = new Intent(getApplicationContext(), Result.class);
                            intent.putExtra("resultImageId", finalImageID);
                            startActivity(intent);

                            finish();
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);

                        } else if (msgFrom != null && msgFrom.contains("The image packs processing is completed successfully")) {
                            handleImagePacksProcessing(msgFrom);
                        }

                    }


                }
            });


        }

        Intent msgIntnet = getIntent();
        String msgFrom = null;
        if (msgIntnet != null && msgIntnet.hasExtra("msgFromFCM")) {
            msgFrom = msgIntnet.getStringExtra("msgFromFCM");
            Log.d("NotifyDialogActivity", "onCreate: " + msgFrom);
            if (msgFrom != null && msgFrom.contains("The video processing is completed successfully")) {
                if (CommonMethods.getInstance() != null) {
                    int freevisitCount = FreeVideoTrialCountManager.getVisitCount(this);
                    if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 &&
                            RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                        if (freevisitCount <= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                            int leftCount = FreeVideoLeftTrialCountManager.getVisitCount(this);
                            if (leftCount > 0) {
                                leftCount--;
                                FreeVideoLeftTrialCountManager.setVisitCount(this, leftCount);
                                Log.d("LEFTCOUNT", "after decrement: " + leftCount);
                            } else {
                                Log.d("LEFTCOUNT", "No left counts to decrement");
                            }
                        } else {
                            Log.d("LEFTCOUNT", "Free visit count exceeds the allowed trial count.");
                        }
                    }
                    CommonMethods.getInstance().setVideoSwap(true);
                }
                textOfNotifyDialog.setText(R.string.the_video_has_been_processed_and_is_now_ready);
            } else {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setVideoSwap(false);
                }
            }

        }


        noButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }


    // face packs code..
    private String[] getPlaceholderImages() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedGender() != null) {
            if (CommonMethods.getInstance().getSelectedGender().equals("Male")) {
                return new String[]{"pack_dummy_m_1", "pack_dummy_m_2", "pack_dummy_m_3", "pack_dummy_m_4", "pack_dummy_m_5", "pack_dummy_m_6", "pack_dummy_m_7", "pack_dummy_m_8", "pack_dummy_m_9", "pack_dummy_m_10", "pack_dummy_m_11", "pack_dummy_m_12", "pack_dummy_m_13", "pack_dummy_m_14"};
            } else {
                return new String[]{"pack_dummy_w_1", "pack_dummy_w_2", "pack_dummy_w_3", "pack_dummy_w_4", "pack_dummy_w_5", "pack_dummy_w_6", "pack_dummy_w_7", "pack_dummy_w_8", "pack_dummy_w_9", "pack_dummy_w_10", "pack_dummy_w_11", "pack_dummy_w_12", "pack_dummy_w_13", "pack_dummy_w_14"};
            }
        }
        return new String[0];
    }

    private int getPackImageTotalCount() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTotalPackItemCount() != null) {
            return Integer.parseInt(CommonMethods.getInstance().getTotalPackItemCount());
        }
        return 14; // Default count if not available
    }

    private void handleImagePacksProcessing(String message) {

        RemoteValues remoteValues = RemoteValues.getRemoteValues();
        if (remoteValues != null && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() != -1 && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() > 0) {
            if (remoteValues != null && remoteValues.getFaceSwapTokenUrl() != null) {
                synchronized (this) {
                    ArrayList<String> imageList = new ArrayList<>();
                    ArrayList<String> beforePurchaseList = new ArrayList<>();
                    String[] images = message.substring(message.indexOf("[") + 1, message.indexOf("]")).replace("'", "").split(", ");
                    for (String image : images) {
                        imageList.add(remoteValues.getFaceSwapTokenUrl() + image);
                        beforePurchaseList.add(remoteValues.getFaceSwapTokenUrl() + image);
                    }
                    Log.d("imageList", "before adding the data FCM  : " + imageList.size());
                    if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().afterPurchaseMadeCall()) {
                        Log.d("imageList", "before added data  : " + beforePurchaseList);
                        ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(this);
                         CommonMethods.getInstance().setFacePackResultArraylistBeforePurchase(beforePurchaseList);
                    }

                    new Handler(Looper.getMainLooper()).post(() -> {

                        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().afterPurchaseMadeCall()) {

                            Log.d("imageList", "after paid also block executing");

                            String[] placeholderImages = getPlaceholderImages();
                            ArrayList<String> placeholderList = new ArrayList<>(Arrays.asList(placeholderImages));
                            Collections.shuffle(placeholderList);
                            placeholderList.toArray(placeholderImages);

                            int packImageTotalCount = getPackImageTotalCount();
                            int currentSize = imageList.size();
                            int placeholdersNeeded = Math.min(packImageTotalCount - currentSize, placeholderImages.length);

                            for (int i = 0; i < placeholdersNeeded; i++) {
                                imageList.add(placeholderImages[i]);
                                Log.d("finalData", "afterAdded : " + imageList.size());
                            }

                            Log.d("finalData", "finalCount : " + imageList);

                            ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(NotifyDialogActivity.this);

                            ArrayList<String> finalArraylistOfafterPack = new ArrayList<>();
                            if (PackRuntimePurchaseHandler.getInstance(NotifyDialogActivity.this).isPackRuntimePurchased()) {
                                if (handler.getStringArrayList() != null) {
                                    finalArraylistOfafterPack.addAll(handler.getStringArrayList());
                                }
                                PackRuntimePurchaseHandler.getInstance(NotifyDialogActivity.this).setPackRuntimePurchased(NotifyDialogActivity.this, false);
                                finalArraylistOfafterPack.addAll(imageList);

                                Log.d("checkFacePackBagroundnoti", "A  : " + finalArraylistOfafterPack);

                            } else {
                                Log.d("checkFacePackBagroundnoti", "B  : " + finalArraylistOfafterPack);
                                finalArraylistOfafterPack.addAll(imageList);
                            }

                            int urlCount = 0;
                            for (String url : finalArraylistOfafterPack) {
                                if (url.startsWith("http") || url.startsWith("https")) {
                                    urlCount++;
                                }
                            }

                            if (urlCount > 6) {
                                CommonMethods.getInstance().setFacePackNotificationPurchasedUser(true);
                            } else {
                                CommonMethods.getInstance().setFacePackNotificationPurchasedUser(false);
                            }
                            CommonMethods.getInstance().setFacePackResultArraylist(finalArraylistOfafterPack);


                        }

                        Intent intent = new Intent(this, FacePackResultActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                        startActivity(intent, options.toBundle());

                    });

                    finish();
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);

                }
            }

        }

    }
}