package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class FaceBitmapSaver {

    // Method to save a rotated bitmap to a file
    public static String saveBitmap(Bitmap bitmap, int rotationDegrees, Context context) {
        if (bitmap == null) {
            Log.e("BitmapSaver", "Input bitmap is null.");
            return null;
        }

        // Rotate the bitmap
        Bitmap rotatedBitmap = rotateImage(bitmap, rotationDegrees);
        if (rotatedBitmap == null) {
            Log.e("BitmapSaver", "Rotated bitmap is null.");
            return null;
        }

        // Get the directory to save the image
        File imagesDirectory = null;
        if (CommonMethods.getInstance() != null) {
            if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                    if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
                        imagesDirectory = getImagesDirectory(context, "FACESWAP");
                    } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto()) {
                        imagesDirectory = getImagesDirectory(context, "FACESWAP");
                    }
                } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                    imagesDirectory = getImagesDirectory(context, "FACEPACK");
                } else {
                    if (CommonMethods.getInstance().isClickedOnGenerateButtonForCoupleCat()) {
                        imagesDirectory = getImagesDirectory(context, "COUPLEFACESWAP");
                    } else {
                        imagesDirectory = getImagesDirectory(context, "FACESWAP");
                    }
                }


            } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                imagesDirectory = getImagesDirectory(context, "FACEPACK");
            } else {
                imagesDirectory = getImagesDirectory(context, "FACESWAP");
            }

        }
        if (imagesDirectory == null) {
            Log.e("BitmapSaver", "Failed to get images directory.");
            return null;
        }

        // Create the directory if it doesn't exist
        if (!imagesDirectory.exists()) {
            if (!imagesDirectory.mkdirs()) {
                Log.e("BitmapSaver", "Failed to create images directory.");
                return null;
            }
        }


        String imageName = "fsm_user_image_" + System.currentTimeMillis() + ".jpg";
        File imageFile = new File(imagesDirectory, imageName);
        // Save the bitmap to the file
        try (FileOutputStream outputStream = new FileOutputStream(imageFile)) {
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
            outputStream.flush();
            Log.d("BitmapSaver", "Bitmap saved successfully at: " + imageFile.getAbsolutePath());
            SharedImageSelection.setSelectedImageUri( Uri.fromFile(imageFile));

            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                    if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                        if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
                            CommonMethods.getInstance().setStoreFatherImage(imageFile.getAbsolutePath());
                            Log.d("BitmapSaver", "V3");
                        } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto()) {
                            CommonMethods.getInstance().setStoreMotherImage(imageFile.getAbsolutePath());
                            Log.d("BitmapSaver", "V4");
                        }
                    } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                        Log.d("BitmapSaver", "V2");
                        CommonMethods.getInstance().setUserSelectedPathForPack(imageFile.getAbsolutePath());
                    } else {
                        Log.d("BitmapSaver", "-------------------------");

                        CommonMethods.getInstance().setUserSelectedAllImageCommonFilePath(imageFile.getAbsolutePath());
                        CommonMethods.getInstance().setCoupleUserCustomFaceUploadedPhotoPath(imageFile.getAbsolutePath());
                    }

                    Log.d("BitmapSaver", "========================");

                } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                    Log.d("BitmapSaver", "V2");
                    CommonMethods.getInstance().setUserSelectedPathForPack(imageFile.getAbsolutePath());
                } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                    if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
                        CommonMethods.getInstance().setStoreFatherImage(imageFile.getAbsolutePath());
                        Log.d("BitmapSaver", "V3");
                    } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto()) {
                        CommonMethods.getInstance().setStoreMotherImage(imageFile.getAbsolutePath());
                        Log.d("BitmapSaver", "V4");
                    }
                } else {
                    CommonMethods.getInstance().setUserUploadedPath(imageFile.getAbsolutePath());
                    SelectedUserLastImage.saveSharePreferenceFile(context, imageFile.getAbsolutePath());

                    int visitCount = UserImagePreferences.getUserVisitSession(context);
                    switch (visitCount) {
                        case 0:
                            Log.d("UserUploadProcess", "First visit session  facebitmapSaver");
                            UserImagePreferences.saveFirstImagePath(context, imageFile.getAbsolutePath());
                            CommonMethods.getInstance().setCsUpdatePhotoCount(0);
                            CommonMethods.getInstance().setFirstPhotoUploded(true);
                            UserImageSavePreferences.saveUserVisitCount(context, 0);
                            break;

                    }

                    Log.d("fileUploaded", " face bitmap saver ::: true");

                }


            }

            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            Log.e("BitmapSaver", "Failed to save bitmap: " + e.getMessage(), e);
            return null;
        }
    }


    // Method to rotate the image
    private static Bitmap rotateImage(Bitmap bitmap, int rotationDegrees) {
        try {
            Matrix matrix = new Matrix();
            matrix.postRotate(rotationDegrees);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (Exception e) {
            Log.e("BitmapSaver", "Failed to rotate image: " + e.getMessage(), e);
            return null;
        }
    }

    public static String fsmUserPhoto() {
        String SAVE_PATH = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() : Environment.getExternalStorageDirectory().toString();
        return new File(SAVE_PATH + "/fsmUserPhoto").getPath();
    }

    public static String fsmPackPhoto() {
        String SAVE_PATH = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() : Environment.getExternalStorageDirectory().toString();
        return new File(SAVE_PATH + "/facePacksPhoto").getPath();
    }

    public static String fsmAibabyGenPhoto() {
        String SAVE_PATH = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ? Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath() : Environment.getExternalStorageDirectory().toString();
        return new File(SAVE_PATH + "/aiBabyGenratorPhoto").getPath();
    }

    public static String coupleUserImageSavedPath(Context context) {
        File privateFolder = new File(context.getFilesDir(), "fsmUserCouplePhoto");
        if (!privateFolder.exists()) {
            privateFolder.mkdirs();  // Create the directory if it doesn't exist
        }
        return privateFolder.getAbsolutePath();
    }


    // Method to get the directory to save images
    private static File getImagesDirectory(Context context, String type) {
        if (context != null && context instanceof Activity) {
            File imagesDirectory = null;
            try {
                if (type.equals("COUPLEFACESWAP")) {
                    imagesDirectory = new File(coupleUserImageSavedPath(context));
                } else if (type.equals("FACEPACK")) {
                    imagesDirectory = new File(fsmPackPhoto());
                } else if (type.equals("AIBABYGENERATOR")) {
                    imagesDirectory = new File(fsmAibabyGenPhoto());
                } else {
                    imagesDirectory = new File(fsmUserPhoto());
                }
            } catch (Exception e) {
                Log.e("BitmapSaver", "Failed to get images directory: " + e.getMessage(), e);
            }
            return imagesDirectory;

        } else {
            return null;
        }
    }

}