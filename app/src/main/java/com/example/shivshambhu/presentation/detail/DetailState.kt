package com.example.shivshambhu.presentation.detail

import com.example.shivshambhu.data.model.Product

sealed interface DetailState {
    data object Loading : DetailState
    data class Success(val product: Product?) : DetailState
    data class Error(val errorMessage: String?) : DetailState
}