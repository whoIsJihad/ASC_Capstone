package com.capstone.studentside.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.capstone.studentside.di.AppContainer
import com.capstone.studentside.ui.assignments.AssignmentDetailScreen
import com.capstone.studentside.ui.assignments.AssignmentDetailViewModel
import com.capstone.studentside.ui.assignments.AssignmentListViewModel
import com.capstone.studentside.ui.assignments.HomeScreen
import com.capstone.studentside.ui.auth.AuthViewModel
import com.capstone.studentside.ui.auth.LoginScreen
import com.capstone.studentside.ui.auth.RegisterScreen
import com.capstone.studentside.ui.scan.ResultScreen
import com.capstone.studentside.ui.scan.ScanScreen
import com.capstone.studentside.ui.scan.ScanViewModel
import com.capstone.studentside.ui.submissions.SubmissionHistoryScreen
import com.capstone.studentside.ui.submissions.SubmissionHistoryViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(container.authRepository)
    )

    NavHost(
        navController = navController,
        startDestination = Routes.Login
    ) {
        composable(Routes.Login) {
            LoginScreen(
                viewModel = authViewModel,
                onAuthenticated = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Routes.Register) }
            )
        }

        composable(Routes.Register) {
            RegisterScreen(
                viewModel = authViewModel,
                onAuthenticated = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onNavigateLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.Home) {
            val assignmentListViewModel: AssignmentListViewModel = viewModel(
                factory = AssignmentListViewModel.Factory(
                    container.authRepository,
                    container.assignmentRepository
                )
            )
            val submissionHistoryViewModel: SubmissionHistoryViewModel = viewModel(
                factory = SubmissionHistoryViewModel.Factory(
                    container.authRepository,
                    container.submissionRepository
                )
            )

            HomeScreen(
                assignmentListViewModel = assignmentListViewModel,
                submissionHistoryContent = {
                    SubmissionHistoryScreen(submissionHistoryViewModel)
                },
                onOpenAssignment = { id ->
                    navController.navigate(Routes.assignmentDetail(id))
                },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Home) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.AssignmentDetail,
            arguments = listOf(navArgument("assignmentId") { type = NavType.IntType })
        ) { entry ->
            val assignmentId = entry.arguments?.getInt("assignmentId") ?: return@composable
            val detailViewModel: AssignmentDetailViewModel = viewModel(
                factory = AssignmentDetailViewModel.Factory(
                    container.authRepository,
                    container.assignmentRepository,
                    assignmentId
                )
            )

            AssignmentDetailScreen(
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() },
                onScan = { id -> navController.navigate(Routes.scan(id)) }
            )
        }

        composable(
            route = Routes.Scan,
            arguments = listOf(navArgument("assignmentId") { type = NavType.IntType })
        ) { entry ->
            val assignmentId = entry.arguments?.getInt("assignmentId") ?: return@composable
            val scanViewModel: ScanViewModel = viewModel(
                factory = ScanViewModel.Factory(
                    container.authRepository,
                    container.assignmentRepository,
                    container.submissionRepository,
                    assignmentId
                )
            )

            ScanScreen(
                viewModel = scanViewModel,
                onBack = { navController.popBackStack() },
                onSubmitted = { score, feedback ->
                    navController.navigate(Routes.result(assignmentId, score, feedback)) {
                        popUpTo(Routes.Home)
                    }
                }
            )
        }

        composable(
            route = Routes.Result,
            arguments = listOf(
                navArgument("assignmentId") { type = NavType.IntType },
                navArgument("score") { type = NavType.IntType },
                navArgument("feedback") { type = NavType.StringType }
            )
        ) { entry ->
            val score = entry.arguments?.getInt("score") ?: 0
            val feedbackEncoded = entry.arguments?.getString("feedback").orEmpty()
            val feedback = URLDecoder.decode(feedbackEncoded, StandardCharsets.UTF_8.name())

            ResultScreen(
                score = score,
                feedback = feedback,
                onDone = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                }
            )
        }
    }
}
