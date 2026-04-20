package io.davidosemwota.supes.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay

@Composable
fun SupesApp() {

    val backStack = remember { mutableStateListOf<Any>(Search) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when(key) {
                is Search -> NavEntry(key) {
                    Text(
                        text = "Search screen",

                    )
                }
                else -> NavEntry(Unit) { Text("Unknown route") }
            }
        }
    )

}