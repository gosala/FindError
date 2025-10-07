package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.myTouch.MultiTouchListener2;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FacePackIndividualResultImage extends AppCompatActivity {

    static ArrayList<Integer> watchAdArray = new ArrayList<>();
    public FirebaseAnalytics mFirebaseAnaytics;
    int position = 0;
    private ImageView outputImage, backFpackPreview;
    private LinearLayout watermarkClosePack;
    private List<String> imageList;
    private String selectedImagePostion;
    private CardView savePackImage;
    private TextView generatePackTextView;
    private String saveImagePath;
    FrameLayout ad_view_banner_face_single_res;

    public String getSaveImagePath() {
        return saveImagePath;
    }

    public void setSaveImagePath(String saveImagePath) {
        this.saveImagePath = saveImagePath;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_face_pack_individual_result_image);

        setStatusBarBackground();
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);


        outputImage = findViewById(R.id.outputImage);
        backFpackPreview = findViewById(R.id.backFpackPreview);
        watermarkClosePack = findViewById(R.id.watermarkClosePack);
        savePackImage = findViewById(R.id.savePackImage);
        generatePackTextView = findViewById(R.id.generatePack);
        ad_view_banner_face_single_res = findViewById(R.id.ad_view_banner_face_single_res);


        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selectItemUrl")) {
            imageList = intent.getStringArrayListExtra("imageList");
            selectedImagePostion = intent.getStringExtra("selectItemUrl");
            if (selectedImagePostion != null && imageList != null && !imageList.isEmpty()) {
                position = imageList.indexOf(selectedImagePostion);
            }

            Log.d("selectItemUrl", "onCreate: " + selectedImagePostion);
            if (selectedImagePostion != null) {
                Glide.with(this).load(selectedImagePostion).into(outputImage);
            }

            MultiTouchListener2 multiTouchListener2view = new MultiTouchListener2(this, outputImage);
            outputImage.setOnTouchListener(multiTouchListener2view);

            watermarkClosePack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    adtoremove(position);
                }
            });

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().watchedRewardAdInIndivusalActivity()) {
                watermarkClosePack.setVisibility(View.GONE);
            }

            if (watchAdArray.contains(position)) {
                watermarkClosePack.setVisibility(View.GONE);
            } else {
                watermarkClosePack.setVisibility(View.VISIBLE);
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().purchasedPack() || CommonMethods.getInstance() != null && CommonMethods.getInstance().isFacePackNotificationPurchasedUser()) {
                watermarkClosePack.setVisibility(View.GONE);
            }


            savePackImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (generatePackTextView.getText().equals(getString(R.string.share_pack_image))) {
                        if (getSaveImagePath() != null) {
                            shareImage(getSaveImagePath());
                        } else {
                            Log.d("PackShare", "onClick: failed ");
                        }
                        return;
                    }
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFacePackSelectedCatName() != null) {
                        String cat_name = CommonMethods.getInstance().getFacePackSelectedCatName();
                        if (watermarkClosePack.getVisibility() == View.VISIBLE) {
                            saveImageWithWatermark(selectedImagePostion);
                        } else {
                            saveImage(selectedImagePostion);
                        }
                    }

                }
            });

            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (Splash.splashInstance != null) {
                    Splash.splashInstance.bannerAdShowNormal(ad_view_banner_face_single_res);
                }
            }else{
                ad_view_banner_face_single_res.setVisibility(View.INVISIBLE);
            }

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPurchasedPackedSaveClick()) {
                savePackImage.setForeground(new ColorDrawable(ContextCompat.getColor(FacePackIndividualResultImage.this, R.color.shade)));
                savePackImage.setClickable(false);
            }

        }


        backFpackPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });

        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isPremiumUser()) {
                watermarkClosePack.setVisibility(View.GONE);
            } else {
                if (CommonMethods.getInstance().isVideoSwap()) {
                    watermarkClosePack.setVisibility(View.GONE);
                }
            }
        }
    }

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }


    @Override
    protected void onResume() {
        super.onResume();
    }

    private void adtoremove(int postion) {
        if (!isFinishing()) {
            Dialog watchRewaradDialog = new Dialog(FacePackIndividualResultImage.this);
            watchRewaradDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            watchRewaradDialog.setContentView(R.layout.ask_to_watch_ad_watermark);
            Window window = watchRewaradDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }
            watchRewaradDialog.getWindow().setGravity(Gravity.CENTER);
            watchRewaradDialog.setCancelable(true);
            watchRewaradDialog.show();
            LinearLayout watchAdandremove = watchRewaradDialog.findViewById(R.id.watchAdandremove);
            ImageView cancel_dialog = watchRewaradDialog.findViewById(R.id.cancel_dialog);
            ImageView processing = watchRewaradDialog.findViewById(R.id.processing);
            Glide.with(this).asGif().load(R.drawable.remove_watermark_gif).into(processing);
            cancel_dialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });

            watchAdandremove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    savePackImage.setForeground(null);
                    watchAdtoremowatrmark(postion);
                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });

            watchRewaradDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface dialogInterface) {

                    if (watchRewaradDialog != null && watchRewaradDialog.isShowing()) {
                        watchRewaradDialog.dismiss();
                    }
                }
            });
        }
    }

    private void watchAdtoremowatrmark(int position) {
        if (Splash.splashInstance != null) {
            showRewardAdHere(Splash.splashInstance.rewardedAdloaded, FacePackIndividualResultImage.this, position);
        }
    }

    private void exitDialog() {
        if (!isFinishing()) {

            Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_confirmation);
            Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
            dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;
            final CardView yes = dialog.findViewById(R.id.yesBtn);
            final CardView no = dialog.findViewById(R.id.noBtn);
            final FrameLayout nativeAd = dialog.findViewById(R.id.native_ad_confirmation);
            final TextView textOnExitDialog = dialog.findViewById(R.id.textOnExitDialog);
            textOnExitDialog.setText(R.string.to_prevent_losing_your_images_save_them_before_exiting);

            if (CommonMethods.getInstance() != null) {
                if (!CommonMethods.getInstance().isPremiumUser()) {
                    if (RemoteValues.getRemoteValues() != null && CommonMethods.getInstance() != null && RemoteValues.getRemoteValues().isExitNative()) {
                            CommonMethods.getInstance().loadNativeAd(FacePackIndividualResultImage.this, nativeAd);

                    } else {
                        nativeAd.setVisibility(View.GONE);
                    }
                } else {
                    nativeAd.setVisibility(View.GONE);
                }
            }

            if (yes != null) {
                yes.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                        finish();
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    }

                });
            }

            if (no != null) {
                no.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (no != null) {
                            no.setSelected(true);
                        }
                        if (dialog != null && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    }
                });
            }
            dialog.show();
        }
    }

    private void setStatusBarBackground() {
        Window window = getWindow();
        Drawable background = ContextCompat.getDrawable(this, R.drawable.status_bar_gradient);
        window.setStatusBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }

        if (background != null) {
            window.getDecorView().setBackground(background);
        }
    }

    @Override
    public void onBackPressed() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPurchasedPackedSaveClick() || CommonMethods.getInstance() != null && CommonMethods.getInstance().isFacePackNotificationPurchasedUser()) {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            if (generatePackTextView.getText().equals(getString(R.string.share_pack_image))) {
                Log.d("OnPackIndBack", "onBackPressed: 1");
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            } else {
                Log.d("OnPackIndBack", "onBackPressed: 1");
                exitDialog();
            }
        }
    }

    private void saveImage(String imageUrl) {
        Glide.with(FacePackIndividualResultImage.this).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                try {
                    File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "FacePack");
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }

                    String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
                    File file = new File(directory, fileName);
                    FileOutputStream out = new FileOutputStream(file);
                    resource.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    out.flush();
                    out.close();

                    setSaveImagePath(file.getAbsolutePath());

                    MediaScannerConnection.scanFile(FacePackIndividualResultImage.this, new String[]{file.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                        @Override
                        public void onScanCompleted(String path, Uri uri) {

                            // File has been scanned and added to the gallery
                        }
                    });

                    generatePackTextView.setText(R.string.share_pack_image);

                    generatePackTextView.setBackground(ContextCompat.getDrawable(FacePackIndividualResultImage.this, R.drawable.play_store_bg));
                    Toast.makeText(FacePackIndividualResultImage.this, R.string.pack_photo_saved_successfully, Toast.LENGTH_SHORT).show();

                } catch (IOException e) {
                    Log.d("whileSavingGotAnIssue", "onResourceReady: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        });
    }

    private void saveImageWithWatermark(String imageUrl) {
        Glide.with(FacePackIndividualResultImage.this).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                try {
                    Bitmap watermark = BitmapFactory.decodeResource(getResources(), R.drawable.watermark);

                    int width = 200;
                    int height = 90;
                    Bitmap scaledWatermark = Bitmap.createScaledBitmap(watermark, width, height, false);

                    // Create a new bitmap with the same dimensions as the original
                    Bitmap newBitmap = Bitmap.createBitmap(resource.getWidth(), resource.getHeight(), resource.getConfig());
                    Canvas canvas = new Canvas(newBitmap);
                    Paint paint = new Paint();

                    // Draw the original image
                    canvas.drawBitmap(resource, 0, 0, paint);

                    // Calculate the position for the watermark
                    int paddingRight = (int) (30 * getResources().getDisplayMetrics().density);
                    int paddingBottom = (int) (30 * getResources().getDisplayMetrics().density);
                    int left = resource.getWidth() - scaledWatermark.getWidth() - paddingRight;
                    int top = resource.getHeight() - scaledWatermark.getHeight() - paddingBottom;

                    // Draw the watermark
                    canvas.drawBitmap(scaledWatermark, left, top, paint);

                    // Save the new image
                    File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "FacePack");
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }

                    String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
                    File file = new File(directory, fileName);

                    setSaveImagePath(file.getAbsolutePath());

                    FileOutputStream out = new FileOutputStream(file);
                    newBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    out.flush();
                    out.close();

                    MediaScannerConnection.scanFile(FacePackIndividualResultImage.this, new String[]{file.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                        @Override
                        public void onScanCompleted(String path, Uri uri) {
                        }
                    });

                    generatePackTextView.setText(R.string.share_pack_image);
                    generatePackTextView.setBackground(ContextCompat.getDrawable(FacePackIndividualResultImage.this, R.drawable.play_store_bg));
                    Toast.makeText(FacePackIndividualResultImage.this, R.string.pack_photo_saved_successfully, Toast.LENGTH_SHORT).show();

                } catch (IOException e) {
                    Log.d("whileSavingGotAnIssue", "onResourceReady: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        });
    }


    //share image
    private void shareImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            Toast.makeText(FacePackIndividualResultImage.this, R.string.image_path_is_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            Toast.makeText(FacePackIndividualResultImage.this, "Image file not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri;
        try {
            // Build the share message
            String packageName = getPackageName();
            String appName = getResources().getString(R.string.app_name);
            String shareMessage = "I am using " + appName + ". Install from Play Store: ";
            shareMessage += "https://play.google.com/store/apps/details?id=" + packageName;

            // For Android 7.0 and above, use FileProvider
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                uri = FileProvider.getUriForFile(this, this.getPackageName() + ".fileprovider", file);
            } else {
                uri = Uri.fromFile(file);
            }

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/*");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share Image"));
        } catch (Exception e) {
            Log.e("ShareImageError", "Error while sharing the image: " + e.getMessage());
            Toast.makeText(FacePackIndividualResultImage.this, "Failed to share the image", Toast.LENGTH_SHORT).show();
        }
    }


    public void showRewardAdHere(RewardedAd rewardedAd, Activity activity, int position) {
        if (rewardedAd != null) {
            rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    {
                        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdClicked() {
                                Log.d(TAG, "Ad was clicked.");
                            }

                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (HomeActivity.homeActivity != null) {
                                    HomeActivity.homeActivity.rewardedAdloaded = null;
                                    HomeActivity.homeActivity.loadAndStoreTheRewardAd();
                                }

                                generatePackTextView.setText(R.string.save_image);
                                generatePackTextView.setBackground(ContextCompat.getDrawable(FacePackIndividualResultImage.this, R.drawable.new_btn_gradient));

                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setWatchedRewardAdInIndivusalActivity(true);
                                }
                                watchAdArray.add(position);
                                savePackImage.setEnabled(true);
                                watermarkClosePack.setVisibility(View.GONE);
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {

                            }

                            @Override
                            public void onAdImpression() {

                            }

                            @Override
                            public void onAdShowedFullScreenContent() {

                            }
                        });
                    }
                }
            });
        }
    }

}