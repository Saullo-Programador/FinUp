package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun FinUpListSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FinUpThemeExtras.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
        FinUpCard {
            Column(Modifier.padding(vertical = 4.dp), content = content)
        }
    }
}

@Composable
fun FinUpListRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconTint: Color = FinUpThemeExtras.colors.brand,
    iconContainer: Color = FinUpThemeExtras.colors.chip,
    titleColor: Color = FinUpThemeExtras.colors.textPrimary,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    showDivider: Boolean = true,
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(icon = icon, tint = iconTint, container = iconContainer, size = 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
                    subtitle?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
                if (trailing != null) {
                    trailing()
                }
                if (showChevron) {
                    Icon(
                        Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (showDivider) {
                HorizontalDivider(
                    color = colors.border,
                    modifier = Modifier.padding(start = 60.dp, end = 12.dp),
                )
            }
        }
    }
}

/** Switch apenas visual: o clique é feito pela linha inteira. */
@Composable
fun FinUpVisualSwitch(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    Box(
        modifier = modifier
            .size(width = 46.dp, height = 26.dp)
            .background(
                if (checked) colors.brand else colors.border,
                RoundedCornerShape(50),
            )
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(20.dp)
                .background(if (checked) colors.onBrand else colors.surface, CircleShape)
                .then(
                    if (checked) Modifier else Modifier.border(1.dp, colors.textSecondary, CircleShape)
                )
        )
    }
}

@Composable
fun FinUpValueTrailing(value: String) {
    val colors = FinUpThemeExtras.colors
    Text(
        value,
        style = MaterialTheme.typography.labelMedium,
        color = colors.textSecondary,
        modifier = Modifier
            .background(colors.chip, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun FinUpSecurityBanner(modifier: Modifier = Modifier) {
    val colors = FinUpThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.incomeContainer,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = colors.income,
                modifier = Modifier.size(18.dp),
            )
            Text(
                "Mantenha o acesso à sua conta protegido.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary,
            )
        }
    }
}
