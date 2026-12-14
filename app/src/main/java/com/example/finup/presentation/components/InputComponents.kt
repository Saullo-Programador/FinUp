package com.example.finup.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme

@Composable
fun InputComponent(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingIconDescription: String? = null,
    onTrailingIconClick: () -> Unit = {},
    trailingContent: @Composable (() -> Unit)? = null,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    supportingText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            enabled = enabled,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) androidx.compose.ui.Modifier.testTag(testTag) else Modifier),
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon?.let {
                { Icon(imageVector = it, contentDescription = null) }
            },
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            singleLine = singleLine,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            supportingText = when {
                isError && errorMessage != null -> {
                    { Text(errorMessage) }
                }

                !supportingText.isNullOrBlank() -> {
                    { Text(supportingText) }
                }

                else -> null
            },
            readOnly = readOnly,
            trailingIcon = when {
                trailingContent != null -> trailingContent
                trailingIcon != null -> {
                    {
                        IconButton (onClick = onTrailingIconClick) {
                            Icon(trailingIcon, contentDescription = trailingIconDescription)
                        }
                    }
                }
                else -> null
            }
        )
    }
}

@Preview(showBackground = true, name = "Estados do Input")
@Composable
fun InputPreview() {
    FinUpTheme{
        Column (Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InputComponent(
                value = "",
                onValueChange = {},
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = androidx.compose.material.icons.Icons.Default.Email
            )
            InputComponent(
                value = "Senha incorreta",
                onValueChange = {},
                label = "Senha",
                isError = true,
                errorMessage = "A senha deve ter 6 caracteres"
            )
        }
    }
}
@Preview(
    showBackground = false, name = "Estados do Input",
    backgroundColor = 0xFF000000, showSystemUi = true
)
@Composable
fun InputPreviewDark() {
    FinUpTheme (
        darkTheme = true
    ) {
        Column (Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InputComponent(
                value = "",
                onValueChange = {},
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = androidx.compose.material.icons.Icons.Default.Email
            )
            InputComponent(
                value = "Senha incorreta",
                onValueChange = {},
                label = "Senha",
                isError = true,
                errorMessage = "A senha deve ter 6 caracteres"
            )
        }
    }
}