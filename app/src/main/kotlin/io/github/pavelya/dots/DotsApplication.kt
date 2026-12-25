package io.github.pavelya.dots

import android.app.Activity
import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsManagerFactory
import io.github.pavelya.dots.ads.AdLog
import io.github.pavelya.dots.ads.AdMobAds
import io.github.pavelya.dots.ads.AdOffers
import io.github.pavelya.dots.ads.Ads
import io.github.pavelya.dots.ads.ConsentWait
import io.github.pavelya.dots.ads.NoAds
import io.github.pavelya.dots.ads.RestrictedProcessing
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.age.FakeAge
import io.github.pavelya.dots.age.PlayAge
import io.github.pavelya.dots.analytics.Analytics
import io.github.pavelya.dots.analytics.ReportingJournal
import io.github.pavelya.dots.analytics.allowAnalytics
import io.github.pavelya.dots.analytics.buildAnalytics
import io.github.pavelya.dots.analytics.stopAnalytics
import io.github.pavelya.dots.audio.AndroidAudio
import io.github.pavelya.dots.audio.Audio
import io.github.pavelya.dots.data.CountingJournal
import io.github.pavelya.dots.data.DailyRepository
import io.github.pavelya.dots.data.GameJournal
import io.github.pavelya.dots.data.GameStore
import io.github.pavelya.dots.data.ProgressRepository
import io.github.pavelya.dots.data.PuzzleClock
import io.github.pavelya.dots.data.SettingsRepository
import io.github.pavelya.dots.data.StatsRepository
import io.github.pavelya.dots.data.ThemeRepository
import io.github.pavelya.dots.data.CosmeticRule
import io.github.pavelya.dots.data.ShopMarks
import io.github.pavelya.dots.data.StoredAdLog
import io.github.pavelya.dots.data.StoredConsent
import io.github.pavelya.dots.data.StoredPurchases
import io.github.pavelya.dots.data.preferencesStore
import io.github.pavelya.dots.haptics.AndroidHaptics
import io.github.pavelya.dots.haptics.Haptics
import io.github.pavelya.dots.shop.NoStore
import io.github.pavelya.dots.shop.Owned
import io.github.pavelya.dots.shop.PlayBilling
import io.github.pavelya.dots.shop.PlayStore
import io.github.pavelya.dots.shop.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

/** Holds the app-wide objects; screens reach them through the application context. */
class DotsApplication : Application() {
    /** Where the settings, purchases and ad log stores read and write their files. */
    private val storeScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    /**
     * The store [name] in `files/datastore/`. A damaged file starts empty ([preferencesStore]): the
     * settings go back to their defaults, Google Play brings the purchases back, and the ad limits
     * start a new day's count.
     */
    private fun store(name: String) = preferencesStore(storeScope) { preferencesDataStoreFile(name) }

    private val settingsStore by lazy { store("settings") }

    /** The purchases Google Play last confirmed; not in the progress store, and not backed up. */
    private val purchasesStore by lazy { store(StoredPurchases.NAME) }

    /** The rewarded ads watched today and the last purchase, for the ad limits, and whether the consent form is settled; not backed up. */
    private val adsStore by lazy { store(StoredAdLog.NAME) }

    val settings: SettingsRepository by lazy { SettingsRepository(settingsStore) }

    private val progressScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    /** The progress store, one for the campaign, the daily puzzle and the stats (a file has one DataStore). Backed up by Android. */
    private val progressStore by lazy { ProgressRepository.store(progressScope) { preferencesDataStoreFile(ProgressRepository.NAME) } }

    /** Campaign progress: stars, the player's own boosters, chests and cosmetics. Backed up by Android. */
    val progress: ProgressRepository by lazy { ProgressRepository(progressStore, progressScope) }

    private var sound: Audio? = null

    /**
     * The game's sound effects and music (docs/design/sound.md), made the first time the app's
     * screen asks for them. Tests may replace it.
     */
    var audio: Audio
        get() = sound ?: AndroidAudio(this).also { sound = it }
        set(value) {
            sound = value
        }

