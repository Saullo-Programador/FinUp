package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpThemeExtras

/** Rótulo + campo + mensagem de erro. */
@Composable
fun FormField(
    label: String,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            if (optional) {
                Text(
                    "Opcional",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
        }
        content()
        if (error != null) {
            Text(error, style = MaterialTheme.typography.labelMedium, color = colors.expense)
        }
    }
}

@Composable
private fun FieldContent(
    icon: ImageVector,
    showChevron: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = colors.textSecondary)
        Box(Modifier.weight(1f)) { content() }
        if (showChevron) {
            Icon(Icons.Outlined.KeyboardArrowDown, null, Modifier.size(18.dp), tint = colors.textSecondary)
        }
    }
}

@Composable
private fun fieldBorder(hasError: Boolean): BorderStroke {
    val colors = FinUpThemeExtras.colors
    return BorderStroke(1.dp, if (hasError) colors.expense else colors.border)
}

@Composable
fun FinUpTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    hasError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = FinUpThemeExtras.colors
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.brand),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = fieldBorder(hasError),
            ) {
                FieldContent(icon = icon, showChevron = false) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

/** Campo clicável: usado pela data e pelos seletores. */
@Composable
fun FinUpSelectorField(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPlaceholder: Boolean = false,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    hasError: Boolean = false,
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        contentColor = colors.textPrimary,
        border = fieldBorder(hasError),
    ) {
        FieldContent(icon = icon, showChevron = showChevron) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPlaceholder || !enabled) colors.textSecondary else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun <T> FinUpDropdownField(
    selected: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    hasError: Boolean = false,
    optionIcon: ((T) -> ImageVector)? = null,
    optionTint: ((T) -> Color)? = null,
    createLabel: String? = null,
    onCreateClick: (() -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        FinUpSelectorField(
            text = selected?.let(optionLabel) ?: placeholder,
            icon = icon,
            onClick = { expanded = true },
            isPlaceholder = selected == null,
            showChevron = true,
            enabled = enabled,
            hasError = hasError,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option), color = colors.textPrimary) },
                    leadingIcon = optionIcon?.let { resolve ->
                        {
                            Icon(
                                imageVector = resolve(option),
                                contentDescription = null,
                                tint = optionTint?.invoke(option) ?: colors.textSecondary,
                            )
                        }
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
            if (createLabel != null && onCreateClick != null) {
                HorizontalDivider(color = colors.border)
                DropdownMenuItem(
                    text = { Text(createLabel, color = colors.brand) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.brand,
                        )
                    },
                    onClick = {
                        expanded = false
                        onCreateClick()
                    },
                )
            }
        }
    }
}

/**
 * Par “rótulo + campo de texto”: evita repetir FormField + FinUpTextField em cada tela.
 */
@Composable
fun FinUpInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
) {
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        FinUpTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            icon = icon,
            hasError = error != null,
            keyboardOptions = keyboardOptions,
        )
    }
}

/** Versão de senha do par acima, com alternância de visibilidade. */
@Composable
fun FinUpPasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    visible: Boolean = false,
) {
    FormField(label = label, modifier = modifier, error = error) {
        FinUpTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            icon = icon,
            hasError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        )
    }
}

/** Par “rótulo + campo clicável” para datas e seleções simples. */
@Composable
fun FinUpSelectorInputField(
    label: String,
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    isPlaceholder: Boolean = false,
    showChevron: Boolean = false,
    enabled: Boolean = true,
) {
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        FinUpSelectorField(
            text = text,
            icon = icon,
            onClick = onClick,
            isPlaceholder = isPlaceholder,
            showChevron = showChevron,
            enabled = enabled,
            hasError = error != null,
        )
    }
}

/** Par “rótulo + dropdown”, com opção de criar novo item. */
@Composable
fun <T> FinUpDropdownInputField(
    label: String,
    selected: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    placeholder: String = "",
    enabled: Boolean = true,
    optionIcon: ((T) -> ImageVector)? = null,
    optionTint: ((T) -> Color)? = null,
    createLabel: String? = null,
    onCreateClick: (() -> Unit)? = null,
) {
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        FinUpDropdownField(
            selected = selected,
            options = options,
            optionLabel = optionLabel,
            onSelect = onSelect,
            icon = icon,
            placeholder = placeholder,
            enabled = enabled,
            hasError = error != null,
            optionIcon = optionIcon,
            optionTint = optionTint,
            createLabel = createLabel,
            onCreateClick = onCreateClick,
        )
    }
}

/** Par “rótulo + campo monetário”, com valor em centavos. */
@Composable
fun FinUpMoneyInputField(
    label: String,
    cents: Long,
    onCentsChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    compact: Boolean = false,
    maxDigits: Int = 9,
    formattedValue: String? = null,
    helper: String? = null,
) {
    val colors = FinUpThemeExtras.colors
    val display = if (cents == 0L) "" else (cents / 100).toString()
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, if (error != null) colors.expense else colors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicTextField(
                    value = display,
                    onValueChange = { text ->
                        val digits = text.filter { it.isDigit() }.take(maxDigits)
                        onCentsChange((digits.toLongOrNull() ?: 0L) * 100)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = if (compact) 12.dp else 14.dp),
                    singleLine = true,
                    textStyle = (if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.headlineSmall)
                        .copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.brand),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorationBox = { inner ->
                        if (display.isEmpty()) {
                            Text(
                                "R$ 0,00",
                                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.headlineSmall,
                                color = colors.textSecondary,
                            )
                        }
                        inner()
                    }
                )
            }
            if (formattedValue != null) {
                Text(formattedValue, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
            if (helper != null) {
                Text(helper, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
        }
    }
}
