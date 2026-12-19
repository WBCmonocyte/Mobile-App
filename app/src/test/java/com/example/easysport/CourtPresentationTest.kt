package com.example.easysport

import com.example.easysport.data.model.courtPhoto
import com.example.easysport.data.repository.SampleData
import com.example.easysport.ui.map.CourtPin
import com.example.easysport.ui.map.MapViewModel
import com.example.easysport.ui.map.overlappingPinIds
import com.example.easysport.util.CourtDistanceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class CourtPresentationTest {
    private val a = SampleData.courts.first().copy(id = "a", latitude = 21.0, longitude = 105.8)
    private val b = a.copy(id = "b", sportType = "Pickleball")

    @Test
    fun sameVenueDifferentSportSurvivesReloadAndReordering() {
        val source = MutableStateFlow(listOf(a, b))
        val vm = MapViewModel(dispatcher = Dispatchers.Unconfined, courtSource = source)
        vm.onCourtSelected(b.id)
        source.value = listOf(b, a)
        assertEquals(b, vm.uiState.value.selectedCourtWithDistance?.court)
        source.value = emptyList()
        source.value = listOf(a, b.copy(latitude = 21.02))
        assertEquals(b.id, vm.uiState.value.selectedCourtId)
        assertEquals(21.02, vm.uiState.value.selectedCourtWithDistance?.court?.latitude)
        vm.onCourtSelected(a.id)
        assertEquals(a.id, vm.uiState.value.userInitiatedCourtId)
    }

    @Test
    fun lateLocationRetainsTappedCourtOutsideRadiusButStillHonorsSportAndQuery() {
        val far = b.copy(latitude = 21.1)
        fun results(sport: String = "Tất cả", query: String = "") =
            CourtDistanceUtils.filterAndSortCourts(
                listOf(a, far), 21.0, 105.8, sport, query,
                applyRadiusFilter = true, retainCourtId = far.id,
            ).map { it.court.id }
        assertEquals(listOf(a.id, far.id), results())
        assertEquals(listOf(a.id), results(a.sportType))
        assertTrue(results(query = "absent").isEmpty())
    }

    @Test
    fun overlappingPinsAreOrderedByTapThenDistanceIndependentOfInputOrder() {
        val pin = CourtPin(a.id, a.name, a.sportType, a.address, 21.0, 105.8)
        val pins = listOf(pin, pin.copy(id = b.id, sport = b.sportType),
            pin.copy(id = "near", latitude = 21.0001), pin.copy(id = "far", latitude = 21.1))
        assertEquals(listOf("b", "a", "near"), overlappingPinIds(pins.reversed(), "b", 0.02))
        assertEquals(listOf("a", "b"), overlappingPinIds(pins, "a", 0.001))
        assertEquals(listOf("far"), overlappingPinIds(pins, "far", 0.02))
        assertTrue(overlappingPinIds(pins, "removed", 0.02).isEmpty())
    }

    @Test
    fun photosAreStableAndSeparatedBySportAndIndoorSetting() {
        val ids = (0..50).map { "court_$it" }
        val photos = listOf("Cầu lông", "Bóng đá", "Pickleball").flatMap { sport ->
            ids.map { courtPhoto(it, sport, false)!! }.distinct()
        }
        assertEquals(9, photos.map { it.cover }.distinct().size)
        assertEquals(9, photos.map { it.thumbnail }.distinct().size)
        assertEquals(courtPhoto("a", "Cầu lông", true), courtPhoto("a", "BADMINTON", true))
        assertTrue(ids.all { courtPhoto(it, "Pickleball", true)?.cover != R.drawable.court_pickleball_1 })
        assertNull(courtPhoto("unknown", "Tennis", false))
    }
}
