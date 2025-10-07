    package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.core

import android.view.View
import android.widget.ImageView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R


val pageCompositePageTransformer = CompositePageTransformer().apply {
    addTransformer(MarginPageTransformer(40))
    addTransformer { page, position ->
        val r = 1 - kotlin.math.abs(position)
        page.scaleY = 0.85f + r * 0.15f
    }
}


    fun setParallaxTransformation(page: View, position: Float) {
        page.apply {
            val parallaxView = findViewById<ImageView?>(R.id.img)

            // Skip transformation if img is not found (e.g., in full ad page)
            if (parallaxView == null) return

            when {
                position < -1 -> {
                    alpha = 1f
                }
                position <= 1 -> {
                    parallaxView.translationX = -position * (width / 2) // Half the normal speed
                }
                else -> {
                    alpha = 1f
                }
            }
        }
    }
