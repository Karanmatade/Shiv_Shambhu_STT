package com.example.shivshambhu.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.shivshambhu.data.local.AddressDao
import com.example.shivshambhu.data.local.OrderDao
import com.example.shivshambhu.data.local.SearchHistoryDao
import com.example.shivshambhu.data.local.TransactionDao
import com.example.shivshambhu.data.database.CartDao
import com.example.shivshambhu.data.database.FavoriteDao
import com.example.shivshambhu.data.model.CartEntity
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Order
import com.example.shivshambhu.data.model.SavedAddress
import com.example.shivshambhu.data.model.SearchHistoryEntity
import com.example.shivshambhu.data.model.Transaction


@Database(
    entities = [FavoriteEntity::class, CartEntity::class, Order::class, SavedAddress::class, SearchHistoryEntity::class, Transaction::class], 
    version = 4, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun orderDao(): OrderDao
    abstract fun addressDao(): AddressDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun transactionDao(): TransactionDao
}