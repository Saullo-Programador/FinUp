package com.example.finup.presentation.newtransaction.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.CategoryTransaction
import com.example.finup.presentation.components.FinUpDropdownInputField
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.components.FinUpSelectorInputField
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.components.icon
import com.example.finup.presentation.newtransaction.NewTransactionActions
import com.example.finup.presentation.newtransaction.NewTransactionUiState
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.presentation.theme.toFinUpColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)

@Composable
fun DetailsSection(
    state: NewTransactionUiState,
    actions: NewTransactionActions,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Dados da transação", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)

        FinUpInputField(
            label = "Descrição",
            value = state.description,
            onValueChange = actions.onDescriptionChange,
            placeholder = "Ex.: salário, supermercado...",
            icon = Icons.AutoMirrored.Outlined.Notes,
            error = state.errors.description,
        )

        FinUpSelectorInputField(
            label = "Data da transação",
            text = state.date.toFieldLabel(),
            icon = Icons.Outlined.CalendarToday,
            onClick = { showDatePicker = true },
        )

        FinUpDropdownInputField<CategoryTransaction>(
            label = "Categoria",
            selected = state.category,
            options = state.availableCategories,
            optionLabel = { it.name },
            optionIcon = { it.iconKey.icon },
            optionTint = { it.colorHex.toFinUpColor() },
            onSelect = actions.onCategoryChange,
            icon = Icons.Outlined.Sell,
            placeholder = "Selecionar categoria",
            error = state.errors.category,
            createLabel = "Criar nova categoria",
            onCreateClick = actions.categories.onOpen,
        )
    }

    if (showDatePicker) {
        TransactionDatePicker(
            initialDate = state.date,
            onConfirm = actions.onDateChange,
            onDismiss = { showDatePicker = false },
        )
    }
}
@RequiresApi(Build.VERSION_CODES.O)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDatePicker(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // O DatePicker trabalha em UTC: converter nos dois sentidos evita o "dia anterior".
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextLinkButton(
                text = "OK",
                onClick = {
                    pickerState.selectedDateMillis?.let {
                        onConfirm(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    onDismiss()
                },
            )
        },
        dismissButton = { TextLinkButton(text = "Cancelar", onClick = onDismiss) },
    ) {
        DatePicker(state = pickerState)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun LocalDate.toFieldLabel(): String {
    val formatted = format(
        DateTimeFormatter.ofPattern("d 'de' MMM 'de' yyyy", Locale.forLanguageTag("pt-BR")),
    )
    return if (this == LocalDate.now()) "Hoje, $formatted" else formatted
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun DetailsSectionPreview() {
    FinUpTheme {
        DetailsSection(
            state = NewTransactionUiState(),
            actions = NewTransactionActions(),
            modifier = Modifier.padding(16.dp),
        )
    }
}
