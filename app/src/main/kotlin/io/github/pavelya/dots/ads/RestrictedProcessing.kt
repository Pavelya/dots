package io.github.pavelya.dots.ads

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import androidx.core.content.edit

/**
 * AdMob's restricted data processing (decision 0044), as Google's page "U.S. states privacy laws
 * compliance" sets it: the key `gad_rdp`, 1, in the app's default SharedPreferences. The Mobile
 * Ads SDK reads it before each ad request, and Google then shows only non-personalised ads.
 *
 * The key says only "restrict ads", which any player's privacy choice could mean; nothing about
 * the age range goes into it. The game sets it on each start from that start's [AgeRule]
 * ([io.github.pavelya.dots.age.AgeRule]) and takes it away when the rule no longer asks for it.
 */
object RestrictedProcessing {
    const val KEY = "gad_rdp"

    /** Turns restricted data processing [on] or off. Writes only when that changes it. */
    fun set(context: Context, on: Boolean) {
        val prefs = prefs(context)
        when {
            on && prefs.getInt(KEY, 0) != 1 -> prefs.edit { putInt(KEY, 1) }
            !on && prefs.contains(KEY) -> prefs.edit { remove(KEY) }
        }
    }

    /** True while restricted data processing is on. */
    fun isOn(context: Context): Boolean = prefs(context).getInt(KEY, 0) == 1

    // edit { } applies: it changes the preferences in memory at once and writes the file
    // afterwards. The SDK reads the same in-memory preferences, so the key is in place before the
    // next ad request.
    @Suppress("DEPRECATION")
    private fun prefs(context: Context): SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
}
