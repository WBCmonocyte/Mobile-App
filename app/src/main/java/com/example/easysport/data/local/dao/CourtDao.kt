package com.example.easysport.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.easysport.data.local.entity.CourtEntity

@Dao
interface CourtDao {
    @Query("SELECT * FROM courts")
    suspend fun getAllCourtsSync(): List<CourtEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourts(courts: List<CourtEntity>)
}
