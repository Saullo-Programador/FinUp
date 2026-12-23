package com.example.finup.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.AppSettings
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.FinUpListRow
import com.example.finup.presentation.components.FinUpListSection
import com.example.finup.presentation.components.FinUpVisualSwitch
import com.example.finup.presentation.components.MenuTile
import com.example.finup.presentation.components.SegmentedTabs
import com.example.finup.presentation.settings.components.ResetDataDialog
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.BiometricHelper

private enum class ThemeOption(val label: String, val value: Boolean?) {
    SYSTEM("Sistema", null),
    LIGHT("Claro", false),
    DARK("Escuro", true),
}

data class SettingsActions(
    val onThemePreferenceChange: (Boolean?) -> Unit = {},
    val onGoalRemindersChange: (Boolean) -> Unit = {},
    val onWeeklySummaryChange: (Boolean) -> Unit = {},
    val onBiometricChange: (Boolean) -> Unit = {},
    val onOpenProfile: () -> Unit = {},
    val onOpenBanks: () -> Unit = {},
    val onOpenStatement: () -> Unit = {},
    val onOpenNotifications: () -> Unit = {},
    val onOpenCategoryExpenses: () -> Unit = {},
    val onOpenMonthlyBudget: () -> Unit = {},
    val onAddTransaction: () -> Unit = {},
    val onNavigateHome: () -> Unit = {},
    val onNavigateStats: () -> Unit = {},
    val onNavigateGoals: () -> Unit = {},
    val onLogout: () -> Unit = {},
    val onResetData: () -> Unit = {},
)

