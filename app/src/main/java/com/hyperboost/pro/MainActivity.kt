package com.hyperboost.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.hyperboost.pro.data.PreferencesManager
import com.hyperboost.pro.ui.screens.*
import com.hyperboost.pro.ui.theme.HyperBoostTheme

private enum class MainTab(val label: String, val icon: ImageVector) {
    OPTIMIZE("Modos", Icons.Default.Tune),
    GAMES("Juegos", Icons.Default.SportsEsports),
    CLEAN("Limpiar", Icons.Default.CleaningServices),
    COOL("Enfriar", Icons.Default.AcUnit),
    WINDOWS("Vista/Flot.", Icons.Default.PictureInPictureAlt),
    POWER("Energía", Icons.Default.PowerSettingsNew)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        setContent {
            HyperBoostTheme {
                var currentTab by remember { mutableStateOf(MainTab.OPTIMIZE) }
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            MainTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            MainTab.OPTIMIZE -> OptimizationScreen(prefs)
                            MainTab.GAMES -> GameSpaceScreen(prefs)
                            MainTab.CLEAN -> CleanerScreen()
                            MainTab.COOL -> CoolingScreen()
                            MainTab.WINDOWS -> FloatingAndDisplayScreen(prefs)
                            MainTab.POWER -> PowerScreen()
                        }
                    }
                }
            }
        }
    }
}
