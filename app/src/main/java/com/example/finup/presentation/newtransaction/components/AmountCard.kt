package com.example.finup.presentation.newtransaction.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

private const val MAX_DIGITS = 11

@Composable
fun AmountCard(
    amountCents: Long,
    onAmountChange: (Long) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
    type: TransactionType = TransactionType.EXPENSE,
) {
    val colors = FinUpThemeExtras.colors
    val text = amountCents.toBrl()
    val isIncome = type == TransactionType.INCOME
    val accent = if (isIncome) colors.primary else colors.warning

    FinUpCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FinUpSpacing.cardPaddingLarge),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Valor",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    if (isIncome) "Receita · BRL" else "Gasto · BRL",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }

            BasicTextField(
                value = TextFieldValue(text, selection = TextRange(text.length)),
                onValueChange = { new ->
                    val digits = new.text.filter(Char::isDigit).trimStart('0').take(MAX_DIGITS)
                    onAmountChange(digits.toLongOrNull() ?: 0L)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Valor da transação" },
                singleLine = true,
                textStyle = MaterialTheme.typography.displayMedium.copy(
                    color = if (isIncome) colors.primary else colors.textPrimary,
                    fontFeatureSettings = "tnum",
                ),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )

            Text(
                text = error ?: "Digite o valor em reais",
                style = MaterialTheme.typography.labelSmall,
                color = if (error != null) colors.warning else colors.textSecondary,
            )
        }
    }
}
