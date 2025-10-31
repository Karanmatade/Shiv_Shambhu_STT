package com.example.shivshambhu.presentation.favorite

import com.example.shivshambhu.data.model.FavoriteEntity


sealed interface FavoriteState {
    data object Loading : FavoriteState
    data object EmptyList : FavoriteState
    data class Success(val favorites: List<FavoriteEntity>) : FavoriteState
    data class Error(val errorMessage: String?) : FavoriteState
}