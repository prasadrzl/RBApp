package com.test.rbapp.data.repo

import com.test.rbapp.data.common.RBApiService
import com.test.rbapp.data.model.mapper.toDomain
import com.test.rbapp.di.IoDispatcher
import com.test.rbapp.domain.model.Customer
import com.test.rbapp.domain.repository.CustomerRepository
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Singleton so Home and Profile share one in-memory copy of the customer:
 * switching tabs doesn't trigger another network call, and a refresh on
 * one screen reaches the other through [customer].
 */
@Singleton
class CustomerRepositoryImpl @Inject constructor(
    private val api: RBApiService,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CustomerRepository {

    private val mutex = Mutex()

    private val _customer = MutableStateFlow<Customer?>(null)
    override val customer: StateFlow<Customer?> = _customer.asStateFlow()

    override suspend fun getCustomer(forceRefresh: Boolean): Result<Customer> = mutex.withLock {
        val cached = _customer.value
        if (!forceRefresh && cached != null) {
            return Result.Success(cached)
        }

        try {
            val users = withContext(ioDispatcher) { api.getUsers() }
            // The assignment treats the first user as the logged-in customer.
            val customer = users.firstOrNull()?.toDomain()
                ?: return Result.Error(ErrorType.NO_DATA)
            _customer.value = customer
            Result.Success(customer)
        } catch (e: IOException) {
            Result.Error(ErrorType.NETWORK)
        } catch (e: HttpException) {
            Result.Error(ErrorType.SERVER)
        } catch (e: SerializationException) {
            Result.Error(ErrorType.UNKNOWN)
        }
    }

    override suspend fun clearCache() = mutex.withLock {
        _customer.value = null
    }
}
