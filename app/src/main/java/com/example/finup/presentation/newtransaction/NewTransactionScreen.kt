package com.example.finup.presentation.newtransaction

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.domain.model.PaymentMethod
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.HeaderComponents
import com.example.finup.presentation.newtransaction.components.AmountCard
import com.example.finup.presentation.newtransaction.components.CategoryCreateSheet
import com.example.finup.presentation.newtransaction.components.DetailsSection
import com.example.finup.presentation.newtransaction.components.PaymentSection
import com.example.finup.presentation.newtransaction.components.TypeSelector
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import java.time.LocalDate

/** Eventos do bottom sheet de criação de categoria. */
data class NewCategoryActions(
    val onOpen: () -> Unit = {},
    val onDismiss: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onIconChange: (CategoryIconKey) -> Unit = {},
    val onColorChange: (String) -> Unit = {},
    val onTypeChange: (TransactionType) -> Unit = {},
    val onCreate: () -> Unit = {},
)

/** Eventos da tela agrupados, para não passar dez lambdas soltas. */
data class NewTransactionActions(
    val onBack: () -> Unit = {},
    val onTypeChange: (TransactionType) -> Unit = {},
    val onAmountChange: (Long) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onDateChange: (LocalDate) -> Unit = {},
    val onCategoryChange: (CategoryTransaction) -> Unit = {},
    val onPaymentMethodChange: (PaymentMethod) -> Unit = {},
    val onInstallmentsChange: (Int) -> Unit = {},
    val onAccountChange: (String) -> Unit = {},
    val onNotesChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
    val categories: NewCategoryActions = NewCategoryActions(),
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewTransactionRoute(
    onClose: () -> Unit,
    transactionId: String? = null,
    viewModel: NewTransactionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val close = {
        viewModel.reset()
        onClose()
    }

    LaunchedEffect(transactionId) {
        if (!transactionId.isNullOrBlank()) viewModel.loadTransaction(transactionId)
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
            categories = NewCategoryActions(
                onOpen = viewModel::onOpenCategorySheet,
                onDismiss = viewModel::onCloseCategorySheet,
                onNameChange = viewModel::onNewCategoryNameChange,
                onIconChange = viewModel::onNewCategoryIconChange,
                onColorChange = viewModel::onNewCategoryColorChange,
                onTypeChange = viewModel::onNewCategoryTypeChange,
                onCreate = viewModel::createCategory,
            ),
        ),
    )
}

@RequiresApi(Build.VERSION_CODES.O)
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
            HeaderComponents(
                onBack = actions.onBack,
                title = if (state.isEdit) "Editar transação" else "Nova transação",
                subtitle = if (state.isEdit) {
                    "Altere os dados da transação selecionada."
                } else {
                    "Registre uma entrada ou saída."
                }
            )
            TypeSelector(selected = state.type, onSelect = actions.onTypeChange)
            AmountCard(
                amountCents = state.amountCents,
                onAmountChange = actions.onAmountChange,
                error = state.errors.amount,
            )
            DetailsSection(state = state, actions = actions)
            PaymentSection(state = state, actions = actions)
            ButtonComponent(
                text = if (state.isEdit) "Salvar alterações" else "Salvar transação",
                onClick = actions.onSave,
                enabled = !state.isSaving,
                icon = Icons.Outlined.Check,
                height = 52.dp,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.hero,
                    contentColor = colors.onHero,
                ),
            )

            if (state.isCategorySheetVisible) {
                CategoryCreateSheet(
                    draft = state.newCategory,
                    onDismiss = actions.categories.onDismiss,
                    onNameChange = actions.categories.onNameChange,
                    onIconChange = actions.categories.onIconChange,
                    onColorChange = actions.categories.onColorChange,
                    onTypeChange = actions.categories.onTypeChange,
                    onCreate = actions.categories.onCreate,
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Claro", widthDp = 360, heightDp = 900)
@Composable
private fun NewTransactionLightPreview() {
    FinUpTheme(darkTheme = false) {
        NewTransactionScreen(NewTransactionUiState(), NewTransactionActions())
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Escuro", widthDp = 360, heightDp = 900)
@Composable
private fun NewTransactionDarkPreview() {
    FinUpTheme(darkTheme = true) {
        NewTransactionScreen(NewTransactionUiState(), NewTransactionActions())
    }
}
