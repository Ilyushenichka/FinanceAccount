package com.yourname.financeaccount.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,
    val amount: Double,
    val categoryId: Int,
    val comment: String,
    val type: String,      // "income" или "expense"
    val date: Long
)
