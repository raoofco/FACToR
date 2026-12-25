package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.DollarFactorApp
import com.example.ui.theme.DollarFactorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val matteBase = Color.parseColor("#0B0B0D")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(matteBase),
            navigationBarStyle = SystemBarStyle.dark(matteBase)
        )
        setContent {
            DollarFactorTheme {
                DollarFactorApp()
            }
        }
    }
}
