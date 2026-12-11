package com.thumbcurfew.app

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings

/** The two switches. Both default to on. */
object Prefs {
    private const val FILE = "thumbcurfew"
    const val KEY_INSTAGRAM = "block_instagram"
    const val KEY_TIKTOK = "block_tiktok"

    fun of(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun instagramOn(context: Context) = of(context).getBoolean(KEY_INSTAGRAM, true)
    fun tiktokOn(context: Context) = of(context).getBoolean(KEY_TIKTOK, true)

    fun setInstagram(context: Context, on: Boolean) =
        of(context).edit().putBoolean(KEY_INSTAGRAM, on).apply()

    fun setTiktok(context: Context, on: Boolean) =
        of(context).edit().putBoolean(KEY_TIKTOK, on).apply()

    /** True when the user has switched Thumb Curfew on in Android's Accessibility settings. */
    fun serviceEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val ours = ComponentName(context, BlockerService::class.java)
        return enabled.split(':').any {
            ComponentName.unflattenFromString(it) == ours
        }
    }
}
