/*
 * BreadFlow - Personal Finance Management
 * Copyright (C) 2026 Maycon Roberto - GitHub: @mayconrob
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.mayconrob.breadflow.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayconrob.breadflow.common.Formatters
import com.mayconrob.breadflow.domain.enums.TransactionType
import com.mayconrob.breadflow.domain.model.Category
import com.mayconrob.breadflow.domain.model.FinancialSummary
import com.mayconrob.breadflow.domain.model.Tag
import com.mayconrob.breadflow.domain.model.Transaction
import com.mayconrob.breadflow.domain.repository.ICategoryRepository
import com.mayconrob.breadflow.domain.repository.ITransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class FinancialDashboardViewModel @Inject constructor(
    private val categoryRepository: ICategoryRepository,
    private val transactionRepository: ITransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinancialDashboardUiState())
    val uiState: StateFlow<FinancialDashboardUiState> = _uiState.asStateFlow()

    val categories: StateFlow<List<Category>> = categoryRepository.all
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isValuesVisible = MutableStateFlow(false)

    private val currentCal = Calendar.getInstance()
    private val _selectedYear = MutableStateFlow(currentCal.get(Calendar.YEAR))
    private val _selectedMonth = MutableStateFlow(currentCal.get(Calendar.MONTH))

    init {
        viewModelScope.launch {
            combine(
                transactionRepository.all,
                categoryRepository.all,
                _isValuesVisible,
                _selectedYear,
                _selectedMonth
            ) { transactions, categories, isVisible, year, month ->

                val (startMonth, endMonth) = Formatters.getMonthRange(year, month)

                val incomeInMonth = transactions
                    .filter {
                        it.transaction.type == TransactionType.ENTRY &&
                        it.transaction.dateTimestamp in startMonth..endMonth
                    }
                    .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.transaction.amount) }

                val expensesInMonth = transactions
                    .filter {
                        it.transaction.type == TransactionType.EXIT &&
                        it.transaction.dateTimestamp in startMonth..endMonth
                    }
                    .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.transaction.amount) }

                val incomeUntilEndOfMonth = transactions
                    .filter {
                        it.transaction.type == TransactionType.ENTRY &&
                        it.transaction.dateTimestamp <= endMonth
                    }
                    .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.transaction.amount) }

                val expensesUntilEndOfMonth = transactions
                    .filter {
                        it.transaction.type == TransactionType.EXIT &&
                        it.transaction.dateTimestamp <= endMonth
                    }
                    .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.transaction.amount) }

                val balanceAtEndOfMonth = incomeUntilEndOfMonth.subtract(expensesUntilEndOfMonth)

                val summary = FinancialSummary(
                    totalIncome = incomeInMonth,
                    totalExpenses = expensesInMonth,
                    currentBalance = balanceAtEndOfMonth
                )

                val categoryBudgets = categories
                    .filter { it.type == TransactionType.EXIT && it.budgetLimit > BigDecimal.ZERO }
                    .map { category ->
                        val spent = transactions
                            .filter {
                                (it.transaction.categoryId == category.id) &&
                                        (it.transaction.type == TransactionType.EXIT) &&
                                        (it.transaction.dateTimestamp in (startMonth..endMonth))
                            }
                            .fold(BigDecimal.ZERO) { acc, item -> acc.add(item.transaction.amount) }

                        val pct = if (category.budgetLimit > BigDecimal.ZERO) {
                            spent.multiply(BigDecimal(100))
                                .divide(category.budgetLimit, 2, RoundingMode.HALF_UP)
                        } else {
                            BigDecimal.ZERO
                        }

                        CategoryBudgetUiState(
                            category = category,
                            totalSpent = spent,
                            consumedPercentage = pct
                        )
                    }

                val recentTransactions = transactions
                    .filter { it.transaction.dateTimestamp <= endMonth }
                    .sortedByDescending { it.transaction.dateTimestamp }
                    .take(5)

                FinancialDashboardUiState(
                    summary = summary,
                    categoryBudgets = categoryBudgets,
                    recentTransactions = recentTransactions,
                    currentMonthLabel = Formatters.formatMonthYear(year, month),
                    selectedYear = year,
                    selectedMonth = month,
                    isLoading = false,
                    isValuesVisible = isVisible
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun addTransaction(
        description: String,
        amount: BigDecimal,
        type: TransactionType,
        categoryId: Long,
        dateTimestamp: Long = System.currentTimeMillis(),
        tags: List<Tag> = emptyList()
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                description = description,
                amount = amount,
                type = type,
                categoryId = categoryId,
                dateTimestamp = dateTimestamp,
                createdAtTimestamp = System.currentTimeMillis(),
                tags = tags
            )
            transactionRepository.insert(transaction)
        }
    }

    fun toggleValueVisibility() {
        _isValuesVisible.value = !_isValuesVisible.value
    }

    fun onPreviousMonth() {
        val currentMonth = _selectedMonth.value
        if (currentMonth == 0) {
            _selectedMonth.value = 11
            _selectedYear.value = _selectedYear.value - 1
        } else {
            _selectedMonth.value = currentMonth - 1
        }
    }

    fun onNextMonth() {
        val currentMonth = _selectedMonth.value
        if (currentMonth == 11) {
            _selectedMonth.value = 0
            _selectedYear.value = _selectedYear.value + 1
        } else {
            _selectedMonth.value = currentMonth + 1
        }
    }

    fun onMonthYearSelected(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
    }
}
