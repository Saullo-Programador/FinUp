package com.example.finup.presentation.auth.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.components.ButtonComponent
import com.example.finup.presentation.components.FinUpBrandImage
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpPasswordInputField
import com.example.finup.presentation.components.SecondaryButtonComponent
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun AuthBrandHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FinUpBrandImage(
            modifier = Modifier.size(width = 180.dp, height = 102.dp),
        )
        Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun AuthPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    placeholder: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    visible: Boolean? = null,
    onToggleVisibility: (() -> Unit)? = null,
) {
    FinUpPasswordInputField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        icon = icon,
        placeholder = placeholder,
        modifier = modifier,
        error = error,
        visible = visible,
        onToggleVisibility = onToggleVisibility,
    )
}

@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = FinUpThemeExtras.colors
    ButtonComponent(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        textStyle = MaterialTheme.typography.labelLarge,
        height = 48.dp,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
        ),
    )
}

@Composable
fun AuthSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SecondaryButtonComponent(
        text = text,
        onClick = onClick,
        modifier = modifier,
        height = 48.dp,
        shape = RoundedCornerShape(14.dp),
    )
}

@Composable
fun AuthErrorText(message: String?, modifier: Modifier = Modifier) {
    if (message.isNullOrBlank()) return
    val colors = FinUpThemeExtras.colors
    Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = colors.expense,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun AuthCard(content: @Composable ColumnScope.() -> Unit) {
    FinUpCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}
