package com.example.finup.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AppSettings
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.FinUpListRow
import com.example.finup.presentation.components.FinUpListSection
import com.example.finup.presentation.components.FinUpSecurityBanner
import com.example.finup.presentation.components.FinUpValueTrailing
import com.example.finup.presentation.components.FinUpVisualSwitch
import com.example.finup.presentation.components.HeaderComponents
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

data class SettingsActions(
    val onDarkThemeChange: (Boolean) -> Unit = {},
    val onGoalRemindersChange: (Boolean) -> Unit = {},
    val onWeeklySummaryChange: (Boolean) -> Unit = {},
    val onBiometricChange: (Boolean) -> Unit = {},
    val onOpenProfile: () -> Unit = {},
    val onOpenNotifications: () -> Unit = {},
    val onAddTransaction: () -> Unit = {},
    val onNavigateHome: () -> Unit = {},
    val onNavigateStatement: () -> Unit = {},
    val onNavigateGoals: () -> Unit = {},
    val onBack: () -> Unit = {},
    val onLogout: () -> Unit = {},
)

@Composable
fun SettingsRoute(
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStatement: () -> Unit,
    onNavigateGoals: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        isDarkTheme = isDarkTheme,
        actions = SettingsActions(
            onDarkThemeChange = { value ->
                viewModel.onDarkThemeChange(value)
                onDarkThemeChange(value)
            },
            onGoalRemindersChange = viewModel::onGoalRemindersChange,
            onWeeklySummaryChange = viewModel::onWeeklySummaryChange,
            onBiometricChange = viewModel::onBiometricChange,
            onOpenProfile = onOpenProfile,
            onOpenNotifications = onOpenNotifications,
            onAddTransaction = onAddTransaction,
            onNavigateHome = onNavigateHome,
            onNavigateStatement = onNavigateStatement,
            onNavigateGoals = onNavigateGoals,
            onBack = onBack,
            onLogout = { viewModel.logout(onLogout) },
        ),
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    isDarkTheme: Boolean,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.PROFILE,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> actions.onNavigateHome()
                        FinUpDestination.STATEMENT -> actions.onNavigateStatement()
                        FinUpDestination.GOALS -> actions.onNavigateGoals()
                        FinUpDestination.PROFILE -> Unit
                    }
                },
                onAddClick = actions.onAddTransaction,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text("Configurações", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Text(
                    "Ajustes",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            FinUpListSection("Conta") {
                FinUpListRow(
                    icon = Icons.Outlined.Person,
                    title = "Perfil",
                    subtitle = "Dados pessoais e preferências",
                    onClick = actions.onOpenProfile,
                    showChevron = true,
                    showDivider = false,
                )
            }

            FinUpListSection("Aparência e idioma") {
                FinUpListRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Modo escuro",
                    onClick = { actions.onDarkThemeChange(!isDarkTheme) },
                    trailing = { FinUpVisualSwitch(isDarkTheme) },
                )
                FinUpListRow(
                    icon = Icons.Outlined.Language,
                    title = "Idioma",
                    onClick = {},
                    trailing = { FinUpValueTrailing("Português (Brasil)") },
                    showDivider = false,
                )
            }

            FinUpListSection("Notificações") {
                FinUpListRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Notificações bancárias",
                    subtitle = "Histórico e permissão de acesso",
                    onClick = actions.onOpenNotifications,
                    showChevron = true,
                )
                FinUpListRow(
                    icon = Icons.Outlined.Event,
                    title = "Lembretes de metas",
                    subtitle = "Acompanhe seus objetivos",
                    onClick = { actions.onGoalRemindersChange(!settings.goalReminders) },
                    trailing = { FinUpVisualSwitch(settings.goalReminders) },
                )
                FinUpListRow(
                    icon = Icons.Outlined.Event,
                    title = "Resumo semanal",
                    subtitle = "Receba um balanço toda semana",
                    onClick = { actions.onWeeklySummaryChange(!settings.weeklySummary) },
                    trailing = { FinUpVisualSwitch(settings.weeklySummary) },
                    showDivider = false,
                )
            }

            FinUpListSection("Segurança") {
                FinUpListRow(
                    icon = Icons.Outlined.Fingerprint,
                    title = "Login por biometria",
                    subtitle = "Use digital/biometria para entrar no app",
                    onClick = { actions.onBiometricChange(!settings.biometricLock) },
                    trailing = { FinUpVisualSwitch(settings.biometricLock) },
                )
                FinUpListRow(
                    icon = Icons.Outlined.Lock,
                    title = "Senha da conta",
                    subtitle = "Recupere pela tela de login (offline)",
                    onClick = {},
                    trailing = { FinUpValueTrailing("Local") },
                )
                FinUpListRow(
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    title = "Sair da conta",
                    onClick = actions.onLogout,
                    iconTint = colors.expense,
                    iconContainer = colors.expenseContainer,
                    titleColor = colors.expense,
                    showDivider = false,
                )
            }

            FinUpSecurityBanner()
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SettingsPreview() {
    FinUpTheme(darkTheme = false) {
        SettingsScreen(
            settings = AppSettings(),
            isDarkTheme = false,
            actions = SettingsActions(),
        )
    }
}
