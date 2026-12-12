package io.github.pavelya.dots.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.pavelya.dots.R

/**
 * A full screen whose real content a later task builds ([task], for example "A-11"). It shows the
 * screen's name and only the links the flow gives it (docs/design/flows.md), so navigation can be
 * built and tested before the screen itself.
 */
@Composable
fun StandInScreen(@StringRes title: Int, task: String, onBack: () -> Unit, links: @Composable ColumnScope.() -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(title, onBack)
        Text(stringResource(R.string.stand_in, task), style = MaterialTheme.typography.bodyLarge)
        links()
    }
}
