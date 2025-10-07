package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class OnBoardingPageModel(
    @SerializedName("title") val title: String = "",
    @SerializedName("subTitle") val subTitle: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("imageUrl") val imageUrl: String = "",
    @SerializedName("isEnabled") val isEnabled: Boolean = true,
    @SerializedName("isAd") val isAd: Boolean = false
)