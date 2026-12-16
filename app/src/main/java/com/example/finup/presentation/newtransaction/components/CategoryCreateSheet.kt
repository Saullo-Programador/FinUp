package com.example.finup.presentation.newtransaction.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.finup.domain.model.CategoryIconKey
import com.example.finup.domain.model.CategoryPalette
import com.example.finup.domain.model.TransactionType
import com.example.finup.presentation.components.FormField
import com.example.finup.presentation.components.FinUpTextField
import com.example.finup.presentation.components.icon
import com.example.finup.presentation.newtransaction.NewCategoryDraft
import com.example.finup.presentation.theme.FinUpThemeExtras

private data class CategoryColorOption(val hex: String, val color: Color)

private val categoryColorOptions = listOf(
    CategoryColorOption(CategoryPalette.GREEN, Color(0xFF006C4C)),
    CategoryColorOption(CategoryPalette.TEAL, Color(0xFF4B635A)),
    CategoryColorOption(CategoryPalette.GOLD, Color(0xFF775A00)),
    CategoryColorOption(CategoryPalette.RED, Color(0xFFBA1A1A)),
    CategoryColorOption(CategoryPalette.PURPLE, Color(0xFF7A4E9E)),
    CategoryColorOption(CategoryPalette.ORANGE, Color(0xFFB0661F)),
    CategoryColorOption(CategoryPalette.BLUE, Color(0xFF3F6B8F)),
    CategoryColorOption(CategoryPalette.PINK, Color(0xFFB0577C)),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryCreateSheet(
    draft: NewCategoryDraft,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onIconChange: (CategoryIconKey) -> Unit,
    onColorChange: (String) -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onCreate: () -> Unit,
) {
    val colors = FinUpThemeExtras.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Nova categoria", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    Text(
                        "Personalize como a categoria aparece.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Fechar", tint = colors.textSecondary)
                }
            }

            FormField(label = "Nome da categoria", error = draft.nameError) {
                FinUpTextField(
                    value = draft.name,
                    onValueChange = onNameChange,
                    placeholder = "Ex.: Transporte, Pets...",
                    icon = Icons.Rounded.Category,
                    hasError = draft.nameError != null,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ícone", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIconKey.entries.forEach { key ->
                        val selected = key == draft.iconKey
                        Surface(
                            onClick = { onIconChange(key) },
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.chip else colors.background,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.brand else colors.border,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = key.icon,
                                    contentDescription = key.name,
                                    tint = if (selected) colors.brand else colors.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cor", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    categoryColorOptions.forEach { option ->
                        val selected = option.hex.equals(draft.colorHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(option.color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) colors.textPrimary else colors.border,
                                    shape = CircleShape,
                                )
                                .clickable { onColorChange(option.hex) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Cor selecionada",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipo de categoria", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                TypeSelector(selected = draft.type, onSelect = onTypeChange)
            }

            Button(
                onClick = onCreate,
                enabled = !draft.isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.hero,
                    contentColor = colors.onHero,
                ),
            ) {
                Text(
                    text = if (draft.isSaving) "Criando..." else "Criar categoria",
                    style = MaterialTheme.typography.titleSmall,
                )
            }

            Box(Modifier.fillMaxWidth().navigationBarsPadding())
        }
    }
}
