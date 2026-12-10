package com.test.rbapp.data.repo

import com.test.rbapp.data.common.RBApiService
import com.test.rbapp.data.model.AddressResponse
import com.test.rbapp.data.model.CompanyResponse
import com.test.rbapp.data.model.UserResponse
import com.test.rbapp.util.ErrorType
import com.test.rbapp.util.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerRepositoryImplTest {

    private val api: RBApiService = mockk()
    private val repository = CustomerRepositoryImpl(api, UnconfinedTestDispatcher())

    private val firstUser = UserResponse(
        id = 1,
        name = "Leanne Graham",
        username = "Bret",
        email = "Sincere@gmail.com",
        phone = "12767267723",
        website = "hildegard.co.in",
        address = AddressResponse("Kulas Light", "Apt123", "Vizag", "12656-474"),
        company = CompanyResponse("Company"),
    )
    private val secondUser = firstUser.copy(id = 2, name = "Ervin Howell", username = "Antonette")

    @Test
    fun `first user from the API is mapped to the customer`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser, secondUser)

        val result = repository.getCustomer()

        assertTrue(result is Result.Success)
        val customer = (result as Result.Success).data
        assertEquals("Leanne Graham", customer.name)
        assertEquals("Bret", customer.username)
        assertEquals("Kulas Light, Apt123, Vizag, 12656-474", customer.address)
        assertEquals("Company", customer.companyName)
    }

    @Test
    fun `no connection maps to a network error`() = runTest {
        coEvery { api.getUsers() } throws IOException("offline")

        assertEquals(Result.Error(ErrorType.NETWORK), repository.getCustomer())
    }

    @Test
    fun `http failure maps to a server error`() = runTest {
        coEvery { api.getUsers() } throws HttpException(
            Response.error<List<UserResponse>>(500, "".toResponseBody(null)),
        )

        assertEquals(Result.Error(ErrorType.SERVER), repository.getCustomer())
    }

    @Test
    fun `empty user list maps to no data`() = runTest {
        coEvery { api.getUsers() } returns emptyList()

        assertEquals(Result.Error(ErrorType.NO_DATA), repository.getCustomer())
    }

    @Test
    fun `second call is served from cache`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)

        repository.getCustomer()
        repository.getCustomer()

        coVerify(exactly = 1) { api.getUsers() }
    }

    @Test
    fun `force refresh bypasses the cache`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)

        repository.getCustomer()
        repository.getCustomer(forceRefresh = true)

        coVerify(exactly = 2) { api.getUsers() }
    }

    @Test
    fun `clearing the cache forces a new request`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)

        repository.getCustomer()
        repository.clearCache()
        repository.getCustomer()

        coVerify(exactly = 2) { api.getUsers() }
    }

    @Test
    fun `successful load publishes the customer to observers`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)
        assertNull(repository.customer.value)

        repository.getCustomer()

        assertEquals("Leanne Graham", repository.customer.value?.name)
    }

    @Test
    fun `failed refresh keeps the last customer and clearing removes it`() = runTest {
        coEvery { api.getUsers() } returns listOf(firstUser)
        repository.getCustomer()

        coEvery { api.getUsers() } throws IOException("offline")
        repository.getCustomer(forceRefresh = true)
        assertEquals("Leanne Graham", repository.customer.value?.name)

        repository.clearCache()
        assertNull(repository.customer.value)
    }
}
