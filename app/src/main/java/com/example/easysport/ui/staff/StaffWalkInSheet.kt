package com.example.easysport.ui.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Court
import com.example.easysport.data.model.StaffBookingItem
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.vnd
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private data class WalkInSlotOption(
    val startMin: Int,
    val endMin: Int,
    val label: String,
    val band: String, // MORNING | AFTERNOON | EVENING
    val price: Int,
    val isPast: Boolean,
)

private fun formatMinutesHHmm(totalMinutes: Int): String {
    val h = (totalMinutes / 60).coerceIn(0, 23)
    val m = (totalMinutes % 60).coerceIn(0, 59)
    return String.format("%02d:%02d", h, m)
}

private fun calculateSlotPrice(court: Court?, startMin: Int, durationMinutes: Int): Int {
    val baseHourly = court?.pricePerHour?.takeIf { it > 0 } ?: 300000
    val startHour = startMin / 60
    val multiplier = when {
        startHour < 12 -> 0.85
        startHour < 17 -> 0.95
        else -> 1.0
    }
    val raw = (baseHourly * multiplier * (durationMinutes / 60.0)).roundToInt()
    // Làm tròn về bội số 1.000đ cho đẹp
    return ((raw + 500) / 1000) * 1000
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProWalkInBottomSheet(
    courts: List<Court>,
    assignedCourt: Court?,
    initialCourt: Court?,
    initialField: String?,
    bookings: List<StaffBookingItem>,
    onDismiss: () -> Unit,
    onConfirm: (
        courtId: String,
        fieldDetail: String,
        slot: String,
        name: String,
        phone: String,
        price: Int,
        deposit: Int,
        remaining: Int,
        paymentMethod: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCourt by remember(initialCourt, assignedCourt, courts) {
        mutableStateOf(initialCourt ?: assignedCourt ?: courts.firstOrNull())
    }
    var showBranchSelector by remember(initialCourt, assignedCourt) {
        mutableStateOf(assignedCourt == null || (initialCourt != null && initialCourt.id != assignedCourt.id))
    }
    var selectedField by remember(selectedCourt, initialField) {
        mutableStateOf(
            initialField?.takeIf { f -> selectedCourt?.fields?.any { it.label == f } == true }
                ?: selectedCourt?.fields?.firstOrNull()?.label
                ?: "Sân 5 người"
        )
    }

    var durationMinutes by remember { mutableIntStateOf(90) } // 60 | 90 | 120
    val now = remember { LocalTime.now() }
    val defaultBand = remember(now) {
        when {
            now.hour < 12 -> "MORNING"
            now.hour < 17 -> "AFTERNOON"
            else -> "EVENING"
        }
    }
    var selectedBand by remember { mutableStateOf(defaultBand) }

    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
    val nowMinutes = remember(now) { now.hour * 60 + now.minute }

    // Tạo toàn bộ các khung giờ trong ngày (06:00 -> 22:00) theo thời lượng đã chọn
    val allDaySlots = remember(selectedCourt, durationMinutes, nowMinutes) {
        val list = mutableListOf<WalkInSlotOption>()
        var s = 6 * 60
        while (s + durationMinutes <= 23 * 60) {
            val e = s + durationMinutes
            val startHour = s / 60
            val band = when {
                startHour < 12 -> "MORNING"
                startHour < 17 -> "AFTERNOON"
                else -> "EVENING"
            }
            val label = "${formatMinutesHHmm(s)} - ${formatMinutesHHmm(e)}"
            val price = calculateSlotPrice(selectedCourt, s, durationMinutes)
            // Cho phép đặt khung giờ đang diễn ra nếu mới qua tối đa 30 phút
            val isPast = (s + 30) < nowMinutes
            list.add(WalkInSlotOption(s, e, label, band, price, isPast))
            s += 60 // Bước 1 giờ cho lưới gọn, dễ chọn
        }
        list
    }

    val slotConflicts = remember(allDaySlots, selectedCourt, selectedField, bookings, todayStr) {
        val cid = selectedCourt?.id ?: ""
        allDaySlots.associate { opt ->
            opt.label to bookings.firstOrNull { b ->
                b.courtId == cid &&
                    b.status.uppercase() in listOf("PAID", "DEPOSIT_PAID", "CHECKED_IN", "PENDING") &&
                    (Regex("(\\d{2}/\\d{2}/\\d{4})").find(b.dateLabel)?.groupValues?.get(1) == todayStr) &&
                    walkInFieldsOverlap(selectedField, b.fieldDetail) &&
                    walkInTimesOverlap(opt.label, b.timeRange)
            }
        }
    }

    val bandSlots = remember(allDaySlots, selectedBand) {
        allDaySlots.filter { it.band == selectedBand }
    }
    val availableInBand = remember(bandSlots, slotConflicts) {
        bandSlots.filter { !it.isPast && slotConflicts[it.label] == null }
    }
    val allAvailableSlots = remember(allDaySlots, slotConflicts) {
        allDaySlots.filter { !it.isPast && slotConflicts[it.label] == null }
    }

    var selectedSlotLabel by remember { mutableStateOf("") }
    LaunchedEffect(availableInBand, allAvailableSlots, selectedField, durationMinutes) {
        val stillValid = allDaySlots.any { it.label == selectedSlotLabel && !it.isPast && slotConflicts[it.label] == null }
        if (!stillValid) {
            selectedSlotLabel = availableInBand.firstOrNull()?.label
                ?: allAvailableSlots.firstOrNull()?.label
                ?: ""
        }
    }

    val selectedSlotObj = remember(allDaySlots, selectedSlotLabel) {
        allDaySlots.firstOrNull { it.label == selectedSlotLabel }
    }

    // Gợi ý khách quen từ danh sách đơn gần đây
    val recentCustomers = remember(bookings) {
        bookings
            .filter { it.customerName.isNotBlank() && !it.customerName.equals("Khách vãng lai", true) }
            .distinctBy { it.customerPhone.ifBlank { it.customerName } }
            .take(5)
    }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var paymentOption by remember { mutableStateOf("Tiền mặt") } // Tiền mặt | VietQR | Trả sau
    var depositPercent by remember { mutableIntStateOf(100) } // 100 | 50 | 30

    val price = selectedSlotObj?.price ?: calculateSlotPrice(selectedCourt, now.hour.coerceIn(6, 21) * 60, durationMinutes)
    val deposit = when {
        paymentOption == "Trả sau" -> 0
        depositPercent == 100 -> price
        else -> (((price * depositPercent / 100.0) + 500) / 1000).toInt() * 1000
    }
    val remaining = (price - deposit).coerceAtLeast(0)
    val apiPaymentMethod = when (paymentOption) {
        "VietQR" -> "VietQR"
        "Trả sau" -> "PAY_LATER"
        else -> "CASH_ON_SITE"
    }
    val canSubmit = selectedSlotObj != null && !selectedSlotObj.isPast && slotConflicts[selectedSlotObj.label] == null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Đặt sân tại quầy",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = ProColors.Ink,
                    )
                    Text(
                        "Hôm nay, $todayStr · ${selectedCourt?.name ?: "Chưa chọn sân"}",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    onClick = {
                        name = "Khách vãng lai"
                        phone = "0900000000"
                    },
                    color = ProColors.AmberBg,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        "⚡ Khách lẻ",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Amber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = ProColors.Muted)
                }
            }
            HorizontalDivider(color = ProColors.Border)

            // SCROLLABLE FORM BODY
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // SECTION 1: CHI NHÁNH & SÂN CON
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("1. Chọn sân thi đấu", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                            if (!showBranchSelector && courts.size > 1) {
                                Text(
                                    "Đổi chi nhánh",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProColors.Primary,
                                    modifier = Modifier.clickable { showBranchSelector = true },
                                )
                            }
                        }

                        if (showBranchSelector) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(courts) { c ->
                                    val sel = selectedCourt?.id == c.id
                                    FilterChip(
                                        selected = sel,
                                        onClick = {
                                            selectedCourt = c
                                            selectedField = c.fields.firstOrNull()?.label ?: "Sân 5 người"
                                        },
                                        label = { Text(c.name, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ProColors.Primary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                        }

                        val fields = selectedCourt?.fields ?: emptyList()
                        if (fields.isNotEmpty()) {
                            val cid = selectedCourt?.id ?: ""
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(fields) { f ->
                                    val sel = selectedField == f.label
                                    val livePlaying = bookings.any { b ->
                                        b.courtId == cid &&
                                            b.status == "CHECKED_IN" &&
                                            walkInFieldsOverlap(f.label, b.fieldDetail)
                                    }
                                    val todayBookedCount = bookings.count { b ->
                                        b.courtId == cid &&
                                            b.status.uppercase() in listOf("PAID", "DEPOSIT_PAID", "CHECKED_IN", "PENDING") &&
                                            (Regex("(\\d{2}/\\d{2}/\\d{4})").find(b.dateLabel)?.groupValues?.get(1) == todayStr) &&
                                            walkInFieldsOverlap(f.label, b.fieldDetail)
                                    }
                                    Surface(
                                        onClick = { selectedField = f.label },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (sel) ProColors.Primary else ProColors.Surface,
                                        border = BorderStroke(1.dp, if (sel) ProColors.Primary else ProColors.Border),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                f.label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (sel) Color.White else ProColors.Ink,
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(
                                                    Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                sel -> Color(0xFF6EE7B7)
                                                                livePlaying -> ProColors.Amber
                                                                else -> ProColors.Emerald
                                                            }
                                                        )
                                                )
                                                Text(
                                                    text = when {
                                                        livePlaying -> "Đang đá"
                                                        todayBookedCount > 0 -> "$todayBookedCount lịch hôm nay"
                                                        else -> "Đang trống"
                                                    },
                                                    fontSize = 10.5.sp,
                                                    color = if (sel) Color.White.copy(alpha = 0.85f) else ProColors.SubInk,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION 2: THỜI LƯỢNG & LƯỚI KHUNG GIỜ
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("2. Thời lượng & Khung giờ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                            Text(
                                "${allAvailableSlots.size} khung trống",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (allAvailableSlots.isEmpty()) ProColors.Rose else ProColors.Emerald,
                            )
                        }

                        // Chọn thời lượng: 60p / 90p / 120p
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60 to "60 phút", 90 to "90 phút", 120 to "120 phút").forEach { (mins, label) ->
                                val active = durationMinutes == mins
                                Surface(
                                    onClick = { durationMinutes = mins },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                                    border = BorderStroke(1.2.dp, if (active) ProColors.Primary else ProColors.Border),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) ProColors.Primary else ProColors.SubInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        // Chọn buổi: Sáng / Chiều / Tối
                        Surface(
                            color = ProColors.Surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                listOf(
                                    "MORNING" to "Sáng (06-12h)",
                                    "AFTERNOON" to "Chiều (12-17h)",
                                    "EVENING" to "Tối (17-23h)",
                                ).forEach { (code, label) ->
                                    val active = selectedBand == code
                                    Surface(
                                        onClick = { selectedBand = code },
                                        color = if (active) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp),
                                        shadowElevation = if (active) 1.dp else 0.dp,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) ProColors.Primary else ProColors.SubInk,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Lưới 2 cột các khung giờ trong buổi
                        if (bandSlots.isEmpty()) {
                            Text("Không có khung giờ phù hợp trong buổi này.", fontSize = 12.sp, color = ProColors.Muted)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                bandSlots.chunked(2).forEach { rowSlots ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowSlots.forEach { slot ->
                                            val conflict = slotConflicts[slot.label]
                                            val isBooked = conflict != null
                                            val isDisabled = slot.isPast || isBooked
                                            val isSelected = !isDisabled && selectedSlotLabel == slot.label

                                            val bg = when {
                                                isSelected -> ProColors.Primary
                                                isBooked -> Color(0xFFFEF2F2)
                                                slot.isPast -> Color(0xFFF1F5F9)
                                                else -> Color.White
                                            }
                                            val border = when {
                                                isSelected -> ProColors.Primary
                                                isBooked -> ProColors.Rose.copy(alpha = 0.4f)
                                                else -> ProColors.Border
                                            }

                                            Surface(
                                                onClick = { if (!isDisabled) selectedSlotLabel = slot.label },
                                                enabled = !isDisabled,
                                                shape = RoundedCornerShape(12.dp),
                                                color = bg,
                                                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, border),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                ) {
                                                    Text(
                                                        text = slot.label,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when {
                                                            isSelected -> Color.White
                                                            isBooked -> ProColors.Rose
                                                            slot.isPast -> ProColors.Muted
                                                            else -> ProColors.Ink
                                                        },
                                                        maxLines = 1,
                                                    )
                                                    Text(
                                                        text = when {
                                                            isBooked -> "Đã đặt · ${conflict?.customerName?.take(12).orEmpty()}"
                                                            slot.isPast -> "Đã qua giờ"
                                                            else -> "${slot.price.vnd()} đ"
                                                        },
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                        color = when {
                                                            isSelected -> Color(0xFF93C5FD)
                                                            isBooked -> ProColors.Rose
                                                            slot.isPast -> ProColors.Muted
                                                            else -> ProColors.Emerald
                                                        },
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                        if (rowSlots.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION 3: THÔNG TIN KHÁCH HÀNG
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Thông tin khách nhận sân", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        if (recentCustomers.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(recentCustomers) { rc ->
                                    AssistChip(
                                        onClick = {
                                            name = rc.customerName
                                            phone = rc.customerPhone
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = ProColors.Primary)
                                        },
                                        label = { Text(rc.customerName, fontSize = 11.5.sp, maxLines = 1) },
                                    )
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Tên khách / Đội") },
                                placeholder = { Text("Anh Tuấn...") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Số điện thoại") },
                                placeholder = { Text("0912...") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // SECTION 4: THANH TOÁN & TẠM TÍNH
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("4. Thanh toán & Thu tiền", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("Tiền mặt", Icons.Rounded.Payments, "Thu tại quầy"),
                                Triple("VietQR", Icons.Rounded.QrCode2, "Quét chuyển khoản"),
                                Triple("Trả sau", Icons.Rounded.Schedule, "Thu khi trả sân"),
                            ).forEach { (opt, ic, sub) ->
                                val active = paymentOption == opt
                                Surface(
                                    onClick = { paymentOption = opt },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ProColors.Primary else ProColors.Border),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(ic, contentDescription = null, tint = if (active) ProColors.Primary else ProColors.SubInk, modifier = Modifier.size(18.dp))
                                        Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) ProColors.Primary else ProColors.Ink, maxLines = 1)
                                        Text(sub, fontSize = 9.5.sp, color = ProColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (paymentOption != "Trả sau") {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(100 to "Thu đủ 100%", 50 to "Cọc 50%", 30 to "Cọc 30%").forEach { (pct, label) ->
                                    val active = depositPercent == pct
                                    FilterChip(
                                        selected = active,
                                        onClick = { depositPercent = pct },
                                        label = {
                                            Text(
                                                label,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ProColors.Emerald,
                                            selectedLabelColor = Color.White,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // Bill Summary Box
                        Surface(
                            color = ProColors.Surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Giá thuê sân ($durationMinutes phút)", fontSize = 12.sp, color = ProColors.SubInk)
                                    Text("${price.vnd()} đ", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Ink)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Thu ngay ($paymentOption)", fontSize = 12.sp, color = ProColors.SubInk)
                                    Text("${deposit.vnd()} đ", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = ProColors.Emerald)
                                }
                                if (remaining > 0) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Còn lại thu khi trả sân", fontSize = 12.sp, color = ProColors.SubInk)
                                        Text("${remaining.vnd()} đ", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Amber)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // STICKY FOOTER CTA
            HorizontalDivider(color = ProColors.Border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Button(
                    enabled = canSubmit,
                    onClick = {
                        val slot = selectedSlotObj ?: return@Button
                        onConfirm(
                            selectedCourt?.id ?: "court_thanh_phat",
                            selectedField,
                            slot.label,
                            name.trim().ifBlank { "Khách vãng lai" },
                            phone.trim().ifBlank { "0900000000" },
                            price,
                            deposit,
                            remaining,
                            apiPaymentMethod,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text(
                        text = when {
                            !canSubmit -> "Vui lòng chọn khung giờ trống"
                            paymentOption == "VietQR" && deposit > 0 -> "Hiện mã VietQR (${deposit.vnd()} đ)"
                            paymentOption == "Trả sau" -> "Giao sân · Thu sau ${price.vnd()} đ"
                            remaining > 0 -> "Thu cọc ${deposit.vnd()} đ & Giữ sân"
                            else -> "Thu Tiền mặt ${price.vnd()} đ & Giao sân"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

private fun walkInFieldsOverlap(fieldA: String, fieldB: String): Boolean {
    val a = fieldA.trim().lowercase()
    val b = fieldB.trim().lowercase()
    if (a.isEmpty() || b.isEmpty()) return true
    if (a == b) return true
    return a.contains(b) || b.contains(a)
}

private fun walkInTimesOverlap(rangeA: String, rangeB: String): Boolean {
    val regex = Regex("(\\d{1,2}):(\\d{2})")
    val mA = regex.findAll(rangeA).toList()
    val mB = regex.findAll(rangeB).toList()
    if (mA.size < 2 || mB.size < 2) return false
    val sA = mA[0].groupValues[1].toInt() * 60 + mA[0].groupValues[2].toInt()
    val eA = mA[1].groupValues[1].toInt() * 60 + mA[1].groupValues[2].toInt()
    val sB = mB[0].groupValues[1].toInt() * 60 + mB[0].groupValues[2].toInt()
    val eB = mB[1].groupValues[1].toInt() * 60 + mB[1].groupValues[2].toInt()
    return sA < eB && sB < eA
}
