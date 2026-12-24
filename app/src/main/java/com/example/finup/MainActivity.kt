package com.example.finup

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.data.local.datastore.AuthSessionDataStore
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

    @Inject
    lateinit var authSessionDataStore: AuthSessionDataStore

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.observeSettings()
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            val systemDark = isSystemInDarkTheme()
            // null = Sistema (padrão), true = Escuro, false = Claro
            val effectiveDark = settings.darkTheme ?: systemDark
            val scope = rememberCoroutineScope()

            DisposableEffect(effectiveDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            fun setThemePreference(value: Boolean?) {
                scope.launch { settingsRepository.update { it.copy(darkTheme = value) } }
            }

            FinUpTheme(darkTheme = effectiveDark) {
                AppNavigation(
                    isDarkTheme = effectiveDark,
                    onToggleTheme = { setThemePreference(!effectiveDark) },
                    onSetTheme = { value -> setThemePreference(value) },
                    onSetThemePreference = { value -> setThemePreference(value) },
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // App fechado (botão voltar ou removido dos recentes): derruba a sessão.
        // Rotação e outras mudanças de configuração mantêm o usuário logado.
        if (!isChangingConfigurations) {
            authSessionDataStore.clearSession()
        }
    }
}
