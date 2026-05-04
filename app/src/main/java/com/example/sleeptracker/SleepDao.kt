package com.example.sleeptracker

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {

    @Insert
    suspend fun insert(sleep: SleepEntity)

    @Query("SELECT * FROM sleep_table ORDER BY startTime DESC")
    fun getAllSleep(): Flow<List<SleepEntity>>
    @Query("SELECT * FROM sleep_table")
    fun getAllSleepRaw(): Flow<List<SleepEntity>>

    @Delete
    suspend fun deleteSleep(sleep: SleepEntity)
}