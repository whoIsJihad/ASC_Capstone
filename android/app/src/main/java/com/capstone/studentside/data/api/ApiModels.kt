package com.capstone.studentside.data.api

data class AuthRequest(
    val email: String,
    val password: String,
    val role: String? = null
)

data class UserDto(
    val id: Int,
    val email: String,
    val role: String
)

data class AuthResponse(
    val user: UserDto,
    val token: String
)

data class QuestionDto(
    val id: Int,
    val assignment_id: Int,
    val question_text: String,
    val marks: Int,
    val question_type: String,
    val model_answer: String,
    val rubric: String?
)

data class AssignmentDto(
    val id: Int,
    val teacher_id: Int,
    val title: String,
    val description: String?,
    val total_marks: Int,
    val questions: List<QuestionDto>? = null
)

data class SignedUploadRequest(
    val file_name: String,
    val content_type: String
)

data class SignedUploadResponse(
    val bucket: String,
    val path: String,
    val token: String,
    val signed_url: String?,
    val supabase_url: String?,
    val content_type: String
)

data class WorksheetAsset(
    val storage_path: String,
    val file_name: String? = null,
    val inline_data_base64: String? = null,
    val public_url: String? = null,
    val mime_type: String? = null,
    val page_number: Int? = null
)

data class EvaluationPayload(
    val obtained_marks: Int,
    val feedback: String? = null,
    val confidence: Double? = null
)

data class CreateSubmissionRequest(
    val assignment_id: Int,
    val worksheet_assets: List<WorksheetAsset>,
    val evaluation: EvaluationPayload
)

data class GradeDto(
    val id: Int,
    val assignment_id: Int,
    val submission_id: Int,
    val student_id: Int,
    val obtained_marks: Int,
    val feedback: String?,
    val confidence: Double?,
    val graded_by: String,
    val graded_at: String
)

data class SubmissionDto(
    val id: Int,
    val assignment_id: Int,
    val student_id: Int,
    val status: String,
    val worksheet_assets: List<WorksheetAsset>?,
    val submitted_at: String,
    val assignment: AssignmentDto? = null,
    val grades: List<GradeDto>? = null
)

data class CreateSubmissionResponse(
    val submission: SubmissionDto,
    val grade: GradeDto?
)

data class ApiErrorResponse(
    val error: String?
)
