package com.example.finup.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.FinanceMessageType
import com.example.finup.presentation.theme.FinUpTheme

private val FinanceMessageType.icon: ImageVector
    get() = when (this) {
        FinanceMessageType.SUCCESS -> Icons.Rounded.CheckCircle
        FinanceMessageType.ERROR -> Icons.Rounded.Error
        FinanceMessageType.WARNING -> Icons.Rounded.Warning
        FinanceMessageType.INFO -> Icons.Rounded.Info
    }

@Composable
fun FinanceSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    type: FinanceMessageType = FinanceMessageType.INFO,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit = {}
) {
    val containerColor = when (type) {
        FinanceMessageType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
        FinanceMessageType.ERROR -> MaterialTheme.colorScheme.errorContainer
        FinanceMessageType.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
        FinanceMessageType.INFO -> MaterialTheme.colorScheme.secondaryContainer
    }

    val contentColor = when (type) {
        FinanceMessageType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
        FinanceMessageType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        FinanceMessageType.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        FinanceMessageType.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Snackbar(
        modifier = modifier,
        action = if (actionLabel != null && onAction != null) {
            {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        color = contentColor
                    )
                }
            }
        } else null,
        dismissAction = {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fechar",
                    tint = contentColor
                )
            }
        },
        containerColor = containerColor,
        contentColor = contentColor,
        shape = ShapeDefaults.Medium
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = contentColor
            )

            Text(
                text = message,
                color = contentColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FinanceSnackbarPreview() {
    FinUpTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FinanceSnackbar(
                message = "Operação realizada com sucesso!",
                type = FinanceMessageType.SUCCESS,
                actionLabel = "Desfazer",
                onAction = {},
                onDismiss = {}
            )
            FinanceSnackbar(
                message = "Ocorreu um erro ao processar o pagamento.",
                type = FinanceMessageType.ERROR,
                actionLabel = "Tentar",
                onAction = {},
                onDismiss = {}
            )
            FinanceSnackbar(
                message = "Atenção: limite do cartão próximo.",
                type = FinanceMessageType.WARNING,
                onDismiss = {}
            )
            FinanceSnackbar(
                message = "Nova versão disponível.",
                type = FinanceMessageType.INFO,
                onDismiss = {}
            )
        }
    }
}
