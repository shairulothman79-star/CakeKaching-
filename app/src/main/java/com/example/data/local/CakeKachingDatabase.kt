package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        TransactionEntity::class,
        SavingsGoalEntity::class,
        TaxReliefEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CakeKachingDatabase : RoomDatabase() {
    abstract fun cakeKachingDao(): CakeKachingDao

    companion object {
        @Volatile
        private var INSTANCE: CakeKachingDatabase? = null

        fun getInstance(context: Context): CakeKachingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CakeKachingDatabase::class.java,
                    "cakekaching_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
