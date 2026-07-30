package com.capstone.studentside.data.repository

import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.api.CreateSubmissionRequest
import com.capstone.studentside.data.api.CreateSubmissionResponse
import com.capstone.studentside.data.api.EvaluationPayload
import com.capstone.studentside.data.api.SignedUploadRequest
import com.capstone.studentside.data.api.StudentSideApi
import com.capstone.studentside.data.api.SubmissionDto
import com.capstone.studentside.data.api.WorksheetAsset
import com.capstone.studentside.domain.LocalGradingEngine

class SubmissionRepository(
    private val api: StudentSideApi,
    private val uploadRepository: UploadRepository
) {
    suspend fun submitWorksheetScan(
        token: String,
        assignment: AssignmentDto,
        imageBytes: ByteArray,
        fileName: String,
        contentType: String = "image/jpeg",
        evaluation: EvaluationPayload? = null
    ): CreateSubmissionResponse {
        val signed = api.createSignedUpload(
            authorization = bearer(token),
            body = SignedUploadRequest(file_name = fileName, content_type = contentType)
        )

        uploadRepository.uploadSigned(signed, imageBytes, contentType)

        val gradeResult = evaluation ?: LocalGradingEngine.evaluate(assignment)

        return api.createSubmission(
            authorization = bearer(token),
            body = CreateSubmissionRequest(
                assignment_id = assignment.id,
                worksheet_assets = listOf(
                    WorksheetAsset(
                        storage_path = signed.path,
                        mime_type = contentType,
                        page_number = 1
                    )
                ),
                evaluation = gradeResult
            )
        )
    }

    suspend fun getMySubmissions(token: String): List<SubmissionDto> {
        return api.getMySubmissions(bearer(token))
    }

    private fun bearer(token: String) = "Bearer $token"
}
