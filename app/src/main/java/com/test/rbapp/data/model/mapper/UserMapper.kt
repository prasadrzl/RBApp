package com.test.rbapp.data.model.mapper

import com.test.rbapp.data.model.AddressResponse
import com.test.rbapp.data.model.UserResponse
import com.test.rbapp.domain.model.Customer

fun UserResponse.toDomain(): Customer = Customer(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    website = website,
    address = address?.toSingleLine().orEmpty(),
    companyName = company?.name.orEmpty(),
)

private fun AddressResponse.toSingleLine(): String =
    listOf(street, suite, city, zipcode)
        .filter { it.isNotBlank() }
        .joinToString(", ")
