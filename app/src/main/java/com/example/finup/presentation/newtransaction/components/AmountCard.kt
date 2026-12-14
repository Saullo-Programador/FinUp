package com.example.finup.presentation.newtransaction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.drawWaves
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

private const val MAX_DIGITS = 11

@Composable
fun AmountCard(
    amountCents: Long,
    onAmountChange: (Long) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val text = amountCents.toBrl()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.hero)
            .drawBehind { drawWaves(colors.heroAccent) }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "VALOR DA TRANSAÇÃO",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onHeroMuted,
            )
            Text(
                "BRL",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onHero,
                modifier = Modifier
                    .background(colors.onHero.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }

        // Os dígitos entram pela direita, como em apps de banco.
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
            textStyle = MaterialTheme.typography.displaySmall.copy(color = colors.onHero),
            cursorBrush = SolidColor(colors.onHero),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        )

        Text(
            text = error ?: "Digite o valor em reais",
            style = MaterialTheme.typography.labelMedium,
            color = if (error != null) colors.heroAccent else colors.onHeroMuted,
        )
    }
}
