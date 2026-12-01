package com.example.reto10.auth

data class AuthUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val providerId: String = "google.com",
    val idToken: String = "",
    val isAuthenticated: Boolean = false
)
