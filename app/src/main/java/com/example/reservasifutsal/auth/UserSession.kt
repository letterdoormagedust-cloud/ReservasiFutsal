package com.example.reservasifutsal.auth

data class UserSession(
    val userId: Int?,
    val name: String,
    val email: String,
    val role: String
)
