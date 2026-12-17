package com.example.plantcare.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.plantcare.data.local.dao.PlantDao
import com.example.plantcare.data.local.dao.SpeciesDao
import com.example.plantcare.data.local.entity.PlantEntity
import com.example.plantcare.data.local.entity.SpeciesCacheEntity
import com.example.plantcare.data.local.entity.SpeciesLookupEntity

/**
 * Lokalna baza danych aplikacji.
 * version – zwiększamy przy każdej zmianie struktury tabel (wymaga migracji).
 */
@Database(
    entities = [
        PlantEntity::class,
        SpeciesCacheEntity::class,
        SpeciesLookupEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PlantCareDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao
    abstract fun speciesDao(): SpeciesDao

    companion object {
        private const val DATABASE_NAME = "plantcare.db"

        fun create(context: Context): PlantCareDatabase =
            Room.databaseBuilder(context, PlantCareDatabase::class.java, DATABASE_NAME)
                .build()
    }
}