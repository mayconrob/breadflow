package com.mayconrob.breadflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mayconrob.breadflow.R
import com.mayconrob.breadflow.common.Formatters
import com.mayconrob.breadflow.common.empty
import com.mayconrob.breadflow.domain.model.Category
import com.mayconrob.breadflow.domain.model.Tag
import com.mayconrob.breadflow.domain.model.TransactionWithCategory
import com.mayconrob.breadflow.ui.TransactionHistoryUiState
import com.mayconrob.breadflow.ui.TransactionHistoryViewModel
import com.mayconrob.breadflow.ui.components.DateRangePickerDialog
import com.mayconrob.breadflow.ui.components.TransactionFilterBottomSheet
import com.mayconrob.breadflow.ui.components.TransactionItem
import com.mayconrob.breadflow.ui.components.TransactionOptionsBottomSheet
import com.mayconrob.breadflow.ui.enums.DateFilterType
import com.mayconrob.breadflow.ui.enums.TransactionFilterType
import com.mayconrob.breadflow.ui.enums.TransactionSortOrder
import com.mayconrob.breadflow.ui.theme.ExpenseRed

@Composable
fun TransactionListRoute(
    onNavigateToEditTransaction: (Long) -> Unit,
    onNavigateToTransactionDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val categories by viewModel.categories.collectAsState()

    TransactionListScreen(
        state = state,
        categories = categories,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onCategoryFilterChanged = viewModel::onCategoryFilterChanged,
        onDateFilterTypeChanged = viewModel::onDateFilterTypeChanged,
        onTransactionFilterTypeChanged = viewModel::onTransactionFilterTypeChanged,
        onSortOrderChanged = viewModel::onSortOrderChanged,
        onDateRangeChanged = viewModel::onDateRangeChanged,
        onClearFilters = viewModel::onClearFilters,
        onEditTransactionClick = { item -> onNavigateToEditTransaction(item.transaction.id) },
        onDetailTransactionClick = { item -> onNavigateToTransactionDetail(item.transaction.id) },
        onDeleteTransactionClick = viewModel::deleteTransaction,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionListScreen(
    state: TransactionHistoryUiState,
    categories: List<Category>,
    onSearchQueryChanged: (String) -> Unit,
    onCategoryFilterChanged: (Long?) -> Unit,
    onDateFilterTypeChanged: (DateFilterType) -> Unit,
    onTransactionFilterTypeChanged: (TransactionFilterType) -> Unit,
    onSortOrderChanged: (TransactionSortOrder) -> Unit,
    onDateRangeChanged: (Long?, Long?) -> Unit,
    onClearFilters: () -> Unit,
    onEditTransactionClick: (TransactionWithCategory) -> Unit,
    onDetailTransactionClick: (TransactionWithCategory) -> Unit,
    onDeleteTransactionClick: (TransactionWithCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterBottomSheet by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var selectedTransactionForOptions by remember { mutableStateOf<TransactionWithCategory?>(null) }

    val filtrosAtivosCount = remember(state) {
        var count = 0
        if (state.dateFilterType != DateFilterType.TODAY) count++
        if (state.selectedCategoryIds.isNotEmpty()) count += state.selectedCategoryIds.size
        if (state.sortOrder != TransactionSortOrder.MOST_RECENT) count++
        if (state.transactionFilterType != TransactionFilterType.ALL) count++
        count
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.title_financial_statement),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChanged,
                label = { Text(stringResource(R.string.text_search_transaction)) },
                placeholder = { Text(stringResource(R.string.text_search_transaction_placeholder)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (state.searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchQueryChanged(String.empty) }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.label_clear_search)
                            )
                        }
                    }
                } else null,
                supportingText = if (state.searchQuery.isNotEmpty() &&
                    (if (state.searchQuery.trim().startsWith(Tag.PREFIX))
                        state.searchQuery.trim().removePrefix(Tag.PREFIX).trim()
                    else state.searchQuery.trim()).length < 2
                ) {
                    { Text(stringResource(R.string.text_search_min_chars_hint)) }
                } else null,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            BadgedBox(
                badge = {
                    if (filtrosAtivosCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text("$filtrosAtivosCount")
                        }
                    }
                }
            ) {
                FilledTonalIconButton(
                    onClick = { showFilterBottomSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = stringResource(R.string.cd_filters_button)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = state.transactionFilterType == TransactionFilterType.ALL,
                onClick = { onTransactionFilterTypeChanged(TransactionFilterType.ALL) },
                label = { Text(stringResource(R.string.text_all_types)) }
            )
            FilterChip(
                selected = state.transactionFilterType == TransactionFilterType.INCOME,
                onClick = { onTransactionFilterTypeChanged(TransactionFilterType.INCOME) },
                label = { Text(stringResource(R.string.text_entries)) }
            )
            FilterChip(
                selected = state.transactionFilterType == TransactionFilterType.EXPENSE,
                onClick = { onTransactionFilterTypeChanged(TransactionFilterType.EXPENSE) },
                label = { Text(stringResource(R.string.text_exits)) }
            )
        }

        val hasActiveRemovableFilters = state.dateFilterType != DateFilterType.TODAY ||
                state.selectedCategoryIds.isNotEmpty() ||
                state.sortOrder != TransactionSortOrder.MOST_RECENT

        if (hasActiveRemovableFilters) {
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.dateFilterType != DateFilterType.TODAY) {
                    val label = when (state.dateFilterType) {
                        DateFilterType.LAST_7_DAYS -> stringResource(R.string.text_last_seven_days)
                        DateFilterType.MONTH_TO_DATE -> stringResource(R.string.text_month_to_today)
                        DateFilterType.CUSTOM_PERIOD -> {
                            if (state.startDateTimestamp != null && state.endDateTimestamp != null) {
                                stringResource(
                                    R.string.text_from_to_date,
                                    Formatters.formatShortDate(state.startDateTimestamp),
                                    Formatters.formatShortDate(state.endDateTimestamp)
                                )
                            } else {
                                stringResource(R.string.text_period_by_date)
                            }
                        }
                        DateFilterType.TODAY -> String.empty
                    }
                    InputChip(
                        selected = true,
                        onClick = { onDateFilterTypeChanged(DateFilterType.TODAY) },
                        label = { Text(label) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.label_clear_search),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                state.selectedCategoryIds.forEach { catId ->
                    val category = categories.find { it.id == catId }
                    val categoryName = category?.name ?: stringResource(R.string.label_category)
                    InputChip(
                        selected = true,
                        onClick = { onCategoryFilterChanged(catId) },
                        label = { Text(categoryName) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.label_clear_search),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                if (state.sortOrder != TransactionSortOrder.MOST_RECENT) {
                    val label = when (state.sortOrder) {
                        TransactionSortOrder.OLDEST -> stringResource(R.string.text_older)
                        TransactionSortOrder.HIGHEST_AMOUNT -> stringResource(R.string.highest_value)
                        TransactionSortOrder.LOWEST_AMOUNT -> stringResource(R.string.lowest_value)
                        TransactionSortOrder.MOST_RECENT -> String.empty
                    }
                    InputChip(
                        selected = true,
                        onClick = { onSortOrderChanged(TransactionSortOrder.MOST_RECENT) },
                        label = { Text(label) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.label_clear_search),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.transactions.isEmpty()) {
            Text(
                text = stringResource(R.string.text_nothing_found_for_the_filters),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.transactions) { item ->
                    TransactionItem(
                        item = item,
                        onClick = { onDetailTransactionClick(it) },
                        onMoreClick = { selectedTransactionForOptions = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showFilterBottomSheet) {
        TransactionFilterBottomSheet(
            state = state,
            categories = categories,
            onDismiss = { showFilterBottomSheet = false },
            onTransactionFilterTypeChanged = onTransactionFilterTypeChanged,
            onDateFilterTypeChanged = onDateFilterTypeChanged,
            onCategoryFilterChanged = onCategoryFilterChanged,
            onSortOrderChanged = onSortOrderChanged,
            onOpenDatePicker = { showDateRangePicker = true },
            onLimparFiltros = onClearFilters
        )
    }

    if (selectedTransactionForOptions != null) {
        val target = selectedTransactionForOptions!!
        TransactionOptionsBottomSheet(
            item = target,
            onDismiss = { selectedTransactionForOptions = null },
            onEditClick = { item ->
                onEditTransactionClick(item)
            },
            onDeleteClick = { item ->
                transactionToDelete = item
            },
            onDetailsClick = { item ->
                onDetailTransactionClick(item)
            }
        )
    }

    if (showDateRangePicker) {
        DateRangePickerDialog(
            initialStartTimestamp = state.startDateTimestamp,
            initialEndTimestamp = state.endDateTimestamp,
            onDismiss = { showDateRangePicker = false },
            onConfirm = { start, end ->
                onDateRangeChanged(start, end)
                showDateRangePicker = false
            }
        )
    }

    if (transactionToDelete != null) {
        val targetTransaction = transactionToDelete!!
        val categoryName =
            targetTransaction.transaction.description.ifBlank { targetTransaction.category.name }
        val amountFormatted = Formatters.formatCurrency(targetTransaction.transaction.amount)

        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.text_delete_transaction),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.text_question_delete_transaction,
                        categoryName,
                        amountFormatted
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTransactionClick(targetTransaction)
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseRed
                    )
                ) {
                    Text(stringResource(R.string.text_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { transactionToDelete = null }
                ) {
                    Text(stringResource(R.string.text_cancel))
                }
            }
        )
    }
}
