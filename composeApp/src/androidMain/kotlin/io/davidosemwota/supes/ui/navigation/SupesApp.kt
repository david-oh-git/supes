package io.davidosemwota.supes.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import io.davidosemwota.supes.features.search.SearchRoute

@Composable
fun SupesApp() {

    val backStack = remember { mutableStateListOf<Any>(SearchRouteKey) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when(key) {
                is SearchRouteKey -> NavEntry(key) {
                    SearchRoute(
                        onNavigateToSuperHeroRoute = { backStack.add(SuperHeroRouteKey(it)) }
                    )
                }
                is SuperHeroRouteKey -> NavEntry(key) {
                    Text("Hero ${key.id}")
                }
                else -> NavEntry(Unit) { Text("Unknown route") }
            }
        }
    )

}