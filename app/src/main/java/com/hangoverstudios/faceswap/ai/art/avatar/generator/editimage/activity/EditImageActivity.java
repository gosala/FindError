package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.activity;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AdToRemoveWatermarkDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ExitDialogEdit;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SaveCardViewAsyncTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act.BackgroundFragEdit;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act.RemoveBGFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.frag_act.StickFrag;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addtextonimage.frag_act.TextEditorDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditBackgroundsCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.EditStickersCountManagerForIntAd;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom.AutofitTextRel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom.NormalMultiTouchListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom.ResizableStickerView;

public class EditImageActivity extends AppCompatActivity implements ResizableStickerView.TouchEventListener, AutofitTextRel.TouchEventListener {


    @SuppressLint("StaticFieldLeak")
    private static EditImageActivity instance;
    public RelativeLayout mainImageLayoutEdit;
    public Bitmap userImageBitmap;
    public ImageView backgrounRemovedBitmapImageView, backgrounsBitmapImageView, removeImg;
    public RelativeLayout delete_text_lay;
    /**
     * This method is the entry point of the activity, where the UI and functionality are initialized.
     * <p>
     * The following methods are called within onCreate():
     * <p>
     * - Customizes the status bar appearance:
     * {@link #setStatusBarBackground()}
     * <p>
     * - Initializes the views (UI components):
     * {@link #intiView()}
     * <p>
     * - Retrieves data and sets the image in the UI:
     * {@link #retriveValuesAndSetImage()}
     * <p>
     * - Sets up click listeners for UI components:
     * {@link #onClicks()}
     * <p>
     * - Adds touch listeners for gesture-based interaction:
     * {@link #setTouchListner()}
     *
     * @param savedInstanceState The saved instance state from a previous session, if available.
     */

    public FirebaseAnalytics mFirebaseAnaytics;
    BackgroundFragEdit backgroundFragEdit;
    private TextView removeBG;
    private ImageView outputImage;
    private CardView cardView;
    private int clickCountForAd = 0;

    /**
     * written by rohith desai
     * Date:11/11/2024
     **/

    public static EditImageActivity getInstance() {
        return instance;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_image);

