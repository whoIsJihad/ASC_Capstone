package com.capstone.studentside.data.repository

import com.capstone.studentside.data.api.SignedUploadResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class UploadRepository(
    private val okHttpClient: OkHttpClient
) {
    fun uploadSigned(
        signed: SignedUploadResponse,
        bytes: ByteArray,
        contentType: String
    ) {
        val uploadUrl = signed.signed_url?.takeIf { it.isNotBlank() }
            ?: buildUploadUrl(signed)

        val request = Request.Builder()
            .url(uploadUrl)
            .put(bytes.toRequestBody(contentType.toMediaType()))
            .header("X-Skip-App-Auth", "true")
            .header("x-upsert", "false")
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val body = response.body?.string().orEmpty()
                throw IllegalStateException("Supabase upload failed (${response.code}): $body")
            }
        }
    }

    private fun buildUploadUrl(signed: SignedUploadResponse): String {
        val base = signed.supabase_url?.trimEnd('/') ?: error("Missing supabase_url from server")
        return "$base/storage/v1/object/upload/sign/${signed.bucket}/${signed.path}"
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("token", signed.token)
            .build()
            .toString()
    }
}
