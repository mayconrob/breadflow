package com.mayconrob.breadflow.ui

import com.mayconrob.breadflow.domain.model.Category
import java.math.BigDecimal

data class CategoryBudgetUiState(
    val category: Category,
    val totalSpent: BigDecimal = BigDecimal.ZERO,
    val consumedPercentage: BigDecimal = BigDecimal.ZERO
)
