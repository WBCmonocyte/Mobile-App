package com.example.easysport.ui.booking

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.easysport.data.model.RecurringComboOption
import com.example.easysport.data.model.RecurringConflictItem
import com.example.easysport.data.model.RecurringPackagePreview
import com.example.easysport.data.model.RecurringSessionPreviewItem

@Preview(name = "Combo · 2 buổi vào ví", showBackground = true, widthDp = 360)
@Composable
private fun ComboWithCredits() = ComboExample(setOf(1, 5))

@Preview(name = "Combo · cần đổi lịch", showBackground = true, widthDp = 320)
@Composable
private fun ComboBlocked() = ComboExample(setOf(2, 4, 6))

@Composable
private fun ComboExample(busy: Set<Int>) {
    val option = RecurringComboOption.WEEKLY_8
    val time = "19:00 - 20:30"
    val dates = listOf("05/01", "12/01", "19/01", "26/01", "02/02", "09/02", "16/02", "23/02")
    val sessions = dates.mapIndexed { i, date ->
        RecurringSessionPreviewItem(i + 1, "$date/2027", "Thứ Ba", time, "Sân 5A",
            option.computeDiscountedUnitPrice(250_000), i + 1 !in busy)
    }
    val preview = RecurringPackagePreview(
        courtId = "demo", courtName = "EasySport", fieldId = "5A", fieldDetail = "Sân 5A",
        packageType = option.packageType, packageTitle = "Combo 8 buổi", startDate = sessions.first().sessionDate,
        weekdayLabel = "Thứ Ba", timeRange = time, slots = listOf(time), totalSessions = sessions.size,
        unitPrice = sessions.first().unitPrice, totalPrice = option.computeDiscountedTotal(250_000),
        allAvailable = busy.isEmpty(), sessions = sessions,
        conflictingSessions = sessions.filterNot { it.available }.map {
            RecurringConflictItem(time, "BOOKED", dateLabel = it.sessionDate, sessionIndex = it.sessionIndex)
        },
        discountPercent = option.discountPercent, discountAmount = option.computeDiscountAmount(250_000),
        originalUnitPrice = 250_000, originalTotalPrice = 2_000_000
    )
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        RecurringComboSelector(option, {})
        RecurringPackagePreviewPanel(preview, false, null, option)
    }
}
