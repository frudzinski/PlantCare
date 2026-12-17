package com.example.plantcare.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Konwertery typów dla Room.
 * SQLite zna tylko liczby, tekst i dane binarne – LocalDate trzeba zamienić na liczbę.
 */
class Converters {

    /** LocalDate → liczba dni od 1970-01-01 (np. 2026-11-19 → 20411). */
    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    /** Liczba dni → LocalDate. */
    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)
}