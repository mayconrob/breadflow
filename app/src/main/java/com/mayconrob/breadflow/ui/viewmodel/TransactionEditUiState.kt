package com.mayconrob.breadflow.ui.viewmodel

import androidx.annotation.StringRes
import com.mayconrob.breadflow.common.empty
import com.mayconrob.breadflow.domain.enums.TransactionType

data class TransactionEditUiState(
    val transactionId: Long = 0L,
    val description: String = String.empty,
    val amountText: String = String.empty,
    val type: TransactionType? = null,
    val selectedCategoryId: Long? = null,
    val note: String = String.empty,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val tags: List<String> = emptyList(),
    val newTagInput: String = String.empty,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    @param:StringRes val errorMessage: Int? = null
)
