package io.github.pavelya.dots.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dots.campaign.Progress
import io.github.pavelya.dots.R
import io.github.pavelya.dots.age.AgeRule
import io.github.pavelya.dots.age.FakeAge
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.PieceStyleId
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.data.RingEffectId
import io.github.pavelya.dots.data.SampleProgress
import io.github.pavelya.dots.data.ThemeId
import io.github.pavelya.dots.ui.theme.Palette

/** The number of taps on the version line that opens the developer menu, as Android's "Build number" does. */
const val DEVELOPER_TAPS = 7

/** The pages Settings opens (the wireframes' Settings details), by [key] in the route. */
enum class SettingsPage(val key: String) {
    PRIVACY("privacy"),
    CREDITS("credits"),

    /** The open-source libraries and the full text of their licences, from Credits. */
    LICENCES("licences"),
    ;

    companion object {
        fun of(key: String?): SettingsPage? = entries.firstOrNull { it.key == key }
    }
}

/**
 * Settings, as the wireframes' frame "Settings" draws it: one scrolling page on the notebook's
 * paper. Sound and feel (music and sound volumes, vibration), the board (the [theme] in use, a row
 * that opens the Theme page through [onTheme] and shows only when there is more than one theme to
 * choose from, flows.md "Choosing a theme"; below it the [pieces] and [rings] in use, rows that open
 * the Pieces and Rings pages through [onPieces] and [onRings] and show only when more than Standard
 * can be chosen, flows.md "Choosing pieces and rings"; high-contrast pieces,
 * threat highlights, links between dots, and placing a dot by drag, the default, or two taps,
 * decisions 0024 and 0026), and help (Replay the tutorial, Send feedback, Privacy, Credits and
 * licences). Send feedback goes to [onFeedback], which opens an email; the other help rows open
 * their pages through [onPage]. Every change goes to [onChange] at once.
 * Tapping the version line [DEVELOPER_TAPS] times opens the developer menu through [onDeveloperMenu];
 * without it, as on store builds, the version line takes no taps.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onChange: (change: (AppSettings) -> AppSettings) -> Unit,
    version: String,
    onPage: (SettingsPage) -> Unit,
    onDeveloperMenu: (() -> Unit)?,
    onReplayTutorial: () -> Unit,
    onFeedback: () -> Unit,
    onBack: () -> Unit,
    theme: ThemeId? = null,
    onTheme: () -> Unit = {},
    pieces: PieceStyleId? = null,
    onPieces: () -> Unit = {},
    rings: RingEffectId? = null,
    onRings: () -> Unit = {},
) {
    val style = Palette.current
    PaperPage(stringResource(R.string.home_settings), onBack) {
        SectionHead(stringResource(R.string.settings_sound_and_feel))
        VolumeRow(stringResource(R.string.settings_music), settings.musicVolume, AppSettings.MAX_VOLUME) { volume ->
            onChange { it.copy(musicVolume = volume) }
        }
        VolumeRow(stringResource(R.string.settings_effects), settings.effectsVolume, AppSettings.MAX_VOLUME) { volume ->
            onChange { it.copy(effectsVolume = volume) }
        }
        SwitchRow(stringResource(R.string.settings_vibration), settings.vibration) { on -> onChange { it.copy(vibration = on) } }

        SectionHead(stringResource(R.string.settings_the_board))
        theme?.let { LinkRow(stringResource(R.string.settings_theme), stringResource(themeName(it)), onClick = onTheme) }
        pieces?.let { LinkRow(stringResource(R.string.settings_pieces), stringResource(pieceStyleName(it)), onClick = onPieces) }
        rings?.let { LinkRow(stringResource(R.string.settings_rings), stringResource(ringEffectName(it)), onClick = onRings) }
        SwitchRow(stringResource(R.string.settings_high_contrast), settings.highContrast) { on -> onChange { it.copy(highContrast = on) } }
        SwitchRow(stringResource(R.string.settings_threats), settings.threatHighlight) { on -> onChange { it.copy(threatHighlight = on) } }
        SwitchRow(stringResource(R.string.settings_links), settings.links) { on -> onChange { it.copy(links = on) } }
        Text(
            stringResource(R.string.settings_placing),
            style = ROW_TEXT,
            color = style.graphite,
            modifier = Modifier.padding(top = 8.dp).semantics { heading() },
        )
        Column(Modifier.selectableGroup()) {
            for (method in PlacingMethod.entries) {
                RadioRow(
                    label = stringResource(if (method == PlacingMethod.TWO_TAPS) R.string.placing_two_taps else R.string.placing_drag),
                    detail = stringResource(if (method == PlacingMethod.TWO_TAPS) R.string.placing_two_taps_detail else R.string.placing_drag_detail),
                    selected = settings.placing == method,
                    tag = if (method == AppSettings().placing) stringResource(R.string.placing_default) else null,
                ) { onChange { it.copy(placing = method) } }
            }
        }

        SectionHead(stringResource(R.string.settings_help))
        LinkRow(stringResource(R.string.settings_replay_tutorial), onClick = onReplayTutorial)
        LinkRow(stringResource(R.string.settings_feedback), onClick = onFeedback)
        LinkRow(stringResource(R.string.settings_privacy)) { onPage(SettingsPage.PRIVACY) }
        LinkRow(stringResource(R.string.settings_credits)) { onPage(SettingsPage.CREDITS) }

        var taps by rememberSaveable { mutableIntStateOf(0) }
        Text(
            stringResource(R.string.settings_version, version),
            style = NoteText.small,
            color = style.graphite,
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(
                    if (onDeveloperMenu == null) {
                        Modifier
                    } else {
                        Modifier.clickable(interactionSource = null, indication = null) {
                            taps += 1
                            if (taps >= DEVELOPER_TAPS) {
                                taps = 0
                                onDeveloperMenu()
                            }
                        }
                    },
                )
                .wrapContentHeight(),
        )
    }
}

/**
 * The developer menu, hidden from players: sample campaign progress, the daily puzzle a year
 * ahead ([dailyAhead]) and its streak cleared, on debug builds ([ads]) Google's consent form as in
 * the EU ([adsInEu]) and its answer forgotten ([onForgetConsent]) and a made-up answer from Google
 * Play about the player's age ([fakeAge], with the [age] rule now), and the game log to share.
 * Opens from the version line in Settings, on debug builds only.
 */
