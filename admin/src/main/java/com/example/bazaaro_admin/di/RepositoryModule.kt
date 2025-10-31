package com.example.bazaaro_admin.di

import com.example.bazaaro_admin.data.repository.AdminAuthRepository
import com.example.bazaaro_admin.data.repository.AdminRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }
    
    @Provides
    @Singleton
    fun provideAdminRepository(firestore: FirebaseFirestore, auth: FirebaseAuth): AdminRepository {
        return AdminRepository(firestore, auth)
    }
    
    @Provides
    @Singleton
    fun provideAdminAuthRepository(auth: FirebaseAuth, firestore: FirebaseFirestore): AdminAuthRepository {
        return AdminAuthRepository(auth, firestore)
    }
}