package com.capstone.studentside.ui.navigation

object Routes {
    const val Login = "login"
    const val Register = "register"
    const val Home = "home"
    const val AssignmentDetail = "assignment/{assignmentId}"
    const val Scan = "scan/{assignmentId}"
    const val Result = "result/{assignmentId}/{score}/{feedback}"

    fun assignmentDetail(assignmentId: Int) = "assignment/$assignmentId"
    fun scan(assignmentId: Int) = "scan/$assignmentId"

    fun result(assignmentId: Int, score: Int, feedback: String): String {
        val encoded = java.net.URLEncoder.encode(feedback, Charsets.UTF_8.name())
        return "result/$assignmentId/$score/$encoded"
    }
}
