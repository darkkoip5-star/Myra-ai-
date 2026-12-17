package com.myra.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import com.myra.ai.data.Store
import com.myra.ai.ui.AppNav
import com.myra.ai.ui.theme.MyraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        setContent {
            val dark = when (Store.themeMode.value) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            MyraTheme(dark) { AppNav() }
        }
    }
}
