package com.example.climbdiary.data

import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val workoutDao: WorkoutDao) {
    fun entriesForDate(dateEpochDay: Long): Flow<List<WorkoutEntryEntity>> =
        workoutDao.getEntriesForDate(dateEpochDay)

    fun allEntries(): Flow<List<WorkoutEntryEntity>> = workoutDao.getAllEntries()

    fun datesWithEntries(): Flow<List<Long>> = workoutDao.getDatesWithEntries()

    suspend fun insertEntry(entry: WorkoutEntryEntity): Long = workoutDao.insertEntry(entry)

    suspend fun getEntryById(id: Long): WorkoutEntryEntity? = workoutDao.getEntryById(id)
}
