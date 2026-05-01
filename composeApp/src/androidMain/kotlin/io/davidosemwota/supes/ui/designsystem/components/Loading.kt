package io.davidosemwota.supes.ui.designsystem.components

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun SupesLoading(
    modifier: Modifier = Modifier,
    color: Color = ProgressIndicatorDefaults.linearColor
) {
    LinearProgressIndicator(
        modifier = modifier,
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}