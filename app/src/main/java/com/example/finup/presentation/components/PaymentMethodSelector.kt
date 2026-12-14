package com.example.finup.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.PaymentMethod
import com.example.finup.presentation.theme.FinUpTheme

val PaymentMethod.icon: ImageVector
    get() = when (this) {
        PaymentMethod.PIX -> Icons.Rounded.QrCode2
        PaymentMethod.CREDIT_CARD -> Icons.Rounded.CreditCard
        PaymentMethod.DEBIT_CARD -> Icons.Rounded.AccountBalanceWallet
        PaymentMethod.CASH -> Icons.Rounded.Payments
        PaymentMethod.BANK_TRANSFER -> Icons.Rounded.SwapHoriz
        PaymentMethod.BOLETO -> Icons.AutoMirrored.Rounded.ReceiptLong
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentMethodSelector(
    selectedMethod: PaymentMethod,
    onMethodSelected: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Forma de pagamento"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PaymentMethod.entries.forEach { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = { onMethodSelected(method) },
                    label = {
                        Text(method.label)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = method.icon,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentMethodPreview() {
    FinUpTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            PaymentMethodSelector(
                selectedMethod = PaymentMethod.PIX,
                onMethodSelected = {}
            )
        }
    }
}
