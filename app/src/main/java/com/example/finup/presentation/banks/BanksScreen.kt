package com.example.finup.presentation.banks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finup.domain.model.BankApp
import com.example.finup.presentation.components.FinUpCard
import com.example.finup.presentation.components.FinUpVisualSwitch
import com.example.finup.presentation.components.FinanceEmptyState
import com.example.finup.presentation.components.FtIconBox
import com.example.finup.presentation.components.ScreenHeader
import com.example.finup.presentation.components.SearchField
import com.example.finup.presentation.theme.FinUpSpacing
import com.example.finup.presentation.theme.FinUpTheme
import com.example.finup.presentation.theme.FinUpThemeExtras

@Composable
fun BanksScreen(
    onBack: () -> Unit,
    onAccountClick: (String) -> Unit = {},
    viewModel: BanksViewModel = hiltViewModel()
) {
    val banks by viewModel.banks.collectAsStateWithLifecycle()
    BanksScreen(
        banks = banks,
        onBack = onBack,
        onAccountClick = onAccountClick,
        onToggleBank = viewModel::toggleBank,
    )
}

@Composable
fun BanksScreen(
    banks: List<BankApp>,
    onBack: () -> Unit,
    onAccountClick: (String) -> Unit = {},
    onToggleBank: (String, Boolean) -> Unit = { _, _ -> },
) {
    val colors = FinUpThemeExtras.colors
    var query by rememberSaveable { mutableStateOf("") }

    val activeCount = remember(banks) { banks.count { it.enabled } }
    val filteredBanks = remember(banks, query) {
        val term = query.trim()
        if (term.isEmpty()) banks else banks.filter {
            it.name.contains(term, ignoreCase = true) || it.packageName.contains(term, ignoreCase = true)
        }
    }

    Scaffold(containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = FinUpSpacing.screenHorizontal, vertical = FinUpSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(FinUpSpacing.sectionGap),
        ) {
            ScreenHeader(
                title = "Bancos monitorados",
                onBack = onBack,
                action = {
                    Text(
                        text = "$activeCount/${banks.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = colors.primary,
                    )
                },
            )

            Text(
                text = "Escolha de quais bancos o FinUp deve capturar notificações.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )

            SearchField(query = query, onQueryChange = { query = it })

            if (filteredBanks.isEmpty()) {
                FinanceEmptyState(
                    title = "Nenhum banco encontrado",
                    description = "Tente buscar por outro nome.",
                    icon = Icons.Outlined.SearchOff,
                    actionLabel = "Limpar busca",
                    onAction = { query = "" },
                )
            } else {
                FinUpCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = FinUpSpacing.xxs),
                    ) {
                        itemsIndexed(filteredBanks, key = { _, item -> item.packageName }) { index, bank ->
                            BankRow(
                                bank = bank,
                                onToggle = { enabled -> onToggleBank(bank.packageName, enabled) },
                                onClick = { onAccountClick(bank.name) },
                            )
                            if (index < filteredBanks.lastIndex) {
                                HorizontalDivider(
                                    color = colors.surfaceVariant,
                                    modifier = Modifier.padding(horizontal = FinUpSpacing.cardPadding),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BankRow(
    bank: BankApp,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit = {},
) {
    val colors = FinUpThemeExtras.colors
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinUpSpacing.cardPadding, vertical = FinUpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(FinUpSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FtIconBox(
                icon = Icons.Outlined.AccountBalance,
                containerColor = if (bank.enabled) colors.iconBox else colors.surfaceVariant,
                contentColor = if (bank.enabled) colors.onIconBox else colors.textSecondary,
                contentDescription = bank.name,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bank.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bank.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier.clickable { onToggle(!bank.enabled) }
            ) {
                FinUpVisualSwitch(checked = bank.enabled)
            }
        }
    }
}

private val sampleBanks = listOf(
    BankApp("com.nu.production", "Nubank", true),
    BankApp("com.itau", "Itaú", false),
    BankApp("br.com.intermedium", "Inter", true),
)

@Preview(name = "Banks Escuro", widthDp = 375, heightDp = 812)
@Composable
private fun BanksDarkPreview() {
    FinUpTheme(darkTheme = true) {
        BanksScreen(
            banks = sampleBanks,
            onBack = {},
        )
    }
}

@Preview(name = "Banks Claro", widthDp = 375, heightDp = 812)
@Composable
private fun BanksLightPreview() {
    FinUpTheme(darkTheme = false) {
        BanksScreen(
            banks = sampleBanks,
            onBack = {},
        )
    }
}
