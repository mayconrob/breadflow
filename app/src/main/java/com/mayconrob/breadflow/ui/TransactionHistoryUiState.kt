package com.mayconrob.breadflow.ui

import com.mayconrob.breadflow.common.empty
import com.mayconrob.breadflow.domain.model.TransactionWithCategory
import com.mayconrob.breadflow.ui.enums.DateFilterType
import com.mayconrob.breadflow.ui.enums.TransactionFilterType
import com.mayconrob.breadflow.ui.enums.TransactionSortOrder

data class TransactionHistoryUiState(
    val transactions: List<TransactionWithCategory> = emptyList(),
    val searchQuery: String = String.empty,
    val selectedCategoryIds: Set<Long> = emptySet(),
    val dateFilterType: DateFilterType = DateFilterType.TODAY,
    val transactionFilterType: TransactionFilterType = TransactionFilterType.ALL,
    val sortOrder: TransactionSortOrder = TransactionSortOrder.MOST_RECENT,
    val startDateTimestamp: Long? = null,
    val endDateTimestamp: Long? = null,
    val isLoading: Boolean = false
)
