package com.example.sleeptracker.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTime(time: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(time))
}