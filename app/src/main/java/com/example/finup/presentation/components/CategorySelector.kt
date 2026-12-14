package com.example.finup.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.finup.presentation.core.FinanceCategory
import com.example.finup.presentation.core.defaultFinanceCategories
import com.example.finup.presentation.theme.FinUpTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorySelector(
    categories: List<FinanceCategory>,
    selectedCategory: FinanceCategory?,
    onCategorySelected: (FinanceCategory) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Categoria"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = category.id == selectedCategory?.id,
                    onClick = { onCategorySelected(category) },
                    label = {
                        Text(category.name)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CategoryPreview() {
    FinUpTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            CategorySelector(
                categories = defaultFinanceCategories,
                selectedCategory = defaultFinanceCategories.first(),
                onCategorySelected = {}
            )
        }
    }
}
