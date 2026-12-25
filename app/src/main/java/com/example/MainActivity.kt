package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DollarFactorApp
import com.example.ui.MainViewModel
import com.example.ui.theme.DollarFactorTheme
import com.example.ui.theme.paletteForMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#181A20")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#181A20"))
        )
        setContent {
            val vm: MainViewModel = viewModel()
            val themeMode by vm.appThemeMode.collectAsStateWithLifecycle()
            val bgArgb = paletteForMode(themeMode).background.toArgb()

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(bgArgb),
                    navigationBarStyle = SystemBarStyle.dark(bgArgb)
                )
            }

            DollarFactorTheme(themeMode = themeMode) {
                DollarFactorApp(viewModel = vm)
            }
        }
    }
}
