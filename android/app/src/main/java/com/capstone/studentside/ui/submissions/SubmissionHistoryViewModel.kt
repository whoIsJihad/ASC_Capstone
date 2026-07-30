package com.capstone.studentside.ui.submissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.capstone.studentside.data.api.SubmissionDto
import com.capstone.studentside.data.repository.AuthRepository
import com.capstone.studentside.data.repository.SubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SubmissionHistoryUiState(
    val recentSubmissions: List<SubmissionDto> = emptyList(),
    val totalSubmissions: Int = 0,
    val averageScore: Double? = null,
    val latestScore: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class SubmissionHistoryViewModel(
    private val authRepository: AuthRepository,
    private val submissionRepository: SubmissionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SubmissionHistoryUiState(isLoading = true))
    val uiState: StateFlow<SubmissionHistoryUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val token = authRepository.currentToken() ?: error("Not authenticated")
                submissionRepository.getMySubmissions(token)
            }.onSuccess { submissions ->
                val recentSubmissions = submissions.take(10)
                val recentScores = recentSubmissions.mapNotNull { submission ->
                    submission.grades?.firstOrNull()?.obtained_marks
                }

                _uiState.value = SubmissionHistoryUiState(
                    recentSubmissions = recentSubmissions,
                    totalSubmissions = submissions.size,
                    averageScore = recentScores.takeIf { it.isNotEmpty() }?.average(),
                    latestScore = recentScores.firstOrNull(),
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to load submissions"
                )
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val submissionRepository: SubmissionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SubmissionHistoryViewModel(authRepository, submissionRepository) as T
        }
    }
}
