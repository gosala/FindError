package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackfragment.FacePackHomeFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

public class FacePacksHomeActivity extends AppCompatActivity {

    public FirebaseAnalytics mFirebaseAnaytics;
    RelativeLayout bannerFacePack;
    FrameLayout ad_view_banner_pack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_face_packs_home);
        ad_view_banner_pack = findViewById(R.id.ad_view_banner_pack);
        View layoutShimmer = findViewById(R.id.layoutShimmer);
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        mFirebaseAnaytics.logEvent(AnalyticsConstants.FACE_PACK_SCREEN, null);

        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (Splash.splashInstance != null) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCollapsingBannerInFacePackHomeScreen()) {
                    Splash.splashInstance.bannerAdShowCollapsible(FacePacksHomeActivity.this,
                            layoutShimmer, ad_view_banner_pack, "ca-app-pub-9569880823887785/6075272961");
                } else {
                    ad_view_banner_pack.setVisibility(View.GONE);
                }
            }
        } else {
            ad_view_banner_pack.setVisibility(View.GONE);
        }
        // Load the fragment
        if (savedInstanceState == null) {
            loadFragment();
        }

        setStatusBarBackground();
        setOnClics();
    }

    private void setOnClics() {
        findViewById(R.id.backSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loadFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragmentContainer, new FacePackHomeFragment());
        transaction.commit();
    }

    @Override
    public void onBackPressed() {

        super.onBackPressed();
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

}
