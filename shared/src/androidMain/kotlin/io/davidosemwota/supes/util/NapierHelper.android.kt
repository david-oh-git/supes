package io.davidosemwota.supes.util

import io.davidosemwota.supes.shared.BuildConfig

actual val isDebugBuild: Boolean
    get() = BuildConfig.DEBUG
