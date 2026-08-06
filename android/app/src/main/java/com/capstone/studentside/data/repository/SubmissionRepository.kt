package com.capstone.studentside.data.repository

import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.api.CreateSubmissionRequest
import com.capstone.studentside.data.api.CreateSubmissionResponse
import com.capstone.studentside.data.api.ApiErrorResponse
import com.capstone.studentside.data.api.EvaluationPayload
import com.capstone.studentside.data.api.StudentSideApi
import com.capstone.studentside.data.api.SubmissionDto
import com.capstone.studentside.data.api.WorksheetAsset
import com.capstone.studentside.domain.LocalGradingEngine
import android.util.Base64
import com.google.gson.Gson
import retrofit2.HttpException

class SubmissionRepository(
    private val api: StudentSideApi,
    @Suppress("UNUSED_PARAMETER") private val uploadRepository: UploadRepository
) {
    suspend fun submitWorksheetScan(
        token: String,
        assignment: AssignmentDto,
        imageBytes: ByteArray,
        fileName: String,
        contentType: String = "image/jpeg",
        evaluation: EvaluationPayload? = null
    ): CreateSubmissionResponse {
        val gradeResult = evaluation ?: LocalGradingEngine.evaluate(assignment)
        val inlineImageBase64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

        return try {
            api.createSubmission(
                authorization = bearer(token),
                body = CreateSubmissionRequest(
                    assignment_id = assignment.id,
                    worksheet_assets = listOf(
                        WorksheetAsset(
                            storage_path = "postgres-inline://$fileName",
                            file_name = fileName,
                            inline_data_base64 = inlineImageBase64,
                            mime_type = contentType,
                            page_number = 1
                        )
                    ),
                    evaluation = gradeResult
                )
            )
        } catch (error: Throwable) {
            throw IllegalStateException("Create submission step failed: ${extractErrorMessage(error)}", error)
        }
    }

    suspend fun getMySubmissions(token: String): List<SubmissionDto> {
        return api.getMySubmissions(bearer(token))
    }

    private fun bearer(token: String) = "Bearer $token"

    companion object {
        fun extractErrorMessage(error: Throwable): String {
            val httpError = error as? HttpException
            if (httpError != null) {
                val body = httpError.response()?.errorBody()?.string().orEmpty()
                if (body.isNotBlank()) {
                    runCatching {
                        Gson().fromJson(body, ApiErrorResponse::class.java)
                    }.getOrNull()?.error?.takeIf { it.isNotBlank() }?.let { return it }
                }
            }

            return error.message ?: "Submission failed"
        }
    }
}
