package com.example.finup.domain.model

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String = "",
) {
    val hasData: Boolean get() = name.isNotBlank() || email.isNotBlank()
}
