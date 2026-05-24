package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.dao.*
import com.example.myapplication.data.entity.*

@Database(
    entities = [
        User::class,
        BarberProfile::class,
        Service::class,
        Appointment::class,
        Review::class
    ],
    version = 8, // Subi para 8 para forçar a atualização de todas as tabelas
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // ESTAS LINHAS SÃO OBRIGATÓRIAS PARA O LOGIN FUNCIONAR:
    abstract fun userDao(): UserDao
    abstract fun barberDao(): BarberDao
    abstract fun serviceDao(): ServiceDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "barber_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}