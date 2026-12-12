package io.github.pavelya.dots.data

/**
 * What Credits in Settings lists: who made the game, every font, sound and music track the app
 * ships with, and the open-source libraries built into it, each with its licence. CreditsTest
 * checks this list against the app's files and dependencies, so nothing shipped is left out.
 * Every asset also has a row in docs/assets.md, the asset register.
 *
 * Below these, the Licences page lists every notice the store build carries (A-61): each
 * library's licence, read from its Maven file, and the notices Google's libraries carry for the
 * open-source code built into them. Google's oss-licenses plugin writes that list when the app is
 * built ([Notices]), so it follows every library update. [licenceAddresses] and [noticeTexts] say
 * what the page shows for a notice that is only a licence's address or lacks its copyright line;
 * ReleaseNoticesTest checks the store build's list against them.
 */
object Credits {
    /**
     * A licence, with its full text in the app's assets at [file], shown on the Licences page. Its
     * [title] fits one line of a heading (CreditsTest).
     */
    enum class Licence(val title: String, val file: String) {
        APACHE_2("Apache License 2.0", "licences/apache-2.0.txt"),
        OFL_1_1("SIL Open Font License 1.1", "licences/ofl-1.1.txt"),

        /**
         * Google's Play Core Software Development Kit Terms of Service, for its Play libraries such
         * as the in-app review prompt; not an open-source licence. The text starts with the full name.
         */
        PLAY_CORE_TERMS("Play Core SDK Terms", "licences/play-core-terms.txt"),

        /**
         * The Android Software Development Kit License Agreement, under which Google ships the Play
         * Billing Library, the Play Age Signals library, the Mobile Ads SDK, the User Messaging
         * Platform and Firebase Analytics; not an open-source licence. The text is the agreement at
         * developer.android.com/studio/terms, the page each of these libraries' Maven files names
         * as its licence (the version of 28 April 2026, R-12).
         */
        ANDROID_SDK("Android SDK License", "licences/android-sdk-license.txt"),

        /**
         * The BSD 3-Clause License of Protocol Buffers, which DataStore carries in its
         * datastore-preferences-external-protobuf module. The text is Protocol Buffers' own notice,
         * with Google's copyright line, which the module's copy leaves out.
         */
        BSD_3_PROTOBUF("BSD 3-Clause License", "licences/protobuf-bsd-3.txt"),
    }

    /**
     * A font, sound or music track: its [name], who made it or where it came from ([source]), its
     * [licence] (null when it is our own work), and the app's [files] it covers, as paths from
     * `app/src/main` (`res/font/caveat.ttf`, `assets/audio/sfx_pen_tap.ogg`).
     */
    data class Asset(val name: String, val source: String, val licence: Licence?, val files: List<String>)

    /**
     * A library built into the app. [modules] are what it covers, checked against the app's
     * dependencies: whole Maven groups (`androidx.core`) or single modules
     * (`com.google.firebase:firebase-crashlytics`), when one group holds libraries with different
     * names or licences. No two libraries cover the same group (CreditsTest), so leaving one out
     * of the list always fails the test.
     */
    data class Library(val name: String, val licence: Licence, val modules: List<String>)

    /** The name under Made by. */
    const val MADE_BY = "School 25"

    /** The fonts the app ships with: the Notebook theme's Caveat and Nunito. */
    val fonts: List<Asset> = listOf(
        Asset(
            "Caveat",
            "The Caveat Project Authors, from Google Fonts",
            Licence.OFL_1_1,
            listOf("res/font/caveat_semibold.ttf", "res/font/caveat_bold.ttf"),
        ),
        Asset(
            "Nunito",
            "The Nunito Project Authors, from Google Fonts",
            Licence.OFL_1_1,
            listOf("res/font/nunito_medium.ttf", "res/font/nunito_bold.ttf", "res/font/nunito_extrabold.ttf"),
        ),
    )

    /**
     * The sound effects and music the app ships with. The effects come from
     * docs/design/sound/make_effects.py: three from the owner's Suno sounds, the rest made in code,
     * Star chart's and Neon arcade's board sounds among them. The music loops are cut from the
     * owner's Suno tracks by docs/design/sound/make_music.py.
     */
    val sounds: List<Asset> = listOf(
        Asset(
            "Pen and paper sounds",
            "$MADE_BY, with Suno",
            null,
            listOf("place_1", "place_2", "place_3", "ring_draw", "bomb").map(::effect),
        ),
        Asset(
            "Notes and chimes",
            "$MADE_BY, made in code",
            null,
            listOf(
                "ring_close", "captured", "capture_big", "threat", "dots_low", "boss_turn", "double_dot",
                "area_light", "win", "lose", "draw", "star", "world_open", "reward",
            ).map(::effect) + listOf("star_chart", "neon_arcade").flatMap(::themeEffects),
        ),
        Asset(
            "Music",
            "$MADE_BY, with Suno",
            null,
            listOf("map", "notebook", "garden", "night_sky", "sea", "boss").map(::music),
        ),
    )

    /** A sound effect's file in the app's assets: `sfx_win` is `assets/audio/sfx_win.ogg`. */
    private fun effect(name: String) = "assets/audio/sfx_$name.ogg"

