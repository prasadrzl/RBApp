package com.test.rbapp.di

import com.test.rbapp.data.repo.AccountsRepositoryImpl
import com.test.rbapp.data.repo.AuthRepositoryImpl
import com.test.rbapp.data.repo.CustomerRepositoryImpl
import com.test.rbapp.domain.repository.AccountsRepository
import com.test.rbapp.domain.repository.AuthRepository
import com.test.rbapp.domain.repository.CustomerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindCustomerRepository(impl: CustomerRepositoryImpl): CustomerRepository

    @Binds
    abstract fun bindAccountsRepository(impl: AccountsRepositoryImpl): AccountsRepository
}
