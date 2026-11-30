package io.github.pavelya.dots

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import io.github.pavelya.dots.ui.DotsApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The phone's volume keys set the game's volume, also when no sound is playing.
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent { DotsApp() }
        // Each time the app opens (not when the phone turns): Google Play's age range in US states
        // with app store age laws (decision 0044), then Google's consent form for ads, where the
        // law needs it (the EU, the EEA, the UK), over the loading screen. Analytics collects
        // nothing until it has both answers (C-03). For a player under 13 the ads never start.
        if (savedInstanceState == null) {
            val app = application as DotsApplication
            app.askAge(this)
            lifecycleScope.launch {
                app.adsInEu = app.settings.settings.first().adsInEu
                app.age.first { it.ads }
                app.ads.start(this@MainActivity) { app.consentAnswered() }
            }
        }
    }
}
