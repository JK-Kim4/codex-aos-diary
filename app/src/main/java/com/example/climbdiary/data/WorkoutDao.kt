package com.example.climbdiary.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: WorkoutEntryEntity): Long

    @Query("SELECT * FROM workout_entries ORDER BY dateEpochDay DESC, createdAtEpochMillis DESC")
    fun getAllEntries(): Flow<List<WorkoutEntryEntity>>

    @Query("SELECT * FROM workout_entries WHERE dateEpochDay = :dateEpochDay ORDER BY createdAtEpochMillis DESC")
    fun getEntriesForDate(dateEpochDay: Long): Flow<List<WorkoutEntryEntity>>

    @Query("SELECT DISTINCT dateEpochDay FROM workout_entries")
    fun getDatesWithEntries(): Flow<List<Long>>

    @Query("SELECT * FROM workout_entries WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): WorkoutEntryEntity?
}
