package com.example.easysport

import com.example.easysport.ui.map.MapViewModel
import com.example.easysport.ui.common.MarkerSportKind
import com.example.easysport.ui.common.resolveMarkerSportKind
import com.example.easysport.util.toggleSportFilter
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class MapViewModelTest {

    @Test
    fun tappingSameSportClearsOnlySportFilter() {
        val vm = MapViewModel(initialSport = "Bóng đá", dispatcher = Dispatchers.Unconfined)
        vm.onSearchQueryChanged("Hà Nội")
        vm.onCourtSelected("court_1")
        vm.onSportSelected("Bóng đá")

        assertEquals("Tất cả", vm.uiState.value.selectedSport)
        assertEquals("Hà Nội", vm.uiState.value.searchQuery)
        assertNull(vm.uiState.value.userInitiatedCourtId)
    }

    @Test
    fun sportsCanBeSelectedClearedAndSelectedAgain() {
        val vm = MapViewModel(dispatcher = Dispatchers.Unconfined)
        for (sport in listOf("Bóng đá", "Cầu lông", "Pickleball", "Tennis")) {
            repeat(2) {
                vm.onSportSelected(sport)
                assertEquals(sport, vm.uiState.value.selectedSport)
                vm.onSportSelected(sport)
                assertEquals("Tất cả", vm.uiState.value.selectedSport)
            }
        }
    }

    @Test
    fun searchFilterUsesNullForAllSports() {
        assertEquals("Cầu lông", toggleSportFilter(null, "Cầu lông"))
        assertNull(toggleSportFilter("cầu lông", "Cầu lông"))
        assertEquals("Pickleball", toggleSportFilter("Cầu lông", "Pickleball"))
    }

    @Test
    fun initialState_hasDefaultSportAndEmptyQuery() {
        val vm = MapViewModel(initialSport = "Bóng đá", dispatcher = Dispatchers.Unconfined)
        assertEquals("Bóng đá", vm.uiState.value.selectedSport)
        assertEquals("", vm.uiState.value.searchQuery)
        assertNull(vm.uiState.value.userInitiatedCourtId)
    }

    @Test
    fun onCourtSelected_setsSelectedAndUserInitiatedCourtId() {
        val vm = MapViewModel(initialSport = "Bóng đá", dispatcher = Dispatchers.Unconfined)
        vm.onCourtSelected("test_court_1")

        assertEquals("test_court_1", vm.uiState.value.userInitiatedCourtId)
    }

    @Test
    fun onSportSelected_resetsSelectionAndUserInitiated() {
        val vm = MapViewModel(initialSport = "Bóng đá", dispatcher = Dispatchers.Unconfined)
        vm.onCourtSelected("court_1")
        vm.onSportSelected("Cầu lông")

        assertEquals("Cầu lông", vm.uiState.value.selectedSport)
        assertNull(vm.uiState.value.userInitiatedCourtId)
    }

    @Test
    fun resolveMarkerSportKind_mapsFootballBadmintonAndPickleball() {
        assertEquals(MarkerSportKind.FOOTBALL, resolveMarkerSportKind("Bóng đá"))
        assertEquals(MarkerSportKind.BADMINTON, resolveMarkerSportKind("Cầu lông"))
        assertEquals(MarkerSportKind.PICKLEBALL, resolveMarkerSportKind("Pickleball"))
        assertEquals(MarkerSportKind.OTHER_BALL, resolveMarkerSportKind("Tennis"))
    }
}

