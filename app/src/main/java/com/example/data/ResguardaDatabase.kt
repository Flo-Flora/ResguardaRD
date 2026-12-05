package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FamilyRoleEntity::class,
        KitItemEntity::class,
        MapMarkerEntity::class,
        MeetingPointsEntity::class,
        FamilyContactEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ResguardaDatabase : RoomDatabase() {
    abstract fun resguardaDao(): ResguardaDao

    companion object {
        @Volatile
        private var INSTANCE: ResguardaDatabase? = null

        fun getInstance(context: Context): ResguardaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ResguardaDatabase::class.java,
                    "resguarda_rd_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
