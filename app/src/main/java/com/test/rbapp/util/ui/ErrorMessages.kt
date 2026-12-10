package com.test.rbapp.util.ui

import androidx.annotation.StringRes
import com.test.rbapp.R
import com.test.rbapp.util.ErrorType

@StringRes
fun ErrorType.toMessageRes(): Int = when (this) {
    ErrorType.NETWORK -> R.string.error_network
    ErrorType.SERVER -> R.string.error_server
    ErrorType.NO_DATA, ErrorType.UNKNOWN -> R.string.error_generic
}
