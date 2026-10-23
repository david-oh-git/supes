package io.davidosemwota.supes.util

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
actual val isDebugBuild: Boolean
    get() = Platform.isDebugBinary
