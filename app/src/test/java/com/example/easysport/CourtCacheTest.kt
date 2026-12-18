package com.example.easysport

import com.example.easysport.data.local.entity.CourtEntity
import com.example.easysport.data.local.entity.toDomainModel
import com.example.easysport.data.local.entity.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CourtCacheTest {
    @Test
    fun cachedCourtRetainsLocationAndSearchFiltersAfterRoundTrip() {
        val court = CourtEntity(
            id = "court-1",
            name = "Sân Cầu Giấy",
            address = "Hà Nội",
            rating = 4.5,
            reviewCount = 12,
            distanceKm = 1.2,
            pricePerHour = 150_000,
            imageRes = 1,
            latitude = 21.03,
            longitude = 105.79,
            sportType = "Cầu lông",
            indoor = true,
            city = "Hà Nội",
            district = "Cầu Giấy",
        )

        assertEquals(court, court.toDomainModel().toEntity())
        val withoutLocation = court.copy(latitude = null, longitude = null, district = null)
        assertEquals(withoutLocation, withoutLocation.toDomainModel().toEntity())
    }
}
