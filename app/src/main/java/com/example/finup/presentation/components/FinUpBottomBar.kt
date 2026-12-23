package com.example.finup.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSizes
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

/** Abas principais aprovadas: Início, Estatísticas, Metas, Mais. */
enum class FinUpDestination(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    HOME("Início", Icons.Outlined.Home, Icons.Rounded.Home),
    STATS("Estatísticas", Icons.Outlined.BarChart, Icons.Rounded.BarChart),
    GOALS("Metas", Icons.Outlined.TrackChanges, Icons.Rounded.TrackChanges),
    MORE("Mais", Icons.Outlined.GridView, Icons.Rounded.GridView),
}

/**
 * BottomBar do redesign Fintrack: barra `surface` sem sombra, 4 ícones e
 * FAB "+" roxo (52dp) sobressaindo no centro.
 */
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
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .height(FinUpSizes.bottomBarHeight)
                .background(colors.surface)
                .border(0.dp, colors.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.surfaceVariant)
                    .align(Alignment.TopCenter),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FinUpSizes.bottomBarHeight)
                    .padding(horizontal = FinUpSpacing.xs),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val items = FinUpDestination.entries
                items.take(2).forEach { destination ->
                    BottomBarItem(
                        destination = destination,
                        selected = destination == selected,
                        onSelect = onSelect,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.width(FinUpSizes.fab + FinUpSpacing.md))
                items.drop(2).forEach { destination ->
                    BottomBarItem(
                        destination = destination,
                        selected = destination == selected,
                        onSelect = onSelect,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // FAB central roxo (52dp), sem sombra, separado por anel do background
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(FinUpSizes.fab + 8.dp)
                .clip(CircleShape)
                .background(colors.background),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .size(FinUpSizes.fab)
                    .clip(CircleShape)
                    .background(colors.primary),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Adicionar lançamento",
                    tint = colors.onPrimary,
                    modifier = Modifier.size(FinUpSizes.icon),
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    destination: FinUpDestination,
    selected: Boolean,
    onSelect: (FinUpDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val tint = if (selected) colors.primary else colors.textSecondary

    Column(
        modifier = modifier
            .height(FinUpSizes.touchMin)
            .clip(RoundedCornerShape(FinUpRadii.item))
            .selectable(selected = selected, role = Role.Tab) { onSelect(destination) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.icon,
            contentDescription = destination.label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
        )
    }
}

@Preview(name = "BottomBar Escuro", showBackground = true)
@Composable
private fun BottomBarDarkPreview() {
    FinUpTheme(darkTheme = true) {
        FinUpBottomBar(FinUpDestination.HOME, {}, {})
    }
}

@Preview(name = "BottomBar Claro", showBackground = true)
@Composable
private fun BottomBarLightPreview() {
    FinUpTheme(darkTheme = false) {
        FinUpBottomBar(FinUpDestination.STATS, {}, {})
    }
}
