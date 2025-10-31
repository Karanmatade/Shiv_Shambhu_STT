package com.example.shivshambhu.presentation.home

import com.example.shivshambhu.data.model.Product

sealed interface HomeState {
    data object Loading : HomeState
    data class Success(val productList: List<Product>) : HomeState
    data class Error(val errorMessage: String?) : HomeState
}