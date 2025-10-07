package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import com.google.mlkit.vision.face.Face;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackSelectGenderActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.List;

public class FacesDialog extends Dialog {

    private final Context context;
    private final List<Face> faces;
    private final Bitmap originalBitmap;
    private int bitmapSelectedPosition;

    public FacesDialog(@NonNull Context context, List<Face> faces, Bitmap originalBitmap) {
        super(context);
        this.context = context;
        this.faces = faces;
        this.originalBitmap = originalBitmap;

        if (faces == null || originalBitmap == null) {
            throw new IllegalArgumentException("Faces and Bitmap cannot be null");
        }

        init();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setOpenedInAllGalleryActivity(true);
        }
    }

    private void init() {
        if (context instanceof Activity && !((Activity) context).isFinishing()) {
            setContentView(R.layout.dialog_faces);

            Window window = getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.MATCH_PARENT);
                window.setWindowAnimations(R.style.RatingDialogAnimation);
            }

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(this);
            }

            // Initialize views with null safety checks
            CardView face1CardV = findViewById(R.id.face1_1);
            LinearLayout face2LinearL = findViewById(R.id.face2LinearL);
            LinearLayout face3LinearLay = findViewById(R.id.face3LinearLay);
            ImageView face1 = findViewById(R.id.face1);
            ImageView face2_1 = findViewById(R.id.face2_1);
            ImageView face2_2 = findViewById(R.id.face2_2);
            ImageView face3_1 = findViewById(R.id.face3_1);
            ImageView face3_2 = findViewById(R.id.face3_2);
            ImageView face3_3 = findViewById(R.id.face3_3);
            ImageView face3_4 = findViewById(R.id.face3_4);

            ImageView face3_1_rel_layout = findViewById(R.id.face3_border_1);
            ImageView face3_1_img_tick = findViewById(R.id.face3_1_img_tick);

            ImageView face3_2_rel_layout = findViewById(R.id.face3_border_3_2);
            ImageView face3_2_img_tick = findViewById(R.id.face3_2_img_tick);

            ImageView face3_3_rel_layout = findViewById(R.id.face3_border_3);
            ImageView face3_3_img_tick = findViewById(R.id.face3_3_img_tick);

            ImageView face3_4_rel_layout = findViewById(R.id.face3_border_4);
            ImageView face3_4_img_tick = findViewById(R.id.face3_4_img_tick);

            ImageView face2_1_rel_layout = findViewById(R.id.face2_border_1);
            ImageView face2_2_rel_layout = findViewById(R.id.face2_border_2);
            ImageView face2_1_img_tick = findViewById(R.id.face2_1_img_tick);
            ImageView face2_2_img_tick = findViewById(R.id.face2_2_img_tick);

            TextView done = findViewById(R.id.unlimitedAccessText);
            TextView tryAnotherImage = findViewById(R.id.tryAnotherImage);

            // Check if all views are not null to avoid null pointer crashes
            if (face1CardV == null || face2LinearL == null || face3LinearLay == null || face1 == null || face2_1 == null || face2_2 == null || face3_1 == null || face3_2 == null || face3_3 == null || face3_4 == null || done == null || tryAnotherImage == null) {
                Log.e("FacesDialog", "One or more views are null!");
                return;
            }

            int faceCount = faces.size();
            int maxFacesToShow = Math.min(faceCount, 4);

            switch (maxFacesToShow) {

                case 1:

                    face2LinearL.setVisibility(View.GONE);
                    face3LinearLay.setVisibility(View.GONE);
                    face1CardV.setVisibility(View.VISIBLE);
                    face1.setImageBitmap(getFaceAndAddPadding(originalBitmap, 0));
                    break;

                case 2:

                    setBitmapSelectedPosition(0);
                    face1CardV.setVisibility(View.GONE);
                    face3LinearLay.setVisibility(View.GONE);
                    face2LinearL.setVisibility(View.VISIBLE);
                    face2_1.setImageBitmap(getFaceAndAddPadding(originalBitmap, 0));
                    face2_2.setImageBitmap(getFaceAndAddPadding(originalBitmap, 1));

                    // Set up listeners safely
                    setFaceClickListeners(face2_1, face2_1_rel_layout, face2_1_img_tick, face2_2_rel_layout, face2_2_img_tick, 0);
                    setFaceClickListeners(face2_2, face2_2_rel_layout, face2_2_img_tick, face2_1_rel_layout, face2_1_img_tick, 1);

                    break;
                case 3:

                    setBitmapSelectedPosition(0);
                    face3LinearLay.setVisibility(View.VISIBLE);
                    face2LinearL.setVisibility(View.GONE);
                    face1CardV.setVisibility(View.GONE);

                    face3_1.setImageBitmap(getFaceAndAddPadding(originalBitmap, 0));
                    face3_2.setImageBitmap(getFaceAndAddPadding(originalBitmap, 1));
                    face3_3.setImageBitmap(getFaceAndAddPadding(originalBitmap, 2));

                    // Setup face click listeners for face3 group
                    setFaceClickListeners(face3_1, face3_1_rel_layout, face3_1_img_tick, face3_2_rel_layout, face3_2_img_tick, face3_3_rel_layout, face3_3_img_tick, 0);
                    setFaceClickListeners(face3_2, face3_2_rel_layout, face3_2_img_tick, face3_1_rel_layout, face3_1_img_tick, face3_3_rel_layout, face3_3_img_tick, 1);
                    setFaceClickListeners(face3_3, face3_3_rel_layout, face3_3_img_tick, face3_2_rel_layout, face3_2_img_tick, face3_1_rel_layout, face3_1_img_tick, 2);

                    break;
                case 4:

                    setBitmapSelectedPosition(0);
                    face2LinearL.setVisibility(View.GONE);
                    face1CardV.setVisibility(View.GONE);
                    face3LinearLay.setVisibility(View.VISIBLE);
                    face3_1.setImageBitmap(getFaceAndAddPadding(originalBitmap, 0));
                    face3_2.setImageBitmap(getFaceAndAddPadding(originalBitmap, 1));
                    face3_3.setImageBitmap(getFaceAndAddPadding(originalBitmap, 2));
                    face3_4.setImageBitmap(getFaceAndAddPadding(originalBitmap, 3));

                    // Setup face click listeners for face4 group
                    setFaceClickListeners(face3_1, face3_1_rel_layout, face3_1_img_tick, face3_2_rel_layout, face3_2_img_tick, face3_3_rel_layout, face3_3_img_tick, face3_4_rel_layout, face3_4_img_tick, 0);
                    setFaceClickListeners(face3_2, face3_2_rel_layout, face3_2_img_tick, face3_1_rel_layout, face3_1_img_tick, face3_3_rel_layout, face3_3_img_tick, face3_4_rel_layout, face3_4_img_tick, 1);
                    setFaceClickListeners(face3_3, face3_3_rel_layout, face3_3_img_tick, face3_2_rel_layout, face3_2_img_tick, face3_1_rel_layout, face3_1_img_tick, face3_4_rel_layout, face3_4_img_tick, 2);
                    setFaceClickListeners(face3_4, face3_4_rel_layout, face3_4_img_tick, face3_3_rel_layout, face3_3_img_tick, face3_2_rel_layout, face3_2_img_tick, face3_1_rel_layout, face3_1_img_tick, 3);


                    break;
            }


            tryAnotherImage.setOnClickListener(v -> {
                if (context instanceof Activity && !((Activity) context).isFinishing()) {
                    dismiss();
                }

            });


            done.setOnClickListener(v -> {
                if (!faces.isEmpty() && getBitmapSelectedPosition() < faces.size() && originalBitmap != null) {
                    Log.d("BitmapSaver", "save clicked: " + getBitmapSelectedPosition());
                    saveBitmapInFile(getBitmapSelectedPosition());
                    if (CommonMethods.getInstance() != null) {
                        if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                            if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                Intent goGenderAct = new Intent(context, FacePackSelectGenderActivity.class);
                                context.startActivity(goGenderAct);

                                // Cast context to Activity to call overridePendingTransition
                                if (context instanceof Activity) {
                                    ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                }

                            } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                ((Activity) context).finish();
                                ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            } else {
                                ((Activity) context).finish();
                                ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            }
                        } else {
                            if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                Intent goGenderAct = new Intent(context, FacePackSelectGenderActivity.class);
                                context.startActivity(goGenderAct);

                                // Cast context to Activity to call overridePendingTransition
                                if (context instanceof Activity) {
                                    ((Activity) context).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                }

                            } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                ((Activity) context).finish();
                                ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                            } else {



                        boolean isUploaded = PhotoUploadHandler.getInstance(context).isPhotoUploaded();
                        if (isUploaded || CommonMethods.getInstance().isChangePhotoFromResultSouceChoose()) {
                            if (Result.result != null) {
                                Result.result.finish();
                            }
                            if (CommonMethods.getInstance().getCommonScreenActivity() != null) {
                                CommonMethods.getInstance().getCommonScreenActivity().finish();
                                Log.d("csFinished", "Working 3");
                            }
                            Log.e("checkIntentPath", "1.");
                            navigateToCommonScreen(context, CommonScreen.class);
                            PhotoUploadHandler photoUploadHandler = PhotoUploadHandler.getInstance(context);
                            photoUploadHandler.setPhotoUploaded(context, false);
                        } else {
                            Log.e("checkIntentPath", "2.");
                            ((Activity) context).finish();
                            ((Activity) context).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

                            if (context instanceof Activity && !((Activity) context).isFinishing()) {
                                dismiss();
                            }


                        }
                            }
                        }
                    }
                }
            });
        }
    }

    public void navigateToCommonScreen(Context context, Class<?> targetClass) {
        // Null checks for the essential parameters
        if (context == null) {
            Log.e("NavigationError", "Context is null. Cannot navigate to CommonScreen.");
            return;
        }

        try {
            // Set up intent and extras
            Intent intent = new Intent(context, targetClass);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
            context.startActivity(intent, options.toBundle());
            ((Activity) context).finish();

            if (context instanceof Activity && !((Activity) context).isFinishing()) {
                dismiss();
            }

        } catch (Exception e) {
            Log.e("NavigationError", "Error navigating to CommonScreen: " + e.getMessage(), e);
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void setFaceClickListeners(ImageView face, ImageView faceRelLayout, ImageView faceImgTick, ImageView otherFaceRelLayout, ImageView otherFaceImgTick, int position) {
        face.setOnClickListener(v -> {
            setBitmapSelectedPosition(position);
            faceRelLayout.setBackground(context.getResources().getDrawable(R.drawable.green_color_selected));
            faceImgTick.setVisibility(View.VISIBLE);
            otherFaceRelLayout.setBackground(null);
            otherFaceImgTick.setVisibility(View.GONE);
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                    Log.d("checkecheck", "setFaceClickListeners:   no need to check ");
                } else {
                    CommonMethods.getInstance().saveDemoValue(context, true);
                }
            }
        });
    }


    @SuppressLint("UseCompatLoadingForDrawables")
    private void setFaceClickListeners(ImageView face, ImageView faceRelLayout, ImageView faceImgTick,
                                       ImageView otherFaceRelLayout, ImageView otherFaceImgTick,
                                       ImageView otherFaceRelLayout1, ImageView otherFaceImgTick1,
                                       ImageView otherFaceRelLayout2, ImageView otherFaceImgTick2,

                                       int position) {
        face.setOnClickListener(v -> {
            setBitmapSelectedPosition(position);
            faceRelLayout.setBackground(context.getResources().getDrawable(R.drawable.green_color_selected));
            faceImgTick.setVisibility(View.VISIBLE);
            otherFaceRelLayout.setBackground(null);
            otherFaceRelLayout1.setBackground(null);
            otherFaceRelLayout2.setBackground(null);
            otherFaceImgTick.setVisibility(View.GONE);
            otherFaceImgTick1.setVisibility(View.GONE);
            otherFaceImgTick2.setVisibility(View.GONE);
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                    Log.d("checkecheck", "setFaceClickListeners:   no need to check ");
                } else {
                    CommonMethods.getInstance().saveDemoValue(context, true);
                }
            }
        });
    }


    @SuppressLint("UseCompatLoadingForDrawables")
    private void setFaceClickListeners(ImageView face, ImageView faceRelLayout, ImageView faceImgTick,
                                       ImageView otherFaceRelLayout, ImageView otherFaceImgTick,
                                       ImageView otherFaceRelLayout1, ImageView otherFaceImgTick1,

                                       int position) {
        face.setOnClickListener(v -> {
            setBitmapSelectedPosition(position);
            faceRelLayout.setBackground(context.getResources().getDrawable(R.drawable.green_color_selected));
            faceImgTick.setVisibility(View.VISIBLE);
            otherFaceRelLayout.setBackground(null);
            otherFaceRelLayout1.setBackground(null);
            otherFaceImgTick.setVisibility(View.GONE);
            otherFaceImgTick1.setVisibility(View.GONE);
            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                    Log.d("checkecheck", "setFaceClickListeners:   no need to check ");
                } else {
                    CommonMethods.getInstance().saveDemoValue(context, true);
                }
            }
        });
    }


    private void saveBitmapInFile(int position) {
        if (position < 0 || position >= faces.size()) {
            Log.e("FacesDialog", "Invalid face position");
            return;
        }

        Face firstFace = faces.get(position);
        Rect boundingBox = firstFace.getBoundingBox();
        if (boundingBox == null || originalBitmap == null) {
            Log.e("FacesDialog", "BoundingBox or Bitmap is null");
            return;
        }


        RemoteValues remoteValues = RemoteValues.getRemoteValues();

        int leftPadding = remoteValues != null ? remoteValues.getLeftFacePadding() : 20;
        int topPadding = remoteValues != null ? remoteValues.getTopFacePadding() : 40;
        int rightPadding = remoteValues != null ? remoteValues.getRightFacePadding() : 20;
        int bottomPadding = remoteValues != null ? remoteValues.getBottomFacePadding() : 30;

        int left = Math.max(boundingBox.left - leftPadding, 0);
        int top = Math.max(boundingBox.top - topPadding, 0);
        int right = Math.min(boundingBox.right + rightPadding, originalBitmap.getWidth());
        int bottom = Math.min(boundingBox.bottom + bottomPadding, originalBitmap.getHeight());


        Bitmap croppedFaceBitmap = Bitmap.createBitmap(originalBitmap, left, top, right - left, bottom - top);

        FaceBitmapSaver.saveBitmap(croppedFaceBitmap, 0, context);

    }



    private Bitmap getFaceAndAddPadding(Bitmap bitmap, int position) {
        if (bitmap == null || bitmap.isRecycled() || position < 0 || position >= faces.size()) {
            Log.e("FacesDialog", "Invalid bitmap or position");
            return null;
        }

        Face face = faces.get(position);
        Rect boundingBox = face.getBoundingBox();
        if (boundingBox == null) {
            Log.e("FacesDialog", "BoundingBox is null");
            return null;
        }

        int left = Math.max(boundingBox.left - 30, 0);
        int top = Math.max(boundingBox.top - 50, 0);
        int right = Math.min(boundingBox.right + 30, bitmap.getWidth());
        int bottom = Math.min(boundingBox.bottom + 40, bitmap.getHeight());

        // Ensure the bitmap is safe to use
        Bitmap safeBitmap = bitmap.copy(bitmap.getConfig(), true);

        try {
            return Bitmap.createBitmap(safeBitmap, left, top, right - left, bottom - top);
        } catch (IllegalArgumentException e) {
            // Log the error and report to Firebase Crashlytics
            Log.e("FacesDialog", "Error creating bitmap: " + e.getMessage());
            return null;    // Rethrow to allow the app to crash
        }
    }


    private int getBitmapSelectedPosition() {
        return bitmapSelectedPosition;
    }

    private void setBitmapSelectedPosition(int bitmapSelectedPosition) {
        this.bitmapSelectedPosition = bitmapSelectedPosition;
    }
}




