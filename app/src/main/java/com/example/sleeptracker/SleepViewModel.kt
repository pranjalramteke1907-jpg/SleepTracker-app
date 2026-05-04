package com.example.sleeptracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SleepViewModel(private val dao: SleepDao) : ViewModel() {

    val sleepList = dao.getAllSleep()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ✅ TOTAL SESSIONS
    val totalSessions = sleepList
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ✅ TOTAL SLEEP
    val totalSleepMinutes = sleepList
        .map { list ->
            list.sumOf {
                ((it.endTime - it.startTime) / 1000 / 60).toInt()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // ✅ AVERAGE SLEEP
    val averageSleepMinutes = sleepList
        .map { list ->
            if (list.isEmpty()) 0
            else list.sumOf {
                ((it.endTime - it.startTime) / 1000 / 60).toInt()
            } / list.size
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun deleteSleep(sleep: SleepEntity) {
        viewModelScope.launch {
            dao.deleteSleep(sleep)
        }
    }
}