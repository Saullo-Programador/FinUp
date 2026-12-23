package com.example.finup.presentation.profile.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.UserProfile
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun ProfileHeroCard(
    profile: UserProfile,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val initials = profile.name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")
        .ifBlank { "F" }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 152.dp)
            .clip(RoundedCornerShape(FinUpRadii.card))
            .background(colors.surface)
            .padding(FinUpSpacing.cardPaddingLarge),
        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Minha conta", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.iconBox, RoundedCornerShape(FinUpRadii.iconBox)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onIconBox,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                if (profile.name.isBlank()) "Seu nome" else profile.name,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (profile.email.isBlank()) "Adicione seu e-mail" else profile.email,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ButtonComponent(
            text = "Editar dados",
            onClick = onEdit,
            icon = Icons.Outlined.Edit,
            iconSize = 16.dp,
            fillWidth = false,
            height = 40.dp,
            textStyle = MaterialTheme.typography.labelLarge,
            shape = RoundedCornerShape(FinUpRadii.button),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    name: String,
    email: String,
    phone: String,
    error: String?,
    isSaving: Boolean,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Editar dados pessoais", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            Text(
                "Essas informações ficam salvas neste dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )

            FinUpInputField(
                label = "Nome",
                value = name,
                onValueChange = onNameChange,
                placeholder = "Seu nome",
                icon = Icons.Outlined.Person,
                error = if (error != null && name.isBlank()) error else null,
            )
            FinUpInputField(
                label = "E-mail",
                value = email,
                onValueChange = onEmailChange,
                placeholder = "voce@exemplo.com",
                icon = Icons.Outlined.Email,
                optional = true,
            )
            FinUpInputField(
                label = "Telefone",
                value = phone,
                onValueChange = onPhoneChange,
                placeholder = "(00) 00000-0000",
                icon = Icons.Outlined.Phone,
                optional = true,
            )

            if (error != null) {
                Text(error, style = MaterialTheme.typography.labelMedium, color = colors.expense)
            }

            ButtonComponent(
                text = if (isSaving) "Salvando..." else "Salvar dados",
                onClick = onSave,
                enabled = !isSaving,
                loading = isSaving,
                modifier = Modifier.padding(bottom = FinUpSpacing.md),
                shape = RoundedCornerShape(FinUpRadii.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            )
        }
    }
}
