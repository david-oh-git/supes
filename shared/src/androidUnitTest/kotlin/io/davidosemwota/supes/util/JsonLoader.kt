package io.davidosemwota.supes.util

import java.lang.Thread


actual fun loadJsonResource(fileName: String): String {

    val classLoader = Thread.currentThread().contextClassLoader
        ?: throw IllegalStateException("ClassLoader not available")

    return classLoader
        .getResourceAsStream(fileName)
        ?.bufferedReader()
        ?.use { it.readText() }
        ?: throw IllegalStateException("Resource not found: $fileName")
}