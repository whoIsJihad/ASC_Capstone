package com.capstone.studentside.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.repository.AssignmentRepository
import com.capstone.studentside.data.repository.AuthRepository
import com.capstone.studentside.data.repository.SubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScanUiState(
    val assignment: AssignmentDto? = null,
    val previewBytes: ByteArray? = null,
    val isLoadingAssignment: Boolean = true,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val submittedScore: Int? = null,
    val submittedFeedback: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ScanUiState
        return previewBytes?.contentEquals(other.previewBytes) == true &&
            assignment == other.assignment &&
            isLoadingAssignment == other.isLoadingAssignment &&
            isSubmitting == other.isSubmitting &&
            error == other.error &&
            submittedScore == other.submittedScore &&
            submittedFeedback == other.submittedFeedback
    }

    override fun hashCode(): Int {
        var result = previewBytes?.contentHashCode() ?: 0
        result = 31 * result + (assignment?.hashCode() ?: 0)
        result = 31 * result + isLoadingAssignment.hashCode()
        result = 31 * result + isSubmitting.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (submittedScore ?: 0)
        result = 31 * result + (submittedFeedback?.hashCode() ?: 0)
        return result
    }
}

class ScanViewModel(
    private val authRepository: AuthRepository,
    private val assignmentRepository: AssignmentRepository,
    private val submissionRepository: SubmissionRepository,
    private val assignmentId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    init {
        loadAssignment()
    }

    private fun loadAssignment() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingAssignment = true, error = null)
            runCatching {
                val token = authRepository.currentToken() ?: error("Not authenticated")
                assignmentRepository.getAssignment(token, assignmentId)
            }.onSuccess { assignment ->
                _uiState.value = _uiState.value.copy(
                    assignment = assignment,
                    isLoadingAssignment = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoadingAssignment = false,
                    error = error.message ?: "Failed to load assignment"
                )
            }
        }
    }

    fun setPreview(bytes: ByteArray) {
        _uiState.value = _uiState.value.copy(previewBytes = bytes, error = null)
    }

    fun submit() {
        val assignment = _uiState.value.assignment ?: return
        val bytes = _uiState.value.previewBytes ?: run {
            _uiState.value = _uiState.value.copy(error = "Capture or pick a worksheet image first.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, error = null)
            runCatching {
                val token = authRepository.currentToken() ?: error("Not authenticated")
                submissionRepository.submitWorksheetScan(
                    token = token,
                    assignment = assignment,
                    imageBytes = bytes,
                    fileName = "worksheet-${assignment.id}.jpg"
                )
            }.onSuccess { response ->
                val grade = response.grade
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    submittedScore = grade?.obtained_marks,
                    submittedFeedback = grade?.feedback ?: "Submission saved."
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = SubmissionRepository.extractErrorMessage(error)
                )
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val assignmentRepository: AssignmentRepository,
        private val submissionRepository: SubmissionRepository,
        private val assignmentId: Int
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScanViewModel(
                authRepository,
                assignmentRepository,
                submissionRepository,
                assignmentId
            ) as T
        }
    }
}
