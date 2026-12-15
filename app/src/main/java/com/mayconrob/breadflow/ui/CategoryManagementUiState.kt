package com.mayconrob.breadflow.ui

import com.mayconrob.breadflow.domain.model.Category

data class CategoryManagementUiState(
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)
