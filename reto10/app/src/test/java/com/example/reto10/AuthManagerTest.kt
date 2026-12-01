package com.example.reto10

import com.example.reto10.auth.AuthUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthManagerTest {

    @Test
    fun testAuthUser_modelProperties() {
        val user = AuthUser(
            uid = "user_123",
            displayName = "Test User",
            email = "test@example.com",
            providerId = "google.com",
            idToken = "token_abc_123",
            isAuthenticated = true
        )

        assertEquals("Test User", user.displayName)
        assertEquals("test@example.com", user.email)
        assertEquals("google.com", user.providerId)
        assertTrue(user.isAuthenticated)
    }
}
