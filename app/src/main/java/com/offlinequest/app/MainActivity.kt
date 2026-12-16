package com.offlinequest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.offlinequest.app.core.theme.OfflineQuestTheme
import com.offlinequest.app.ui.MainViewModel
import com.offlinequest.app.ui.navigation.OfflineQuestRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
            OfflineQuestTheme(themeMode = prefs.themeMode) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.offlinequest.app.core.i18n.LocalAppStrings provides
                        com.offlinequest.app.core.i18n.AppStrings.forLanguage(prefs.appLanguage)
                ) {
                    OfflineQuestRoot(viewModel = viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsAndUsage()
    }
}
