package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.R

/**
 * Centralized asset constants for AWAAZ Home screen banners, avatars, and welcome audio.
 *
 * Replace the drawable or raw files at the paths listed below when swapping in custom assets.
 */
object AwaazAssetConstants {

    const val HERO_FEMALE_ASSET_PATH = "res/drawable/awaaz_hero_student.png"
    const val HERO_MALE_ASSET_PATH = "res/drawable/awaaz_hero_student_male.png"
    const val HERO_FALLBACK_ASSET_PATH = "res/drawable/awaaz_hero_student.png"
    const val WELCOME_SOUND_ASSET_PATH = "res/raw/welcome_calm_chime.wav"

    @DrawableRes
    val HERO_FEMALE_DRAWABLE_RES: Int = R.drawable.awaaz_hero_student

    @DrawableRes
    val HERO_MALE_DRAWABLE_RES: Int = R.drawable.awaaz_hero_student_male

    @DrawableRes
    val HERO_DEFAULT_DRAWABLE_RES: Int = R.drawable.awaaz_hero_student

    @RawRes
    val WELCOME_CALM_SOUND_RES: Int = R.raw.welcome_calm_chime

    /**
     * Resolves the hero banner portrait drawable based on the user's gender from `users/{uid}` in Firestore.
     * - "female" -> female student portrait ([HERO_FEMALE_DRAWABLE_RES])
     * - "male"   -> male student portrait ([HERO_MALE_DRAWABLE_RES])
     * - missing / blank / other -> fallback to default image ([HERO_DEFAULT_DRAWABLE_RES])
     */
    @DrawableRes
    fun resolveHeroBannerDrawable(gender: String?): Int {
        return when (gender?.trim()?.lowercase()) {
            "female", "f", "girl", "woman" -> HERO_FEMALE_DRAWABLE_RES
            "male", "m", "boy", "man" -> HERO_MALE_DRAWABLE_RES
            else -> HERO_DEFAULT_DRAWABLE_RES
        }
    }
}
