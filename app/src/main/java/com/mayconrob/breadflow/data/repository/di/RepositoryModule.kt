package com.mayconrob.breadflow.data.repository.di

import com.mayconrob.breadflow.data.repository.CategoryRepositoryImpl
import com.mayconrob.breadflow.data.repository.TagRepositoryImpl
import com.mayconrob.breadflow.data.repository.TransactionRepositoryImpl
import com.mayconrob.breadflow.domain.repository.ICategoryRepository
import com.mayconrob.breadflow.domain.repository.ITagRepository
import com.mayconrob.breadflow.domain.repository.ITransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): ICategoryRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): ITransactionRepository

    @Binds
    @Singleton
    abstract fun bindTagRepository(
        impl: TagRepositoryImpl
    ): ITagRepository
}
