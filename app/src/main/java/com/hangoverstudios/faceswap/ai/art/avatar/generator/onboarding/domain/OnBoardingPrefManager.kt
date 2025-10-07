package com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.domain

import android.content.Context
import android.content.SharedPreferences

class OnBoardingPrefManager (_context: Context) {


    private val pref: SharedPreferences
    private val editor: SharedPreferences.Editor


    var isFirstTimeLaunch: Boolean
        get() {
            return pref.getBoolean(IS_FIRST_TIME_LAUNCH, true)
        }
        set(isFirstTime) {
            editor.putBoolean(IS_FIRST_TIME_LAUNCH, isFirstTime)
            editor.commit()
        }

    var isUserClickedOnGo: Boolean
        get() = pref.getBoolean(IS_USER_CLICKED_ON_GO, true)
        set(value) {
            editor.putBoolean(IS_USER_CLICKED_ON_GO, value)
            editor.commit()
        }


    init {
        pref = _context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        editor = pref.edit()
    }

    companion object {
        private const val IS_FIRST_TIME_LAUNCH = "IS_FIRST_TIME_LAUNCH"
        private const val IS_USER_CLICKED_ON_GO = "iI_USERCLIKED_ON_GO"
        private const val PREF_NAME = "PREF_NAME"
    }

}