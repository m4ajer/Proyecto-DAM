package com.gestorAhorros.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gestorAhorros.data.model.Category
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.data.model.User
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.util.PasswordUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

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

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gestor_ahorros_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedTestData(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedTestData(db: AppDatabase) {
            db.categoryDao().insertAll(CategoryRepository.categoriasPredefinidas)

            val salt = PasswordUtil.generateSalt()
            val hash = PasswordUtil.hashPassword("test123", salt)
            val userId = db.userDao().insert(
                User(
                    nombre = "Usuario",
                    apellidos = "Demo",
                    email = "test@test.com",
                    passwordHash = hash,
                    salt = salt,
                    colorAvatar = "#2196F3"
                )
            ).toInt()

            val hoy = LocalDate.now()

            // 22 movimientos en los ÚLTIMOS 30 DÍAS (visibles con el filtro por defecto)
            val recientes = listOf(
                Movement(userId=userId, categoryId=1,  descripcion="Nómina mayo",           importe=1800.00, tipo="INGRESO", fecha=hoy.minusDays(2).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Mercadona",              importe=67.40,   tipo="GASTO",   fecha=hoy.minusDays(3).toString()),
                Movement(userId=userId, categoryId=15, descripcion="Restaurante La Pasta",   importe=24.50,   tipo="GASTO",   fecha=hoy.minusDays(4).toString()),
                Movement(userId=userId, categoryId=8,  descripcion="Gasolina",               importe=55.00,   tipo="GASTO",   fecha=hoy.minusDays(5).toString()),
                Movement(userId=userId, categoryId=16, descripcion="Netflix",                importe=15.99,   tipo="GASTO",   fecha=hoy.minusDays(7).toString()),
                Movement(userId=userId, categoryId=2,  descripcion="Proyecto freelance",     importe=350.00,  tipo="INGRESO", fecha=hoy.minusDays(8).toString()),
                Movement(userId=userId, categoryId=12, descripcion="Cine",                   importe=12.00,   tipo="GASTO",   fecha=hoy.minusDays(10).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Lidl compra semanal",    importe=43.20,   tipo="GASTO",   fecha=hoy.minusDays(11).toString()),
                Movement(userId=userId, categoryId=9,  descripcion="Alquiler",               importe=650.00,  tipo="GASTO",   fecha=hoy.minusDays(13).toString()),
                Movement(userId=userId, categoryId=10, descripcion="Farmacia",               importe=18.75,   tipo="GASTO",   fecha=hoy.minusDays(14).toString()),
                Movement(userId=userId, categoryId=4,  descripcion="Regalo cumpleaños",      importe=100.00,  tipo="INGRESO", fecha=hoy.minusDays(15).toString()),
                Movement(userId=userId, categoryId=14, descripcion="Auriculares JBL",        importe=79.99,   tipo="GASTO",   fecha=hoy.minusDays(16).toString()),
                Movement(userId=userId, categoryId=8,  descripcion="Abono transporte",       importe=55.00,   tipo="GASTO",   fecha=hoy.minusDays(18).toString()),
                Movement(userId=userId, categoryId=11, descripcion="Libro programación",     importe=34.90,   tipo="GASTO",   fecha=hoy.minusDays(19).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Mercadona semana 3",     importe=58.30,   tipo="GASTO",   fecha=hoy.minusDays(21).toString()),
                Movement(userId=userId, categoryId=16, descripcion="Spotify",                importe=9.99,    tipo="GASTO",   fecha=hoy.minusDays(22).toString()),
                Movement(userId=userId, categoryId=15, descripcion="Cena con amigos",        importe=32.00,   tipo="GASTO",   fecha=hoy.minusDays(23).toString()),
                Movement(userId=userId, categoryId=13, descripcion="Camisetas verano",       importe=45.00,   tipo="GASTO",   fecha=hoy.minusDays(25).toString()),
                Movement(userId=userId, categoryId=3,  descripcion="Dividendos acciones",    importe=87.50,   tipo="INGRESO", fecha=hoy.minusDays(26).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Frutería del mercado",   importe=22.40,   tipo="GASTO",   fecha=hoy.minusDays(28).toString()),
                Movement(userId=userId, categoryId=17, descripcion="Peluquería",             importe=25.00,   tipo="GASTO",   fecha=hoy.minusDays(29).toString()),
                Movement(userId=userId, categoryId=12, descripcion="Videojuego Steam",       importe=19.99,   tipo="GASTO",   fecha=hoy.minusDays(30).toString())
            )

            // 15 movimientos de MÁS DE 30 DÍAS (ocultos por defecto, útiles para probar fecha personalizada)
            val antiguos = listOf(
                Movement(userId=userId, categoryId=1,  descripcion="Nómina abril",           importe=1800.00, tipo="INGRESO", fecha=hoy.minusDays(32).toString()),
                Movement(userId=userId, categoryId=9,  descripcion="Alquiler abril",         importe=650.00,  tipo="GASTO",   fecha=hoy.minusDays(33).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Compra semanal abril",   importe=61.80,   tipo="GASTO",   fecha=hoy.minusDays(35).toString()),
                Movement(userId=userId, categoryId=2,  descripcion="Consultoría abril",      importe=500.00,  tipo="INGRESO", fecha=hoy.minusDays(38).toString()),
                Movement(userId=userId, categoryId=8,  descripcion="Gasolina viaje",         importe=70.00,   tipo="GASTO",   fecha=hoy.minusDays(40).toString()),
                Movement(userId=userId, categoryId=15, descripcion="Cena aniversario",       importe=85.00,   tipo="GASTO",   fecha=hoy.minusDays(44).toString()),
                Movement(userId=userId, categoryId=5,  descripcion="Venta ordenador viejo",  importe=220.00,  tipo="INGRESO", fecha=hoy.minusDays(47).toString()),
                Movement(userId=userId, categoryId=10, descripcion="Dentista",               importe=120.00,  tipo="GASTO",   fecha=hoy.minusDays(50).toString()),
                Movement(userId=userId, categoryId=1,  descripcion="Nómina marzo",           importe=1800.00, tipo="INGRESO", fecha=hoy.minusDays(62).toString()),
                Movement(userId=userId, categoryId=9,  descripcion="Alquiler marzo",         importe=650.00,  tipo="GASTO",   fecha=hoy.minusDays(63).toString()),
                Movement(userId=userId, categoryId=14, descripcion="Monitor nuevo",          importe=299.00,  tipo="GASTO",   fecha=hoy.minusDays(68).toString()),
                Movement(userId=userId, categoryId=3,  descripcion="Dividendos Q1",          importe=145.00,  tipo="INGRESO", fecha=hoy.minusDays(72).toString()),
                Movement(userId=userId, categoryId=11, descripcion="Curso online Udemy",     importe=49.99,   tipo="GASTO",   fecha=hoy.minusDays(75).toString()),
                Movement(userId=userId, categoryId=12, descripcion="Concierto",              importe=65.00,   tipo="GASTO",   fecha=hoy.minusDays(80).toString()),
                Movement(userId=userId, categoryId=7,  descripcion="Compra mes anterior",    importe=55.20,   tipo="GASTO",   fecha=hoy.minusDays(85).toString())
            )

            db.movementDao().insertAll(recientes + antiguos)
        }
    }
}