@Composable
fun SettingsRoute(
    isDarkTheme: Boolean,
    onThemePreferenceChange: (Boolean?) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenBanks: () -> Unit,
    onOpenStatement: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCategoryExpenses: () -> Unit = {},
    onOpenMonthlyBudget: () -> Unit = {},
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStats: () -> Unit,
    onNavigateGoals: () -> Unit,
    onLogout: () -> Unit,
    onResetData: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val resetState by viewModel.resetState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canUseBiometric = settings.biometricLock && BiometricHelper.canAuthenticate(context)

    SettingsScreen(
        settings = settings,
        isDarkTheme = isDarkTheme,
        resetState = resetState,
        canUseBiometric = canUseBiometric,
        onResetPasswordChange = viewModel::onResetPasswordChange,
        onResetPasswordVisibleChange = viewModel::onResetPasswordVisibleChange,
        onResetDialogDismiss = viewModel::hideResetDialog,
        onResetWithPassword = { viewModel.resetWithPassword(onResetData) },
        onResetWithBiometrics = {
            if (activity != null) {
                BiometricHelper.authenticate(
                    activity = activity,
                    title = "Confirmar exclusão de dados",
                    subtitle = "Use sua biometria para apagar todos os dados do app",
                    onSuccess = { viewModel.resetWithBiometrics(onResetData) },
                    onError = { /* silencioso; usuário pode usar senha */ },
                )
            }
        },
        actions = SettingsActions(
            onThemePreferenceChange = { value ->
                viewModel.onThemePreferenceChange(value)
                onThemePreferenceChange(value)
            },
            onGoalRemindersChange = viewModel::onGoalRemindersChange,
            onWeeklySummaryChange = viewModel::onWeeklySummaryChange,
            onBiometricChange = viewModel::onBiometricChange,
            onOpenProfile = onOpenProfile,
            onOpenBanks = onOpenBanks,
            onOpenStatement = onOpenStatement,
            onOpenNotifications = onOpenNotifications,
            onOpenCategoryExpenses = onOpenCategoryExpenses,
            onOpenMonthlyBudget = onOpenMonthlyBudget,
            onAddTransaction = onAddTransaction,
            onNavigateHome = onNavigateHome,
            onNavigateStats = onNavigateStats,
            onNavigateGoals = onNavigateGoals,
            onLogout = { viewModel.logout(onLogout) },
            onResetData = viewModel::showResetDialog,
        ),
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    isDarkTheme: Boolean,
    actions: SettingsActions,
    resetState: ResetDataUiState = ResetDataUiState(),
    canUseBiometric: Boolean = false,
    onResetPasswordChange: (String) -> Unit = {},
    onResetPasswordVisibleChange: () -> Unit = {},
    onResetDialogDismiss: () -> Unit = {},
    onResetWithPassword: () -> Unit = {},
    onResetWithBiometrics: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val selectedThemeOption = ThemeOption.entries.firstOrNull { it.value == settings.darkTheme } ?: ThemeOption.SYSTEM

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.MORE,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> actions.onNavigateHome()
                        FinUpDestination.STATS -> actions.onNavigateStats()
                        FinUpDestination.GOALS -> actions.onNavigateGoals()
                        FinUpDestination.MORE -> Unit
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
                .padding(
                    start = FinUpSpacing.screenHorizontal,
                    top = FinUpSpacing.md,
                    end = FinUpSpacing.screenHorizontal,
                    bottom = FinUpSpacing.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            Column {
                Text("Mais", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text(
                    "Atalhos, aparência e segurança da conta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            // Grade 2 colunas de MenuTile (padrão Menu "Mais" do redesign)
            Column(verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                    MenuTile(Icons.Outlined.Person, "Perfil", "Dados pessoais", actions.onOpenProfile, Modifier.weight(1f))
                    MenuTile(Icons.AutoMirrored.Outlined.ReceiptLong, "Histórico", "Extrato completo", actions.onOpenStatement, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                    MenuTile(Icons.Outlined.AccountBalance, "Bancos", "Apps monitorados", actions.onOpenBanks, Modifier.weight(1f))
                    MenuTile(Icons.Outlined.Notifications, "Notificações", "Alertas bancários", actions.onOpenNotifications, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                    MenuTile(Icons.Outlined.BarChart, "Estatísticas", "Análise por período", actions.onNavigateStats, Modifier.weight(1f))
                    MenuTile(Icons.Outlined.DonutLarge, "Orçamento mensal", "Resumo real do mês", actions.onOpenMonthlyBudget, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm)) {
                    MenuTile(Icons.Outlined.PieChart, "Categorias", "Despesas por categoria", actions.onOpenCategoryExpenses, Modifier.weight(1f))
                    MenuTile(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        title = "Sair",
                        description = "Encerrar sessão",
                        onClick = actions.onLogout,
                        iconTint = colors.warning,
                        iconContainer = colors.warningContainer,
                        titleColor = colors.warning,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Seletor obrigatório: Claro / Escuro / Sistema
            FinUpCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(FinUpSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
                ) {
                    Text(
                        "Aparência",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                    SegmentedTabs(
                        tabs = ThemeOption.entries,
                        selected = selectedThemeOption,
                        label = { it.label },
                        onSelect = { actions.onThemePreferenceChange(it.value) },
                    )
                }
            }

            FinUpListSection("Preferências") {
                FinUpListRow(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Lembretes de metas",
                    subtitle = "Acompanhe seus objetivos",
                    onClick = { actions.onGoalRemindersChange(!settings.goalReminders) },
                    trailing = { FinUpVisualSwitch(settings.goalReminders) },
                )
                FinUpListRow(
                    icon = Icons.Outlined.BarChart,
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
                    subtitle = "Use digital para entrar no app",
                    onClick = { actions.onBiometricChange(!settings.biometricLock) },
                    trailing = { FinUpVisualSwitch(settings.biometricLock) },
                )
                FinUpListRow(
                    icon = Icons.Outlined.DeleteForever,
                    title = "Apagar dados do app",
                    subtitle = "Exclui conta e dados locais",
                    onClick = actions.onResetData,
                    iconTint = colors.warning,
                    iconContainer = colors.warningContainer,
                    titleColor = colors.warning,
                    showDivider = false,
                )
            }
        }

        if (resetState.isDialogVisible) {
            ResetDataDialog(
                password = resetState.password,
                passwordVisible = resetState.passwordVisible,
                error = resetState.error,
                isResetting = resetState.isResetting,
                canUseBiometric = canUseBiometric,
                onPasswordChange = onResetPasswordChange,
                onTogglePasswordVisible = onResetPasswordVisibleChange,
                onDismiss = onResetDialogDismiss,
                onConfirmPassword = onResetWithPassword,
                onConfirmBiometric = onResetWithBiometrics,
            )
        }
    }
}

@Preview(name = "Mais Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun SettingsDarkPreview() {
    FinUpTheme(darkTheme = true) {
        SettingsScreen(AppSettings(), true, SettingsActions())
    }
}
