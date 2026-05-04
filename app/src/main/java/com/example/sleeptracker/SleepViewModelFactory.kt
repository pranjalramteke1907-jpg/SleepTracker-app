package com.example.sleeptracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SleepViewModelFactory(
    private val dao: SleepDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SleepViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SleepViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}