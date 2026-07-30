package com.capstone.studentside.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface StudentSideApi {
    @POST("auth/login")
    suspend fun login(@Body body: AuthRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body body: AuthRequest): AuthResponse

    @GET("assignments")
    suspend fun getAssignments(@Header("Authorization") authorization: String): List<AssignmentDto>

    @GET("assignments/{id}")
    suspend fun getAssignment(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int
    ): AssignmentDto

    @POST("uploads/signed-url")
    suspend fun createSignedUpload(
        @Header("Authorization") authorization: String,
        @Body body: SignedUploadRequest
    ): SignedUploadResponse

    @POST("submissions")
    suspend fun createSubmission(
        @Header("Authorization") authorization: String,
        @Body body: CreateSubmissionRequest
    ): CreateSubmissionResponse

    @GET("submissions/me")
    suspend fun getMySubmissions(@Header("Authorization") authorization: String): List<SubmissionDto>
}
