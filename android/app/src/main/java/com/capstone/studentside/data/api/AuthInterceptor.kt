package com.capstone.studentside.data.api

import com.capstone.studentside.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val existingAuthorization = chain.request().header("Authorization")
        if (!existingAuthorization.isNullOrBlank()) {
            return chain.proceed(chain.request())
        }

        val token = runBlocking { tokenStore.getToken() }
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
