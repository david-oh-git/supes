package io.davidosemwota.supes.ui.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import io.davidosemwota.supes.ui.theme.SupesTheme
import androidx.compose.material3.Surface

@Composable
fun PreviewComposable(
    content: @Composable () -> Unit,
) {
    SupesTheme  {
        Surface(
            color = MaterialTheme.colorScheme.background,
            content = content,
        )
    }
}