package io.github.pavelya.dots

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.ui.DotsApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The phone's volume keys set the game's volume, also when no sound is playing.
        volumeControlStream = AudioManager.STREAM_MUSIC
        val app = application as DotsApplication
        val opens = savedInstanceState == null
        // Android ended the game's process in the background, and the player comes back to the
        // screen they left: a saved state, but nothing has been asked in this process.
        val restored = !opens && !app.ageAsked
        if (opens) app.adsAsked = false
        // The loading screen waits for Google's consent form (ConsentWait). A phone turned meanwhile
        // has a new activity, which asks again: the form belongs to the old one. A restored game
        // has no loading screen, so no form may open.
        val waits = opens || app.consentWait.holds
        if (waits) app.consentWait.begin()
        if (restored) app.consentWait.restored()
        setContent { DotsApp() }
        // Each time the app opens or is restored in a new process (not when the phone turns): Google
        // Play's age range in US states with app store age laws (decision 0044), then Google's
        // consent form for ads, where the law needs it (the EU, the EEA, the UK), over the loading
        // screen. Analytics collects nothing until it has both answers (C-03). For a player under
        // 13 the ads never start.
        if (opens || restored) app.askAge(this)
        // Also when the phone is turned before the age rule was known: the old activity can't ask any more.
        if (waits || !app.adsAsked) {
            lifecycleScope.launch {
                if (app.consentStands()) app.consentWait.answerStands()
            }
            lifecycleScope.launch {
                app.adsInEu = app.settings.settings.first().adsInEu
                app.age
                    .onEach { if (it != AgeRule.ASKING && !it.ads) app.consentWait.over() }
                    .first { it.ads }
                app.adsAsked = true
                app.ads.start(this@MainActivity, app.consentWait) { app.consentAnswered() }
            }
        }
    }
}
