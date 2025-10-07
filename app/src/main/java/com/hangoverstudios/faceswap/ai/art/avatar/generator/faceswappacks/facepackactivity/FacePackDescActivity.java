package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

public class FacePackDescActivity extends AppCompatActivity {
    public static FacePackDescActivity facePackDescActivityInstance;
    public FirebaseAnalytics mFirebaseAnaytics;
    FrameLayout ad_view_banner_single;
    private ImageView packDeatilsImage, selectedImage;
    private TextView catDesc, packCatNameText;
    private CardView generatePackCardView;
    private PhotoData photoData;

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

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_face_pack_desc);

        facePackDescActivityInstance = this;
        photoData = new PhotoData(this);
        setStatusBarBackground();
        catDesc = findViewById(R.id.catDesc);
        packDeatilsImage = findViewById(R.id.packDeatilsImage);
        selectedImage = findViewById(R.id.selectedImage);
        packCatNameText = findViewById(R.id.packCatName);
        generatePackCardView = findViewById(R.id.generatePackCardView);
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.pack_single_cat_sel_scr_view, null);

        ad_view_banner_single = findViewById(R.id.ad_view_banner_single);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (Splash.splashInstance != null) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableBannerAdInFaceDesc()) {
                    Splash.splashInstance.bannerAdShowAdUnit(ad_view_banner_single, "ca-app-pub-9569880823887785/3867896111", ad_view_banner_single);
                } else {
                    ad_view_banner_single.setVisibility(View.GONE);
                }
            }
        } else {
            ad_view_banner_single.setVisibility(View.GONE);
        }

        Intent intent = getIntent();
        if (intent != null) {
            if (CommonMethods.getInstance() != null) {
                String packInfoImage = intent.getStringExtra("packInfoImage");
                String dialogPurchaseImage = intent.getStringExtra("dialogPurchaseImage");
                String packDesc = intent.getStringExtra("packDesc");
                String packCatName = intent.getStringExtra("packCatName");
                String freePackCountUpto = intent.getStringExtra("freePackCountUpto");
                String totalItemCount = intent.getStringExtra("totalItemCount");
                String subscriptionKey = intent.getStringExtra("subscriptionKey");

                if (packCatName != null) {
                    packCatNameText.setText(packCatName);
                    CommonMethods.getInstance().setFacePackSelectedCatName(packCatName);

                }


                if (subscriptionKey != null) {

                    CommonMethods.getInstance().setSubscriptionKey(subscriptionKey);
                    Log.d("worldTourSubKey", "onCreate: " + subscriptionKey);
                }

                if (dialogPurchaseImage != null) {

                    CommonMethods.getInstance().setDialogPurchaseImage(dialogPurchaseImage);
                    Log.d("dialogImageUrlPurchase", "dialogPurchaseImage: " + dialogPurchaseImage);
                } else {
                    Log.d("dialogImageUrlPurchase", "nulll  dialogPurchaseImage : ");
                }

                if (freePackCountUpto != null) {

                    CommonMethods.getInstance().setFreePackCountUpto(freePackCountUpto);
                    CommonMethods.getInstance().setFreePackCountUptoAfterPro(freePackCountUpto);

                }

                if (totalItemCount != null) {

                    CommonMethods.getInstance().setTotalPackItemCount(totalItemCount);

                }
                if (packInfoImage != null) {

                    CommonMethods.getInstance().setUserSelectedImageName(extractSegmentAfterSecondSlash(packInfoImage));
                    Glide.with(this).load(packInfoImage).into(packDeatilsImage);

                } else {
                    Log.d("packDeatilsImage", "onCreate: ");
                }

                if (packDesc != null) {
                    catDesc.setText(packDesc);
                } else {
                    catDesc.setText(R.string.description_not_available);
                }
            }
        } else {
            Log.d("Description", "onCreate: No data available from intent");
        }

        generatePackCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setUserClickedOnFacePackToPickGalleryImage(true);
                }

                MyFirebaseLogEvents.logCustomEvent(FacePackDescActivity.this,"pack_desc_sel_generate_click_in_app_started");
                Intent goInAppGal = new Intent(FacePackDescActivity.this, InAppGalleryActivity.class);
                startActivity(goInAppGal);
                finish();
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });


        findViewById(R.id.backFacePacjAct).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);

    }


    public String extractSegmentAfterSecondSlash(String url) {
        String[] parts = url.split("/");
        if (parts.length > 4) {
            return parts[4];
        }
        return "";
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

}