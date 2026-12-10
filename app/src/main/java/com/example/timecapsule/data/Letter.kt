package com.example.timecapsule.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Письмо-капсула. Все даты хранятся как epochDay (количество дней с 01.01.1970). */
@Entity(tableName = "letters")
data class Letter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val text: String,
    val createdAt: Long,
    val openDate: Long,
    val isOpened: Boolean = false,
    val openedAt: Long? = null
)
