package com.example.finup.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.UserProfile
import com.example.finup.presentation.components.FinUpListRow
import com.example.finup.presentation.components.FinUpListSection
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.profile.components.ProfileEditSheet
import com.example.finup.presentation.profile.components.ProfileHeroCard
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

data class ProfileActions(
    val onEditProfile: () -> Unit = {},
    val onDismissEdit: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onEmailChange: (String) -> Unit = {},
    val onPhoneChange: (String) -> Unit = {},
    val onSaveProfile: () -> Unit = {},
    val onOpenBanks: () -> Unit = {},
    val onOpenNotifications: () -> Unit = {},
    val onBack: () -> Unit = {},
)

@Composable
fun ProfileRoute(
    onBack: () -> Unit,
    onOpenBanks: () -> Unit,
    onOpenNotifications: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileScreen(
        state = state,
        actions = ProfileActions(
            onEditProfile = viewModel::onEditClick,
            onDismissEdit = viewModel::onDismissEdit,
            onNameChange = viewModel::onNameChange,
            onEmailChange = viewModel::onEmailChange,
            onPhoneChange = viewModel::onPhoneChange,
            onSaveProfile = viewModel::save,
            onOpenBanks = onOpenBanks,
            onOpenNotifications = onOpenNotifications,
            onBack = onBack,
        ),
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    actions: ProfileActions,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FinUpSpacing.screenHorizontal, vertical = FinUpSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            ScreenHeader(
                onBack = actions.onBack,
                title = "Perfil",
            )

            ProfileHeroCard(profile = state.profile, onEdit = actions.onEditProfile)

            FinUpListSection("Minha conta") {
                FinUpListRow(
                    icon = Icons.Outlined.Person,
                    title = "Dados pessoais",
                    subtitle = "Nome, e-mail e telefone",
                    onClick = actions.onEditProfile,
                )
                FinUpListRow(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "Contas e carteiras",
                    subtitle = "Bancos monitorados pelo FinUp",
                    onClick = actions.onOpenBanks,
                )
                FinUpListRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Notificações",
                    subtitle = "Histórico de notificações bancárias",
                    onClick = actions.onOpenNotifications,
                )
                FinUpListRow(
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    title = "Ajuda",
                    subtitle = "Perguntas frequentes e contato",
                    onClick = {},
                    showDivider = false,
                )
            }
        }
    }

    if (state.isEditing) {
        ProfileEditSheet(
            name = state.draftName,
            email = state.draftEmail,
            phone = state.draftPhone,
            error = state.error,
            isSaving = state.isSaving,
            onNameChange = actions.onNameChange,
            onEmailChange = actions.onEmailChange,
            onPhoneChange = actions.onPhoneChange,
            onDismiss = actions.onDismissEdit,
            onSave = actions.onSaveProfile,
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ProfilePreview() {
    FinUpTheme(darkTheme = false) {
        ProfileScreen(
            state = ProfileUiState(
                profile = UserProfile("Mariana Costa", "mariana.costa@example.com", "(11) 99999-0000")
            ),
            actions = ProfileActions(),
        )
    }
}
