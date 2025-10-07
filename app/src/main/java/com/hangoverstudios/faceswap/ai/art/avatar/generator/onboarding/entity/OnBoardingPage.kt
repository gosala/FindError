package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R

enum class OnBoardingPage(
    @StringRes val titleResource: Int,
    @StringRes val subTitleResource: Int,
    @StringRes val descriptionResource: Int,
    @DrawableRes val logoResource: Int
) {

    ONE(
        R.string.onboarding_slide1_title, R.string.onboarding_face_swap_subtitle, R.string
            .onboarding_face_swap_description, R.drawable.face_swap
    ),
    TWO(
        R.string.onboarding_slide2_title, R.string.onboarding_baby_generator_subtitle, R.string
            .onboarding_baby_generator_description, R.drawable.ai_b
    ),
    THREE(
        R.string.onboarding_slide2_title, R.string.onboarding_video_swap_subtitle, R.string
            .onboarding_video_swap_description, R.drawable.v_swap_m
    )
}