package com.example.finup.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceDropdown(
    value: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Selecione",
    enabled: Boolean = true
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) expanded = !expanded
        },
        modifier = modifier
    ) {
        InputComponent(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = label,
            trailingContent = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled
                )
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun FinanceDropdownPreview() {
    FinUpTheme {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            var selectedValue by remember { mutableStateOf("Opção 1") }
            FinanceDropdown(
                value = selectedValue,
                options = listOf("Opção 1", "Opção 2", "Opção 3"),
                onOptionSelected = { selectedValue = it },
                label = "Selecione uma opção"
            )
        }
    }
}