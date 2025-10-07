package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result.pathToSaveFacePackImage;
import static com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result.pathtoSave;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.adloder.InterstitialAdManagerNew;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.CreationsAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.HashSet;

public class MyCreations extends AppCompatActivity {
    private static final int REQUEST_STORAGE_PERMISSION = 2;
    private static final int STORAGE_PERMISSION_CREATIONS = 3;
    public static LinearLayout imageNotThereLay;
    private final Bundle myCreationsAnlyticsBundle = new Bundle();
    public FirebaseAnalytics mFirebaseAnaytics;
    CreationsAdapter creationsAdapter;
    String selectedType;
    View creationLine, facePackLine;
    LinearLayout openPack, openCreation;
    private RecyclerView mRecyclerView;
    private ImageView creationsBack;
    FrameLayout ad_view_banner_creations;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_creations);

        setStatusBarBackground();

        mRecyclerView = findViewById(R.id.mRecyclerView2);
        imageNotThereLay = findViewById(R.id.imageNotThereLay2);
        creationsBack = findViewById(R.id.creationsBack);
        creationLine = findViewById(R.id.creationLine);
        facePackLine = findViewById(R.id.facePackLine);
        openPack = findViewById(R.id.openPack);
        openCreation = findViewById(R.id.openCreation);
        ad_view_banner_creations = findViewById(R.id.ad_view_banner_creations);

        openCreation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                facePackLine.setVisibility(View.INVISIBLE);
                creationLine.setVisibility(View.VISIBLE);
                setImageAdapter(fetchAllImages("creations"));
            }
        });

        openPack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                facePackLine.setVisibility(View.VISIBLE);
                creationLine.setVisibility(View.INVISIBLE);
                setImageAdapter(fetchAllImages("pack"));
            }
        });

        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        myCreationsAnlyticsBundle.putString("Activity", "MyCreations");

        if (CommonMethods.getInstance() != null) {
            if (!CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isCreationInterstitial()) {
                    CommonMethods.getInstance().setCreationAdVoilention(true);
                    InterstitialAdManagerNew.getInstance().showAdWithLoading(
                                this,
                                () -> {

                                }
                        );

                }
            }
        }

        if (android.os.Build.VERSION.SDK_INT >= 32) {
            if (ContextCompat.checkSelfPermission(MyCreations.this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(MyCreations.this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_STORAGE_PERMISSION);
            }
        } else if (ContextCompat.checkSelfPermission(MyCreations.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MyCreations.this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_STORAGE_PERMISSION);
        }

        creationsBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                creationsBack.setSelected(true);
                onBackPressed();
            }
        });

        if (fetchAllImages("pack").isEmpty()) {
            openPack.setVisibility(View.GONE);
            setImageAdapter(fetchAllImages("creations"));
            facePackLine.setVisibility(View.INVISIBLE);
            creationLine.setVisibility(View.VISIBLE);
        } else if (fetchAllImages("creations").isEmpty()) {
            openCreation.setVisibility(View.GONE);
            setImageAdapter(fetchAllImages("pack"));
            facePackLine.setVisibility(View.VISIBLE);
            creationLine.setVisibility(View.INVISIBLE);
        } else {

            facePackLine.setVisibility(View.INVISIBLE);
            creationLine.setVisibility(View.VISIBLE);
            openCreation.setVisibility(View.VISIBLE);
        }

        if (fetchAllImages("creations").isEmpty() && fetchAllImages("pack").isEmpty()) {
            openPack.setVisibility(View.GONE);
            openCreation.setVisibility(View.VISIBLE);
            facePackLine.setVisibility(View.INVISIBLE);
            creationLine.setVisibility(View.VISIBLE);
            openCreation.setVisibility(View.VISIBLE);

        }

        if (!fetchAllImages("creations").isEmpty() && !fetchAllImages("pack").isEmpty()) {
            openPack.setVisibility(View.VISIBLE);
            openCreation.setVisibility(View.VISIBLE);
            facePackLine.setVisibility(View.INVISIBLE);
            creationLine.setVisibility(View.VISIBLE);
            openCreation.setVisibility(View.VISIBLE);
            setImageAdapter(fetchAllImages("creations"));
        }


    }

    @Override
    public void onBackPressed() {
        if (RemoteValues.getRemoteValues() != null) {
            RemoteValues.getRemoteValues().setSortingChanged(true);
        }
        finish();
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

    private void setImageAdapter(final ArrayList<String> imageFilesList) {
        if (mRecyclerView != null && imageFilesList != null && !imageFilesList.isEmpty()) {

           /* if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (Splash.splashInstance != null) {
                    Splash.splashInstance.bannerAdShowCollapsible(ad_view_banner_creations);
                }
            }else{
                ad_view_banner_creations.setVisibility(View.GONE);
            }*/

            creationsAdapter = new CreationsAdapter(MyCreations.this, imageFilesList, selectedType);
            StaggeredGridLayoutManager gridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            mRecyclerView.setLayoutManager(gridLayoutManager);
            mRecyclerView.setNestedScrollingEnabled(true);
            mRecyclerView.setAdapter(creationsAdapter);
        } else {
//            ad_view_banner_creations.setVisibility(View.INVISIBLE);
            Log.e("CreationsAdapter", "mRecyclerView or imageFilesList is null/empty");
        }
    }


    public ArrayList<String> fetchAllImages(String from) {
        ArrayList<String> mediaList = new ArrayList<>();
        HashSet<String> mediaPathSet = new HashSet<>();
        String[] imageProjection = {MediaStore.Images.Media._ID, MediaStore.Images.Media.DATA};
        String[] videoProjection = {MediaStore.Video.Media._ID, MediaStore.Video.Media.DATA};
        String selection = MediaStore.Images.Media.DATA + " LIKE ?";
        String videoSelection = MediaStore.Video.Media.DATA + " LIKE ?";
        String orderBy = MediaStore.Images.Media.DATE_TAKEN + " DESC";
        String pathToFacePackImages = pathToSaveFacePackImage() + "%";
        String pathToSavedImages = pathtoSave() + "%";
        String relativeVideoPath = Environment.DIRECTORY_MOVIES + "/FSVideos";
        String pathToVideoFiles = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" + relativeVideoPath + "/%";

        if (from.equals("creations")) {
            fetchMediaFromPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imageProjection, selection, new String[]{pathToSavedImages}, orderBy, mediaList, mediaPathSet);
            fetchMediaFromPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, videoProjection, videoSelection, new String[]{pathToVideoFiles}, orderBy, mediaList, mediaPathSet);
        } else {
            fetchMediaFromPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imageProjection, selection, new String[]{pathToFacePackImages}, orderBy, mediaList, mediaPathSet);
        }

        String excludedPath = "storage/emulated/0/Pictures/facePacksPhoto/";
        mediaList.removeIf(path -> path.contains(excludedPath));

        Log.d("addDataFromPack", "fetchAllImages: " + mediaList);
        return mediaList;
    }


    private void fetchMediaFromPath(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String orderBy,
            ArrayList<String> mediaList,
            HashSet<String> mediaPathSet
    ) {
        synchronized (this) {
            try (Cursor cursor = getContentResolver().query(uri, projection, selection, selectionArgs, orderBy)) {
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                        String mediaPath = cursor.getString(columnIndex);
                        synchronized (mediaPathSet) {
                            if (!mediaPathSet.contains(mediaPath)) {
                                runOnUiThread(() -> {
                                    mediaList.add(0, mediaPath);
                                    mediaPathSet.add(mediaPath);
                                });
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onResume() {
        super.onResume();

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getMainUrl() == null) {
                Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        } else {
            Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                new CountDownTimer(100, 100) {
                    public void onTick(long millisUntilFinished) {
                        // Not used in this example
                    }

                    public void onFinish() {
                        setImageAdapter(fetchAllImages("creations"));
                    }
                }.start();
            } else {
                Toast.makeText(MyCreations.this, R.string.gallery_permission_denied, Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == STORAGE_PERMISSION_CREATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                new CountDownTimer(100, 100) {
                    public void onTick(long millisUntilFinished) {
                        // Not used in this example
                    }

                    public void onFinish() {
                        setImageAdapter(fetchAllImages("creations"));
                    }
                }.start();
            } else {
                Toast.makeText(MyCreations.this, R.string.gallery_permission_denied_2, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}