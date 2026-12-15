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
import com.mayconrob.breadflow.domain.enums.TransactionType
import com.mayconrob.breadflow.domain.model.Category
import com.mayconrob.breadflow.domain.repository.ICategoryRepository
import com.mayconrob.breadflow.domain.repository.ITransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class CategoryManagementViewModel @Inject constructor(
    private val categoryRepository: ICategoryRepository,
    private val transactionRepository: ITransactionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoryManagementUiState())
    val uiState: StateFlow<CategoryManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.all.collect { categories ->
                _uiState.value = _uiState.value.copy(
                    categories = categories
                )
            }
        }
    }

    fun addCategory(
        name: String,
        type: TransactionType,
        budgetLimit: BigDecimal,
        colorHex: String
    ) {
        viewModelScope.launch {
            val category = Category(
                name = name,
                type = type,
                budgetLimit = budgetLimit,
                colorHex = colorHex
            )
            categoryRepository.insert(category)
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.update(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            val hasTransactions = transactionRepository.hasTransactionsForCategory(category.id)
            if (hasTransactions) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Não é possível excluir a categoria \"${category.name}\" pois existem transações vinculadas a ela."
                )
            } else {
                categoryRepository.delete(category)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