    private var vibrations: Haptics? = null

    /** The game's vibrations (docs/design/motion.md, rule 6), made the first time the app's screen asks for them. Tests may replace it. */
    var haptics: Haptics
        get() = vibrations ?: AndroidHaptics(this).also { vibrations = it }
        set(value) {
            vibrations = value
        }

    /** Google Play's review prompt, asked for after a level won with three stars; tests replace it. */
    var reviews: ReviewPrompt = PlayReviewPrompt()

    /** The daily puzzle's clock; tests replace it with one they set. */
    var clock: PuzzleClock = PuzzleClock()

    /** The daily puzzles solved and the recent attempts, for the streak and Result. Backed up with the progress. */
    val daily: DailyRepository by lazy { DailyRepository(progressStore, progressScope) { clock } }

    /** The saved game and the game log; files are written on one background thread, in order. */
    val games: GameStore by lazy {
        val disk = Executors.newSingleThreadExecutor { task -> Thread(task, "game-store").apply { isDaemon = true } }
        GameStore({ File(filesDir, "games") }, BuildConfig.VERSION_NAME, disk)
    }

    /**
     * Whether this is a debug build, which offers every theme, piece style and ring effect
     * (decision 0029). Tests set it to false to see what a release build shows.
     */
    var debugBuild: Boolean = BuildConfig.DEBUG

    private val shop = MutableStateFlow<Store?>(null)

    /**
     * Where the Shop sells (docs/design/money.md): Google Play, made the first time it is asked
     * for, or [NoStore] on a phone without the Play Store app, such as the tests' phone. Tests may
     * replace it, before the app's screen opens.
     */
    var store: Store
        @Synchronized get() = shop.value ?: (if (hasPlayStore()) PlayStore(PlayBilling(this), StoredPurchases(purchasesStore), progressScope) else NoStore).also { shop.value = it }

        @Synchronized set(value) {
            shop.value = value
        }

    private val adsNow = MutableStateFlow<Ads?>(null)

    /**
     * Google's rewarded ads and consent form (C-03): AdMob, made the first time it is asked for, or
     * [NoAds] on a phone without Google Play services, such as the tests' phone. Tests may replace
     * it, before the app's screen opens.
     */
    var ads: Ads
        @Synchronized get() = adsNow.value ?: (if (hasPlayServices()) admob() else NoAds).also { adsNow.value = it }

        @Synchronized set(value) {
            adsNow.value = value
        }

    /** The developer menu's "Ads as in the EU", read from Settings before the ads start (MainActivity). */
    @Volatile
    var adsInEu = false

    /** AdMob, with the developer menu's "Ads as in the EU" on debug builds, and Google Play's age rule. */
    private fun admob(): Ads = AdMobAds(this, BuildConfig.REWARDED_AD_UNIT, testRegion = { debugBuild && adsInEu }, age = { ageNow.value })

    private val ageNow = MutableStateFlow(AgeRule.ASKING)

    /**
     * Google Play's age rule for this run of the app (decision 0044), asked each time the app opens
     * or is restored in a new process ([askAge]). Kept in memory only: never in a file, and never
     * sent anywhere.
     */
    val age: StateFlow<AgeRule> = ageNow.asStateFlow()

    /** The developer menu's made-up answer from Google Play, used on debug builds only. In memory, so it ends with the app. */
    @Volatile
    var fakeAge: FakeAge? = null

    /**
     * Where the age range comes from: Google Play, the developer menu's [fakeAge], or null on a
     * phone without Google Play, such as the tests' phone. Tests may replace it.
     */
    var ageSignals: () -> AgeSignalsManager? = {
        fakeAge?.takeIf { debugBuild }?.manager() ?: if (hasPlayStore()) AgeSignalsManagerFactory.create(this) else null
    }

    private val main by lazy { Handler(Looper.getMainLooper()) }

