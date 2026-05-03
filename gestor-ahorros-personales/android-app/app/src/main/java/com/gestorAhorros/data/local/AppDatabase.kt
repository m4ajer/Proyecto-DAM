package com.gestorAhorros.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gestorAhorros.data.model.Category
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.data.model.User

/**
 * Base de datos Room de la aplicación.
 *
 * Contiene las tablas:
 *  - users: usuarios registrados (autenticación local)
 *  - categories: categorías predefinidas de movimientos
 *  - movements: movimientos económicos del usuario
 *
 * Cuando se modifique el esquema se debe incrementar la versión
 * y añadir una Migration correspondiente.
 */
@Database(
    entities = [User::class, Category::class, Movement::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun movementDao(): MovementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Devuelve la instancia Singleton de la base de datos.
         * Thread-safe gracias a synchronized.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gestor_ahorros_db"
                )
                    .fallbackToDestructiveMigration()  // solo en desarrollo
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
