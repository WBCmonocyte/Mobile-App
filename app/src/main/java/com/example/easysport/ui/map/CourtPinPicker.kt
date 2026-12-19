package com.example.easysport.ui.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.tr
import com.example.easysport.util.CourtDistanceUtils
import org.osmdroid.views.MapView

internal data class CourtPin(
    val id: String,
    val name: String,
    val sport: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
)

// Độ rộng trên mặt đất của nửa ghim, tính theo mức thu phóng hiện tại.
internal fun MapView.pinRadiusKm(): Double =
    18.0 * resources.displayMetrics.density / projection.metersToPixels(1000f)

internal fun overlappingPinIds(pins: List<CourtPin>, tappedId: String, radiusKm: Double): List<String> {
    val tapped = pins.firstOrNull { it.id == tappedId } ?: return emptyList()
    return pins.mapNotNull { pin ->
        val distance = CourtDistanceUtils.calculateHaversineKm(
            tapped.latitude, tapped.longitude, pin.latitude, pin.longitude,
        )
        if (distance <= radiusKm) pin.id to distance else null
    }.sortedWith(compareBy({ it.first != tappedId }, { it.second }, { it.first })).map { it.first }
}

@Composable
internal fun rememberCourtPinPicker(
    pins: List<CourtPin>,
    onSelect: (String) -> Unit,
): (String, Double) -> Unit {
    val currentPins by rememberUpdatedState(pins)
    val select by rememberUpdatedState(onSelect)
    var choices by remember { mutableStateOf(emptyList<String>()) }
    if (choices.isNotEmpty()) {
        val byId = pins.associateBy { it.id }
        val available = choices.mapNotNull { byId[it] }
        AlertDialog(
            onDismissRequest = { choices = emptyList() },
            title = { Text(tr("Chọn sân tại đây", "Choose a court here")) },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    if (available.isEmpty()) item {
                        Text(tr("Các sân này không còn trong kết quả.", "These courts are no longer in the results."))
                    }
                    items(available, key = { it.id }) { pin ->
                        Column(
                            Modifier.fillMaxWidth().clickable {
                                choices = emptyList()
                                select(pin.id)
                            }.padding(vertical = 12.dp)
                        ) {
                            Text(pin.sport, color = EsColors.Primary, fontWeight = FontWeight.Bold)
                            Text(pin.name, fontWeight = FontWeight.SemiBold)
                            Text(pin.address, fontSize = 12.sp)
                        }
                        HorizontalDivider(color = EsColors.Border)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { choices = emptyList() }) { Text(tr("Đóng", "Close")) }
            },
        )
    }
    return remember {
        { id, radiusKm ->
            val matches = overlappingPinIds(currentPins, id, radiusKm)
            if (matches.size == 1) select(matches.single()) else choices = matches
        }
    }
}
