package com.capstone.studentside.ui.assignments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.capstone.studentside.ui.components.ErrorBanner
import com.capstone.studentside.ui.components.LoadingOverlay
import com.capstone.studentside.ui.submissions.SubmissionHistoryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    assignmentListViewModel: AssignmentListViewModel,
    submissionHistoryContent: @Composable () -> Unit,
    onOpenAssignment: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val assignmentState by assignmentListViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StudentSide") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Worksheets") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My submissions") }
                )
            }

            when (selectedTab) {
                0 -> AssignmentListScreen(
                    state = assignmentState,
                    onRefresh = assignmentListViewModel::refresh,
                    onOpenAssignment = onOpenAssignment
                )
                1 -> submissionHistoryContent()
            }
        }
    }
}

@Composable
fun AssignmentListScreen(
    state: AssignmentListUiState,
    onRefresh: () -> Unit,
    onOpenAssignment: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        state.error?.let {
            ErrorBanner(it)
            TextButton(onClick = onRefresh, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Retry")
            }
        }

        if (state.assignments.isEmpty() && !state.isLoading && state.error == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("No worksheets yet.")
                Text("Ask your teacher to publish an assignment.")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "For local testing, seed demo worksheets on the server and then refresh this screen."
                )
                TextButton(onClick = onRefresh) {
                    Text("Refresh")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.assignments, key = { it.id }) { assignment ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAssignment(assignment.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = assignment.title, style = MaterialTheme.typography.titleMedium)
                            assignment.description?.let {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = it, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "${assignment.total_marks} marks")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap to open and scan your solved worksheet",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    LoadingOverlay(state.isLoading)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailScreen(
    viewModel: AssignmentDetailViewModel,
    onBack: () -> Unit,
    onScan: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val assignment = state.assignment

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(assignment?.title ?: "Worksheet") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            state.error?.let { ErrorBanner(it) }
            assignment?.description?.let {
                Text(text = it)
                Spacer(modifier = Modifier.height(12.dp))
            }
            Text(text = "Total marks: ${assignment?.total_marks ?: "-"}")
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Questions", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            assignment?.questions.orEmpty().forEachIndexed { index, question ->
                Text(text = "${index + 1}. ${question.question_text} (${question.marks} marks)")
                question.rubric?.let { rubric ->
                    Text(
                        text = "Rubric: $rubric",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            androidx.compose.material3.Button(
                onClick = { assignment?.let { onScan(it.id) } },
                modifier = Modifier.fillMaxWidth(),
                enabled = assignment != null
            ) {
                Text("Scan & upload worksheet")
            }
        }
    }

    LoadingOverlay(state.isLoading)
}
