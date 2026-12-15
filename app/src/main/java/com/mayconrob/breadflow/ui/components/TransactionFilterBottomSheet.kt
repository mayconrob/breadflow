package com.mayconrob.breadflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayconrob.breadflow.R
import com.mayconrob.breadflow.common.Formatters
import com.mayconrob.breadflow.domain.model.Category
import com.mayconrob.breadflow.ui.TransactionHistoryUiState
import com.mayconrob.breadflow.ui.enums.DateFilterType
import com.mayconrob.breadflow.ui.enums.TransactionFilterType
import com.mayconrob.breadflow.ui.enums.TransactionSortOrder
import com.mayconrob.breadflow.ui.theme.DarkCardBorder
import com.mayconrob.breadflow.ui.theme.DarkSurface

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFilterBottomSheet(
    state: TransactionHistoryUiState,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onTransactionFilterTypeChanged: (TransactionFilterType) -> Unit,
    onDateFilterTypeChanged: (DateFilterType) -> Unit,
    onCategoryFilterChanged: (Long?) -> Unit,
    onSortOrderChanged: (TransactionSortOrder) -> Unit,
    onOpenDatePicker: () -> Unit,
    onLimparFiltros: () -> Unit
) {
    var isCategoriesExpanded by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
                .animateContentSize()
        ) {
            // Header: Título e Botão Limpar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.title_filters),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        isCategoriesExpanded = false
                        onLimparFiltros()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_clear_filters),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            HorizontalDivider(
                color = DarkCardBorder,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 1. Tipo de Transação
            Text(
                text = stringResource(R.string.label_filter_transaction_type),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = state.transactionFilterType == TransactionFilterType.ALL,
                    onClick = {
                        isCategoriesExpanded = false
                        onTransactionFilterTypeChanged(TransactionFilterType.ALL)
                    },
                    label = { Text(stringResource(R.string.text_all_types)) }
                )
                FilterChip(
                    selected = state.transactionFilterType == TransactionFilterType.INCOME,
                    onClick = {
                        isCategoriesExpanded = false
                        onTransactionFilterTypeChanged(TransactionFilterType.INCOME)
                    },
                    label = { Text(stringResource(R.string.text_entries)) }
                )
                FilterChip(
                    selected = state.transactionFilterType == TransactionFilterType.EXPENSE,
                    onClick = {
                        isCategoriesExpanded = false
                        onTransactionFilterTypeChanged(TransactionFilterType.EXPENSE)
                    },
                    label = { Text(stringResource(R.string.text_exits)) }
                )
            }

            // 2. Período
            Text(
                text = stringResource(R.string.label_filter_period),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = state.dateFilterType == DateFilterType.TODAY,
                    onClick = { onDateFilterTypeChanged(DateFilterType.TODAY) },
                    label = { Text(stringResource(R.string.text_today)) }
                )
                FilterChip(
                    selected = state.dateFilterType == DateFilterType.LAST_7_DAYS,
                    onClick = { onDateFilterTypeChanged(DateFilterType.LAST_7_DAYS) },
                    label = { Text(stringResource(R.string.text_last_seven_days)) }
                )
                FilterChip(
                    selected = state.dateFilterType == DateFilterType.MONTH_TO_DATE,
                    onClick = { onDateFilterTypeChanged(DateFilterType.MONTH_TO_DATE) },
                    label = { Text(stringResource(R.string.text_month_to_today)) }
                )

                val isPeriodoActive = state.dateFilterType == DateFilterType.CUSTOM_PERIOD
                val periodoLabel =
                    if (isPeriodoActive && state.startDateTimestamp != null && state.endDateTimestamp != null) {
                        stringResource(
                            R.string.text_from_to_date,
                            Formatters.formatShortDate(state.startDateTimestamp),
                            Formatters.formatShortDate(state.endDateTimestamp)
                        )
                    } else {
                        stringResource(R.string.text_period_by_date)
                    }

                FilterChip(
                    selected = isPeriodoActive,
                    onClick = onOpenDatePicker,
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.DateRange, contentDescription = null)
                    },
                    label = { Text(periodoLabel) }
                )
            }

            // 3. Ordenação
            Text(
                text = stringResource(R.string.label_sort_by),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = state.sortOrder == TransactionSortOrder.MOST_RECENT,
                    onClick = { onSortOrderChanged(TransactionSortOrder.MOST_RECENT) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.most_recent)) }
                )
                FilterChip(
                    selected = state.sortOrder == TransactionSortOrder.OLDEST,
                    onClick = { onSortOrderChanged(TransactionSortOrder.OLDEST) },
                    label = { Text(stringResource(R.string.text_older)) }
                )
                FilterChip(
                    selected = state.sortOrder == TransactionSortOrder.HIGHEST_AMOUNT,
                    onClick = { onSortOrderChanged(TransactionSortOrder.HIGHEST_AMOUNT) },
                    label = { Text(stringResource(R.string.highest_value)) }
                )
                FilterChip(
                    selected = state.sortOrder == TransactionSortOrder.LOWEST_AMOUNT,
                    onClick = { onSortOrderChanged(TransactionSortOrder.LOWEST_AMOUNT) },
                    label = { Text(stringResource(R.string.lowest_value)) }
                )
            }

            // 4. Categorias
            Text(
                text = stringResource(R.string.label_filter_categories),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
            )

            val hasExpanse =
                state.transactionFilterType == TransactionFilterType.ALL && categories.size > 5
            val initialCategories = if (hasExpanse) categories.take(6) else categories
            val remainingCategories = if (hasExpanse) categories.drop(6) else emptyList()

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = state.selectedCategoryIds.isEmpty(),
                    onClick = { onCategoryFilterChanged(null) },
                    label = { Text(stringResource(R.string.text_all_categories)) }
                )
                initialCategories.forEach { cat ->
                    FilterChip(
                        selected = cat.id in state.selectedCategoryIds,
                        onClick = { onCategoryFilterChanged(cat.id) },
                        label = { Text(cat.name) }
                    )
                }
            }

            if (hasExpanse) {
                val remainingCount = remainingCategories.size
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isCategoriesExpanded = !isCategoriesExpanded }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isCategoriesExpanded) {
                                stringResource(R.string.text_less)
                            } else {
                                stringResource(R.string.text_more)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Icon(
                            imageVector = if (isCategoriesExpanded) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = if (isCategoriesExpanded) {
                            stringResource(R.string.text_qty_categories, categories.size)
                        } else {
                            stringResource(R.string.text_qty_categories, remainingCount)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )
                }

                AnimatedVisibility(
                    visible = isCategoriesExpanded,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        remainingCategories.forEach { cat ->
                            FilterChip(
                                selected = cat.id in state.selectedCategoryIds,
                                onClick = { onCategoryFilterChanged(cat.id) },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.apply_filters),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
