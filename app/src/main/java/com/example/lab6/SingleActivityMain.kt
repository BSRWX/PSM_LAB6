package com.example.lab6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab6.ui.theme.Lab6Theme
import kotlinx.serialization.Serializable

@Serializable
data object SelectionRoute : NavKey

@Serializable
data class ClocksRoute(val selectedZoneIds: List<String>) : NavKey

class SingleActivityMain : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab6Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val backStack = rememberNavBackStack(SelectionRoute)

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = entryProvider {
                            entry<SelectionRoute> {
                                ZoneSelectionScreen(
                                    onShowTimeClick = { selectedZones ->
                                        backStack.add(ClocksRoute(selectedZones))
                                    }
                                )
                            }
                            entry<ClocksRoute> { route ->
                                ClocksScreen(zoneIds = route.selectedZoneIds)
                            }
                        }
                    )
                }
            }
        }
    }
}