package com.capstone.studentside.ui.submissions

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.capstone.studentside.ui.components.ErrorBanner
import com.capstone.studentside.ui.components.LoadingOverlay

@Composable
fun SubmissionHistoryScreen(viewModel: SubmissionHistoryViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        state.error?.let {
            ErrorBanner(it)
            TextButton(onClick = viewModel::refresh, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("Retry")
            }
        }

        if (state.recentSubmissions.isEmpty() && !state.isLoading && state.error == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("No submissions yet.")
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Last 10 results", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Saved submissions: ${state.totalSubmissions}")
                state.latestScore?.let { Text("Latest score: $it") }
                state.averageScore?.let { average ->
                    Text("Average score (last 10): ${"%.1f".format(average)}")
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.recentSubmissions, key = { it.id }) { submission ->
                    val grade = submission.grades?.firstOrNull()
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = submission.assignment?.title ?: "Assignment #${submission.assignment_id}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Status: ${submission.status}")
                            grade?.let {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Score: ${it.obtained_marks}")
                                it.feedback?.let { feedback ->
                                    Text(text = feedback, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Submitted: ${submission.submitted_at}",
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
