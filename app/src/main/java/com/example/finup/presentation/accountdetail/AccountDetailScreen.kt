package com.example.finup.presentation.accountdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.components.TransactionItem
import com.example.finup.presentation.core.TransactionType
import com.example.finup.presentation.core.TransactionUiModel
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpThemeExtras
import com.example.finup.util.toBrl
import com.example.finup.util.toShortDatePtBr
import com.example.finup.util.toTimePtBr
import kotlin.math.abs

@Composable
fun AccountDetailRoute(
    onBack: () -> Unit,
    onEditTransaction: (String) -> Unit,
    viewModel: AccountDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountDetailScreen(state = state, onBack = onBack, onEditTransaction = onEditTransaction)
}

@Composable
fun AccountDetailScreen(
    state: AccountDetailUiState,
    onBack: () -> Unit,
    onEditTransaction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FinUpThemeExtras.colors
    Scaffold(modifier = modifier, containerColor = colors.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = FinUpSpacing.screenHorizontal,
                end = FinUpSpacing.screenHorizontal,
                top = FinUpSpacing.sm,
                bottom = FinUpSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            item {
                ScreenHeader(title = "Detalhe da conta", onBack = onBack)
            }
            item {
                FinUpCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(FinUpSpacing.cardPaddingLarge),
                        verticalArrangement = Arrangement.spacedBy(FinUpSpacing.xs),
                    ) {
                        Text(
                            text = state.bankName.ifBlank { "Conta" },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = state.balanceCents.toBrl(),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                        )
                        Text(
                            text = "Saldo calculado pelas transações desta conta",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
            item {
                Text(
                    text = "Transações",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
            }
            if (state.transactions.isEmpty() && !state.isLoading) {
                item {
                    FinanceEmptyState(
                        title = "Nenhuma transação",
                        description = "Não há movimentações registradas para esta conta.",
                    )
                }
            } else {
                item {
                    FinUpCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = FinUpSpacing.cardPadding, vertical = FinUpSpacing.xs)) {
                            state.transactions.forEachIndexed { index, tx ->
                                TransactionItem(
                                    transaction = TransactionUiModel(
                                        id = tx.id,
                                        description = tx.merchant.ifBlank { tx.description },
                                        category = "${tx.bankName} · ${tx.description}",
                                        amount = abs(tx.amountCents) / 100.0,
                                        date = tx.timestamp.toShortDatePtBr() + " " + tx.timestamp.toTimePtBr(),
                                        type = if (tx.type == com.example.finup.domain.model.TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE,
                                    ),
                                    onClick = { onEditTransaction(tx.id) },
                                )
                                if (index < state.transactions.lastIndex) {
                                    HorizontalDivider(color = colors.surfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
