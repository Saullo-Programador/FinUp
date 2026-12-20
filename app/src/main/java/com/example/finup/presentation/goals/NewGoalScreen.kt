package com.example.finup.presentation.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.GoalIcon
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpInputField
import com.example.finup.presentation.components.FinUpMoneyInputField
import com.example.finup.presentation.components.FinUpSelectorInputField
import com.example.finup.presentation.components.HeaderComponents
import com.example.finup.presentation.components.TextLinkButton
import com.example.finup.presentation.goals.components.GoalIconPicker
import com.example.finup.presentation.goals.components.PrimaryActionButton
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import com.example.finup.util.toShortPtBr
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

data class NewGoalActions(
    val onBack: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onTargetChange: (Long) -> Unit = {},
    val onDeadlineChange: (LocalDate) -> Unit = {},
    val onSavedChange: (Long) -> Unit = {},
    val onIconChange: (GoalIcon) -> Unit = {},
    val onSave: () -> Unit = {},
)

@Composable
fun NewGoalRoute(
    onClose: () -> Unit,
    viewModel: NewGoalViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onClose()
    }

    NewGoalScreen(
        state = state,
        actions = NewGoalActions(
            onBack = onClose,
            onNameChange = viewModel::onNameChange,
            onTargetChange = viewModel::onTargetChange,
            onDeadlineChange = viewModel::onDeadlineChange,
            onSavedChange = viewModel::onSavedChange,
            onIconChange = viewModel::onIconChange,
            onSave = viewModel::save,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGoalScreen(
    state: NewGoalUiState,
    actions: NewGoalActions,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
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
                title = "Nova meta",
                subtitle = "Defina quanto você quer guardar.",
                onBack = actions.onBack,
            )

            FinUpCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinUpMoneyInputField(
                        label = "Valor da meta",
                        cents = state.targetCents,
                        onCentsChange = actions.onTargetChange,
                        error = state.targetError,
                        helper = if (state.targetError == null) "Informe o valor que deseja alcançar" else null,
                        formattedValue = if (state.targetCents > 0) state.targetCents.toBrl() else null,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Detalhes da meta", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                FinUpCard {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FinUpInputField(
                            label = "Nome da meta",
                            value = state.name,
                            onValueChange = actions.onNameChange,
                            placeholder = "Ex.: Reserva de emergência",
                            icon = Icons.Outlined.Flag,
                            error = state.nameError,
                        )
                        FinUpSelectorInputField(
                            label = "Prazo",
                            text = state.deadline?.toShortPtBr() ?: "Selecionar data limite",
                            icon = Icons.Outlined.Event,
                            onClick = { showDatePicker = true },
                            isPlaceholder = state.deadline == null,
                            optional = true,
                        )
                        FinUpMoneyInputField(
                            label = "Valor já guardado",
                            cents = state.savedCents,
                            onCentsChange = actions.onSavedChange,
                            optional = true,
                            compact = true,
                            helper = "Se já começou a guardar, registre o valor inicial.",
                            formattedValue = if (state.savedCents > 0) state.savedCents.toBrl() else null,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ícone da meta", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                Text(
                    "Escolha um símbolo para reconhecer seu objetivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                FinUpCard {
                    GoalIconPicker(
                        options = GoalIcon.entries,
                        selected = state.icon,
                        onSelect = actions.onIconChange,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            PrimaryActionButton(
                text = "Criar meta",
                icon = Icons.Outlined.Check,
                onClick = actions.onSave,
                enabled = !state.isSaving,
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (state.deadline ?: LocalDate.now())
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextLinkButton(
                    text = "OK",
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            actions.onDeadlineChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showDatePicker = false
                    },
                )
            },
            dismissButton = { TextLinkButton(text = "Cancelar", onClick = { showDatePicker = false }) },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun NewGoalScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        NewGoalScreen(
            state = NewGoalUiState(
                name = "Reserva de emergência",
                targetCents = 1000000L,
                savedCents = 250000L,
                deadline = LocalDate.of(2026, 12, 31),
                icon = GoalIcon.SHIELD,
            ),
            actions = NewGoalActions(),
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun NewGoalScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        NewGoalScreen(
            state = NewGoalUiState(
                name = "Reserva de emergência",
                targetCents = 1000000L,
                savedCents = 250000L,
                deadline = LocalDate.of(2026, 12, 31),
                icon = GoalIcon.SHIELD,
            ),
            actions = NewGoalActions(),
        )
    }
}
