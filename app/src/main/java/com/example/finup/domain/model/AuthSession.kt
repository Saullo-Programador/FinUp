package com.example.finup.domain.model

data class AuthSession(
    val hasAccount: Boolean = false,
    val isLoggedIn: Boolean = false,
    val username: String = "",
)