@Composable
fun DeveloperScreen(
    onProgress: (Progress) -> Unit,
    loggedGames: Int,
    onFirstStart: () -> Unit = {},
    dailyAhead: Boolean = false,
    onDailyAhead: (Boolean) -> Unit = {},
    onClearDaily: () -> Unit = {},
    ads: Boolean = false,
    adsInEu: Boolean = false,
    onAdsInEu: (Boolean) -> Unit = {},
    onForgetConsent: () -> Unit = {},
    age: AgeRule = AgeRule.ASKING,
    fakeAge: FakeAge? = null,
    onFakeAge: (FakeAge?) -> Unit = {},
    onShareLog: () -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        PageHeader(stringResource(R.string.developer_title), onBack, stringResource(R.string.back))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.developer_note), style = MaterialTheme.typography.bodyMedium)

            Section(R.string.developer_progress)
            Text(stringResource(R.string.developer_progress_note), style = MaterialTheme.typography.bodyMedium)
            for ((label, progress) in listOf(
                R.string.developer_progress_none to { Progress.NONE },
                R.string.developer_progress_world_needs_stars to { SampleProgress.worldNeedsStars },
                R.string.developer_progress_mid_world to { SampleProgress.midWorld },
                R.string.developer_progress_everything to { SampleProgress.everything },
            )) {
                OutlinedButton(onClick = { onProgress(progress()) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(label))
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Section(R.string.developer_first)
            Text(stringResource(R.string.developer_first_note), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onFirstStart, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.developer_first_again))
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Section(R.string.developer_daily)
            Text(stringResource(R.string.developer_daily_note), style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.developer_daily_ahead), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = dailyAhead, onCheckedChange = onDailyAhead)
            }
            OutlinedButton(onClick = onClearDaily, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.developer_daily_clear))
            }

            if (ads) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Section(R.string.developer_ads)
                Text(stringResource(R.string.developer_ads_note), style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.developer_ads_in_eu), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = adsInEu, onCheckedChange = onAdsInEu)
                }
                OutlinedButton(onClick = onForgetConsent, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.developer_ads_forget))
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Section(R.string.developer_age)
                Text(stringResource(R.string.developer_age_note), style = MaterialTheme.typography.bodyMedium)
                Column(Modifier.selectableGroup()) {
                    for (choice in listOf<FakeAge?>(null) + FakeAge.entries) {
                        val selected = choice == fakeAge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(selected = selected, role = Role.RadioButton, onClick = { onFakeAge(choice) }),
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Text(
                                stringResource(choice?.label ?: R.string.developer_age_google_play),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
                Text(
                    stringResource(
                        when (age) {
                            AgeRule.ASKING -> R.string.developer_age_now_asking
                            AgeRule.NO_LIMIT -> R.string.developer_age_now_no_limit
                            AgeRule.TEEN -> R.string.developer_age_now_teen
                            AgeRule.CHILD -> R.string.developer_age_now_child
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Section(R.string.log_title)
            Text(
                if (loggedGames == 0) stringResource(R.string.log_empty) else pluralStringResource(R.plurals.log_detail, loggedGames, loggedGames),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = onShareLog, enabled = loggedGames > 0, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.log_share))
            }
        }
    }
}

@Composable
private fun Section(@StringRes title: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}
