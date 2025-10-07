package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class PrivacyPolicy extends AppCompatActivity {

    public FirebaseAnalytics mFirebaseAnaytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
        

        setContentView(R.layout.activity_privacy_policy);
        
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);

        String url = getIntent().getStringExtra("FROM");

        WebView webView = findViewById(R.id.webview);
        if (url != null) {
            if (url.equals("T&C")) {
                webView.loadUrl("file:///android_asset/t_and_conditon.html");
            } else {
                webView.loadUrl("file:///android_asset/privacypolicy.html");
            }
        } else {
            Log.d("TAG ppp", "onCreate: null");
        }
        WebSettings webSettings = webView.getSettings();
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(false);
        webView.setInitialScale(1);
        webSettings.setDisplayZoomControls(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return true;
            }
        });

    }

    private void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

}