        instance = this;
        backgroundFragEdit = new BackgroundFragEdit();

        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.EDIT_IMAGE_SCREEN, null);

        setStatusBarBackground();
        intiView();
        retriveValuesAndSetImage();
        defaultImageFromSplashNotificationIntent();
        onClicks();
        setTouchListner();
        setPremiumValues();

    }


    public void setPremiumValues() {
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().isPremiumUser()) {
                findViewById(R.id.watermarkClose).setVisibility(View.GONE);
            }
        }
    }

    /**
     * @SuppressLint("ClickableViewAccessibility") This method sets a touch listener for the ImageView that allows multi-touch gestures.
     * The listener detects touch interactions, such as dragging, scaling, or rotating the image.
     * <p>
     * - The listener is applied to the view with ID {@link R.id#backgrounRemovedBitmapImageView}.
     * <p>
     * The touch events are handled by a custom touch listener class {@link NormalMultiTouchListener},
     * which manages how multi-touch gestures are processed on this ImageView.
     * <p>
     * The primary gestures might include:
     * - Pinch-to-zoom (scaling the image)
     * - Dragging (moving the image within the view)
     * - Rotating (adjusting the image orientation based on gesture)
     * @see android.view.View#setOnTouchListener(android.view.View.OnTouchListener)
     */
    @SuppressLint("ClickableViewAccessibility")
    private void setTouchListner() {
        findViewById(R.id.backgrounRemovedBitmapImageView).setOnTouchListener(new NormalMultiTouchListener());
    }


    /**
     * This method sets up click listeners for various UI components and handles user interactions.
     * It initializes actions like adding stickers, editing the image, and showing dialogs.
     * <p>
     * Click actions defined:
     * <p>
     * - Adds stickers to the image:
     * {@link #onClicks() findViewById(R.id.add_stickers)}
     * - When the "Add Stickers" button is clicked, it opens a {@link StickFrag} BottomSheetDialog for sticker selection.
     * <p>
     * - Navigates back to the edit screen:
     * {@link #onClicks() findViewById(R.id.backEdit)}
     * - When the "Back" button is clicked, it calls {@link #callExitBottomSheet()} to show an exit confirmation BottomSheetDialog.
     * <p>
     * Other functionality triggered on setup:
     * <p>
     * - Shows a dialog to add text on the image:
     * {@link #showDialogToShowAddTextOnImage()}
     * <p>
     * - Shows a dialog to remove the background of the image:
     * {@link #showDialogToRemoveBG()}
     * <p>
     * - Shows a dialog to add a background to the image:
     * {@link #sshowDialogToAddBackground()}
     * <p>
     * - Saves the image after editing:
     * {@link #saveImage()}
     * <p>
     * - Removes the watermark by showing an ad:
     * {@link #removeWatermarkWithAd()}
     * <p>
     * - Handles dummy clicks (placeholder for additional functionality):
     * {@link #dummyForRemoveClicks()}
     * <p>
     * - Loads the default image from a splash notification intent:
     * {@link #defaultImageFromSplashNotificationIntent()}
     */

    private void onClicks() {

        findViewById(R.id.add_stickers).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                StickFrag stickerFragment = new StickFrag();
                stickerFragment.show(getSupportFragmentManager(), "BottomSheetDialog");

            }
        });


        findViewById(R.id.backEdit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callExitBottomSheet();
            }
        });

        showDialogToShowAddTextOnImage();
        showDialogToRemoveBG();
        sshowDialogToAddBackground();
        saveImage();
        removeWatermarkWithAd();
        dummyForRemoveClicks();
    }


    /**
     * This method retrieves the image URL passed from the splash notification intent
     * and loads the image if a valid token is received.
     * <p>
     * - Retrieves the intent data from the previous activity.
     * - If the token value is valid and non-empty, it applies button tint using {@link #setButtonTint()}
     * and loads the image using {@link #loadImage(String)}.
     * <p>
     * - Logs an error if the token is invalid or no data is passed.
     */
    private void defaultImageFromSplashNotificationIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            String tokenValue = intent.getStringExtra("tokenValue");
            if (tokenValue != null && !tokenValue.isEmpty()) {
                setButtonTint();
                loadImage(tokenValue);
            } else {
                Log.d("EditActivityResult", "Invalid image URL: ");
            }
        } else {
            Log.d("EditActivityResult", "No data passed from the previous activity: ");
        }
    }

    private void loadImage(String imageUrl) {
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getRemoveBGTokenUrl() != null)
            Glide.with(this).asBitmap().load(RemoteValues.getRemoteValues().getRemoveBGTokenUrl() + imageUrl).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, Transition<? super Bitmap> transition) {
                    userImageBitmap = resource;
                    backgrounRemovedBitmapImageView.setImageBitmap(resource);
                }

                @Override
                public void onLoadFailed(@Nullable Drawable errorDrawable) {
                    super.onLoadFailed(errorDrawable);
                    Log.e("EditImageActivity", "Failed to load the image.");
                }
            });

    }


    /**
     * This method sets touch listeners for specific views in the activity.
     * <p>
     * The following actions are performed within dummyForRemoveClicks():
     * <p>
     * - Adds touch listeners to views to handle touch events:
     * {@link View.OnTouchListener}
     * <p>
     * - When any of the specified views are touched, it triggers the removal of borders from child views:
     * {@link #removeBordersFromChildren()}
     * <p>
     * - Applies the touch listener to multiple views like:
     * {@link R.id#outputImage}
     * {@link R.id#backgrounsBitmapImageView}
     * {@link R.id#backgrounRemovedBitmapImageView}
     * {@link R.id#dummyForOnCLick}
     */

    private void dummyForRemoveClicks() {

        View.OnTouchListener onTouchListener = new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                removeBordersFromChildren();
                return false;
            }
        };

        findViewById(R.id.outputImage).setOnTouchListener(onTouchListener);
        findViewById(R.id.backgrounsBitmapImageView).setOnTouchListener(onTouchListener);
        findViewById(R.id.backgrounRemovedBitmapImageView).setOnTouchListener(onTouchListener);
        findViewById(R.id.dummyForOnCLick).setOnTouchListener(onTouchListener);
    }


    private void removeBordersFromChildren() {
        int childCount = mainImageLayoutEdit.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = mainImageLayoutEdit.getChildAt(i);
            if (childAt instanceof AutofitTextRel) {
                ((AutofitTextRel) childAt).setBorderVisibility(false);
            } else if (childAt instanceof ResizableStickerView) {
                ((ResizableStickerView) childAt).setBorderVisibility(false);
            }
        }
    }


    private void removeWatermarkWithAd() {

        findViewById(R.id.watermarkClose).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AdToRemoveWatermarkDialog adToRemoveDialog = new AdToRemoveWatermarkDialog(EditImageActivity.this);
                adToRemoveDialog.showAdToRemoveDialog();
            }
        });
    }


    public void sshowDialogToAddBackground() {
        findViewById(R.id.add_background).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Use a new instance of the fragment each time
                FragmentManager fragmentManager = getSupportFragmentManager();
                String tag = "BackgroundFragEdit";

                // Check if the fragment already exists
                Fragment existingFragment = fragmentManager.findFragmentByTag(tag);
                if (existingFragment == null) {
                    BackgroundFragEdit newBackgroundFragEdit = new BackgroundFragEdit();
                    newBackgroundFragEdit.show(fragmentManager, tag);
                } else {
                    // Optional: bring the existing fragment to the front
                    fragmentManager.beginTransaction()
                            .show(existingFragment)
                            .commit();
                }

            }
        });
    }

    private void saveImage() {
        findViewById(R.id.saveEditImage).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                    savePremiumUserImage();
                    return;
                }

                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableRewardAdWhileEditSaving()) {
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                        savePremiumUserImage();
                    } else {
                        watchADWhileSaving();
                    }
                } else {

                    mFirebaseAnaytics.logEvent(AnalyticsConstants.edit_scr_submit_click, null);
                    savePremiumUserImage();

                }
            }
        });
    }


    private void watchADWhileSaving() {
        if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.rewardedAdloaded != null) {
            forSavingRewardAd(HomeActivity.homeActivity.rewardedAdloaded, EditImageActivity.this);
        } else {
            savePremiumUserImage();
        }
    }


    public void forSavingRewardAd(RewardedAd rewardedAd, Activity activity) {
        if (rewardedAd != null) {
            rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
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


                            savePremiumUserImage();

                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {


                            savePremiumUserImage();

                        }

                        @Override
                        public void onAdImpression() {

                        }

                        @Override
                        public void onAdShowedFullScreenContent() {

                        }
                    });

                }
            });
        }
    }


    private void savePremiumUserImage() {
        // To call and execute the AsyncTask
        int childCount = mainImageLayoutEdit.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = mainImageLayoutEdit.getChildAt(i);
            if (childAt instanceof AutofitTextRel) {
                ((AutofitTextRel) childAt).setBorderVisibility(false);
            }
            if (childAt instanceof ResizableStickerView) {
                ((ResizableStickerView) childAt).setBorderVisibility(false);
            }
            if (childAt instanceof ResizableStickerView) {
                ((ResizableStickerView) childAt).setBorderVisibility(false);
            }
        }
        findViewById(R.id.watermark_close).setVisibility(View.INVISIBLE);
        new SaveCardViewAsyncTask(EditImageActivity.this).execute(cardView);
    }

    // show remove bg dialog
    private void showDialogToRemoveBG() {
        if (removeBG.getTextColors().getDefaultColor() == ContextCompat.getColor(this, R.color.defaultcardviewcolor)) {
            Snackbar snackbar = Snackbar.make(findViewById(R.id.remove_background), "Background already removed", Snackbar.LENGTH_INDEFINITE);
            View snackbarView = snackbar.getView();
            snackbarView.setBackgroundColor(Color.RED);
            TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
            textView.setTextColor(Color.WHITE);
            snackbar.show();
            return;
        }

        findViewById(R.id.remove_background).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                findViewById(R.id.progress_bar_edit).setVisibility(View.GONE);
                RemoveBGFragment removeBGFragment = new RemoveBGFragment(userImageBitmap);
                removeBGFragment.show(getSupportFragmentManager(), "RemoveBGFragment");
            }
        });

    }


    // retrieve image image
    private void retriveValuesAndSetImage() {

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getResultBitmap() != null) {
            userImageBitmap = CommonMethods.getInstance().getResultBitmap();
            outputImage.setImageBitmap(CommonMethods.getInstance().getResultBitmap());
        }

    }


    // initview
    private void intiView() {
        WindowManager windowManager = (WindowManager) this.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        outputImage = findViewById(R.id.outputImage);
        mainImageLayoutEdit = findViewById(R.id.mainImageLayout_edit);
        backgrounRemovedBitmapImageView = findViewById(R.id.backgrounRemovedBitmapImageView);
        backgrounsBitmapImageView = findViewById(R.id.backgrounsBitmapImageView);
        removeImg = findViewById(R.id.removeImg);
        removeBG = findViewById(R.id.removeBG);
        cardView = findViewById(R.id.cardView);
        delete_text_lay = findViewById(R.id.delete_text_lay);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableRemoveBackgrounInEditActivity()) {
            findViewById(R.id.remove_background).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.remove_background).setVisibility(View.GONE);
        }

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isAiBabySwap()) {
            CardView cardView = findViewById(R.id.cardView);
            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) cardView.getLayoutParams();
            layoutParams.dimensionRatio = "3:4";
        } else {
            CardView cardView = findViewById(R.id.cardView);
            ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) cardView.getLayoutParams();
            layoutParams.dimensionRatio = "9:16";
        }

        ImageView watchAdIcon = findViewById(R.id.watchAdIcon);

        if (CommonMethods.getInstance() != null) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableRewardAdWhileEditSaving()) {
                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                    watchAdIcon.setImageDrawable(getDrawable(R.drawable.reward_icon_remove_watermark));
                } else {
                    watchAdIcon.setImageDrawable(getDrawable(R.drawable.save));
                }
            } else {
                watchAdIcon.setImageDrawable(getDrawable(R.drawable.save));
            }
        }


    }

    public void setOutputImage(Bitmap bitmap) {
        backgrounRemovedBitmapImageView.setImageBitmap(bitmap);
        findViewById(R.id.dummyForOnCLick).setVisibility(View.GONE);
    }

    public void hideOrignalImage() {
        outputImage.setVisibility(View.GONE);
    }

    public void setBackgroundToImage(Bitmap bitmap) {
        if (bitmap != null) {
            backgrounsBitmapImageView.setImageBitmap(bitmap);
        }
    }

    public void setButtonTint() {
        findViewById(R.id.add_background).setVisibility(View.VISIBLE);
        findViewById(R.id.remove_background).setClickable(false);
        findViewById(R.id.remove_background).setVisibility(View.GONE);
    }


    /**
     * Displays a dialog for adding text to an image.
     * <p>
     * - Sets up a click listener for the "add text" button.
     * - Shows a {@link TextEditorDialogFragment} for text input.
     * - Once text is confirmed, creates a new {@link AutofitTextRel} view.
     * - Applies the entered text and color, and adds the text view to the center of the main image layout.
     */

    private void showDialogToShowAddTextOnImage() {

        findViewById(R.id.add_text).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextEditorDialogFragment textEditorDialogFragment = new TextEditorDialogFragment();
                textEditorDialogFragment.show(getSupportFragmentManager(), "TextEditor");
                textEditorDialogFragment.setOnTextEditorListener(new TextEditorDialogFragment.TextEditorListener() {
                    @SuppressLint("ClickableViewAccessibility")
                    @Override
                    public void onDone(@NonNull String inputText, int colorCode) {


                        AutofitTextRel autofitTextRel = new AutofitTextRel(EditImageActivity.this);
                        autofitTextRel.setText(inputText);
                        autofitTextRel.setTextColor(colorCode);
                        autofitTextRel.setOnTouchCallbackListener(EditImageActivity.this);
                        autofitTextRel.setBorderVisibility(false);

                        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(400, 200);

                        layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
                        mainImageLayoutEdit.addView(autofitTextRel, layoutParams);


                    }
                });

            }
        });
    }


    // set status bar background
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


    /**
     * Adds a resizable sticker view to the main image layout.
     * <p>
     * - Creates a new {@link ResizableStickerView} and sets the provided bitmap as the sticker image.
     * - Configures touch interaction and hides the sticker's border by default.
     * - Adds the sticker to the center of the main image layout with specified dimensions.
     */


    @SuppressLint("ClickableViewAccessibility")
    public void addStickerView(Bitmap mResource) {

        ResizableStickerView resizableStickerView = new ResizableStickerView(this);
        resizableStickerView.main_iv.setImageBitmap(mResource);
        resizableStickerView.setOnTouchCallbackListener(this);
        resizableStickerView.setBorderVisibility(false);

        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(400, 400);
        layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);

        mainImageLayoutEdit.addView(resizableStickerView, layoutParams);


    }


    @Override
    public void onBackPressed() {
        callExitBottomSheet();
    }

    private void callExitBottomSheet() {
        ExitDialogEdit exitDialog = new ExitDialogEdit(this);
        exitDialog.show();
    }


    @Override
    protected void onDestroy() {
        EditBackgroundsCountManagerForIntAd.setVisitCount(EditImageActivity.this, 0);
        EditStickersCountManagerForIntAd.setVisitCount(EditImageActivity.this, 0);
        super.onDestroy();
    }

    @Override
    public void onDelete() {

    }

    @Override
    public void onDoubleTap() {

    }

    @Override
    public void onEdit(View view, Uri uri) {

    }

    @Override
    public void onRotateDown(View view) {

    }

    @Override
    public void onRotateMove(View view) {

    }

    @Override
    public void onRotateUp(View view) {

    }

    @Override
    public void onScaleDown(View view) {

    }

    @Override
    public void onScaleMove(View view) {

    }

    @Override
    public void onScaleUp(View view) {

    }

    @Override
    public void onTouchDown(View view) {
        int childCount = this.mainImageLayoutEdit.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = this.mainImageLayoutEdit.getChildAt(i);

            if (childAt instanceof AutofitTextRel) {
                ((AutofitTextRel) childAt).setBorderVisibility(false);
            }
            if (childAt instanceof ResizableStickerView) {
                ((ResizableStickerView) childAt).setBorderVisibility(false);
            }
        }

    }

    @Override
    public void onTouchMove(View view) {

    }

    @Override
    public void onTouchUp(View view) {

    }
}