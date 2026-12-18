package com.example.finup

import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AppSettings
import com.example.finup.domain.repository.SettingsRepository
import com.example.finup.presentation.navigation.AppNavigation
import com.example.finup.presentation.theme.FinUpTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.observeSettings()
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(settings.darkTheme ?: systemDark) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(settings.darkTheme) {
                settings.darkTheme?.let { darkTheme = it }
            }

            fun setTheme(value: Boolean) {
                darkTheme = value
                scope.launch { settingsRepository.update { it.copy(darkTheme = value) } }
            }

            FinUpTheme(darkTheme = darkTheme) {
                AppNavigation(
                    isDarkTheme = darkTheme,
                    onToggleTheme = { setTheme(!darkTheme) },
                    onSetTheme = { value -> setTheme(value) },
                )
            }
        }
    }
}
