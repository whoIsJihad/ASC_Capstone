package com.capstone.studentside.data.repository

import com.capstone.studentside.data.api.AuthRequest
import com.capstone.studentside.data.api.AuthResponse
import com.capstone.studentside.data.api.StudentSideApi
import com.capstone.studentside.data.local.TokenStore

class AuthRepository(
    private val api: StudentSideApi,
    private val tokenStore: TokenStore
) {
    suspend fun login(email: String, password: String): AuthResponse {
        val normalizedEmail = email.trim().lowercase()
        val response = api.login(AuthRequest(email = normalizedEmail, password = password))
        tokenStore.saveSession(response.token, response.user.email)
        return response
    }

    suspend fun registerStudent(email: String, password: String): AuthResponse {
        val normalizedEmail = email.trim().lowercase()
        val response = api.register(
            AuthRequest(email = normalizedEmail, password = password, role = "student")
        )
        tokenStore.saveSession(response.token, response.user.email)
        return response
    }

    suspend fun logout() {
        tokenStore.clear()
    }

    suspend fun currentToken(): String? = tokenStore.getToken()
}
