package com.example.timecapsule.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

const val MILLIS_IN_DAY = 86_400_000L

/** Сегодняшний день как epochDay. */
fun today(): Long = LocalDate.now().toEpochDay()

fun formatDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(formatter)