    /** Counts the questions to Google Play, so only the latest one's answer counts. */
    private var asked = 0

    /**
     * Whether this process has asked Google Play for the age range. A screen restored from a saved
     * state asks if not: Android ended the process that asked. Main thread only.
     */
    val ageAsked: Boolean get() = asked > 0

    /**
     * Whether the ads have been started since the app opened ([Ads.start]). They wait for the age
     * rule, and a phone turned meanwhile has a new activity to start them. Main thread only.
     */
    var adsAsked = false

    /**
     * Whether the title page is playing, from the loading screen's end to Level 1. In memory only: a
     * phone turned meanwhile finds it true, and the page plays on; a game Android restores in a new
     * process finds it false, and has no title (docs/design/first-start.md). Main thread only.
     */
    var titlePlays = false

    /**
     * Asks Google Play for the player's age range ([PlayAge]) and applies the answer to the ads
     * and Analytics. An answer that hasn't come within [AGE_WAIT_MILLIS] counts as none, as when
     * Google Play can't be reached; a late answer still applies when it comes. Main thread only.
     */
    fun askAge(activity: Activity) {
        val question = ++asked
        val manager = ageSignals() ?: return useAge(AgeRule.NO_LIMIT)
        main.postDelayed({ if (question == asked && ageNow.value == AgeRule.ASKING) useAge(AgeRule.NO_LIMIT) }, AGE_WAIT_MILLIS)
        PlayAge(manager).ask(activity) { rule -> if (question == asked) useAge(rule) }
    }

    /**
     * Applies [rule] (decision 0044): restricted data processing for ads first, so no ad is asked
     * for without it, then the offers, the loaded ad and Analytics.
     */
    private fun useAge(rule: AgeRule) {
        RestrictedProcessing.set(this, rule.ads && !rule.personalisedAds)
        ageNow.value = rule
        adsNow.value?.ageChanged()
        switchAnalytics()
    }

    private val storedConsent by lazy { StoredConsent(adsStore) }

    /** Holds the loading screen until Google's consent form is settled, so it never opens over a game (A-64). */
    val consentWait = ConsentWait { stands -> progressScope.launch { storedConsent.keep(stands) } }

    /** Whether the consent form was settled when the game last heard from Google. */
    suspend fun consentStands(): Boolean = storedConsent.stands()

    /** Forgets the consent answer, so the form shows again on the next start: the developer menu only. */
    fun forgetConsent() {
        ads.forgetConsent()
        progressScope.launch { storedConsent.keep(false) }
    }

    /** True once Google's consent form has the player's answer, or has said none is needed (C-03). */
    @Volatile
    private var consentKnown = false

    /** Google's consent form has the player's answer, or has said none is needed: Analytics may start, if the age rule allows it. */
    fun consentAnswered() {
        consentKnown = true
        switchAnalytics()
    }

    /** Turns Google Analytics' collection on or off: Firebase in store builds, nothing in debug builds. Tests may replace it. */
    var analyticsCollection: (Boolean) -> Unit = { on -> if (on) allowAnalytics(this) else stopAnalytics(this) }

    /** What [analyticsCollection] was last told, or null before the first time. */
    private var analyticsOn: Boolean? = null

    /**
     * Analytics collects only once the consent form has its answer and Google Play's age rule allows
     * it; for a player under 13 it stops. Firebase is told only when that changes. Main thread only.
     */
    private fun switchAnalytics() {
        val rule = ageNow.value
        val on = when {
            rule == AgeRule.ASKING -> return
            !rule.analytics -> false
            consentKnown -> true
            else -> return
        }
        if (on != analyticsOn) {
            analyticsOn = on
            analyticsCollection(on)
        }
    }

    /** The rewarded ads watched today and the last purchase, for the ad limits. Not backed up. */
    val adLog: AdLog by lazy { StoredAdLog(adsStore, progressScope) }

