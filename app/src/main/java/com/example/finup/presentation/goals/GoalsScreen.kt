package com.example.finup.presentation.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.tooling.preview.Preview
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.IconBadge
import com.example.finup.presentation.goals.components.GoalCard
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import java.time.LocalDate

@Composable
fun GoalsRoute(
    onAddTransaction: () -> Unit,
    onNewGoal: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStatement: () -> Unit,
    onNavigateSettings: () -> Unit,
    viewModel: GoalsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GoalsScreen(
        state = state,
        onNewGoal = onNewGoal,
        onAddTransaction = onAddTransaction,
        onNavigateHome = onNavigateHome,
        onNavigateStatement = onNavigateStatement,
        onNavigateSettings = onNavigateSettings,
    )
}

@Composable
fun GoalsScreen(
    state: GoalsUiState,
    onNewGoal: () -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStatement: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.GOALS,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> onNavigateHome()
                        FinUpDestination.STATEMENT -> onNavigateStatement()
                        FinUpDestination.GOALS -> Unit
                        FinUpDestination.PROFILE -> onNavigateSettings()
                    }
                },
                onAddClick = onAddTransaction,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                Text("Metas", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text(
                    "Acompanhe seus próximos objetivos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
            item(key = "total") {
                val count = state.goals.size
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.hero,
                    contentColor = colors.onHero,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TOTAL GUARDADO", style = MaterialTheme.typography.labelSmall, color = colors.onHeroMuted)
                            Text(state.totalSavedCents.toBrl(), style = MaterialTheme.typography.headlineMedium)
                            Text(
                                if (count == 1) "Em 1 meta ativa" else "Em $count metas ativas",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onHeroMuted,
                            )
                        }
                        IconBadge(icon = Icons.Outlined.StarBorder, tint = colors.onHero, container = colors.onHero.copy(alpha = 0.14f), size = 40.dp)
                    }
                }
            }
            item(key = "section") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Minhas metas", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    NewGoalButton(onClick = onNewGoal)
                }
            }
            if (state.goals.isEmpty() && !state.isLoading) {
                item(key = "empty") {
                    Text(
                        "Você ainda não tem metas. Crie a primeira para começar a guardar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            } else {
                items(state.goals, key = { it.id }) { goal -> GoalCard(goal) }
            }
        }
    }
}

@Composable
private fun NewGoalButton(onClick: () -> Unit) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = colors.chip,
        contentColor = colors.brand,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Add, null, Modifier.size(14.dp))
            Text("Nova meta", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private val sampleGoals = listOf(
    Goal(
        id = "1",
        name = "Reserva de emergência",
        icon = GoalIcon.SHIELD,
        deadline = LocalDate.of(2026, 12, 31),
        savedCents = 250000L,
        targetCents = 1000000L,
    ),
    Goal(
        id = "2",
        name = "Viagem de férias",
        icon = GoalIcon.TRAVEL,
        deadline = LocalDate.of(2027, 7, 15),
        savedCents = 450000L,
        targetCents = 500000L,
    ),
    Goal(
        id = "3",
        name = "Notebook novo",
        icon = GoalIcon.LAPTOP,
        deadline = null,
        savedCents = 150000L,
        targetCents = 800000L,
    ),
)

@Preview(name = "Claro", widthDp = 360, heightDp = 800)
@Composable
private fun GoalsScreenLightPreview() {
    FinUpTheme(darkTheme = false) {
        GoalsScreen(
            state = GoalsUiState(
                isLoading = false,
                goals = sampleGoals,
            ),
            onNewGoal = {},
            onAddTransaction = {},
            onNavigateHome = {},
            onNavigateStatement = {},
            onNavigateSettings = {},
        )
    }
}

@Preview(name = "Escuro", widthDp = 360, heightDp = 800)
@Composable
private fun GoalsScreenDarkPreview() {
    FinUpTheme(darkTheme = true) {
        GoalsScreen(
            state = GoalsUiState(
                isLoading = false,
                goals = sampleGoals,
            ),
            onNewGoal = {},
            onAddTransaction = {},
            onNavigateHome = {},
            onNavigateStatement = {},
            onNavigateSettings = {},
        )
    }
}
