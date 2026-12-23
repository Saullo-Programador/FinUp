package com.example.finup.presentation.newtransaction.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.SegmentedTabs

@Composable
fun TypeSelector(
    selected: TransactionType,
    onSelect: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedTabs(
        tabs = TransactionType.entries,
        selected = selected,
        label = { if (it == TransactionType.INCOME) "Receita" else "Gasto" },
        onSelect = onSelect,
        modifier = modifier,
    )
}
