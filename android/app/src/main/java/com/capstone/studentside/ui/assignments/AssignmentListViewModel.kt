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

data class AssignmentListUiState(
    val assignments: List<AssignmentDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AssignmentListViewModel(
    private val authRepository: AuthRepository,
    private val assignmentRepository: AssignmentRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AssignmentListUiState(isLoading = true))
    val uiState: StateFlow<AssignmentListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val token = authRepository.currentToken() ?: error("Not authenticated")
                assignmentRepository.listAssignments(token)
            }.onSuccess { assignments ->
                _uiState.value = AssignmentListUiState(assignments = assignments, isLoading = false)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to load assignments"
                )
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val assignmentRepository: AssignmentRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AssignmentListViewModel(authRepository, assignmentRepository) as T
        }
    }
}
