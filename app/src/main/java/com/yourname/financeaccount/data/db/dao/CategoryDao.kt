package com.yourname.financeaccount.data.db.dao

import androidx.room.*
import com.yourname.financeaccount.data.db.entities.CategoryEntity

@Dao
interface CategoryDao {

    @Insert
    suspend fun insertCategory(category: CategoryEntity)

    @Query("SELECT * FROM categories WHERE type = :type")
    suspend fun getCategoriesByType(type: String): List<CategoryEntity>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT name FROM categories WHERE id = :id LIMIT 1")
    suspend fun getCategoryNameById(id: Int): String?

    @Insert
    suspend fun insertAll(categories: List<CategoryEntity>)
}
