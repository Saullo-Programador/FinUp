package com.example.finup.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme

@Composable
fun DescriptionTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Descrição",
    placeholder: String = "Ex: Compra no supermercado",
    maxLength: Int = 100,
    enabled: Boolean = true
) {
    InputComponent(
        value = value,
        onValueChange = {
            if (it.length <= maxLength) {
                onValueChange(it)
            }
        },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = label,
        placeholder = placeholder,
        singleLine = true,
        supportingText = "${value.length}/$maxLength"
    )
}


@Preview(showBackground = true)
@Composable
fun DescriptionPreview() {
    FinUpTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            var value by remember { mutableStateOf("Compra no supermercado") }
            DescriptionTextField(
                value = value,
                onValueChange = { value = it }
            )
        }
    }
}