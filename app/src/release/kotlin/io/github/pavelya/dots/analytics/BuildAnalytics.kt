package io.github.pavelya.dots.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Store builds send each event to Google Analytics for Firebase (decision 0033). What Firebase may
 * collect besides (no advertising ID, no Android ID, no ads consent) is set in this build's
 * `AndroidManifest.xml`; the EU and UK consent form (C-03) decides whether it collects at all there.
 */
fun buildAnalytics(context: Context): Analytics {
    val firebase = FirebaseAnalytics.getInstance(context)
    return Analytics { event ->
        val params = Bundle()
        event.params.forEach { (key, value) ->
            when (value) {
                is Long -> params.putLong(key, value)
                else -> params.putString(key, value.toString())
            }
        }
        firebase.logEvent(event.name, params)
    }
}

/**
 * Lets Google Analytics collect, once Google's consent form has the player's answer or has said
 * none is needed (C-03), and Google Play's age rule allows it (decision 0044). Until then this
 * build's `AndroidManifest.xml` keeps collection off, so nothing leaves the phone before the
 * answer. Firebase remembers it for the next starts; where the player declined, the consent form's
 * answer (consent mode) still keeps analytics storage off.
 */
fun allowAnalytics(context: Context) {
    FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(true)
}

/**
 * Stops Google Analytics from collecting: Google Play says the player is under 13 (decision 0044).
 * Firebase remembers it, so on the next start nothing is collected before the age is known either.
 * Crash reports are not affected.
 */
fun stopAnalytics(context: Context) {
    FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(false)
}
