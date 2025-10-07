package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.GalleryImageAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adaters.GalleryRecentAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ImageSaverFromImageView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PhotoUploadHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastImage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SharedImageSelection;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UploadPhotoWarningDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UserImagePreferences;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.UserImageSavePreferences;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.CommonScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackSelectGenderActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.isCouplePhotoUploaded;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InAppGalleryActivity extends AppCompatActivity implements isCouplePhotoUploaded {

    // Constants for permission requests and settings
    public static final int REQUEST_STORAGE_PERMISSION = 2;
    private static final int SETTINGS_REQUEST_CODE = 123;
    private final List<String> recentlyAddedImages = new ArrayList<>();
    private final String[] appPermissions = {Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    private final ImageSaverFromImageView imageSaverFromImageView = new ImageSaverFromImageView();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    int demoNum = 0;
    ImageView goToCrop;
    ConstraintLayout demoLAu;
    private GalleryImageAdapter galleryImageAdapter = new GalleryImageAdapter();
    private PhotoData photoData;
    private RecyclerView galleryRecyclerview, recentlyUsedRecyclerviewRec;
    private ImageView backiag, help;
    private ImageView demo1Rel, demo2Rel, demo3Rel, demo4Rel, nativeAdInAppGal;
    private ImageView demo1Tick, demo2Tick, demo3Tick, demo4Tick;
    private Uri demo1Uri, demo2Uri, demo3Uri, demo4Uri;
    private LinearLayout demoViews, recentlyUsedLin;
    private FrameLayout small_native_ad_container;
    private FirebaseAnalytics mFirebaseAnalytics;
    private GalleryRecentAdapter galleryRecentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_in_app_gallery);


        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnalytics.logEvent(AnalyticsConstants.INAPP_GALLERY_SCREEN, null);


        // Initialize views and setup the gallery adapter
        galleryRecyclerview = findViewById(R.id.galleryRecyclerview);
        recentlyUsedLin = findViewById(R.id.recentlyUsedLin);
        recentlyUsedRecyclerviewRec = findViewById(R.id.recentlyUsedRecyclerviewRec);
        backiag = findViewById(R.id.backiag);
        demoLAu = findViewById(R.id.demoLAu);
        demo1Rel = findViewById(R.id.demo1Rel);
        demo2Rel = findViewById(R.id.demo2Rel);
        demo3Rel = findViewById(R.id.demo3Rel);
        demo4Rel = findViewById(R.id.demo4Rel);
        demoViews = findViewById(R.id.demoViews);
        goToCrop = findViewById(R.id.goToCrop);
        demo1Tick = findViewById(R.id.demo1Tick);
        demo2Tick = findViewById(R.id.demo2Tick);
        demo3Tick = findViewById(R.id.demo3Tick);
        demo4Tick = findViewById(R.id.demo4Tick);
        small_native_ad_container = findViewById(R.id.small_native_ad_container);


        demo1Uri = new ImageSaverFromImageView().saveImageToDevice(this, demo1Rel, "demo1");
        demo2Uri = new ImageSaverFromImageView().saveImageToDevice(this, demo2Rel, "demo2");
        demo3Uri = new ImageSaverFromImageView().saveImageToDevice(this, demo3Rel, "demo3");
        demo4Uri = new ImageSaverFromImageView().saveImageToDevice(this, demo4Rel, "demo4");

        final FrameLayout nativeExit = findViewById(R.id.nativeadInApp);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnablenNativeAdInInAppGallery()) {
                CommonMethods.getInstance().loadNativeAd(this, "ca-app-pub-9569880823887785/6494059451", nativeExit);
            } else {
                nativeExit.setVisibility(View.GONE);
            }
        } else {
            nativeExit.setVisibility(View.GONE);
        }


        new Handler(Looper.getMainLooper()).post(() -> {
            goToCrop.setOnClickListener(v -> {

                String fromOption = SharedImageSelection.getFrom();
                if (fromOption != null) {
                    if (!fromOption.equals("")) {
                        if (fromOption.equals("main")) {

                            MyFirebaseLogEvents.logCustomEvent(InAppGalleryActivity.this, "in_app_gallery_select_image_uploaded_started");

                            Uri imageUri = SharedImageSelection.getSelectedImageUri();
                            if (imageUri != null) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    runFaceDetection(imageUri);
                                });
                            } else {
                                Log.d("imageUri", "1: ");
                            }
                        } else if (fromOption.equals("recent")) {

                            MyFirebaseLogEvents.logCustomEvent(InAppGalleryActivity.this, "in_app_gallery_select_recent_image_uploaded_started");

                            if (CommonMethods.getInstance() != null) {
                                Uri imageUri = SharedImageSelection.getSelectedImageUri();
                                if (imageUri != null) {
                                    FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(InAppGalleryActivity.this);
                                    mFirebaseAnaytics.logEvent(AnalyticsConstants.in_app_recents_select, null);
                                    String modifiedPath = convertFilePath(imageUri.toString());
                                    if (modifiedPath != null) {
                                        CommonMethods.getInstance().saveDemoValue(InAppGalleryActivity.this, true);
                                        CommonMethods.getInstance().setOpenedInAllGalleryActivity(true);

                                        if (CommonMethods.getInstance() != null) {

                                            if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {

                                                if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                    babyFacePackIntentAction(modifiedPath);
                                                    Log.d("coupleTattoCat", "1: ");
                                                } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                                    facePackIntentAction(modifiedPath);
                                                    Log.d("coupleTattoCat", "2: ");
                                                } else {
                                                    CommonMethods.getInstance().setUserSelectedAllImageCommonFilePath(modifiedPath);
                                                    CommonMethods.getInstance().setCoupleUserCustomFaceUploadedPhotoPath(modifiedPath);
                                                    finish();
                                                }


                                            } else if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                                facePackIntentAction(modifiedPath);
                                            } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                                                babyFacePackIntentAction(modifiedPath);
                                            } else {

                                                CommonMethods.getInstance().setUserUploadedPath(modifiedPath);
                                                SelectedUserLastImage.saveSharePreferenceFile(InAppGalleryActivity.this, modifiedPath);


                                                boolean isUploaded = PhotoUploadHandler.getInstance(InAppGalleryActivity.this).isPhotoUploaded();
                                                if (isUploaded || CommonMethods.getInstance().isChangePhotoFromResultSouceChoose()) {
                                                    if (Result.result != null) {
                                                        Result.result.finish();
                                                    }
                                                    if (CommonMethods.getInstance().getCommonScreenActivity() != null) {
                                                        CommonMethods.getInstance().getCommonScreenActivity().finish();
                                                        Log.d("csFinished", "Working 2");
                                                    }
                                                    navigateToCommonScreen(InAppGalleryActivity.this, CommonScreen.class);
                                                    Log.d("GalleryRecentAdapter", "Working 1");
                                                } else {
                                                    Log.d("GalleryRecentAdapter", "Working 2");
                                                    finish();
                                                }


                                                int visitCount = UserImagePreferences.getUserVisitSession(InAppGalleryActivity.this);
                                                switch (visitCount) {
                                                    case 0:
                                                        Log.d("UserUploadProcess", "First visit session  facebitmapSaver");
                                                        UserImagePreferences.saveFirstImagePath(InAppGalleryActivity.this, modifiedPath);
                                                        CommonMethods.getInstance().setCsUpdatePhotoCount(0);
                                                        CommonMethods.getInstance().setFirstPhotoUploded(true);
                                                        UserImageSavePreferences.saveUserVisitCount(InAppGalleryActivity.this, 0);
                                                        break;

                                                }

                                                CommonMethods.getInstance().setUserSelectedAllImageCommonFilePath(modifiedPath);

                                                PhotoUploadHandler photoUploadHandler = PhotoUploadHandler.getInstance(InAppGalleryActivity.this);
                                                photoUploadHandler.setPhotoUploaded(InAppGalleryActivity.this, false);


                                            }
                                        }


                                        Log.d("fileUploaded", " recent adapter ::: true");


                                    } else {
                                        Log.e("GalleryAdapter", "File path conversion failed for URI: ");
                                    }
                                } else {
                                    Log.e("GalleryAdapter", "issue is here user is restricting");
                                }


                            } else {
                                Log.e("GalleryAdapter", "CommonMethods instance is null");
                            }
                        } else if (fromOption.equals("demo")) {

                            MyFirebaseLogEvents.logCustomEvent(InAppGalleryActivity.this, "in_app_gallery_select_demo_image_uploaded_started");


                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setDemoImageClicked(true);
                                CommonMethods.getInstance().setOpenedInAllGalleryActivity(true);
                                CommonMethods.getInstance().saveDemoValue(InAppGalleryActivity.this, true);

                                if (demoNum == 1) {
                                    imageSaverFromImageView.saveImageToDevice(InAppGalleryActivity.this, demo1Rel);
                                } else if (demoNum == 2) {
                                    imageSaverFromImageView.saveImageToDevice(InAppGalleryActivity.this, demo2Rel);
                                } else if (demoNum == 3) {
                                    imageSaverFromImageView.saveImageToDevice(InAppGalleryActivity.this, demo3Rel);
                                } else if (demoNum == 4) {
                                    imageSaverFromImageView.saveImageToDevice(InAppGalleryActivity.this, demo4Rel);
                                }

                                if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
                                    facePackIntentWithRestricted();
                                    return;
                                }

                                if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple") || CommonMethods.getInstance() != null && CommonMethods.getInstance().isInBetweenItemsCoupleIsImageThere()) {
                                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getCoupleUserCustomFaceUploadedPhotoPath() == null) {
                                        Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    finish();
                                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                                    return;
                                }

                                facePackIntentWithRestricted();

                            }


                        }


                    } else {
                        Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                }

            });
        });

        help = findViewById(R.id.help);

        backiag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        demo1Rel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.in_app_demo_select, null);
                executorService.execute(() -> {
                    demoNum = 1;
                    SharedImageSelection.setSelectedImageUri(demo1Uri, true, "demo");
                    SharedImageSelection.setIsGalleryImageSelected(false);
                    SharedImageSelection.setIsRecentImageSelected(false);
                    runOnUiThread(() -> updateDemoTicks(demo1Uri)); // Update UI on main thread
                });
            }
        });


        demo2Rel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.in_app_demo_select, null);
                executorService.execute(() -> {
                    demoNum = 2;
                    SharedImageSelection.setSelectedImageUri(demo2Uri, true, "demo");
                    SharedImageSelection.setIsGalleryImageSelected(false);
                    SharedImageSelection.setIsRecentImageSelected(false);
                    runOnUiThread(() -> updateDemoTicks(demo2Uri)); // Update UI on main thread
                });
            }
        });


        demo3Rel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.in_app_demo_select, null);
                executorService.execute(() -> {
                    demoNum = 3;
                    SharedImageSelection.setSelectedImageUri(demo3Uri, true, "demo");
                    SharedImageSelection.setIsGalleryImageSelected(false);
                    SharedImageSelection.setIsRecentImageSelected(false);
                    runOnUiThread(() -> updateDemoTicks(demo3Uri)); // Update UI on main thread
                });
            }
        });


        demo4Rel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.in_app_demo_select, null);
                executorService.execute(() -> {
                    demoNum = 4;
                    SharedImageSelection.setSelectedImageUri(demo4Uri, true, "demo");
                    SharedImageSelection.setIsGalleryImageSelected(false);
                    SharedImageSelection.setIsRecentImageSelected(false);
                    runOnUiThread(() -> updateDemoTicks(demo4Uri)); // Update UI on main thread
                });
            }
        });

        help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setEnabled(false);

                UploadPhotoWarningDialog uploadPhotoWarningDialog = new UploadPhotoWarningDialog(InAppGalleryActivity.this);
                uploadPhotoWarningDialog.showTutorialDialog();
                v.postDelayed(() -> v.setEnabled(true), 1000); // 1000ms delay
            }
        });

        findViewById(R.id.fileGoToSetting).setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package", getPackageName(), null);
            intent.setData(uri);
            startActivityForResult(intent, SETTINGS_REQUEST_CODE);

        });


        photoData = new PhotoData(this);

        new Handler(Looper.getMainLooper()).post(() -> {

            // Check and request permissions if necessary
            if (checkAndRequestPermission()) {
                fetchLatestImages();
                setRecentlyUsed();
            }

            // Set status bar as gradient
            setStatusBarBackground();

            // Apply slide-in animations
            setSlideInAnimation(galleryRecyclerview);
            setSlideInAnimation(demoViews);

        });


    }

    private void setupSharedImageListener() {
        SharedImageSelection.setListener(() -> {
            if (galleryImageAdapter != null) {
                galleryImageAdapter.notifyDataSetChanged();
            }
            if (galleryRecentAdapter != null) {
                galleryRecentAdapter.notifyDataSetChanged();
            }
            // Call demo tick update too
            Uri selectedUri = SharedImageSelection.getSelectedImageUri();
            boolean isDemo = SharedImageSelection.isDemoImageSelected();
            if (isDemo) updateDemoTicks(selectedUri);
            else updateDemoTicks(null); // hide all demo ticks
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserClickedOnFacePackToPickGalleryImage(false);
            CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImage(false);
        }
    }

    private void updateDemoTicks(Uri selectedUri) {
        String selectedPath = selectedUri != null ? selectedUri.getPath() : "";

        demo1Tick.setVisibility(uriEqualsByPath(demo1Uri, selectedPath) ? View.VISIBLE : View.GONE);
        demo2Tick.setVisibility(uriEqualsByPath(demo2Uri, selectedPath) ? View.VISIBLE : View.GONE);
        demo3Tick.setVisibility(uriEqualsByPath(demo3Uri, selectedPath) ? View.VISIBLE : View.GONE);
        demo4Tick.setVisibility(uriEqualsByPath(demo4Uri, selectedPath) ? View.VISIBLE : View.GONE);
    }

    private boolean uriEqualsByPath(Uri uri, String pathToMatch) {
        return uri != null && pathToMatch != null && uri.getPath().equals(pathToMatch);
    }


    private void babyFacePackIntentAction(String modifiedPath) {
        if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedFatherPhoto()) {
            CommonMethods.getInstance().setStoreFatherImage(modifiedPath);
        } else if (CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImageUploadedMotherPhoto()) {
            CommonMethods.getInstance().setStoreMotherImage(modifiedPath);
        }
        finish();
    }

    private void facePackIntentAction(String modifiedPath) {
        CommonMethods.getInstance().setUserSelectedPathForPack(modifiedPath);

        if (CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
            Intent goGenderAct = new Intent(InAppGalleryActivity.this, FacePackSelectGenderActivity.class);
            startActivity(goGenderAct);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        } else {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }

    private void facePackIntentWithRestricted() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnFacePackToPickGalleryImage()) {
            Intent goGenderAct = new Intent(InAppGalleryActivity.this, FacePackSelectGenderActivity.class);
            startActivity(goGenderAct);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        } else {
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isUserClickedOnBabyGenToPickGalleryImage()) {
                Log.d("BitmapSaverRec1", "ai baby finished");
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            } else {
                if (CommonMethods.getInstance() != null) {
                    boolean isUploaded = PhotoUploadHandler.getInstance(InAppGalleryActivity.this).isPhotoUploaded();
                    if (isUploaded || CommonMethods.getInstance().isChangePhotoFromResultSouceChoose()) {
                        navigateToCommonScreen(InAppGalleryActivity.this, CommonScreen.class);
                        if (Result.result != null) {
                            Result.result.finish();
                        }
                        if (CommonMethods.getInstance().getCommonScreenActivity() != null) {
                            CommonMethods.getInstance().getCommonScreenActivity().finish();
                            Log.d("csFinished", "Working 1");
                        }
                        Log.d("BitmapSaverRec1", "Navigating to CommonScreen");
                    } else {
                        Log.d("BitmapSaverRec1", "Finishing Activity as photo is not uploaded");
                        finish();
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    }
                }
            }

        }

    }

    private String convertFilePath(String originalPath) {
        // Remove "file://" from the beginning of the path
        return originalPath.replace("file://", "");
    }

    public void navigateToCommonScreen(Context context, Class<?> targetClass) {
        // Null checks for the essential parameters
        if (context == null) {
            Log.e("BitmapSaverRec1", "Context is null. Cannot navigate to CommonScreen.");
            return;
        }

        try {
            // Set up intent and extras
            Intent intent = new Intent(context, targetClass);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(context,
                    R.anim.slide_in_right, R.anim.slide_out_left);
            context.startActivity(intent, options.toBundle());
            ((Activity) context).finish();
        } catch (Exception e) {
            Log.e("BitmapSaverRec1", "Error navigating to CommonScreen: " + e.getMessage(), e);
        }
    }

    // Request the necessary permissions for storage
    public boolean checkAndRequestPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 32) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.pop_up_grant_per_gallery_view, null);
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_STORAGE_PERMISSION);
                return false;
            } else {
                return true;
            }
        } else {
            ArrayList<String> permissionsToRequest = new ArrayList<>();
            for (String permission : appPermissions) {
                if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                    permissionsToRequest.add(permission);
                }
            }
            if (permissionsToRequest.isEmpty()) {
                return true;
            }
            mFirebaseAnalytics.logEvent(AnalyticsConstants.pop_up_grant_per_gallery_view, null);
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), REQUEST_STORAGE_PERMISSION);
            return false;
        }
    }

    private void setSlideInAnimation(View view) {
        Animation animation = new TranslateAnimation(Animation.RELATIVE_TO_PARENT, -0.6f, // Start point (from left)
                Animation.RELATIVE_TO_PARENT, 0.0f,  // End point (to original position)
                Animation.RELATIVE_TO_PARENT, 0.0f,  // No vertical translation
                Animation.RELATIVE_TO_PARENT, 0.0f);
        animation.setDuration(600); // Animation duration in milliseconds
        view.startAnimation(animation);
    }


    // Handle permission request results
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLatestImages();
                setRecentlyUsed();
            } else {
                findViewById(R.id.inAppGalRecView).setVisibility(View.GONE);
                findViewById(R.id.recentlyUsedLin).setVisibility(View.GONE);
                findViewById(R.id.ManuallyGalleryPermission_Layout).setVisibility(View.VISIBLE);

            }
        }

        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("InAppGalleryActivityCamera", "onRequestPermissionsResult: ");
                galleryImageAdapter.openCamera(InAppGalleryActivity.this);
            } else {
                Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                galleryImageAdapter.openGallery();
            } else {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.pop_up_perm_denied, null);
                Toast.makeText(this, R.string.camera_permission_denied_1, Toast.LENGTH_SHORT).show();
            }
        }
    }


    @SuppressLint("StaticFieldLeak")
    private void fetchLatestImages() {
        new AsyncTask<Void, Void, List<String>>() {
            @Override
            protected List<String> doInBackground(Void... voids) {
                List<String> imagePaths = new ArrayList<>();
                imagePaths.add("camera_iag"); // Placeholder for camera
                imagePaths.add("gallery_iag"); // Placeholder for gallery

                String[] projection = {MediaStore.Images.Media._ID, MediaStore.Images.Media.DATA};
                String orderBy = MediaStore.Images.Media.DATE_TAKEN + " DESC";

                String selection = MediaStore.Images.Media.MIME_TYPE + " IN (?, ?, ?) AND " +
                        MediaStore.Images.Media.DATA + " NOT LIKE ? AND " +
                        MediaStore.Images.Media.DATA + " NOT LIKE ?";

                String[] selectionArgs = new String[]{
                        "image/jpeg", "image/png", "image/jpg",
                        "%/fsmUserPhoto/%", "%/facePacksPhoto/%"
                };


                Cursor cameraAndGalleryCursor = getContentResolver().query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        projection,
                        selection,
                        selectionArgs,
                        orderBy
                );

                if (cameraAndGalleryCursor != null) {
                    while (cameraAndGalleryCursor.moveToNext()) {
                        int columnIndex = cameraAndGalleryCursor.getColumnIndex(MediaStore.Images.Media.DATA);
                        String imagePath = cameraAndGalleryCursor.getString(columnIndex);
                        imagePaths.add(imagePath); // Add the image path as a string
                    }
                    cameraAndGalleryCursor.close();
                }
                return imagePaths; // Return the list of image paths
            }

            @Override
            protected void onPostExecute(List<String> imagePaths) {
                // Check if the RecyclerView and imagePaths are not null
                if (galleryRecyclerview != null && imagePaths != null && !imagePaths.isEmpty()) {
                    GridLayoutManager ss = new GridLayoutManager(InAppGalleryActivity.this, 4); // 4 columns in the grid
                    galleryRecyclerview.setLayoutManager(ss);
                    galleryImageAdapter = new GalleryImageAdapter(InAppGalleryActivity.this, InAppGalleryActivity.this, imagePaths);
                    galleryRecyclerview.setAdapter(galleryImageAdapter);

                    // Notify the adapter that the dataset has changed

                    if (galleryImageAdapter != null) {
                        galleryImageAdapter.notifyDataSetChanged();
                    }
                    if (galleryRecentAdapter != null) {
                    }
                    setupSharedImageListener();
                } else {
                    // Handle the null or empty state here, for example:
                    Log.e("Gallery", "RecyclerView or imagePaths is null/empty");
                    // You could also show a message to the user if needed
                }
            }
        }.execute();
    }


    private void setRecentlyUsed() {
        // Clear existing imageUrisCartoon list if needed
        recentlyAddedImages.clear();

        executorService.execute(() -> {
            String[] projection = {MediaStore.Images.Media._ID, MediaStore.Images.Media.DATA};
            String orderBy = MediaStore.Images.Media.DATE_TAKEN + " DESC";

            String selection = MediaStore.Images.Media.DATA + " LIKE ? OR " + MediaStore.Images.Media.DATA + " LIKE ?";
            String[] selectionArgs = new String[]{"%fsmUserPhoto%", "%facePacksPhoto%"};

            Cursor faceSwapCursor = null;
            try {
                faceSwapCursor = getContentResolver().query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        projection,
                        selection,
                        selectionArgs,
                        orderBy
                );

                if (faceSwapCursor != null) {
                    while (faceSwapCursor.moveToNext()) {
                        int columnIndex = faceSwapCursor.getColumnIndex(MediaStore.Images.Media.DATA);
                        String imagePath = faceSwapCursor.getString(columnIndex);
                        Uri imageUri = Uri.parse("file://" + imagePath);
                        recentlyAddedImages.add(0, imageUri.toString()); // Add at the 0th position
                    }
                }
            } catch (Exception e) {
                Log.e("setRecentlyUsedAsync", "Error querying MediaStore", e);
            } finally {
                if (faceSwapCursor != null) {
                    faceSwapCursor.close();
                }
            }

            // Update the UI on the main thread
            runOnUiThread(this::updateUI);
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void updateUI() {
        if (recentlyAddedImages.isEmpty()) {
            recentlyUsedLin.setVisibility(View.GONE);
        } else {
            recentlyUsedLin.setVisibility(View.VISIBLE);
        }

        if (recentlyUsedRecyclerviewRec != null && !recentlyAddedImages.isEmpty()) {
            LinearLayoutManager recentlyUsedLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
            recentlyUsedRecyclerviewRec.setLayoutManager(recentlyUsedLayoutManager);
            galleryRecentAdapter = new GalleryRecentAdapter(this, this, recentlyAddedImages);
            recentlyUsedRecyclerviewRec.setAdapter(galleryRecentAdapter);
            galleryRecentAdapter.notifyDataSetChanged();

            // Call only if galleryImageAdapter is already set
            if (galleryImageAdapter != null) {
                setupSharedImageListener();
            }
        }
    }


    // Handle results from the settings activity and other activities
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        if (requestCode == SETTINGS_REQUEST_CODE) {
            if (android.os.Build.VERSION.SDK_INT >= 32) {
                if (ContextCompat.checkSelfPermission(InAppGalleryActivity.this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                    findViewById(R.id.ManuallyGalleryPermission_Layout).setVisibility(View.GONE);
                    findViewById(R.id.inAppGalRecView).setVisibility(View.VISIBLE);
                    findViewById(R.id.recentlyUsedLin).setVisibility(View.VISIBLE);
                    fetchLatestImages();
                    setRecentlyUsed();
                } else {
                    findViewById(R.id.inAppGalRecView).setVisibility(View.GONE);
                    findViewById(R.id.recentlyUsedLin).setVisibility(View.GONE);
                    findViewById(R.id.ManuallyGalleryPermission_Layout).setVisibility(View.VISIBLE);

                }
            } else {
                if (ContextCompat.checkSelfPermission(InAppGalleryActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    findViewById(R.id.ManuallyGalleryPermission_Layout).setVisibility(View.GONE);
                    findViewById(R.id.inAppGalRecView).setVisibility(View.VISIBLE);
                    findViewById(R.id.recentlyUsedLin).setVisibility(View.VISIBLE);
                    fetchLatestImages();
                    setRecentlyUsed();


                } else {
                    findViewById(R.id.inAppGalRecView).setVisibility(View.GONE);
                    findViewById(R.id.recentlyUsedLin).setVisibility(View.GONE);
                    findViewById(R.id.ManuallyGalleryPermission_Layout).setVisibility(View.VISIBLE);
                }
            }

        }

        if (requestCode == 101 && resultCode == -1 && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                mFirebaseAnalytics.logEvent(AnalyticsConstants.gallery_took_photo_view, null);
                //gallery
                Log.d("uri_checking", "called runface detection ");
                runFaceDetection(uri);

            } else {
                Log.d("uri_checking", "onActivityResult: null2 ");

            }
        } else if (resultCode == -1 && requestCode == 1001 && data != null) {


            if (data != null && data.getExtras() != null) {
                Object bitmapObj = data.getExtras().get("data");
                if (bitmapObj instanceof Bitmap) {
                    Bitmap imageBitmap = (Bitmap) bitmapObj;
                    galleryImageAdapter.runFaceDetection(imageBitmap, InAppGalleryActivity.this);
                } else {
                    // Handle case when bitmap is null or not a Bitmap instance
                    Toast.makeText(this, "Image capture failed. Please try again.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Handle null intent or extras
                Toast.makeText(this, "No image data received.", Toast.LENGTH_SHORT).show();
            }


        }


    }


    private void runFaceDetection(Uri imageUri) {
        try {
            if (galleryImageAdapter != null && galleryImageAdapter.handleSamplingAndRotationBitmap(InAppGalleryActivity.this, imageUri) != null) {
                Bitmap bitmap = galleryImageAdapter.handleSamplingAndRotationBitmap(InAppGalleryActivity.this, imageUri);
                if (bitmap != null) {
                    Log.d("uri_checking", "not null bitmap ");
                    galleryImageAdapter.runFaceDetection(bitmap, InAppGalleryActivity.this);
                } else {
                    Log.d("uri_checking", "is null is null  ");
                }
            }
        } catch (Exception e) {
            Log.d("ExceptionCalled", "runFaceDetection: ");
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();


        finish();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setUserClickedOnBabyGenToPickGalleryImage(false);
        }
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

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
    public void uploadedCoupleLeftPhoto(boolean isUploaded) {

    }

    @Override
    public void uploadedCoupleRightPhoto(boolean isUploaded) {

    }
}