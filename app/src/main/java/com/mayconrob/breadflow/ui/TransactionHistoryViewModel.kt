package com.mayconrob.breadflow.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayconrob.breadflow.common.Formatters
import com.mayconrob.breadflow.common.empty
import com.mayconrob.breadflow.domain.enums.TransactionType
import com.mayconrob.breadflow.domain.model.Category
import com.mayconrob.breadflow.domain.model.Tag
import com.mayconrob.breadflow.domain.model.TransactionWithCategory
import com.mayconrob.breadflow.domain.repository.ICategoryRepository
import com.mayconrob.breadflow.domain.repository.ITransactionRepository
import com.mayconrob.breadflow.ui.enums.DateFilterType
import com.mayconrob.breadflow.ui.enums.TransactionFilterType
import com.mayconrob.breadflow.ui.enums.TransactionSortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class HistoryFilterParams(
    val query: String,
    val filterCatIds: Set<Long>,
    val transactionFilter: TransactionFilterType,
    val sortOrder: TransactionSortOrder,
    val dateFilter: DateFilterType,
    val startDate: Long?,
    val endDate: Long?
)

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val transactionRepository: ITransactionRepository,
    private val categoryRepository: ICategoryRepository
) : ViewModel() {

    private val transactionFilterType = MutableStateFlow(TransactionFilterType.ALL)

    val categories: StateFlow<List<Category>> = combine(
        categoryRepository.all,
        transactionFilterType
    ) { allCategories, filterType ->
        val sorted = allCategories.sortedWith(compareBy({ it.type }, { it.name }))
        when (filterType) {
            TransactionFilterType.ALL -> sorted
            TransactionFilterType.INCOME -> sorted.filter { it.type == TransactionType.ENTRY }
            TransactionFilterType.EXPENSE -> sorted.filter { it.type == TransactionType.EXIT }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val searchQuery = MutableStateFlow(String.empty)
    private val selectedCategoryIds = MutableStateFlow<Set<Long>>(emptySet())
    private val dateFilterType = MutableStateFlow(DateFilterType.TODAY)
    private val sortOrder = MutableStateFlow(TransactionSortOrder.MOST_RECENT)
    private val startDate = MutableStateFlow<Long?>(null)
    private val endDate = MutableStateFlow<Long?>(null)

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val dateFilterFlow =
                combine(dateFilterType, startDate, endDate) { type, start, end ->
                    Triple(type, start, end)
                }

            val filterParamsFlow = combine(
                searchQuery,
                selectedCategoryIds,
                transactionFilterType,
                sortOrder,
                dateFilterFlow
            ) { query, filterCatIds, filterType, order, dateFilter ->
                val (typeDate, start, end) = dateFilter
                HistoryFilterParams(
                    query,
                    filterCatIds,
                    filterType,
                    order,
                    typeDate,
                    start,
                    end
                )
            }

            combine(
                transactionRepository.all,
                filterParamsFlow
            ) { transactions, params ->
                val trimmedQuery = params.query.trim()
                val isTagOnlySearch = trimmedQuery.startsWith(Tag.PREFIX)
                val cleanQuery =
                    if (isTagOnlySearch) trimmedQuery.removePrefix(Tag.PREFIX) else trimmedQuery
                val isSearchActive = cleanQuery.length >= 2
                val normalizedQuery =
                    if (isSearchActive) Formatters.removeAccents(cleanQuery) else String.empty

                val todayRange =
                    if (params.dateFilter == DateFilterType.TODAY) Formatters.getTodayRange() else null
                val last7DaysRange =
                    if (params.dateFilter == DateFilterType.LAST_7_DAYS) Formatters.getLast7DaysRange() else null
                val monthToTodayRange =
                    if (params.dateFilter == DateFilterType.MONTH_TO_DATE) Formatters.getMonthToTodayRange() else null
                val periodRange =
                    if (params.dateFilter == DateFilterType.CUSTOM_PERIOD && params.startDate != null && params.endDate != null) {
                        Pair(
                            Formatters.getStartOfDay(params.startDate),
                            Formatters.getEndOfDay(params.endDate)
                        )
                    } else null

                val filteredTransactions = transactions.filter { item ->
                    when (params.transactionFilter) {
                        TransactionFilterType.ALL -> Unit
                        TransactionFilterType.INCOME -> if (item.transaction.type != TransactionType.ENTRY) return@filter false
                        TransactionFilterType.EXPENSE -> if (item.transaction.type != TransactionType.EXIT) return@filter false
                    }

                    if (params.filterCatIds.isNotEmpty() && item.transaction.categoryId !in params.filterCatIds) {
                        return@filter false
                    }

                    val timestamp = item.transaction.dateTimestamp
                    val matchesDate = when (params.dateFilter) {
                        DateFilterType.TODAY -> todayRange?.let { timestamp in it.first..it.second }
                            ?: true

                        DateFilterType.LAST_7_DAYS -> last7DaysRange?.let { timestamp in it.first..it.second }
                            ?: true

                        DateFilterType.MONTH_TO_DATE -> monthToTodayRange?.let { timestamp in it.first..it.second }
                            ?: true

                        DateFilterType.CUSTOM_PERIOD -> periodRange?.let { timestamp in it.first..it.second }
                            ?: true
                    }
                    if (!matchesDate) return@filter false

                    if (isSearchActive) {
                        val matchesTags = item.transaction.tags.any { tag ->
                            tag.name.contains(cleanQuery, ignoreCase = true) ||
                                    Formatters.removeAccents(tag.name)
                                        .contains(normalizedQuery, ignoreCase = true)
                        }

                        if (isTagOnlySearch) {
                            if (!matchesTags) return@filter false
                        } else {
                            val matchesDescription = item.transaction.description.contains(
                                cleanQuery,
                                ignoreCase = true
                            ) ||
                                    Formatters.removeAccents(item.transaction.description)
                                        .contains(normalizedQuery, ignoreCase = true)
                            if (!matchesDescription && !matchesTags) return@filter false
                        }
                    }

                    true
                }

                val sortedTransactions = when (params.sortOrder) {
                    TransactionSortOrder.MOST_RECENT -> filteredTransactions.sortedWith(
                        compareByDescending<TransactionWithCategory> { it.transaction.dateTimestamp }
                            .thenByDescending { it.transaction.id }
                    )
                    TransactionSortOrder.OLDEST -> filteredTransactions.sortedWith(
                        compareBy<TransactionWithCategory> { it.transaction.dateTimestamp }
                            .thenBy { it.transaction.id }
                    )
                    TransactionSortOrder.HIGHEST_AMOUNT -> filteredTransactions.sortedWith(
                        compareByDescending<TransactionWithCategory> { it.transaction.amount }
                            .thenByDescending { it.transaction.id }
                    )
                    TransactionSortOrder.LOWEST_AMOUNT -> filteredTransactions.sortedWith(
                        compareBy<TransactionWithCategory> { it.transaction.amount }
                            .thenByDescending { it.transaction.id }
                    )
                }

                TransactionHistoryUiState(
                    transactions = sortedTransactions,
                    searchQuery = params.query,
                    selectedCategoryIds = params.filterCatIds,
                    dateFilterType = params.dateFilter,
                    transactionFilterType = params.transactionFilter,
                    sortOrder = params.sortOrder,
                    startDateTimestamp = params.startDate,
                    endDateTimestamp = params.endDate,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onCategoryFilterChanged(categoryId: Long?) {
        if (categoryId == null) {
            selectedCategoryIds.value = emptySet()
        } else {
            val current = selectedCategoryIds.value.toMutableSet()
            if (current.contains(categoryId)) {
                current.remove(categoryId)
            } else {
                current.add(categoryId)
            }
            selectedCategoryIds.value = current
        }
    }

    fun onDateFilterTypeChanged(type: DateFilterType) {
        dateFilterType.value = type
    }

    fun onTransactionFilterTypeChanged(type: TransactionFilterType) {
        transactionFilterType.value = type
        selectedCategoryIds.value = emptySet()
    }

    fun onSortOrderChanged(order: TransactionSortOrder) {
        sortOrder.value = order
    }

    fun onDateRangeChanged(startDate: Long?, endDate: Long?) {
        this.startDate.value = startDate
        this.endDate.value = endDate
        dateFilterType.value = DateFilterType.CUSTOM_PERIOD
    }

    fun onClearFilters() {
        dateFilterType.value = DateFilterType.TODAY
        startDate.value = null
        endDate.value = null
        selectedCategoryIds.value = emptySet()
        sortOrder.value = TransactionSortOrder.MOST_RECENT
        transactionFilterType.value = TransactionFilterType.ALL
    }

    fun deleteTransaction(item: TransactionWithCategory) {
        viewModelScope.launch {
            transactionRepository.delete(item.transaction)
        }
    }
}
