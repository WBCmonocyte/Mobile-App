package com.example.easysport

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.easysport.data.local.AppDatabase
import com.example.easysport.data.local.entity.CourtEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CourtDaoTest {
    @Test
    fun refreshReplacesCachedCourtWithSameId() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.courtDao()
            val court = CourtEntity("a", "Sân A", "Hà Nội", 4.5, 3, 1.0, 100_000, 1)
            val updated = court.copy(pricePerHour = 120_000, district = "Cầu Giấy")
            dao.insertCourts(listOf(court))
            dao.insertCourts(listOf(updated))
            assertEquals(listOf(updated), dao.getAllCourtsSync())
        } finally {
            db.close()
        }
    }
}
