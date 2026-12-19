package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/**
 * Componente de Botão reutilizável com suporte a ícones (à esquerda e/ou à direita),
 * estado de carregamento e personalização de tema.
 */
@Composable
fun ButtonComponent(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    enabled: Boolean = true,
    loading: Boolean = false,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    textColor: Color? = null,
    elevation: ButtonElevation? = null,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    iconColor: Color? = null,
    iconSize: Dp = 20.dp,
    iconContentDescription: String? = null,
    border: BorderStroke? = null,
    shape: Shape = RoundedCornerShape(12.dp),
    height: Dp = 56.dp,
    fillWidth: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height),
        enabled = enabled && !loading, // Desabilita se estiver carregando
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border
    ) {
        // Resolve a cor de conteúdo do tema (onPrimary/onError/etc.) a menos que
        // o chamador informe uma cor explícita.
        val contentColor = textColor ?: LocalContentColor.current
        val effectiveIconColor = iconColor ?: contentColor

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            // Row para organizar Ícones (à esquerda/direita) + Texto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Ícone à esquerda (Leading Icon)
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconContentDescription,
                        tint = effectiveIconColor,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(
                    text = text,
                    style = textStyle,
                    color = contentColor
                )

                // Ícone à direita (Trailing Icon)
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = iconContentDescription,
                        tint = effectiveIconColor,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

/** Botão secundário (contornado) com o mesmo padrão visual do [ButtonComponent]. */
@Composable
fun SecondaryButtonComponent(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleSmall,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = FinUpThemeExtras.colors.textPrimary
    ),
    border: BorderStroke? = BorderStroke(1.dp, FinUpThemeExtras.colors.border),
    shape: Shape = RoundedCornerShape(12.dp),
    height: Dp = 56.dp,
    fillWidth: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height),
        enabled = enabled,
        shape = shape,
        colors = colors,
        border = border,
    ) {
        Text(text, style = textStyle, color = FinUpThemeExtras.colors.textPrimary)
    }
}

/** Botão de link/ação secundária, usado em navegação e textos “Esqueci minha senha”. */
@Composable
fun TextLinkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = FinUpThemeExtras.colors.brand,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    iconSize: Dp = 16.dp,
) {
    TextButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(iconSize),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text, style = textStyle, color = color)
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ButtonComponentPreview() {
    FinUpTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botão padrão
            ButtonComponent(
                text = "Salvar",
                onClick = {}
            )

            // Botão com ícone à esquerda
            ButtonComponent(
                text = "Enviar E-mail",
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = {}
            )

            // Botão com ícone à direita
            ButtonComponent(
                text = "Avançar",
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {}
            )

            // Botão com novo ícone (Adicionar)
            ButtonComponent(
                text = "Novo Cadastro",
                icon = Icons.Default.Add,
                onClick = {}
            )

            // Botão carregando
            ButtonComponent(
                text = "Carregando",
                loading = true,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ButtonComponentPreviewDark() {
    FinUpTheme(
        darkTheme = true
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botão padrão
            ButtonComponent(
                text = "Salvar",
                onClick = {}
            )

            // Botão com ícone à esquerda
            ButtonComponent(
                text = "Enviar E-mail",
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = {}
            )

            // Botão com ícone à direita
            ButtonComponent(
                text = "Avançar",
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {}
            )

            // Botão carregando
            ButtonComponent(
                text = "Carregando",
                loading = true,
                onClick = {}
            )
        }
    }
}
