package com.nane.post4

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Database(entities = [Data_Kewarganegaraan::class], version = 1, exportSchema = false)
abstract class DatabaseKewarganegaraan : RoomDatabase() {

    // DAO (akses ke query-query database)
    abstract fun dataKewarganegaraanDAO(): DataKewarnegaraanDAO

    companion object {
        @Volatile
        private var INSTANCE: DatabaseKewarganegaraan? = null

        // Executor untuk menjalankan query di background thread
        private const val NUMBER_OF_THREADS = 4
        val databaseWriteExecutor: ExecutorService = Executors.newFixedThreadPool(NUMBER_OF_THREADS)

        // Singleton: memastikan hanya ada satu instance database
        fun getDatabase(context: Context): DatabaseKewarganegaraan {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseKewarganegaraan::class.java,
                    "db_kewarganegaraan"
                )
                    .fallbackToDestructiveMigration() // reset DB jika versi berubah
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}