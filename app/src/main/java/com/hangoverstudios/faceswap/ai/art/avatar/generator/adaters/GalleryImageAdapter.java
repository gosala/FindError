package com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.mlkit.vision.face.Face;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FaceDetectionHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FacesDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PhotoUploadHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SharedImageSelection;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackSelectGenderActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class GalleryImageAdapter extends RecyclerView.Adapter<GalleryImageAdapter.GalleryImageViewHolder> {

    public static final int REQUEST_CAMERA_PERMISSION = 1001;
    public Context mContext;
    public Uri photoURI;
    private List<String> imageUris;
    private PhotoData photoData;
    private Activity mActivity;



    public GalleryImageAdapter() {
    }

    public GalleryImageAdapter(Activity activity, Context mContext, List<String> imageUris) {
        this.mActivity = activity;
        this.imageUris = imageUris;
        this.mContext = mContext != null ? mContext : activity.getApplicationContext();

    }

    public int getResourceImage(String imageName) {
        if (imageName != null) {
            return mContext.getResources().getIdentifier(imageName, "drawable", mContext.getPackageName());
        }
        return 0;
    }

    @NonNull
    @Override
    public GalleryImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.gallery_item_container, parent, false);
        return new GalleryImageViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryImageViewHolder holder, int position) {
        holder.imageView.setVisibility(View.VISIBLE);

        // Check if the position is valid for the imageUris list
        if (position >= 0 && position < imageUris.size()) {
            if (position == 0 || position == 1) {
                if (position == 0) {
                    holder.chosenOneAn.setVisibility(View.GONE);
                    holder.optionNameGallery.setText(mContext.getString(R.string.camera));
                    holder.progress_bar.setVisibility(View.GONE);
                } else {
                    holder.chosenOneAn.setVisibility(View.GONE);
                    holder.optionNameGallery.setText(mContext.getString(R.string.gallery));
                    holder.progress_bar.setVisibility(View.GONE);
                }

                Glide.with(holder.imageView.getContext()).load(getResourceImage(imageUris.get(position))) // Safely access the list
                        .transition(DrawableTransitionOptions.withCrossFade()) // Apply fade-in effect
                        .into(holder.imageView);
            } else {
                holder.optionNameGallery.setText("");

                Glide.with(holder.imageView.getContext()).load(new File(imageUris.get(position))) // Load image from the file path
                        .transition(DrawableTransitionOptions.withCrossFade()) // Apply fade-in effect
                        .into(holder.imageView);


                // ✅ Show tick if this image is selected
                Uri selectedUri = SharedImageSelection.getSelectedImageUri();

                boolean isDemo = SharedImageSelection.isDemoImageSelected();
                boolean isGalleryImageSelected = SharedImageSelection.isIsGalleryImageSelected();

                Uri currentUri = Uri.fromFile(new File(imageUris.get(position)));

                holder.chosenOneAn.setVisibility(
                        !isDemo && isGalleryImageSelected && selectedUri != null && selectedUri.equals(currentUri) ? View.VISIBLE : View.GONE
                );

//                holder.chosenOneAn.setVisibility(position == selectedPosition ? View.VISIBLE : View.GONE);

            }
        } else {
            // Handle case where position is out of bounds (optional)
            holder.imageView.setVisibility(View.GONE);
            holder.optionNameGallery.setText("");
            holder.progress_bar.setVisibility(View.GONE);
        }

        holder.imageView.setOnClickListener(view -> {
            switch (position) {
                case 0:
                    FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(mContext);
                    mFirebaseAnaytics.logEvent(AnalyticsConstants.in_app_camera_select, null);
                    reqPermissonOpenCamera(mActivity);
                    break;
                case 1:
                    FirebaseAnalytics mFirebaseAnayticsG = FirebaseAnalytics.getInstance(mContext);
                    mFirebaseAnayticsG.logEvent(AnalyticsConstants.in_app_gallery_select, null);
                    openGallery();
                    break;
                default:
                    if (position >= 0 && position < imageUris.size()) {


                        Uri imageUri = Uri.fromFile(new File(imageUris.get(position)));
                        SharedImageSelection.setSelectedImageUri(imageUri, false, "main");
                        SharedImageSelection.setIsRecentImageSelected(false);
                        SharedImageSelection.setIsGalleryImageSelected(true);
                    } else {
                        Log.d("imageUri", "3: ");
                    }
            }
        });
    }


    /**
     * This method is used to run face detection on the provided bitmap.
     * It resizes the bitmap to half its original size and then detects faces.
     *
     * @param bitmap   The bitmap to run face detection on.
     * @param mContext The context in which the face detection is run.
     */

    public void runFaceDetection(Bitmap bitmap, Context mContext) {
        if (bitmap != null) {
            // Get original width and height
            int originalWidth = bitmap.getWidth();
            int originalHeight = bitmap.getHeight();
            // Calculate new width and height (half of original)
            int newWidth = originalWidth;
            int newHeight = originalHeight;
            // Create a new Bitmap with half the size
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, false);
            // Use resizedBitmap as needed
            Log.d("BitmapInfo", "Resized Bitmap Width: " + newWidth + ", Height: " + newHeight);
            if (mContext != null && mContext instanceof Activity) {

                if (resizedBitmap != null) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        FaceDetectionHelper.detectFaces(mContext, resizedBitmap, isDetected -> {
                            if (isDetected) {
                                Log.e("BitmapSaver", "isDetected true.");
                                if (CommonMethods.getInstance() != null) {

                                    CommonMethods.getInstance().setOpenedInAllGalleryActivity(true);

                                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                                        if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                            babyFacePackIntentAction(mContext);
                                        } else {
                                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                                                if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                    ((Activity) mContext).finish();
                                                    ((Activity) mContext).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                                } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                                    babyFacePackIntentAction(mContext);
                                                } else {
                                                    ((Activity) mContext).finish();
                                                    ((Activity) mContext).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                                }
                                            }
                                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                Log.d("BitmapSaverRec1", "ai baby finished");
                                                ((Activity) mContext).finish();
                                                ((Activity) mContext).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                            } else {
                                                CommonMethods.getInstance().saveDemoValue(mContext, true);
                                            }
                                        }
                                    } else {

                                        if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {

                                            babyFacePackIntentAction(mContext);

                                        } else {
                                            if (CommonMethods.getInstance() != null) {
                                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                                                    if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                        ((Activity) mContext).finish();
                                                        ((Activity) mContext).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                                    } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                                        babyFacePackIntentAction(mContext);
                                                    } else {
                                                        CommonMethods.getInstance().saveDemoValue(mContext, true);
                                                    }
                                                }
                                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                    Log.d("BitmapSaverRec1", "ai baby finished");
                                                    ((Activity) mContext).finish();
                                                    ((Activity) mContext).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                                } else {
                                                    CommonMethods.getInstance().saveDemoValue(mContext, true);

                                                    // other than couple and home couple cat.
                                                    boolean isUploaded = PhotoUploadHandler.getInstance(mContext).isPhotoUploaded();
                                                    if (isUploaded || CommonMethods.getInstance().isChangePhotoFromResultSouceChoose()) {
                                                        if (Result.result != null) {
                                                            Result.result.finish();
                                                        }
                                                        if (CommonMethods.getInstance().getCommonScreenActivity() != null) {
                                                            CommonMethods.getInstance().getCommonScreenActivity().finish();
                                                            Log.d("csFinished", "Working 2");
                                                        }
                                                        Log.e("checkIntentPath", "1.");
                                                        navigateToCommonScreen(mContext, CommonScreen.class);
                                                    } else {
                                                        Log.e("checkIntentPath", "2.");
                                                        ((Activity) mContext).finish();
                                                        ((Activity) mContext).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                                    }

                                                    PhotoUploadHandler photoUploadHandler = PhotoUploadHandler.getInstance(mContext);
                                                    photoUploadHandler.setPhotoUploaded(mContext, false);
                                                }

                                            }

                                        }
                                    }
                                }


                            }
                        }, paddedFaceRects -> {
                            Log.e("BitmapSaver", "Detected faces with padding.");
                            new Handler(Looper.getMainLooper()).post(() -> showFacesDialog(mContext, paddedFaceRects, resizedBitmap));
                        });
                    });

                }

            } else {
                Log.e("ActivityError", "mActivity null.");
            }

        } else {
            Log.e("BitmapError", "Original Bitmap is null.");
        }

    }


    /**
     * This method is used to navigate to the CommonScreen activity.
     * It performs null checks on the context and handles any exceptions that may occur during navigation.
     *
     * @param context     The context from which the navigation is initiated.
     * @param targetClass The target activity class to navigate to.
     */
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
        } catch (Exception e) {
            Log.e("NavigationError", "Error navigating to CommonScreen: " + e.getMessage(), e);
        }
    }


    /**
     * This method is used to handle the intent action for the baby face pack.
     * It checks if the context is not null and is an instance of Activity before starting the FacePackSelectGenderActivity.
     *
     * @param mContext The context from which the intent action is initiated.
     */
    private void babyFacePackIntentAction(Context mContext) {
        if (mContext != null && mContext instanceof Activity) {
            Intent goGenderAct = new Intent(mContext, FacePackSelectGenderActivity.class);
            ((Activity) mContext).startActivity(goGenderAct);
            ((Activity) mContext).overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            ((Activity) mContext).finish();
        } else {
            Log.e("GalleryImageAdapter", "Context is either null or not an instance of Activity");
        }
    }


    /**
     * This method handles the sampling and rotation of a bitmap image from a given URI.
     * It reads the image, decodes it with sampling to reduce memory usage, and rotates it if necessary based on EXIF data.
     *
     * @param context       The context in which the method is called.
     * @param selectedImage The URI of the selected image.
     * @return A Bitmap object representing the processed image.
     * @throws IOException If there is an error reading the image or processing it.
     */
    public Bitmap handleSamplingAndRotationBitmap(Context context, Uri selectedImage) throws IOException {
        if (context == null || selectedImage == null) {
            throw new IllegalArgumentException("Context and selectedImage must not be null");
        }

        int MAX_HEIGHT = 1080;
        int MAX_WIDTH = 720;

        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;

        InputStream imageStream = null;
        try {
            imageStream = context.getContentResolver().openInputStream(selectedImage);
            if (imageStream == null) {
                throw new IOException("Unable to open input stream for the provided Uri");
            }
            BitmapFactory.decodeStream(imageStream, null, options);
        } catch (SecurityException e) {
            // Handle the security exception
            throw new IOException("Permission denied to access the URI", e);
        } finally {
            if (imageStream != null) {
                imageStream.close();
            }
        }

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options, MAX_WIDTH, MAX_HEIGHT);

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false;
        Bitmap img = null;
        try {
            imageStream = context.getContentResolver().openInputStream(selectedImage);
            if (imageStream == null) {
                throw new IOException("Unable to open input stream for the provided Uri");
            }
            img = BitmapFactory.decodeStream(imageStream, null, options);
            if (img == null) {
                throw new IOException("Failed to decode bitmap from the provided Uri");
            }
        } catch (SecurityException e) {
            // Handle the security exception
            throw new IOException("Permission denied to access the URI", e);
        } finally {
            if (imageStream != null) {
                imageStream.close();
            }
        }

        // Rotate the image if required
        return rotateImageIfRequired(context, img, selectedImage);
    }


    /**
     * This method calculates the inSampleSize for bitmap decoding.
     * It determines how much to downsample the image based on the requested width and height.
     *
     * @param options   The BitmapFactory.Options object containing the original dimensions of the image.
     * @param reqWidth  The required width for the decoded bitmap.
     * @param reqHeight The required height for the decoded bitmap.
     * @return The calculated inSampleSize value.
     */
    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }


    /**
     * This method rotates the image if required based on the EXIF orientation data.
     * It reads the EXIF data from the image and applies the appropriate rotation.
     *
     * @param context       The context in which the method is called.
     * @param img           The Bitmap image to be rotated.
     * @param selectedImage The URI of the selected image.
     * @return A Bitmap object representing the rotated image.
     * @throws IOException If there is an error reading the EXIF data.
     */
    private Bitmap rotateImageIfRequired(Context context, Bitmap img, Uri selectedImage) throws IOException {
        InputStream input = context.getContentResolver().openInputStream(selectedImage);
        ExifInterface ei;
        if (Build.VERSION.SDK_INT > 23) ei = new ExifInterface(input);
        else ei = new ExifInterface(selectedImage.getPath());
        int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return rotateImage(img, 90);
            case ExifInterface.ORIENTATION_ROTATE_180:
                return rotateImage(img, 180);
            case ExifInterface.ORIENTATION_ROTATE_270:
                return rotateImage(img, 270);
            default:
                return img;
        }
    }


    /**
     * This method rotates the given bitmap image by the specified degree.
     * It uses a Matrix to apply the rotation transformation.
     *
     * @param img    The Bitmap image to be rotated.
     * @param degree The degree by which to rotate the image.
     * @return A Bitmap object representing the rotated image.
     */
    private Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        return Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);
    }


    /**
     * This method shows a dialog with detected faces in the provided bitmap.
     * It checks if the context is an instance of Activity before showing the dialog.
     *
     * @param context The context in which the dialog is shown.
     * @param faces   The list of detected faces.
     * @param bitmap  The bitmap image containing the faces.
     */
    private void showFacesDialog(Context context, List<Face> faces, Bitmap bitmap) {
        if (context instanceof Activity activity) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                new FacesDialog(context, faces, bitmap).show();
            } else {
                Log.e("showFacesDialog", "Activity is not in a valid state to show dialog.");
            }
        } else {
            Log.e("showFacesDialog", "Context is not an instance of Activity.");
        }
    }


    @Override
    public int getItemCount() {
        return imageUris.size();
    }


    /**
     * This method requests permission to open the camera if it is not already granted.
     * If permission is granted, it opens the camera.
     *
     * @param mActivity The activity from which the permission request is made.
     */
    private void reqPermissonOpenCamera(Activity mActivity) {
        if (ContextCompat.checkSelfPermission(mActivity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(mActivity, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera(mActivity);
        }
    }


    /**
     * This method opens the camera to capture an image.
     * It logs an event to Firebase Analytics and starts the camera intent.
     * If the intent cannot be resolved, it shows a toast message.
     *
     * @param mActivity The activity from which the camera is opened.
     */

    public void openCamera(Activity mActivity) {
        if (mActivity == null) {
            Log.e("openCamera", "Activity is null, cannot proceed");
            return;
        }

        FirebaseAnalytics mFirebaseAnayticsG = FirebaseAnalytics.getInstance(mActivity);
        mFirebaseAnayticsG.logEvent(AnalyticsConstants.camera_view, null);

        photoData = new PhotoData(mActivity); // Ensure this is not using null context inside

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        PackageManager pm = mActivity.getPackageManager();

        if (pm != null && intent.resolveActivity(pm) != null) {
            mActivity.startActivityForResult(intent, REQUEST_CAMERA_PERMISSION);
        } else {
            Toast.makeText(mActivity, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }


    /**
     * This method opens the gallery to select an image.
     * It checks if the activity is not null and starts the gallery intent.
     * If the intent cannot be resolved, it logs an error message.
     */

    public void openGallery() {
        if (mActivity != null) {


            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            if (pickIntent.resolveActivity(mContext.getPackageManager()) != null) {
                try {
                    ((Activity) mContext).startActivityForResult(pickIntent, 101);
                } catch (ActivityNotFoundException e) {
                    Log.e("TAG", "Not Found.");
                }
            }
        } else {
            Log.d("mActivity", "openGallery: null");
        }
    }


    public static class GalleryImageViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;
        RelativeLayout galleryRelativeLayout;
        ProgressBar progress_bar;
        TextView optionNameGallery;
        ImageView chosenOneAn; // add this to the holder class

        public GalleryImageViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.imageView);
            progress_bar = itemView.findViewById(R.id.progress_bar);
            chosenOneAn = itemView.findViewById(R.id.chosenOne);
            optionNameGallery = itemView.findViewById(R.id.optionNameGallery);
            galleryRelativeLayout = itemView.findViewById(R.id.galleryRelativeLayout);


        }
    }


}
