package com.mayconrob.breadflow.ui

import com.mayconrob.breadflow.common.Formatters
import com.mayconrob.breadflow.domain.model.FinancialSummary
import com.mayconrob.breadflow.domain.model.TransactionWithCategory
import java.util.Calendar

data class FinancialDashboardUiState(
    val summary: FinancialSummary = FinancialSummary(),
    val categoryBudgets: List<CategoryBudgetUiState> = emptyList(),
    val recentTransactions: List<TransactionWithCategory> = emptyList(),
    val currentMonthLabel: String = Formatters.getCurrentMonthName(),
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val isLoading: Boolean = false,
    val isValuesVisible: Boolean = false,
)
