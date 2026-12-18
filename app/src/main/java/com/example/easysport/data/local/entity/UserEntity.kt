package com.example.easysport.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val dateOfBirth: String = "",
    val passwordHash: String = "",
    val locked: Boolean = false
)
