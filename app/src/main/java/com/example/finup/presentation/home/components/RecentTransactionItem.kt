package com.example.finup.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.HomeTransaction
import com.example.finup.domain.model.HomeTransactionCategory
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toSignedBrl

@Composable
fun RecentTransactionItem(
    transaction: HomeTransaction,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = FinUpThemeExtras.colors
    val (icon, tint, container) = when (transaction.category) {
        HomeTransactionCategory.GROCERIES -> Triple(Icons.Outlined.ShoppingCart, colors.warning, colors.warningContainer)
        HomeTransactionCategory.TRANSFER -> Triple(Icons.Outlined.SwapHoriz, colors.income, colors.incomeContainer)
        HomeTransactionCategory.SUBSCRIPTION -> Triple(Icons.Outlined.Subscriptions, colors.purple, colors.purpleContainer)
        HomeTransactionCategory.OTHER -> Triple(Icons.AutoMirrored.Outlined.ReceiptLong, colors.textSecondary, colors.chip)
    }
    val amountColor = if (transaction.amountCents >= 0) colors.income else colors.textPrimary

    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(icon = icon, tint = tint, container = container, size = 40.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    transaction.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    transaction.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (isVisible) transaction.amountCents.toSignedBrl() else "R$ ••••",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isVisible) amountColor else colors.textSecondary,
                maxLines = 1,
            )
        }
    }

    if (onClick != null) {
        Surface(onClick = onClick, color = Color.Transparent, modifier = modifier.fillMaxWidth()) {
            content()
        }
    } else {
        content()
    }
}
