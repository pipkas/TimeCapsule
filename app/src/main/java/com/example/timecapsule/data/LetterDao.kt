package com.example.timecapsule.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LetterDao {

    @Insert
    suspend fun insert(letter: Letter)

    @Query("SELECT * FROM letters WHERE isOpened = 0 ORDER BY openDate ASC, id ASC")
    fun observeClosed(): Flow<List<Letter>>

    @Query("SELECT * FROM letters WHERE isOpened = 1 ORDER BY openedAt DESC, id DESC")
    fun observeOpened(): Flow<List<Letter>>

    @Query("SELECT * FROM letters WHERE id = :id")
    suspend fun getById(id: Long): Letter?

    @Query("UPDATE letters SET isOpened = 1, openedAt = :openedAt WHERE id = :id")
    suspend fun markOpened(id: Long, openedAt: Long)
}
