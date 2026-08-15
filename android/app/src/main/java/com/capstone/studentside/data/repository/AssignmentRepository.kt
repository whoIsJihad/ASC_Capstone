package com.capstone.studentside.data.repository

import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.api.StudentSideApi

class AssignmentRepository(
    private val api: StudentSideApi
) {
    suspend fun listAssignments(token: String): List<AssignmentDto> {
        return api.getAssignments(bearer(token))
    }

    suspend fun getAssignment(token: String, id: Int): AssignmentDto {
        return api.getAssignment(bearer(token), id)
    }

    private fun bearer(token: String) = "Bearer $token"
}
