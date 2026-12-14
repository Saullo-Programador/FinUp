package com.example.finup.presentation.newtransaction.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.presentation.components.FinUpDropdownField
import com.example.finup.presentation.components.FinUpTextField
import com.example.finup.presentation.components.FormField
import com.example.finup.presentation.newtransaction.NewTransactionActions
import com.example.finup.presentation.newtransaction.NewTransactionUiState
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun PaymentSection(
    state: NewTransactionUiState,
    actions: NewTransactionActions,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Pagamento", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FormField(label = "Forma de pagamento", modifier = Modifier.weight(1f)) {
                FinUpDropdownField(
                    selected = state.paymentMethod,
                    options = PaymentMethod.entries,
                    optionLabel = { it.label },
                    onSelect = actions.onPaymentMethodChange,
                    icon = Icons.Outlined.CreditCard,
                )
            }
            FormField(label = "Parcelamento", modifier = Modifier.weight(1f)) {
                FinUpDropdownField(
                    selected = state.installments,
                    options = (1..12).toList(),
                    optionLabel = { if (it == 1) "À vista" else "${it}x" },
                    onSelect = actions.onInstallmentsChange,
                    icon = Icons.Outlined.CreditCard,
                    enabled = state.canInstall,
                )
            }
        }

        FormField(label = "Conta", error = state.errors.account) {
            FinUpDropdownField(
                selected = state.account,
                options = state.accounts,
                optionLabel = { it },
                onSelect = actions.onAccountChange,
                icon = Icons.Outlined.AccountBalance,
                placeholder = "Selecionar conta",
                hasError = state.errors.account != null,
            )
        }

        FormField(label = "Observações", optional = true) {
            FinUpTextField(
                value = state.notes,
                onValueChange = actions.onNotesChange,
                placeholder = "Adicione detalhes sobre a transação",
                icon = Icons.Outlined.Edit,
            )
        }
    }
}
