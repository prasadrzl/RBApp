package com.test.rbapp.data.model

import kotlinx.serialization.Serializable

// Only the fields the app uses; other API fields (geo, catchPhrase…) are ignored.
@Serializable
data class UserResponse(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val website: String = "",
    val address: AddressResponse? = null,
    val company: CompanyResponse? = null,
)

@Serializable
data class AddressResponse(
    val street: String = "",
    val suite: String = "",
    val city: String = "",
    val zipcode: String = "",
)

@Serializable
data class CompanyResponse(
    val name: String = "",
)
