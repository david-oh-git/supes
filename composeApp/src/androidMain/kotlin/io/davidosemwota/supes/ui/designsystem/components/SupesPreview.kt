package io.davidosemwota.supes.ui.designsystem.components

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview


@Preview(
    showSystemUi = true,
    name = "Light preview",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
annotation class LightPreview


@Preview(
    showSystemUi = true,
    name = "Dark preview",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class DarkPreview

@LightPreview
@DarkPreview
annotation class GeneralPreview