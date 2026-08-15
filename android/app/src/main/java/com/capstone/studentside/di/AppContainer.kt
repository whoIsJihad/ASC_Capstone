package com.capstone.studentside.di

import com.capstone.studentside.BuildConfig
import com.capstone.studentside.data.api.AuthInterceptor
import com.capstone.studentside.data.api.StudentSideApi
import com.capstone.studentside.data.local.TokenStore
import com.capstone.studentside.data.repository.AssignmentRepository
import com.capstone.studentside.data.repository.AuthRepository
import com.capstone.studentside.data.repository.SubmissionRepository
import com.capstone.studentside.data.repository.UploadRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: android.content.Context) {
    val tokenStore = TokenStore(context.applicationContext)

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenStore))
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: StudentSideApi = retrofit.create(StudentSideApi::class.java)

    val authRepository = AuthRepository(api, tokenStore)
    val assignmentRepository = AssignmentRepository(api)
    val uploadRepository = UploadRepository(okHttpClient)
    val submissionRepository = SubmissionRepository(api, uploadRepository)
}
