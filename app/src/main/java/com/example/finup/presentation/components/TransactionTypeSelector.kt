package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.TransactionType
import com.example.finup.presentation.theme.FinUpTheme

@Composable
fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TransactionType.entries.forEach { type ->
            val selected = selectedType == type
            val isIncome = type == TransactionType.INCOME

            val containerColor = when {
                selected && isIncome -> MaterialTheme.colorScheme.primaryContainer
                selected -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            val contentColor = when {
                selected && isIncome -> MaterialTheme.colorScheme.onPrimaryContainer
                selected -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            ButtonComponent(
                text = type.label,
                onClick = { onTypeSelected(type) },
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.titleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor
                ),
                textColor = contentColor,
                icon = if (isIncome) {
                    Icons.AutoMirrored.Filled.TrendingUp
                } else {
                    Icons.AutoMirrored.Filled.TrendingDown
                },
                iconColor = contentColor,
                iconSize = 18.dp,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = if (selected) 10.dp else 0.dp,
                    pressedElevation = if (selected) 10.dp else 0.dp,
                    focusedElevation = if (selected) 10.dp else 0.dp,
                    hoveredElevation = if (selected) 10.dp else 0.dp,
                    disabledElevation = if (selected) 10.dp else 0.dp
                ),
                shape = MaterialTheme.shapes.medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionTypePreview() {
    FinUpTheme {
        TransactionTypeSelector(
            selectedType = TransactionType.INCOME,
            onTypeSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionTypeExpensePreview() {
    FinUpTheme {
        TransactionTypeSelector(
            selectedType = TransactionType.EXPENSE,
            onTypeSelected = {}
        )
    }
}
