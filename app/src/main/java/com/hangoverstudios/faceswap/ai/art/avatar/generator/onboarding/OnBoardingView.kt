package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.viewpager2.widget.ViewPager2
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity
import com.hangoverstudios.faceswap.ai.art.avatar.generator.databinding.OnboardingViewBinding
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.core.setParallaxTransformation
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.domain.OnBoardingPrefManager
import com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity.OnBoardingPageModel
import java.lang.reflect.Type

class OnBoardingView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0,
        defStyleRes: Int = 0
) : FrameLayout(context, attrs, defStyleAttr, defStyleRes) {

    //    private val numberOfPages = OnBoardingPage.entries.size
    private val pages = getOnBoardingPagesFromRemote()
    private val prefManager: OnBoardingPrefManager = OnBoardingPrefManager(context)
    private val adapter: OnBoardingPagerAdapter = OnBoardingPagerAdapter()
    private val binding: OnboardingViewBinding =
            OnboardingViewBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        setupView()
    }

    fun getOnBoardingPagesFromRemote(): List<OnBoardingPageModel> {
        val json = RemoteValues.getRemoteValues()?.onboarding_pages_config ?: return emptyList()

        return try {
            val gson = Gson()
            val type: Type = object : TypeToken<List<OnBoardingPageModel>>() {}.type
            val pages: List<OnBoardingPageModel> = gson.fromJson(json, type)
            pages.filter { it.isEnabled }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun setupView() {
        binding.slider.adapter = adapter
        addSlideChangeListener()
        addButtonsClickListeners()
        setUpSlider()
    }

    private fun addSlideChangeListener() {
        binding.slider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val isFullNativeEnabled = RemoteValues.getRemoteValues().isEnableFullNative
                val isFullNativeAd = adapter.getItemViewType(position) == OnBoardingPagerAdapter.TYPE_FULL_AD

                if (isFullNativeEnabled && isFullNativeAd) {
                    Log.d("VisibilityTest", "Setting GONE for ad page")

                    binding.nextBtn.animate()
                            .alpha(0f)
                            .setDuration(200)
                            .withEndAction {
                                binding.nextBtn.visibility = View.GONE
                            }.start()

                    binding.pageIndicator.animate()
                            .alpha(0f)
                            .setDuration(200)
                            .withEndAction {
                                binding.pageIndicator.visibility = View.GONE
                            }.start()

                } else {
                    binding.nextBtn.apply {
                        visibility = View.VISIBLE
                        animate().alpha(1f).setDuration(200).start()
                        text = if (position == adapter.itemCount - 1) {
                            "Get Started"
                        } else {
                            context.getString(R.string.next)
                        }
                        setTextColor(
                                Color.parseColor(
                                        if (position == adapter.itemCount - 1) "#8D00F1" else "#A5A5A5"
                                )
                        )
                    }

                    binding.pageIndicator.apply {
                        visibility = View.VISIBLE
                        animate().alpha(1f).setDuration(200).start()
                    }
                }
//                binding.nextBtn.text = if (position == numberOfPages - 1) "Get Started" else "Next"
            }
        })
    }


    private fun addButtonsClickListeners() {
        binding.nextBtn.setOnClickListener {
            navigateToNextSlide()
        }
        binding.skipBtn.setOnClickListener {
            navigateToMainActivity()
        }
    }

    private fun setUpSlider() {
        binding.slider.setPageTransformer { page, position ->
            setParallaxTransformation(
                    page,
                    position
            )
        }
        binding.slider.currentItem = 0
        binding.pageIndicator.attachTo(binding.slider)
    }

    private fun navigateToNextSlide() {
        val nextSlidePos = binding.slider.currentItem + 1
        if (nextSlidePos < adapter.itemCount) {
            binding.slider.setCurrentItem(nextSlidePos, true)
            binding.slider.postDelayed({
                loadAdForPosition(nextSlidePos)
            }, 900)
        } else {
            Log.d("ClickedToNextScreen", "Navigating to MainActivity")
            prefManager.isFirstTimeLaunch = false
            navigateToMainActivity()
        }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(context, HomeActivity::class.java).apply {
            putExtra("fromSplash", "toHome")
        }
        context.startActivity(intent)
        (context as Activity).overridePendingTransition(
                R.anim.slide_in_right,
                R.anim.slide_out_left
        )
        (context as Activity).finish()


    }

    private fun loadAdForPosition(position: Int) {
        if (CommonMethods.getInstance()?.isPremiumUser == true) return

        binding.slider.post {
            adapter.getViewHolder(position)?.binding?.nativeAD?.let { adView ->
                /*when (position) {
                    0 -> CachedNativeAd.showNativeAdOB1(
                        context,
                        adView,
                        "ca-app-pub-9569880823887785/6297558843"
                    )

                    1 -> CachedNativeAd.showNativeAdOB2(
                        context,
                        adView,
                        "ca-app-pub-9569880823887785/8632078141"
                    )

                    2 -> CachedNativeAd.showNativeAdOB3(
                        context,
                        adView,
                        "ca-app-pub-9569880823887785/7318996472"
                    )

                    else -> Log.e("OnBoardingPager", "No ad for position: $position")
                }*/

                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser) {
                    if (RemoteValues.getRemoteValues()?.isEnableFullNative == true) {
                        when (position) {
                            0 -> CachedNativeAd.showNativeAdOB1(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/6297558843"
                            )

                            1 -> CachedNativeAd.showNativeAdOB2(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/8632078141"
                            )


                            3 -> CachedNativeAd.showNativeAdOB3(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/7318996472"
                            )

                            else -> Log.e("OnBoardingPager", "No ad for position: $position")
                        }
                    } else {
                        when (position) {
                            0 -> CachedNativeAd.showNativeAdOB1(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/6297558843"
                            )

                            1 -> CachedNativeAd.showNativeAdOB2(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/8632078141"
                            )

                            2 -> CachedNativeAd.showNativeAdOB3(
                                    context,
                                    adView,
                                    "ca-app-pub-9569880823887785/7318996472"
                            )

                            else -> Log.e("OnBoardingPager", "No ad for position: $position")
                        }
                    }

                } else {
                    Log.e("OnBoardingPager", "No ad for position: $position")
                }
            } ?: Log.e("OnBoardingPager", "ViewHolder is null for position: $position")
        }
    }

    private fun Boolean?.orTrue() = this ?: true
}

