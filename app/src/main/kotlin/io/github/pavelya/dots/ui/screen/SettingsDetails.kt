package io.github.pavelya.dots.ui.screen

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.pavelya.dots.R
import io.github.pavelya.dots.data.Credits
import io.github.pavelya.dots.data.Notices
import io.github.pavelya.dots.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A page Settings opens, on the same paper (the wireframes' frame "Settings details"): Privacy,
 * Credits, the open-source licences, and a stand-in for the Play Games backup, which O-02 builds
 * and no row opens until then (decision 0037). Credits opens the licences with [onPage].
 *
 * Privacy (the wireframes' Settings details: Privacy, D-28): what the game keeps and sends; the
 * privacy policy, which opens in the browser ([onPrivacyPolicy]); Ad choices, which opens Google's
 * consent form again ([onAdChoices]), where the law gives the player that choice ([adChoices]); and
 * the Show ad offers switch ([showAdOffers], [onShowAdOffers]).
 *
 * The open-source licences: the libraries in Credits, each licence's full text, and then every
 * notice the build carries (A-61), [notices], or when null the list the build wrote ([Notices]).
 */
@Composable
fun SettingsDetailsScreen(
    page: SettingsPage,
    onPage: (SettingsPage) -> Unit,
    onBack: () -> Unit,
    onPrivacyPolicy: () -> Unit = {},
    adChoices: Boolean = false,
    onAdChoices: () -> Unit = {},
    showAdOffers: Boolean = true,
    onShowAdOffers: (Boolean) -> Unit = {},
    notices: List<Notices.Notice>? = null,
) {
    when (page) {
        SettingsPage.PRIVACY -> PaperPage(stringResource(R.string.settings_privacy), onBack, stringResource(R.string.back_to_settings)) {
            IntroCard(stringResource(R.string.privacy_intro))
            LinkRow(stringResource(R.string.privacy_policy), stringResource(R.string.privacy_policy_detail), onClick = onPrivacyPolicy)
            if (adChoices) LinkRow(stringResource(R.string.privacy_ad_choices), stringResource(R.string.privacy_ad_choices_detail), onClick = onAdChoices)
            SwitchRow(stringResource(R.string.privacy_show_ad_offers), showAdOffers, stringResource(R.string.privacy_show_ad_offers_detail), onShowAdOffers)
        }
        SettingsPage.BACKUP -> PaperPage(stringResource(R.string.settings_backup), onBack, stringResource(R.string.back_to_settings)) {
            IntroCard(stringResource(R.string.stand_in, "O-02"))
        }
        SettingsPage.CREDITS -> PaperPage(stringResource(R.string.credits_title), onBack, stringResource(R.string.back_to_settings)) {
            InfoRow(stringResource(R.string.credits_made_by), Credits.MADE_BY)
            AssetCredits(R.string.credits_fonts, Credits.fonts)
            AssetCredits(R.string.credits_sounds, Credits.sounds)
            LinkRow(stringResource(R.string.licences_title)) { onPage(SettingsPage.LICENCES) }
        }
        SettingsPage.LICENCES -> PaperPage(stringResource(R.string.licences_title), onBack) {
            IntroCard(stringResource(R.string.licences_intro))
            for (library in Credits.libraries) InfoRow(library.name, library.licence.title)
            for (licence in Credits.licences) {
                SectionHead(licence.title)
                LicenceText(licence)
            }
            NoticeList(notices)
        }
    }
}

/** A heading ([title]) and one row per font, sound or music track; nothing when the app ships none. */
@Composable
private fun AssetCredits(@StringRes title: Int, assets: List<Credits.Asset>) {
    if (assets.isEmpty()) return
    SectionHead(stringResource(title))
    for (asset in assets) {
        InfoRow(asset.name, listOf(asset.source, asset.licence?.title ?: stringResource(R.string.credits_ours)).joinToString(" · "), detailBelow = true)
    }
}

/** The full text of [licence], from the app's assets, on a white card. */
@Composable
private fun LicenceText(licence: Credits.Licence) = AssetText(licence.file)

/** A text from the app's assets ([file]), with its lines joined into paragraphs, on a white card. */
@Composable
private fun AssetText(file: String, bottom: Int = 0) {
    val context = LocalContext.current
    val text by produceState<String?>(null, file) {
        value = withContext(Dispatchers.IO) {
            context.assets.open(file).bufferedReader().use { reflow(it.readText()) }
        }
    }
    TextCard(text.orEmpty(), bottom)
}

/** [text] in small type on a white card laid on the page, as the licences are printed; it can be selected and copied. */
@Composable
private fun TextCard(text: String, bottom: Int = 0) {
    val style = Palette.current
    SelectionContainer {
        Text(
            text,
            style = NoteText.small.copy(fontSize = 12.sp),
            color = style.pencil,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = bottom.dp)
                .shadow(2.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(12.dp),
        )
    }
}

/**
 * The notices from the libraries (the canvas frames `licences-notice*`, A-61): a heading, what they
 * are, and one row per notice, A to Z. A row opens its text in place, under it; another tap shuts
 * it. [given] is the list to show; when null, the one the build wrote, read when the page opens.
 */
@Composable
private fun NoticeList(given: List<Notices.Notice>?) {
    val context = LocalContext.current
    val notices by produceState(given, given) {
        if (given == null) value = withContext(Dispatchers.IO) { builtNotices(context) }
    }
    val list = notices ?: return
    if (list.isEmpty()) return
    SectionHead(stringResource(R.string.notices_head))
    IntroCard(stringResource(R.string.notices_intro))
    val open = remember(list) { mutableStateMapOf<Int, Boolean>() }
    list.forEachIndexed { i, notice ->
        key(i) {
            val opened = open[i] == true
            NoticeRow(notice.name, opened) { open[i] = !opened }
            if (opened) NoticeText(Notices.shown(notice))
        }
    }
}

/** The notices the oss-licenses plugin wrote into this build's raw resources. */
private fun builtNotices(context: Context): List<Notices.Notice> {
    val resources = context.resources
    val metadata = resources.openRawResource(R.raw.third_party_license_metadata).bufferedReader().use { it.readText() }
    val texts = resources.openRawResource(R.raw.third_party_licenses).use { it.readBytes() }
    return Notices.parse(metadata, texts)
}

/** A notice's row: its [name], and a chevron that points down, or up while it is [opened]. TalkBack hears whether it is open. */
@Composable
private fun NoticeRow(name: String, opened: Boolean, onClick: () -> Unit) {
    val style = Palette.current
    val state = stringResource(if (opened) R.string.notice_opened else R.string.notice_shut)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .dashedUnderline(style)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = state },
    ) {
        Text(name, style = ROW_TEXT, color = style.pencil, modifier = Modifier.weight(1f).padding(vertical = 4.dp))
        Icon(
            remember(style) { Doodles.icon(Doodles.CHEVRON, style.blue, width = 2f) },
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(18.dp).rotate(if (opened) -90f else 90f),
        )
    }
}

/** An opened notice's text, on a white card under its row. */
@Composable
private fun NoticeText(shown: Notices.Shown) {
    when (shown) {
        is Notices.Shown.Text -> TextCard(remember(shown) { reflow(shown.text) }, bottom = 4)
        is Notices.Shown.Asset -> AssetText(shown.file, bottom = 4)
        is Notices.Shown.Above -> TextCard(stringResource(R.string.notice_above, shown.licence.title), bottom = 4)
    }
}

/**
 * A plain-text licence with its lines broken for 80 columns, as paragraphs that wrap to the
 * phone's width: each run of lines between blank lines becomes one line.
 */
internal fun reflow(text: String): String =
    text.split(Regex("""\n\s*\n"""))
        .map { paragraph -> paragraph.lines().joinToString(" ") { it.trim() }.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n\n")
