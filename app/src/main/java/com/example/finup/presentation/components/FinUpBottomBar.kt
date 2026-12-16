package com.example.finup.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

enum class FinUpDestination(val label: String, val icon: ImageVector) {
    HOME("Início", Icons.Outlined.Home),
    STATEMENT("Extrato", Icons.AutoMirrored.Outlined.ReceiptLong),
    GOALS("Metas", Icons.Outlined.TrackChanges),
    PROFILE("Ajustes", Icons.Outlined.Settings),
}

@Composable
fun FinUpBottomBar(
    selected: FinUpDestination,
    onSelect: (FinUpDestination) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                val items = FinUpDestination.entries
                items.take(2).forEach { BarItem(it, it == selected, onSelect, Modifier.weight(1f)) }
                Spacer(Modifier.width(72.dp))
                items.drop(2).forEach { BarItem(it, it == selected, onSelect, Modifier.weight(1f)) }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(56.dp),
            shape = CircleShape,
            containerColor = colors.brand,
            contentColor = colors.onBrand,
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Nova transação")
        }
    }
}

@Composable
private fun BarItem(
    destination: FinUpDestination,
    selected: Boolean,
    onSelect: (FinUpDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val color = if (selected) colors.brand else colors.textSecondary

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .selectable(selected = selected, role = Role.Tab) { onSelect(destination) }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(destination.icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(destination.label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Preview(showBackground = true)
@Composable
private fun FinUpBottomBarPreview() {
    FinUpTheme {
        FinUpBottomBar(
            selected = FinUpDestination.HOME,
            onSelect = {},
            onAddClick = {}
        )
    }
}
