package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents
import com.hangoverstudios.faceswap.ai.art.avatar.generator.databinding.ActivityOnBoardingNewBinding
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues

class OnBoardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnBoardingNewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        this.enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityOnBoardingNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        MyFirebaseLogEvents.logCustomEvent(this@OnBoardingActivity, "on_boarding_activity_shown")
        hideSystemUI()
        showIntestiaAD()
    }

    private fun showIntestiaAD() {
        if (RemoteValues.getRemoteValues() != null) {
//            if (RemoteConfig.getOurRemote().isEnableInterstitialInOnBoardingActivity) {
//                CommonMethods.getInstance().viewInterstitialAd(getString(R.string.interstitial_ad_unit_of_on_boarding_activity),this,
//                    this)
//            }
        }
    }

    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController!!.hide(WindowInsets.Type.systemBars())
            window.insetsController!!.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            val decorView = window.decorView
            decorView.systemUiVisibility =
                (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN)
        }
    }

    override fun onBackPressed() {

    }


}
