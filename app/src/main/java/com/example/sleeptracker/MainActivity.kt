package com.example.sleeptracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sleeptracker.ui.theme.SleepTrackerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SleepDatabase.getDatabase(this)

        setContent {
            SleepTrackerTheme {

                var startTime by remember { mutableStateOf(0L) }
                var durationText by remember { mutableStateOf("Sleep Duration: ") }
                val scope = rememberCoroutineScope()
                val sleepGoalMinutes = 8 * 60

                val sleepViewModel: SleepViewModel = viewModel(
                    factory = SleepViewModelFactory(db.sleepDao())
                )

                val sleepList by sleepViewModel.sleepList.collectAsState()
                val totalSessions by sleepViewModel.totalSessions.collectAsState()
                val totalSleepMinutes by sleepViewModel.totalSleepMinutes.collectAsState()
                val averageSleepMinutes by sleepViewModel.averageSleepMinutes.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = "🌙 Sleep Tracker",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Sleep Goal 🎯",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Daily Goal: 8 hours")
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Statistics 📊",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Total Sessions: $totalSessions")
                                Text("Total Sleep: $totalSleepMinutes minutes")
                                Text("Average Sleep: $averageSleepMinutes minutes")
                            }
                        }

                        Button(
                            onClick = {
                                startTime = System.currentTimeMillis()
                                durationText = "Sleep started 😴"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Text("Start Sleep")
                        }

                        Button(
                            onClick = {
                                if (startTime == 0L) {
                                    durationText = "Press Start first!"
                                    return@Button
                                }

                                val endTime = System.currentTimeMillis()
                                val duration = (endTime - startTime) / 1000 / 60

                                durationText =
                                    if (duration >= sleepGoalMinutes) {
                                        "Sleep Duration: $duration minutes ✅ Goal achieved"
                                    } else {
                                        "Sleep Duration: $duration minutes ❌ Goal missed"
                                    }

                                val sleep = SleepEntity(
                                    startTime = startTime,
                                    endTime = endTime
                                )

                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        db.sleepDao().insert(sleep)
                                    }
                                }

                                startTime = 0L
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Text("Stop Sleep")
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Text(
                                text = durationText,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Sleep Graph 📈",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                SleepChart(sleepList)
                            }
                        }

                        Text(
                            text = "Sleep History 💖",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        SleepHistoryScreen(viewModel = sleepViewModel)
                    }
                }
            }

        }
    }
}