package com.example.finup.presentation.newtransaction

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.newtransaction.components.AmountCard
import com.example.finup.presentation.newtransaction.components.DetailsSection
import com.example.finup.presentation.newtransaction.components.PaymentSection
import com.example.finup.presentation.newtransaction.components.TransactionHeader
import com.example.finup.presentation.newtransaction.components.TypeSelector
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import java.time.LocalDate

/** Eventos da tela agrupados, para não passar dez lambdas soltas. */
data class NewTransactionActions(
    val onBack: () -> Unit = {},
    val onTypeChange: (TransactionType) -> Unit = {},
    val onAmountChange: (Long) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onDateChange: (LocalDate) -> Unit = {},
    val onCategoryChange: (String) -> Unit = {},
    val onPaymentMethodChange: (PaymentMethod) -> Unit = {},
    val onInstallmentsChange: (Int) -> Unit = {},
    val onAccountChange: (String) -> Unit = {},
    val onNotesChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
)

@Composable
fun NewTransactionRoute(
    onClose: () -> Unit,
    viewModel: NewTransactionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val close = {
        viewModel.reset()
        onClose()
    }

    BackHandler(onBack = close)
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) close()
    }

    NewTransactionScreen(
        state = state,
        actions = NewTransactionActions(
            onBack = close,
            onTypeChange = viewModel::onTypeChange,
            onAmountChange = viewModel::onAmountChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onDateChange = viewModel::onDateChange,
            onCategoryChange = viewModel::onCategoryChange,
            onPaymentMethodChange = viewModel::onPaymentMethodChange,
            onInstallmentsChange = viewModel::onInstallmentsChange,
            onAccountChange = viewModel::onAccountChange,
            onNotesChange = viewModel::onNotesChange,
            onSave = viewModel::save,
        ),
    )
}

@Composable
fun NewTransactionScreen(
    state: NewTransactionUiState,
    actions: NewTransactionActions,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TransactionHeader(onBack = actions.onBack)
            TypeSelector(selected = state.type, onSelect = actions.onTypeChange)
            AmountCard(
                amountCents = state.amountCents,
                onAmountChange = actions.onAmountChange,
                error = state.errors.amount,
            )
            DetailsSection(state = state, actions = actions)
            PaymentSection(state = state, actions = actions)
            Button(
                onClick = actions.onSave,
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.hero,
                    contentColor = colors.onHero,
                ),
            ) {
                Icon(Icons.Outlined.Check, null, Modifier.padding(end = 8.dp).size(18.dp))
                Text("Salvar transação", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Preview(name = "Claro", widthDp = 360, heightDp = 900)
@Composable
private fun NewTransactionLightPreview() {
    FinUpTheme(darkTheme = false) {
        NewTransactionScreen(NewTransactionUiState(), NewTransactionActions())
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 900)
@Composable
private fun NewTransactionDarkPreview() {
    FinUpTheme(darkTheme = true) {
        NewTransactionScreen(NewTransactionUiState(), NewTransactionActions())
    }
}
