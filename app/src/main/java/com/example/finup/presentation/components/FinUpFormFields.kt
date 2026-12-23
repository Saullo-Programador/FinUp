package com.example.finup.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl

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
    isFocused: Boolean = false,
    hasError: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    val iconTint by animateColorAsState(
        targetValue = when {
            hasError -> colors.expense
            isFocused -> colors.brand
            else -> colors.textSecondary
        },
        animationSpec = tween(180),
        label = "fieldIconTint",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(start = 12.dp, end = if (trailing != null) 4.dp else 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = iconTint)
        Box(Modifier.weight(1f)) { content() }
        if (trailing != null) {
            trailing()
        } else if (showChevron) {
            Icon(Icons.Outlined.KeyboardArrowDown, null, Modifier.size(18.dp), tint = colors.textSecondary)
        }
    }
}

@Composable
private fun fieldBorder(hasError: Boolean, isFocused: Boolean = false): BorderStroke {
    val colors = FinUpThemeExtras.colors
    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> colors.expense
            isFocused -> colors.brand
            else -> colors.border
        },
        animationSpec = tween(180),
        label = "fieldBorderColor",
    )
    return BorderStroke(if (isFocused || hasError) 1.5.dp else 1.dp, borderColor)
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
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    var isFocused by remember { mutableStateOf(false) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.brand),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            Surface(
                shape = RoundedCornerShape(FinUpRadii.input),
                color = colors.surface,
                border = if (isFocused || hasError) fieldBorder(hasError = hasError, isFocused = isFocused) else null,
            ) {
                FieldContent(
                    icon = icon,
                    showChevron = false,
                    isFocused = isFocused,
                    hasError = hasError,
                    trailing = trailing,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
        shape = RoundedCornerShape(FinUpRadii.input),
        color = colors.surface,
        contentColor = colors.textPrimary,
        border = if (hasError) fieldBorder(hasError = true) else null,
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

/** Versão de senha do par acima, com alternância de visibilidade integrada. */
@Composable
fun FinUpPasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    visible: Boolean? = null,
    onToggleVisibility: (() -> Unit)? = null,
) {
    var internalVisible by rememberSaveable { mutableStateOf(false) }
    val isVisible = visible ?: internalVisible
    val showToggle = visible == null || onToggleVisibility != null

    FormField(label = label, modifier = modifier, error = error) {
        FinUpTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            icon = icon,
            hasError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = if (showToggle) {
                {
                    IconButton(
                        onClick = {
                            if (onToggleVisibility != null) {
                                onToggleVisibility()
                            } else {
                                internalVisible = !internalVisible
                            }
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (isVisible) "Ocultar senha" else "Mostrar senha",
                            tint = FinUpThemeExtras.colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                null
            },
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

/** Par “rótulo + campo monetário”, com valor em centavos e formatação em tempo real. */
@Composable
fun FinUpMoneyInputField(
    label: String,
    cents: Long,
    onCentsChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    compact: Boolean = false,
    maxDigits: Int = 11,
    formattedValue: String? = null,
    helper: String? = null,
) {
    val colors = FinUpThemeExtras.colors
    var isFocused by remember { mutableStateOf(false) }
    val display = cents.toBrl()
    val textStyle = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall)
        .copy(
            color = if (cents == 0L) colors.textSecondary else colors.textPrimary,
            fontFeatureSettings = "tnum",
        )

    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isFocused) colors.surface else colors.surfaceSubtle.copy(alpha = 0.55f),
                border = fieldBorder(hasError = error != null, isFocused = isFocused),
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicTextField(
                    value = TextFieldValue(display, selection = TextRange(display.length)),
                    onValueChange = { new ->
                        val digits = new.text.filter(Char::isDigit).trimStart('0').take(maxDigits)
                        onCentsChange(digits.toLongOrNull() ?: 0L)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .padding(horizontal = 14.dp, vertical = if (compact) 12.dp else 14.dp),
                    singleLine = true,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(colors.brand),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
            }
            if (helper != null) {
                Text(helper, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            } else if (formattedValue != null && cents == 0L) {
                Text(formattedValue, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
        }
    }
}
