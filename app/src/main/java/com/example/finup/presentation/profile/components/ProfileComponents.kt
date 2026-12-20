package com.example.finup.presentation.profile.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.UserProfile
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.components.drawWaves
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun ProfileHeroCard(
    profile: UserProfile,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWaves(colors.heroAccent)
        }
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("MINHA CONTA", style = MaterialTheme.typography.labelSmall, color = colors.onHeroMuted)
                IconBadge(
                    icon = Icons.Outlined.Person,
                    tint = colors.onHero,
                    container = colors.onHero.copy(alpha = 0.14f),
                    size = 40.dp,
                )
            }
            Text(
                if (profile.name.isBlank()) "Seu nome" else profile.name,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onHero,
            )
            Text(
                if (profile.email.isBlank()) "Adicione seu e-mail" else profile.email,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onHeroMuted,
            )
            ButtonComponent(
                text = "Editar dados",
                onClick = onEdit,
                modifier = Modifier.padding(top = 8.dp),
                fillWidth = false,
                height = 40.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.onHero.copy(alpha = 0.14f),
                    contentColor = colors.onHero,
                ),
            )
        }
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
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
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
                modifier = Modifier.padding(bottom = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.hero,
                    contentColor = colors.onHero,
                ),
            )
        }
    }
}
