package com.pama.plant2.mechanics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.pama.plant2.mechanics.ui.Plant2App
import com.pama.plant2.mechanics.ui.theme.Plant2Theme
import com.pama.plant2.mechanics.ui.theme.resolveEffectiveLayoutTier
import com.pama.plant2.mechanics.viewmodel.AuthViewModel
import com.pama.plant2.mechanics.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val mainViewModel: MainViewModel = hiltViewModel()

            val isDark by mainViewModel.isDarkTheme.collectAsStateWithLifecycle()
            val layoutMode by mainViewModel.screenLayoutMode.collectAsStateWithLifecycle()
            val settings by mainViewModel.appSettings.collectAsStateWithLifecycle()

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val widthDp = maxWidth.value.toInt()
                val layoutTier = resolveEffectiveLayoutTier(layoutMode, widthDp)

                Plant2Theme(
                    darkTheme = isDark,
                    fontOption = settings.system.appFont,
                    baseFontSizePx = settings.system.baseFontSizePx,
                    applyFontGlobally = settings.system.applyFontGlobally,
                    layoutTier = layoutTier
                ) {
                    Plant2App(
                        authViewModel = authViewModel,
                        mainViewModel = mainViewModel
                    )
                }
            }
        }
    }
}
