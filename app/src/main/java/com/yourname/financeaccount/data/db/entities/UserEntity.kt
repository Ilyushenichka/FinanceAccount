package com.yourname.financeaccount.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблица пользователей (локальные профили)
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val fullName: String,
    val birthDate: Long,
    val pinCode: String,     // 4-значный PIN
    val profilePhoto: String? = null
)