    /**
     * Whether a rewarded ad may be offered now, and watching one (docs/design/money.md, "Rewarded
     * ads"): the [ads], the limits in [adLog], and Show ad offers in Settings.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val offers: AdOffers by lazy {
        ads // made now, if not yet
        AdOffers(
            ads = { ads },
            log = adLog,
            adsState = adsNow.filterNotNull().flatMapLatest { it.state }.stateIn(progressScope, SharingStarted.Eagerly, ads.state.value),
            on = settings.settings.map { it.showAdOffers }.stateIn(progressScope, SharingStarted.Eagerly, null),
            age = age,
            now = { clock.now() },
            today = { clock.today().epochDay },
            scope = progressScope,
        )
    }

    /** The cosmetics the player owns: earned by playing (the progress) or bought (Google Play). */
    @OptIn(ExperimentalCoroutinesApi::class)
    val owned: StateFlow<Owned> by lazy {
        store // made now, if not yet
        combine(progress.saved.filterNotNull(), shop.filterNotNull().flatMapLatest { it.state }) { saved, play -> Owned.of(saved, play) }
            .stateIn(progressScope, SharingStarted.Eagerly, Owned.NONE)
    }

    /** What the Shop has shown of the items earned: New marks and the map's red dot. Backed up with the progress. */
    val marks: ShopMarks by lazy { ShopMarks(progressStore) }

    /**
     * The theme, piece style and ring effect in use, and those the player can choose: those owned,
     * or every one on a debug build (decision 0029). Backed up with the progress.
     */
    val themes: ThemeRepository by lazy { ThemeRepository(progressStore, owned) { CosmeticRule.owned(debugBuild, owned.value) } }

    /** The player's totals on Stats: games played and won, captures. Backed up with the progress. */
    val stats: StatsRepository by lazy { StatsRepository(progressStore, progressScope) }

    private var events: Analytics? = null

    /** Passes each event on only while Google Play's age rule lets Analytics collect (decision 0044). */
    private val reports = Analytics { event ->
        if (ageNow.value.analytics) (events ?: buildAnalytics(this).also { events = it }).log(event)
    }

    /**
     * Where the game reports level starts and ends, boosters and daily puzzles (decision 0033):
     * Google Analytics in store builds, nothing in debug builds. Nothing is reported while the age
     * rule is unknown or for a player under 13 (decision 0044). Tests may replace what is behind it.
     */
    var analytics: Analytics
        get() = reports
        set(value) {
            events = value
        }

    /**
     * Where a game reports itself: the saved games and the log ([games]), the totals on Stats once
     * it ends, and each new level game to [analytics]. Every new game starts here.
     */
    val journal: GameJournal by lazy { ReportingJournal(CountingJournal(games, stats)) { analytics } }

    /** True when the phone has Google Play's store app, which sells the Shop's items. */
    private fun hasPlayStore(): Boolean = hasPackage(PLAY_STORE)

    /** True when the phone has Google Play services, which AdMob's ads need. */
    private fun hasPlayServices(): Boolean = hasPackage(PLAY_SERVICES)

    private fun hasPackage(name: String): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(name, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(name, 0)
        }
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate() {
        super.onCreate()
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            // Debug builds report slow work on the main thread and leaks in the log (logcat "StrictMode").
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
        }
        // No ad offers for 24 hours after a purchase (money.md, "Rewarded ads"). The store may be
        // replaced (the tests), so this follows whichever store is in use.
        progressScope.launch {
            shop.filterNotNull().flatMapLatest { it.paid }.collect { adLog.paid(clock.now()) }
        }
    }

    private companion object {
        /** Google Play's store app (AndroidManifest.xml asks to see it). */
        const val PLAY_STORE = "com.android.vending"

        /** Google Play services (AndroidManifest.xml asks to see it). */
        const val PLAY_SERVICES = "com.google.android.gms"

        /** How long the game waits for Google Play's age range before it counts as no answer. */
        const val AGE_WAIT_MILLIS = 10_000L
    }
}
