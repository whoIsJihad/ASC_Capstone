package com.capstone.studentside.ui.assignments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.repository.AssignmentRepository
import com.capstone.studentside.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AssignmentDetailUiState(
    val assignment: AssignmentDto? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AssignmentDetailViewModel(
    private val authRepository: AuthRepository,
    private val assignmentRepository: AssignmentRepository,
    private val assignmentId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(AssignmentDetailUiState(isLoading = true))
    val uiState: StateFlow<AssignmentDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val token = authRepository.currentToken() ?: error("Not authenticated")
                assignmentRepository.getAssignment(token, assignmentId)
            }.onSuccess { assignment ->
                _uiState.value = AssignmentDetailUiState(assignment = assignment, isLoading = false)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to load assignment"
                )
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val assignmentRepository: AssignmentRepository,
        private val assignmentId: Int
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AssignmentDetailViewModel(authRepository, assignmentRepository, assignmentId) as T
        }
    }
}
