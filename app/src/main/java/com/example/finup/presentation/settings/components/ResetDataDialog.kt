package com.example.finup.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.FinUpPasswordInputField
import com.example.finup.presentation.components.SecondaryButtonComponent
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun ResetDataDialog(
    password: String,
    passwordVisible: Boolean,
    error: String?,
    isResetting: Boolean,
    canUseBiometric: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmPassword: () -> Unit,
    onConfirmBiometric: () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    AlertDialog(
        onDismissRequest = { if (!isResetting) onDismiss() },
        title = { Text("Apagar todos os dados", color = colors.textPrimary) },
        text = {
            Column {
                Text(
                    "Isso apaga conta, senha, transações, notificações, metas, categorias e preferências deste dispositivo. " +
                        "A ação não pode ser desfeita.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(12.dp))
                FinUpPasswordInputField(
                    label = "Confirme sua senha",
                    value = password,
                    onValueChange = onPasswordChange,
                    placeholder = "Sua senha local",
                    icon = Icons.Outlined.Lock,
                    error = error,
                    visible = passwordVisible,
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextLinkButton(
                        text = if (passwordVisible) "Ocultar senha" else "Mostrar senha",
                        onClick = onTogglePasswordVisible,
                        color = colors.brand,
                    )
                }
            }
        },
        confirmButton = {
            SecondaryButtonComponent(
                text = if (isResetting) "Apagando..." else "Apagar dados",
                onClick = onConfirmPassword,
                enabled = !isResetting && password.isNotBlank(),
                fillWidth = false,
            )
        },
        dismissButton = {
            if (canUseBiometric) {
                TextLinkButton(
                    text = "Usar biometria",
                    onClick = onConfirmBiometric,
                    enabled = !isResetting,
                    leadingIcon = Icons.Outlined.Fingerprint,
                )
            } else {
                TextLinkButton(text = "Cancelar", onClick = onDismiss, enabled = !isResetting)
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun ResetDataDialogPreview() {
    FinUpTheme {
        ResetDataDialog(
            password = "",
            passwordVisible = false,
            error = null,
            isResetting = false,
            canUseBiometric = true,
            onPasswordChange = {},
            onTogglePasswordVisible = {},
            onDismiss = {},
            onConfirmPassword = {},
            onConfirmBiometric = {},
        )
    }
}
