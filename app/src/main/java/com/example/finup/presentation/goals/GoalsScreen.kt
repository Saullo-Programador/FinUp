package com.example.finup.presentation.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.Goal
import com.example.finup.domain.model.GoalIcon
import com.example.finup.presentation.components.FinUpBottomBar
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpDestination
import com.example.finup.presentation.components.FtIconBox
import com.example.finup.presentation.components.ProgressLine
import com.example.finup.presentation.goals.components.GoalCard
import com.example.finup.presentation.theme.FinUpRadii
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import java.time.LocalDate

@Composable
fun GoalsRoute(
    onAddTransaction: () -> Unit,
    onNewGoal: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStats: () -> Unit,
    onNavigateSettings: () -> Unit,
    viewModel: GoalsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GoalsScreen(
        state = state,
        onNewGoal = onNewGoal,
        onAddTransaction = onAddTransaction,
        onNavigateHome = onNavigateHome,
        onNavigateStats = onNavigateStats,
        onNavigateSettings = onNavigateSettings,
    )
}

@Composable
fun GoalsScreen(
    state: GoalsUiState,
    onNewGoal: () -> Unit,
    onAddTransaction: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateStats: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    val totalTarget = state.goals.sumOf { it.targetCents }
    val totalProgress = if (totalTarget > 0L) (state.totalSavedCents.toFloat() / totalTarget).coerceIn(0f, 1f) else 0f
    val totalPercent = (totalProgress * 100).toInt()

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        bottomBar = {
            FinUpBottomBar(
                selected = FinUpDestination.GOALS,
                onSelect = {
                    when (it) {
                        FinUpDestination.HOME -> onNavigateHome()
                        FinUpDestination.STATS -> onNavigateStats()
                        FinUpDestination.GOALS -> Unit
                        FinUpDestination.MORE -> onNavigateSettings()
                    }
                },
                onAddClick = onAddTransaction,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = FinUpSpacing.screenHorizontal,
                top = FinUpSpacing.md,
                end = FinUpSpacing.screenHorizontal,
                bottom = FinUpSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Metas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        "Acompanhe seus objetivos financeiros.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }

            item(key = "total") {
                FinUpCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(FinUpSpacing.cardPaddingLarge),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                    ) {
                        Text(
                            "Total guardado",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            state.totalSavedCents.toBrl(),
                            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.primary,
                        )
                        ProgressLine(
                            label = "Guardado: ${state.totalSavedCents.toBrl()} / ${totalTarget.toBrl()}",
                            percent = totalPercent,
                            progress = totalProgress,
                        )
                    }
                }
            }

            items(state.goals, key = { it.id }) { goal ->
                GoalCard(goal)
            }

            // Card vazio "Adicionar meta" seguindo o padrão do redesign
            item(key = "add-goal") {
                Surface(
                    onClick = onNewGoal,
                    shape = RoundedCornerShape(FinUpRadii.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.surfaceVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(FinUpSpacing.cardPadding),
                        horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FtIconBox(
                            icon = Icons.Outlined.Add,
                            containerColor = colors.chip,
                            contentColor = colors.primary,
                            contentDescription = "Adicionar meta",
                        )
                        Column {
                            Text(
                                "Adicionar meta",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                            )
                            Text(
                                "Defina um novo objetivo e acompanhe o progresso.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val sampleGoals = listOf(
    Goal("1", "Reserva de emergência", GoalIcon.SHIELD, LocalDate.of(2026, 12, 31), 250000L, 1000000L),
    Goal("2", "Viagem de férias", GoalIcon.TRAVEL, LocalDate.of(2027, 7, 15), 450000L, 500000L),
)

@Preview(name = "Goals Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun GoalsDarkPreview() {
    FinUpTheme(darkTheme = true) {
        GoalsScreen(GoalsUiState(isLoading = false, goals = sampleGoals), {}, {}, {}, {}, {})
    }
}
