package com.test.rbapp.data.common

import com.test.rbapp.data.model.UserResponse
import retrofit2.http.GET

interface RBApiService {

    @GET("users")
    suspend fun getUsers(): List<UserResponse>

    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}
