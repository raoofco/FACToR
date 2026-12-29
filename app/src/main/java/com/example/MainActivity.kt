package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FactorApp
import com.example.ui.MainViewModel
import com.example.ui.theme.FactorTheme
import com.example.ui.theme.paletteForMode
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#181A20")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#181A20"))
        )
        setContent {
            val vm: MainViewModel = viewModel()
            val themeMode by vm.appThemeMode.collectAsStateWithLifecycle()
            val savedAccent by vm.appAccentPreset.collectAsStateWithLifecycle()
            val liveAccent by vm.livePreviewAccent.collectAsStateWithLifecycle()
            val savedFont by vm.appFontFamily.collectAsStateWithLifecycle()
            val liveFont by vm.livePreviewFont.collectAsStateWithLifecycle()
            val appFontSize by vm.appFontSizePreset.collectAsStateWithLifecycle()
            val appFontBold by vm.appFontBold.collectAsStateWithLifecycle()
            val effectiveAccent = liveAccent ?: savedAccent
            val effectiveFont = liveFont ?: savedFont
            val bgArgb = paletteForMode(themeMode).background.toArgb()

            LaunchedEffect(bgArgb) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(bgArgb),
                    navigationBarStyle = SystemBarStyle.dark(bgArgb)
                )
            }

            FactorTheme(
                themeMode = themeMode,
                accentPreset = effectiveAccent,
                appFontFamily = effectiveFont,
                appFontSizePreset = appFontSize,
                appFontBold = appFontBold
            ) {
                FactorApp(viewModel = vm)
            }
        }
    }
}
