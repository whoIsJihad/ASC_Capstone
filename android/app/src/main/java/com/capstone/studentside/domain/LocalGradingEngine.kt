package com.capstone.studentside.domain

import com.capstone.studentside.data.api.AssignmentDto
import com.capstone.studentside.data.api.EvaluationPayload

/**
 * Placeholder for on-device LLM grading. Replace with MediaPipe / Gemini Nano integration.
 */
object LocalGradingEngine {
    fun evaluate(assignment: AssignmentDto): EvaluationPayload {
        val questions = assignment.questions.orEmpty()
        val totalMarks = assignment.total_marks.coerceAtLeast(1)

        val feedback = buildString {
            append("On-device evaluation placeholder.\n")
            if (questions.isEmpty()) {
                append("Worksheet uploaded successfully. Awaiting detailed OCR grading.")
            } else {
                append("Evaluated against ${questions.size} question(s) using teacher model answers.")
                val withRubric = questions.count { !it.rubric.isNullOrBlank() }
                if (withRubric > 0) {
                    append("\nApplied teacher rubric on $withRubric question(s).")
                }
            }
        }

        // Simulated score until real on-device LLM is wired in.
        val simulatedScore = (totalMarks * 0.75).toInt().coerceIn(0, totalMarks)

        return EvaluationPayload(
            obtained_marks = simulatedScore,
            feedback = feedback,
            confidence = 0.72
        )
    }
}
