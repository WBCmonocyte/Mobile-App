package com.example.easysport.ui.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Court
import com.example.easysport.data.model.OwnerWeekSchedule
import com.example.easysport.data.model.StaffMemberOption
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProStatusDotPill
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
internal fun OwnerBranchOptionSelectorBar(
    options: List<Triple<String, String, String>>,
    selectedId: String?,
    allowAll: Boolean = true,
    allLabel: String = "Tất cả chi nhánh",
    subtitleWhenAll: String = "Chạm để tìm & lọc theo chi nhánh",
    actionLabel: String = "Đổi sân",
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    val selected = remember(options, selectedId) {
        options.firstOrNull { it.first == selectedId }
    }

    Surface(
        onClick = { showPicker = true },
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProColors.Border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ProColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = selected?.second ?: if (allowAll) "$allLabel (${options.size})" else "Chọn chi nhánh",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = selected?.third?.ifBlank { "Đang chọn chi nhánh này" } ?: subtitleWhenAll,
                    fontSize = 11.5.sp,
                    color = ProColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(color = ProColors.PrimarySoft, shape = RoundedCornerShape(999.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (showPicker) {
        SearchableOptionBranchPickerSheet(
            options = options,
            selectedId = selectedId,
            allowAll = allowAll,
            allLabel = allLabel,
            onSelect = { id ->
                showPicker = false
                onSelect(id)
            },
            onDismiss = { showPicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchableOptionBranchPickerSheet(
    options: List<Triple<String, String, String>>,
    selectedId: String?,
    allowAll: Boolean,
    allLabel: String,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(options, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) options else options.filter {
            it.second.lowercase().contains(q) || it.third.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Chọn chi nhánh / cụm sân", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = ProColors.Ink)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Tìm tên sân hoặc khu vực...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProColors.Muted) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Xóa", tint = ProColors.Muted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                if (allowAll && query.isBlank()) {
                    item {
                        val active = selectedId == null
                        Surface(
                            onClick = { onSelect(null) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                            border = BorderStroke(1.dp, if (active) ProColors.Primary else ProColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("$allLabel (${options.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (active) ProColors.Primary else ProColors.Ink)
                                if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                items(filtered, key = { it.first }) { (id, name, subtitle) ->
                    val active = selectedId == id
                    Surface(
                        onClick = { onSelect(id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) ProColors.PrimarySoft else Color.White,
                        border = BorderStroke(1.dp, if (active) ProColors.Primary else ProColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (active) ProColors.Primary else ProColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (subtitle.isNotBlank()) {
                                    Text(subtitle, fontSize = 11.5.sp, color = ProColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OwnerBranchSelectorBar(
    courts: List<Court>,
    selectedBranchId: String?,
    allowAll: Boolean = true,
    onSelectBranch: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    val selectedCourt = remember(courts, selectedBranchId) {
        courts.firstOrNull { it.id == selectedBranchId }
    }

    Surface(
        onClick = { showPicker = true },
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProColors.Border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ProColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = selectedCourt?.name ?: "Tất cả chi nhánh (${courts.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = selectedCourt?.address?.ifBlank { "Đang lọc theo chi nhánh này" }
                        ?: "Chạm để lọc nhanh theo chi nhánh",
                    fontSize = 11.5.sp,
                    color = ProColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(color = ProColors.PrimarySoft, shape = RoundedCornerShape(999.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text("Đổi sân", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (showPicker) {
        SearchableBranchPickerSheet(
            courts = courts,
            selectedBranchId = selectedBranchId,
            allowAll = allowAll,
            onSelect = { id ->
                showPicker = false
                onSelectBranch(id)
            },
            onDismiss = { showPicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchableBranchPickerSheet(
    courts: List<Court>,
    selectedBranchId: String?,
    allowAll: Boolean,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(courts, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) courts else courts.filter {
            it.name.lowercase().contains(q) || it.address.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Chọn chi nhánh / cụm sân", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = ProColors.Ink)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Tìm tên sân hoặc địa chỉ...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProColors.Muted) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Xóa", tint = ProColors.Muted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                if (allowAll && query.isBlank()) {
                    item {
                        val active = selectedBranchId == null
                        Surface(
                            onClick = { onSelect(null) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                            border = BorderStroke(1.dp, if (active) ProColors.Primary else ProColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Tất cả chi nhánh (${courts.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (active) ProColors.Primary else ProColors.Ink)
                                if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                items(filtered, key = { it.id }) { c ->
                    val active = selectedBranchId == c.id
                    Surface(
                        onClick = { onSelect(c.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) ProColors.PrimarySoft else Color.White,
                        border = BorderStroke(1.dp, if (active) ProColors.Primary else ProColors.Border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(c.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (active) ProColors.Primary else ProColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (c.address.isNotBlank()) {
                                    Text(c.address, fontSize = 11.5.sp, color = ProColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OwnerWeekMatrixCard(
    schedule: OwnerWeekSchedule,
    onCellClick: (date: String, slotLabel: String) -> Unit,
) {
    val slotCols = listOf(
        Triple("MORNING", "Sáng", "Ca Sáng (06:00 - 12:00)"),
        Triple("AFTERNOON", "Chiều", "Ca Chiều (12:00 - 17:00)"),
        Triple("EVENING", "Tối", "Ca Tối (17:00 - 23:00)"),
    )
    ProCard {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Ngày", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, modifier = Modifier.width(64.dp))
                slotCols.forEach { (_, shortLabel, _) ->
                    Text(
                        shortLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.SubInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(color = ProColors.Border)
            schedule.days.forEach { day ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(Modifier.width(58.dp)) {
                        Text(
                            day.weekday,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (day.isPast) ProColors.Muted else ProColors.Ink,
                        )
                        Text(day.date.take(5), fontSize = 10.5.sp, color = ProColors.Muted)
                    }
                    slotCols.forEach { (code, _, fallbackLabel) ->
                        val slot = day.slots.firstOrNull { it.code.equals(code, true) }
                        val assigned = slot?.shifts?.size ?: 0
                        val minReq = slot?.minStaff ?: 1
                        val full = assigned >= minReq
                        val firstStaff = slot?.shifts?.firstOrNull()?.staffName?.split(" ")?.lastOrNull().orEmpty()
                        val cellBg = when {
                            day.isPast -> ProColors.Surface
                            full -> ProColors.EmeraldBg
                            assigned > 0 -> ProColors.AmberBg
                            else -> Color(0xFFFEF2F2)
                        }
                        val cellFg = when {
                            day.isPast -> ProColors.Muted
                            full -> ProColors.Emerald
                            assigned > 0 -> ProColors.Amber
                            else -> ProColors.Rose
                        }
                        Surface(
                            onClick = {
                                if (!day.isPast) onCellClick(day.date, slot?.label ?: fallbackLabel)
                            },
                            enabled = !day.isPast,
                            shape = RoundedCornerShape(9.dp),
                            color = cellBg,
                            border = BorderStroke(1.dp, cellFg.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = if (full) "✓ $assigned/$minReq" else "$assigned/$minReq",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cellFg,
                                    maxLines = 1,
                                )
                                if (firstStaff.isNotBlank()) {
                                    Text(
                                        text = if (assigned > 1) "$firstStaff +${assigned - 1}" else firstStaff,
                                        fontSize = 9.5.sp,
                                        color = ProColors.SubInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else if (!day.isPast) {
                                    Text("+ Xếp", fontSize = 9.5.sp, color = cellFg, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProAssignShiftBottomSheet(
    staffList: List<StaffMemberOption>,
    courts: List<Court>,
    schedule: OwnerWeekSchedule?,
    initialDate: String?,
    initialSlot: String?,
    initialCourtId: String? = null,
    onDismiss: () -> Unit,
    onConfirmBatch: (
        staffId: String,
        dates: List<String>,
        slot: String,
        duty: String,
        notes: String,
        courtId: String,
        courtName: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val today = remember { LocalDate.now() }
    val todayStr = remember(today) { today.format(dateFmt) }
    val nowTime = remember { LocalTime.now() }

    val weekSelectableDays = remember(schedule) {
        val fromSchedule = schedule?.days?.filter { !it.isPast }?.map { it.date to it.weekday }.orEmpty()
        fromSchedule.ifEmpty {
            (0L..6L).map { off ->
                val d = today.plusDays(off)
                val dow = when (d.dayOfWeek.value) {
                    1 -> "T2"; 2 -> "T3"; 3 -> "T4"; 4 -> "T5"; 5 -> "T6"; 6 -> "T7"; else -> "CN"
                }
                d.format(dateFmt) to dow
            }
        }
    }

    val defaultDate = remember(initialDate, weekSelectableDays) {
        initialDate?.takeIf { d -> !runCatching { LocalDate.parse(d, dateFmt).isBefore(today) }.getOrDefault(false) }
            ?: weekSelectableDays.firstOrNull()?.first
            ?: todayStr
    }
    var selectedDates by remember(defaultDate) { mutableStateOf(setOf(defaultDate)) }
    var showExtraDatePicker by remember { mutableStateOf(false) }

    val slotDefs = listOf(
        Triple("MORNING", "Ca Sáng", "Ca Sáng (06:00 - 12:00)" to LocalTime.of(12, 0)),
        Triple("AFTERNOON", "Ca Chiều", "Ca Chiều (12:00 - 17:00)" to LocalTime.of(17, 0)),
        Triple("EVENING", "Ca Tối", "Ca Tối (17:00 - 23:00)" to LocalTime.of(23, 0)),
    )
    var selectedSlot by remember(initialSlot) {
        val initial = initialSlot?.takeIf { s -> slotDefs.any { it.third.first == s } }
            ?: slotDefs.firstOrNull { (_, _, pair) ->
                !(selectedDates.size == 1 && selectedDates.first() == todayStr && !nowTime.isBefore(pair.second))
            }?.third?.first
            ?: slotDefs.last().third.first
        mutableStateOf(initial)
    }

    var selectedCourtId by remember(courts, initialCourtId) {
        mutableStateOf(
            initialCourtId?.takeIf { id -> courts.any { it.id == id } }
                ?: courts.firstOrNull { it.id == "court_thanh_phat" }?.id
                ?: courts.firstOrNull()?.id
                ?: "court_thanh_phat"
        )
    }
    val selectedCourt = remember(courts, selectedCourtId) {
        courts.firstOrNull { it.id == selectedCourtId } ?: courts.firstOrNull()
    }

    val hoursMap = remember(schedule) {
        schedule?.staffStats?.associate { it.staffId to it.hours } ?: emptyMap()
    }
    val primaryDate = selectedDates.firstOrNull() ?: todayStr
    val assignedInPrimarySlot = remember(schedule, primaryDate, selectedSlot) {
        schedule?.days
            ?.firstOrNull { it.date == primaryDate }
            ?.slots
            ?.firstOrNull { it.label == selectedSlot }
            ?.shifts
            ?.map { it.staffId }
            ?.toSet()
            ?: emptySet()
    }

    var selectedStaffId by remember(staffList) {
        mutableStateOf(
            staffList.firstOrNull { it.id !in assignedInPrimarySlot }?.id
                ?: staffList.firstOrNull()?.id
                ?: ""
        )
    }
    var duty by remember { mutableStateOf("Lễ tân & Thu ngân") }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Phân ca làm việc", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = ProColors.Ink)
                    Text("Chọn 1 hoặc nhiều ngày trong tuần để xếp nhanh", fontSize = 12.sp, color = ProColors.SubInk)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = ProColors.Muted)
                }
            }
            HorizontalDivider(color = ProColors.Border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. Chi nhánh (Searchable)
                if (courts.isNotEmpty()) {
                    OwnerBranchSelectorBar(
                        courts = courts,
                        selectedBranchId = selectedCourtId,
                        allowAll = false,
                        onSelectBranch = { id -> if (id != null) selectedCourtId = id },
                    )
                }

                // 2. Chọn ngày (Multi-select pills trong tuần + lịch mở rộng)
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
                            Text("1. Ngày trực (${selectedDates.size} ngày)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                            Text(
                                "+ Chọn ngày khác",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProColors.Primary,
                                modifier = Modifier.clickable { showExtraDatePicker = true },
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(weekSelectableDays) { (dStr, dow) ->
                                val active = dStr in selectedDates
                                Surface(
                                    onClick = {
                                        selectedDates = if (active && selectedDates.size > 1) {
                                            selectedDates - dStr
                                        } else {
                                            selectedDates + dStr
                                        }
                                    },
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (active) ProColors.Primary else ProColors.Surface,
                                    border = BorderStroke(1.dp, if (active) ProColors.Primary else ProColors.Border),
                                ) {
                                    Column(
                                        modifier = Modifier.width(54.dp).padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(dow, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (active) Color.White else ProColors.Ink)
                                        Text(dStr.take(5), fontSize = 10.5.sp, color = if (active) Color.White.copy(alpha = 0.85f) else ProColors.Muted)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Khung ca trực (3 cột trực quan)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Khung ca trực", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            slotDefs.forEach { (code, shortTitle, pair) ->
                                val (fullLabel, endTime) = pair
                                val onlyToday = selectedDates.size == 1 && selectedDates.first() == todayStr
                                val endedToday = onlyToday && !nowTime.isBefore(endTime)
                                val active = selectedSlot == fullLabel
                                val timeSub = when (code) {
                                    "MORNING" -> "06:00 - 12:00"
                                    "AFTERNOON" -> "12:00 - 17:00"
                                    else -> "17:00 - 23:00"
                                }
                                Surface(
                                    onClick = { if (!endedToday) selectedSlot = fullLabel },
                                    enabled = !endedToday,
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        endedToday -> Color(0xFFF1F5F9)
                                        active -> ProColors.Primary
                                        else -> ProColors.Surface
                                    },
                                    border = BorderStroke(1.dp, if (active && !endedToday) ProColors.Primary else ProColors.Border),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            shortTitle,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                endedToday -> ProColors.Muted
                                                active -> Color.White
                                                else -> ProColors.Ink
                                            },
                                        )
                                        Text(
                                            if (endedToday) "Đã hết giờ" else timeSub,
                                            fontSize = 10.sp,
                                            color = when {
                                                endedToday -> ProColors.Rose
                                                active -> Color(0xFF93C5FD)
                                                else -> ProColors.SubInk
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Chọn nhân viên (Thẻ trực quan kèm giờ công tuần)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. Chọn nhân viên (${staffList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        if (staffList.isEmpty()) {
                            Text("Chưa có tài khoản nhân viên.", fontSize = 12.5.sp, color = ProColors.Muted)
                        } else {
                            staffList.forEach { st ->
                                val active = selectedStaffId == st.id
                                val already = st.id in assignedInPrimarySlot
                                val h = hoursMap[st.id] ?: 0.0
                                val hStr = if (h % 1.0 == 0.0) "${h.toInt()}h" else String.format("%.1fh", h)
                                val nearLimit = h >= 42.0
                                Surface(
                                    onClick = { selectedStaffId = st.id },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ProColors.Primary else ProColors.Border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(if (active) ProColors.Primary else Color.White),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                st.name.split(" ").lastOrNull()?.take(1)?.uppercase() ?: "N",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = if (active) Color.White else ProColors.Primary,
                                            )
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(st.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ProColors.Ink)
                                            Text(
                                                "Tuần này: $hStr / 48h",
                                                fontSize = 11.5.sp,
                                                color = if (nearLimit) ProColors.Rose else ProColors.SubInk,
                                            )
                                        }
                                        ProStatusDotPill(
                                            text = when {
                                                already -> "Đã có ca"
                                                nearLimit -> "Gần đầy giờ"
                                                else -> "Sẵn sàng"
                                            },
                                            dotColor = when {
                                                already -> ProColors.Amber
                                                nearLimit -> ProColors.Rose
                                                else -> ProColors.Emerald
                                            },
                                            textColor = when {
                                                already -> ProColors.Amber
                                                nearLimit -> ProColors.Rose
                                                else -> ProColors.Emerald
                                            },
                                            bgColor = when {
                                                already -> ProColors.AmberBg
                                                nearLimit -> ProColors.RoseBg
                                                else -> ProColors.EmeraldBg
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Nhiệm vụ & Ghi chú
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("4. Nhiệm vụ & Ghi chú", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val duties = listOf("Lễ tân & Thu ngân", "Trực sân & POS", "Quản lý ca", "Hỗ trợ giải đấu")
                            items(duties) { d ->
                                FilterChip(
                                    selected = duty == d,
                                    onClick = { duty = d },
                                    label = { Text(d, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Ghi chú cho nhân viên (tuỳ chọn)") },
                            placeholder = { Text("VD: Kiểm kê tủ nước đầu ca...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Sticky Footer CTA
            HorizontalDivider(color = ProColors.Border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Button(
                    enabled = selectedStaffId.isNotBlank() && selectedDates.isNotEmpty(),
                    onClick = {
                        val c = selectedCourt
                        onConfirmBatch(
                            selectedStaffId,
                            selectedDates.toList().sorted(),
                            selectedSlot,
                            duty.trim().ifBlank { "Lễ tân & Thu ngân" },
                            notes.trim(),
                            c?.id ?: "court_thanh_phat",
                            c?.name ?: "Sân bóng Thành Phát",
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text(
                        text = if (selectedDates.size > 1) {
                            "Xếp ${selectedDates.size} ca trực đã chọn"
                        } else {
                            "Xác nhận phân ca (${selectedDates.firstOrNull().orEmpty()})"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }

    if (showExtraDatePicker) {
        val initMs = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val dpState = rememberDatePickerState(initialSelectedDateMillis = initMs)
        DatePickerDialog(
            onDismissRequest = { showExtraDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val ms = dpState.selectedDateMillis ?: initMs
                        val picked = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        selectedDates = selectedDates + picked.format(dateFmt)
                        showExtraDatePicker = false
                    },
                ) { Text("Thêm ngày", fontWeight = FontWeight.Bold, color = ProColors.Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showExtraDatePicker = false }) { Text("Đóng") }
            },
        ) {
            DatePicker(state = dpState, showModeToggle = false)
        }
    }
}
