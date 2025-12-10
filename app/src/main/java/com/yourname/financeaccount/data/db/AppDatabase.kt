package com.yourname.financeaccount.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.yourname.financeaccount.data.db.dao.CategoryDao
import com.yourname.financeaccount.data.db.dao.TransactionDao
import com.yourname.financeaccount.data.db.dao.UserDao
import com.yourname.financeaccount.data.db.entities.CategoryEntity
import com.yourname.financeaccount.data.db.entities.TransactionEntity
import com.yourname.financeaccount.data.db.entities.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_db"
                ).build()

                INSTANCE = instance

                // ⚡ Предзаполняем категории в фоне
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateIfNeeded(instance)
                }

                instance
            }
        }

        /** Проверяем, есть ли категории, и если таблица пустая — заполняем */
        private suspend fun prepopulateIfNeeded(db: AppDatabase) {
            val dao = db.categoryDao()
            val existing = dao.getAllCategories()

            if (existing.isNotEmpty()) return

            val categories = listOf(
                // EXPENSES
                CategoryEntity(0, "Продукты", "expense"),
                CategoryEntity(0, "Кафе и рестораны", "expense"),
                CategoryEntity(0, "Транспорт", "expense"),
                CategoryEntity(0, "Одежда и обувь", "expense"),
                CategoryEntity(0, "Развлечения", "expense"),
                CategoryEntity(0, "Подписки и сервисы", "expense"),
                CategoryEntity(0, "Медицина", "expense"),
                CategoryEntity(0, "Переводы", "expense"),
                CategoryEntity(0, "Коммунальные услуги", "expense"),
                CategoryEntity(0, "Животные", "expense"),
                CategoryEntity(0, "Образование", "expense"),
                CategoryEntity(0, "Другое", "expense"),

                // INCOME
                CategoryEntity(0, "Зарплата", "income"),
                CategoryEntity(0, "Бонусы", "income"),
                CategoryEntity(0, "Переводы", "income"),
                CategoryEntity(0, "Пассивный доход", "income"),
                CategoryEntity(0, "Другое", "income"),
            )

            dao.insertAll(categories)
        }
    }
}
