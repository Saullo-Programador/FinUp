package com.example.finup.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Data da transação",
    enabled: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }

    val formatter = remember {
        DateTimeFormatter.ofPattern(
            "dd/MM/yyyy",
            Locale.forLanguageTag("pt-BR")
        )
    }

    InputComponent(
        value = selectedDate.format(formatter),
        onValueChange = {},
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                showDialog = true
            },
        readOnly = true,
        enabled = enabled,
        label = label,
        trailingIcon = Icons.Rounded.DateRange,
        trailingIconDescription = "Selecionar data",
        onTrailingIconClick = {
            if (enabled) {
                showDialog = true
            }
        },
        singleLine = true
    )

    if (showDialog) {
        val initialMillis = selectedDate
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )

        DatePickerDialog(
            onDismissRequest = {
                showDialog = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val date = Instant
                                .ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            onDateSelected(date)
                        }

                        showDialog = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text("Selecione uma data")
                },
                headline = {
                    Text("Data da transação")
                }
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun DatePickerPreview() {
    FinUpTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            DatePickerField(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )
        }
    }
}