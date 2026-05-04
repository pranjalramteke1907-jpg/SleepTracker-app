package com.example.sleeptracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptracker.utils.formatTime

@Composable
fun SleepHistoryScreen(viewModel: SleepViewModel) {
    val sleepList by viewModel.sleepList.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sleepList) { sleep ->

            val durationMin = (sleep.endTime - sleep.startTime) / (1000 * 60)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "😴 Sleep Session",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        IconButton(onClick = {
                            viewModel.deleteSleep(sleep)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("🌙 Start: ${formatTime(sleep.startTime)}")
                    Text("🌅 End: ${formatTime(sleep.endTime)}")

                    Spacer(modifier = Modifier.height(10.dp))

                    AssistChip(
                        onClick = {},
                        label = {
                            Text("Duration: ${durationMin} min")
                        }
                    )
                }
            }
        }
    }
}