    /** A theme's board sounds (sound.md, "What a theme replaces"): `star_chart` gives `assets/audio/sfx_star_chart_place_1.ogg` and the rest. */
    private fun themeEffects(theme: String) = listOf(
        "place_1", "place_2", "place_3", "ring_draw", "ring_close", "captured", "capture_big", "threat", "bomb",
        "double_dot", "area_light",
    ).map { effect("${theme}_$it") }

    /** A music loop's file in the app's assets: `map` is `assets/audio/music_map.ogg`. */
    private fun music(name: String) = "assets/audio/music_$name.ogg"

    val libraries: List<Library> = listOf(
        Library("Kotlin", Licence.APACHE_2, listOf("org.jetbrains.kotlin")),
        Library("Kotlin coroutines", Licence.APACHE_2, listOf("org.jetbrains.kotlinx")),
        Library(
            "Jetpack Compose",
            Licence.APACHE_2,
            listOf("androidx.compose.ui", "androidx.compose.foundation", "androidx.compose.runtime", "androidx.compose.animation"),
        ),
        Library("Material 3 for Compose", Licence.APACHE_2, listOf("androidx.compose.material3")),
        Library("AndroidX Core", Licence.APACHE_2, listOf("androidx.core")),
        Library("AndroidX Activity", Licence.APACHE_2, listOf("androidx.activity")),
        Library("AndroidX Lifecycle", Licence.APACHE_2, listOf("androidx.lifecycle")),
        Library("AndroidX Navigation", Licence.APACHE_2, listOf("androidx.navigation")),
        // DataStore's modules are Apache 2.0, except the copy of Protocol Buffers it carries.
        Library("AndroidX DataStore", Licence.APACHE_2, listOf("androidx.datastore:datastore-preferences")),
        Library("Protocol Buffers (in DataStore)", Licence.BSD_3_PROTOBUF, listOf("androidx.datastore:datastore-preferences-external-protobuf")),
        Library("AndroidX WorkManager", Licence.APACHE_2, listOf("androidx.work")),
        // The two Play libraries share a Maven group but not a licence, so each names its module.
        Library("Google Play In-App Review", Licence.PLAY_CORE_TERMS, listOf("com.google.android.play:review")),
        Library("Google Play Age Signals", Licence.ANDROID_SDK, listOf("com.google.android.play:age-signals")),
        Library("Google Play Billing Library", Licence.ANDROID_SDK, listOf("com.android.billingclient")),
        Library("Google Mobile Ads SDK", Licence.ANDROID_SDK, listOf("com.google.android.gms")),
        Library("Google User Messaging Platform", Licence.ANDROID_SDK, listOf("com.google.android.ump")),
        // Store builds only (decisions 0032, 0033). What the two bring with them is under one of
        // the same two licences: Google's Play services libraries (com.google.android.gms) and
        // firebase-measurement-connector under the Android SDK License; the other Firebase
        // modules, Google's data transport, Guava and Error Prone annotations under Apache 2.0.
        Library("Firebase Crashlytics", Licence.APACHE_2, listOf("com.google.firebase:firebase-crashlytics")),
        Library("Firebase Analytics", Licence.ANDROID_SDK, listOf("com.google.firebase:firebase-analytics")),
    )

    /**
     * The licences whose full text the page prints above the notices, by the address a library's
     * Maven file gives in place of the text: such a notice says where to read it. Every address
     * the store build's Maven files use is here (ReleaseNoticesTest).
     */
    val licenceAddresses: Map<String, Licence> = mapOf(
        "http://www.apache.org/licenses/LICENSE-2.0.txt" to Licence.APACHE_2,
        "https://www.apache.org/licenses/LICENSE-2.0.txt" to Licence.APACHE_2,
        "https://developer.android.com/studio/terms.html" to Licence.ANDROID_SDK,
        "https://developer.android.com/guide/playcore/license" to Licence.PLAY_CORE_TERMS,
    )

    /**
     * Notices the page shows from the app's assets in place of the build's text, by the notice's
     * name: the MIT and BSD licences require the copyright line, and these notices come without
     * one. DataStore's Protocol Buffers and Checker Framework's annotations (through Guava) give
     * only their licence's address; Google's copies of Checker Framework's notice leave out its
     * copyright line, and so does archive-patcher's (in Play Core) for its MIT part. The texts:
     * Protocol Buffers' notice; checker-qual's, from its jar; archive-patcher's, from its
     * repository, with the copyright line of libdivsufsort, which its MIT part comes from.
     */
    val noticeTexts: Map<String, String> = mapOf(
        "Preferences External Protobuf" to Licence.BSD_3_PROTOBUF.file,
        "Checker Qual" to "licences/checker-framework-mit.txt",
        "Checker Framework Annotations" to "licences/checker-framework-mit.txt",
        "checker_framework_util" to "licences/checker-framework-mit.txt",
        "archive_patcher" to "licences/archive-patcher.txt",
    )

    /** Every licence something in the app relies on, each once. */
    val licences: List<Licence>
        get() = ((fonts + sounds).mapNotNull { it.licence } + libraries.map { it.licence }).distinct()
}
