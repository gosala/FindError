package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageSaverFromImageView {

    // Function to save the image from the ImageView to the app's private storage
    public void saveImageToDevice(Context context, ImageView imageView) {
        if (context != null && context instanceof Activity) {
            BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
            if (drawable != null) {
                Bitmap bitmap = drawable.getBitmap();

                // Get the current time and format it for the file name
                String currentTime = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String fileName = "Image_" + currentTime + ".jpg";

                try {
                    // Create a directory in the app's private storage
                    File storageDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "FaceSwapImages");
                    if (!storageDir.exists()) {
                        storageDir.mkdirs();
                    }

                    // Save the image file in the app's private directory
                    File imageFile = new File(storageDir, fileName);
                    OutputStream fos = new FileOutputStream(imageFile);

                    // Compress and save the bitmap to the output stream
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                    fos.close();


                    // Set the saved image path for later use

                    if (CommonMethods.getInstance() != null) {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                            if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
                                    CommonMethods.getInstance().setStoreFatherImage(imageFile.getAbsolutePath());
                                    Log.d("DemoFlow", "V3");
                                } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto()) {
                                    CommonMethods.getInstance().setStoreMotherImage(imageFile.getAbsolutePath());
                                    Log.d("DemoFlow", "V4");
                                }
                            } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                Log.d("DemoFlow", "V2");
                                CommonMethods.getInstance().setUserSelectedPathForPack(imageFile.getAbsolutePath());
                            } else {
                                Log.d("DemoFlow", "17:::::::::"+imageFile.getAbsolutePath());
                                CommonMethods.getInstance().setCoupleUserCustomFaceUploadedPhotoPath(imageFile.getAbsolutePath());
                            }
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
                            Log.d("BitmapSaver", "V5");


                            int visitCount = UserImagePreferences.getUserVisitSession(context);
                            switch (visitCount) {
                                case 0:
                                    Log.d("UserUploadProcess", "First visit session  facebitmapSaver");
                                    UserImagePreferences.saveFirstImagePath(context, imageFile.getAbsolutePath());
                                    CommonMethods.getInstance().setCsUpdatePhotoCount(0);
                                    CommonMethods.getInstance().setFirstPhotoUploded(true);
                                    UserImageSavePreferences.saveUserVisitCount(context, 0);
                                    break;
                                /*case 1:
                                    UserImagePreferences.saveSecondImagePath(context, imageFile.getAbsolutePath());
                                    Log.d("UserUploadProcess", "Second visit session facebitmapSaver");
                                    CommonMethods.getInstance().setCsUpdatePhotoCount(1);
                                    CommonMethods.getInstance().setSecondPhotoUploded(true);
                                    UserImageSavePreferences.saveUserVisitCount(context, 1);
                                    break;
                                case 2:
                                    UserImagePreferences.saveThirdImagePath(context, imageFile.getAbsolutePath());
                                    CommonMethods.getInstance().setCsUpdatePhotoCount(2);
                                    UserImageSavePreferences.saveUserVisitCount(context, 2);
                                    CommonMethods.getInstance().setThirdToUpdateThePhotoCs(true);
                                    Log.d("UserUploadProcess", "Third visit session facebitmapSaver");
                                    break;

                                case 3:
                                    UserImagePreferences.saveForthImagePath(context, imageFile.getAbsolutePath());
                                    CommonMethods.getInstance().setCsUpdatePhotoCount(3);
                                    UserImageSavePreferences.saveUserVisitCount(context, 3);
                                    CommonMethods.getInstance().setFourthUpdateThePhotoCs(true);
                                    Log.d("UserUploadProcess", "forht visit session facebitmapSaver");
                                    break;
                                default:
                                    Log.d("UserUploadProcess", "No session data or error occurred facebitmapSaver");*/
                            }


                            Log.d("fileUploaded", " InApp Gallery Demo  ::: true");
                            CommonMethods.getInstance().setUserSelectedAllImageCommonFilePath(imageFile.getAbsolutePath());

                            PhotoUploadHandler photoUploadHandler = PhotoUploadHandler.getInstance(context);
                            photoUploadHandler.setPhotoUploaded(context, false);



                        }


                    }


                } catch (Exception e) {
                    // Handle any errors that occur
                    e.printStackTrace();
                    if (context instanceof Activity) {
                        ((Activity) context).runOnUiThread(() ->
                                Toast.makeText(context, context.getString(R.string.failed_to_save_image), Toast.LENGTH_SHORT).show()
                        );
                    }
                }
            } else {
                // Notify the user if the image is not available
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, context.getString(R.string.no_image_to_save), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }
    }

    public Uri saveImageToDevice(Context context, ImageView imageView, String nameTag) {
        BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
        if (drawable != null) {
            Bitmap bitmap = drawable.getBitmap();

            // Use nameTag instead of timestamp to generate a unique filename per demo image
            String fileName = "Image_" + nameTag + ".jpg";

            try {
                File storageDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "FaceSwapImages");
                if (!storageDir.exists()) {
                    storageDir.mkdirs();
                }

                File imageFile = new File(storageDir, fileName);

                // Overwrite if it already exists
                if (imageFile.exists()) {
                    imageFile.delete();
                }

                OutputStream fos = new FileOutputStream(imageFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.close();

                return Uri.fromFile(imageFile);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show();
                return null;
            }
        } else {
            Toast.makeText(context, "No image to save", Toast.LENGTH_SHORT).show();
            return null;
        }
    }


}

