package com.example.sleeptracker

import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry

@Composable
fun SleepChart(sleepList: List<SleepEntity>) {
    val entries = sleepList.take(7).mapIndexed { index, sleep ->
        val durationMinutes = (sleep.endTime - sleep.startTime) / 1000f / 60f
        BarEntry(index.toFloat(), durationMinutes)
    }

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                setFitBars(true)
            }
        },
        update = { chart ->
            val dataSet = BarDataSet(entries, "Sleep Minutes").apply {
                color = Color.rgb(233, 30, 99)
            }
            chart.data = BarData(dataSet)
            chart.invalidate()
        }
    )
}