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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Court
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.model.TournamentTeamItem
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProKpiCard
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.common.TournamentMatchesContent
import com.example.easysport.ui.common.TournamentStandingsContent
import com.example.easysport.ui.staff.EmptyStateCard
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private fun sportLabel(code: String): String = when (code.uppercase()) {
    "FOOTBALL" -> "⚽ Bóng đá"
    "BADMINTON" -> "🏸 Cầu lông"
    "PICKLEBALL" -> "🏓 Pickleball"
    "TENNIS" -> "🎾 Tennis"
    else -> "🏆 Thể thao"
}

private fun formatLabel(code: String): String = when (code.uppercase()) {
    "GROUP_KNOCKOUT" -> "Vòng bảng + Knockout"
    "ROUND_ROBIN" -> "Vòng tròn tính điểm"
    else -> "Loại trực tiếp"
}

private fun vndInt(v: Int): String = String.format("%,d", v).replace(',', '.')
private fun vndLong(v: Long): String = String.format("%,d", v).replace(',', '.')

private fun formatDisplayDateTime(localIso: String): String {
    if (localIso.isBlank()) return "—"
    return runCatching {
        LocalDateTime.parse(localIso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm"))
    }.getOrElse { localIso.replace('T', ' ') }
}

private data class TourStatusStyle(
    val label: String,
    val dot: Color,
    val text: Color,
    val bg: Color,
)

// =========================================================================
// 1. MÀN HÌNH QUẢN LÝ GIẢI ĐẤU (OWNER TOURNAMENTS TAB)
// =========================================================================

@Composable
fun OwnerTournamentsTab(
    tournaments: List<OwnerTournamentItem>,
    onAddTournament: () -> Unit,
    onEditTournament: (OwnerTournamentItem) -> Unit,
    onDeleteTournament: (OwnerTournamentItem) -> Unit,
    onAddTeam: (tournamentId: String, teamName: String, captainName: String, captainPhone: String, feePaid: Boolean, note: String) -> Unit,
    onToggleTeamFee: (tournamentId: String, teamId: String) -> Unit,
    onDeleteTeam: (tournamentId: String, teamId: String) -> Unit,
    onGenerateSchedule: (tournamentId: String) -> Unit = {},
    onAdvanceKnockout: (tournamentId: String) -> Unit = {},
    onUpdateMatchScore: (tournamentId: String, matchId: String, homeScore: Int, awayScore: Int) -> Unit = { _, _, _, _ -> },
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var managingTeamsTournamentId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(tournaments, statusFilter) {
        if (statusFilter == "ALL") tournaments
        else tournaments.filter { it.status.equals(statusFilter, ignoreCase = true) }
    }

    val upcomingOrOngoing = remember(tournaments) {
        tournaments.count { it.status == "UPCOMING" || it.status == "ONGOING" }
    }
    val totalTeamsRegistered = remember(tournaments) {
        tournaments.sumOf { it.registeredTeamsCount }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProKpiCard(
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = ProColors.Amber,
                    iconBg = ProColors.AmberBg,
                    value = "$upcomingOrOngoing / ${tournaments.size}",
                    label = "Giải sắp & đang diễn ra",
                    modifier = Modifier.weight(1f),
                )
                ProKpiCard(
                    icon = Icons.Rounded.Groups,
                    iconTint = ProColors.Primary,
                    iconBg = ProColors.PrimarySoft,
                    value = "$totalTeamsRegistered đội",
                    label = "Tổng đội đã đăng ký",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Danh sách giải đấu (${filtered.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = ProColors.Ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onAddTournament,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tạo giải đấu", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        item {
            val filters = listOf(
                "ALL" to "Tất cả",
                "UPCOMING" to "Sắp diễn ra",
                "ONGOING" to "Đang diễn ra",
                "ENDED" to "Đã kết thúc",
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (key, label) ->
                    val active = statusFilter == key
                    FilterChip(
                        selected = active,
                        onClick = { statusFilter = key },
                        label = {
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ProColors.Primary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Chưa có giải đấu nào trong mục này",
                    subtitle = "Bấm \"+ Tạo giải đấu\" để thiết lập giải chuyên nghiệp — giải sắp diễn ra sẽ tự động hiển thị trên mục Tin tức của Khách hàng.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { t ->
                val st = when (t.status) {
                    "ONGOING" -> TourStatusStyle("Đang diễn ra", ProColors.Emerald, ProColors.Emerald, ProColors.EmeraldBg)
                    "ENDED" -> TourStatusStyle("Đã kết thúc", ProColors.Muted, ProColors.Muted, ProColors.Surface)
                    else -> TourStatusStyle("Sắp diễn ra", ProColors.Amber, ProColors.Amber, ProColors.AmberBg)
                }
                val progress = if (t.maxTeams > 0) (t.registeredTeamsCount.toFloat() / t.maxTeams).coerceIn(0f, 1f) else 0f

                ProCard(onClick = { managingTeamsTournamentId = t.id }) {
                    Column(
                        Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = t.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    color = ProColors.Ink,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProStatusDotPill(st.label, st.dot, st.text, st.bg)
                                    Surface(
                                        color = ProColors.PrimarySoft,
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = sportLabel(t.sportType),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ProColors.Primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditTournament(t) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Sửa", tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteTournament(t) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa", tint = ProColors.Rose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Địa điểm & thời gian
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(15.dp))
                                Text(t.courtName.ifBlank { t.courtId }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(15.dp))
                                Text(
                                    "${formatDisplayDateTime(t.startsAtLocal)} → ${formatDisplayDateTime(t.endsAtLocal)}",
                                    fontSize = 12.sp,
                                    color = ProColors.SubInk,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(15.dp))
                                Text("Thể thức: ${formatLabel(t.formatType)}", fontSize = 12.sp, color = ProColors.SubInk)
                            }
                        }

                        // Thanh tiến độ đăng ký đội & lệ phí
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        "Đội đăng ký: ${t.registeredTeamsCount}/${t.maxTeams} đội",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ProColors.Ink,
                                    )
                                    Text(
                                        text = if (t.entryFee > 0) "Lệ phí: ${vndInt(t.entryFee)} đ/đội" else "Miễn phí",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ProColors.Emerald,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (progress >= 1f) ProColors.Emerald else ProColors.Primary,
                                    trackColor = Color(0xFFE2E8F0),
                                )
                                if (t.entryFee > 0 && t.paidTeamsCount > 0) {
                                    Text(
                                        "Đã thu lệ phí: ${vndLong(t.collectedFee)} đ (${t.paidTeamsCount}/${t.registeredTeamsCount} đội)",
                                        fontSize = 11.5.sp,
                                        color = ProColors.SubInk,
                                    )
                                }
                            }
                        }

                        if (t.prizePool.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ProColors.Amber, modifier = Modifier.size(15.dp))
                                Text("Giải thưởng: ${t.prizePool}", fontSize = 12.5.sp, color = ProColors.Ink, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (t.championName.isNotBlank()) {
                            Surface(
                                color = Color(0xFFFFFBEB),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text("🥇", fontSize = 14.sp)
                                    Text(
                                        text = "Vô địch: ${t.championName}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        } else if (t.matches.isNotEmpty()) {
                            val finishedCount = t.matches.count { it.status.equals("FINISHED", ignoreCase = true) }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Tiến độ thi đấu: $finishedCount/${t.matches.size} trận đã kết thúc",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ProColors.Primary,
                                )
                            }
                        }

                        Button(
                            onClick = { managingTeamsTournamentId = t.id },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEEF4FF),
                                contentColor = ProColors.Primary,
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Đội (${t.registeredTeamsCount}/${t.maxTeams}) · BXH & Lịch đấu",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }

    val managingTournament = remember(tournaments, managingTeamsTournamentId) {
        tournaments.firstOrNull { it.id == managingTeamsTournamentId }
    }
    if (managingTournament != null) {
        TournamentTeamsSheet(
            tournament = managingTournament,
            onDismiss = { managingTeamsTournamentId = null },
            onAddTeam = { name, cap, phone, paid, note ->
                onAddTeam(managingTournament.id, name, cap, phone, paid, note)
            },
            onToggleFee = { teamId -> onToggleTeamFee(managingTournament.id, teamId) },
            onDeleteTeam = { teamId -> onDeleteTeam(managingTournament.id, teamId) },
            onGenerateSchedule = { onGenerateSchedule(managingTournament.id) },
            onAdvanceKnockout = { onAdvanceKnockout(managingTournament.id) },
            onUpdateMatchScore = { mId, hs, aScore -> onUpdateMatchScore(managingTournament.id, mId, hs, aScore) },
        )
    }
}

// =========================================================================
// 2. BOTTOM SHEET TẠO / SỬA GIẢI ĐẤU CHUYÊN NGHIỆP (CÓ CALENDAR & PRESET)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentFormSheet(
    initial: OwnerTournamentItem?,
    courts: List<Court>,
    defaultContactPhone: String = "",
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        courtId: String,
        startsAt: String,
        endsAt: String,
        maxTeams: Int,
        entryFee: Int,
        prizePool: String,
        contactPhone: String,
        description: String,
        sportType: String,
        formatType: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultStartDate = remember { LocalDate.now().plusDays(7) }

    val initStartDt = remember(initial) {
        initial?.startsAtLocal?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
    }
    val initEndDt = remember(initial) {
        initial?.endsAtLocal?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
    }

    var sportType by remember { mutableStateOf(initial?.sportType ?: "FOOTBALL") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var selectedCourtId by remember {
        mutableStateOf(initial?.courtId?.takeIf { it.isNotBlank() } ?: courts.firstOrNull()?.id ?: "")
    }
    var startDate by remember { mutableStateOf(initStartDt?.toLocalDate() ?: defaultStartDate) }
    var startTime by remember {
        mutableStateOf(initStartDt?.toLocalTime()?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "08:00")
    }
    var endDate by remember { mutableStateOf(initEndDt?.toLocalDate() ?: defaultStartDate) }
    var endTime by remember {
        mutableStateOf(initEndDt?.toLocalTime()?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "17:00")
    }
    var formatType by remember { mutableStateOf(initial?.formatType ?: "KNOCKOUT") }
    var maxTeams by remember { mutableIntStateOf(initial?.maxTeams ?: 8) }
    var isFree by remember { mutableStateOf(initial != null && initial.entryFee == 0) }
    var entryFeeStr by remember { mutableStateOf(if (initial != null) initial.entryFee.toString() else "500000") }
    var prizePool by remember { mutableStateOf(initial?.prizePool ?: "") }
    var contactPhone by remember { mutableStateOf(initial?.contactPhone?.ifBlank { defaultContactPhone } ?: defaultContactPhone) }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }

    val titleInvalid = submitted && title.isBlank()
    val phoneDigits = contactPhone.filter(Char::isDigit)
    val phoneInvalid = submitted && contactPhone.isNotBlank() && phoneDigits.length !in 9..11
    val feeInvalid = submitted && !isFree && (entryFeeStr.toIntOrNull() ?: 0) <= 0
    val timeInvalid = submitted && !LocalDateTime.of(endDate, LocalTime.parse(endTime))
        .isAfter(LocalDateTime.of(startDate, LocalTime.parse(startTime)))

    var pickingDateFor by remember { mutableStateOf<String?>(null) } // "START" | "END"
    var showCourtPicker by remember { mutableStateOf(false) }

    val courtMatchesSport: (Court, String) -> Boolean = { c, code ->
        val st = c.sportType.trim().lowercase()
        when (code) {
            "BADMINTON" -> st.contains("cầu lông") || st.contains("badminton")
            "PICKLEBALL" -> st.contains("pickle")
            "TENNIS" -> st.contains("tennis") || st.contains("quần vợt")
            else -> st.contains("bóng đá") || st.contains("football")
        }
    }
    val sportDisplayLabel = when (sportType) {
        "BADMINTON" -> "Cầu lông"
        "PICKLEBALL" -> "Pickleball"
        "TENNIS" -> "Tennis"
        else -> "Bóng đá"
    }
    val selectedCourtObj = remember(courts, selectedCourtId) {
        courts.firstOrNull { it.id == selectedCourtId } ?: courts.firstOrNull()
    }

    val dateDisplayFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val timeOptions = remember { listOf("07:00", "08:00", "09:00", "14:00", "16:00", "17:00", "18:00", "19:00", "21:00", "22:00") }

    val daySpan = remember(startDate, endDate) {
        (ChronoUnit.DAYS.between(startDate, endDate) + 1).coerceAtLeast(1)
    }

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
                .navigationBarsPadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (initial == null) "Tổ chức giải đấu mới" else "Chỉnh sửa giải đấu",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ProColors.Ink,
                    )
                    Text(
                        text = "Giải sắp diễn ra sẽ tự động đăng lên mục Tin tức Khách hàng",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = ProColors.Muted)
                }
            }

            HorizontalDivider(color = ProColors.Border)

            // Scrollable form body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // SECTION 1: MÔN THỂ THAO & THÔNG TIN CHUNG
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Thông tin giải đấu", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        Text("Chọn môn thể thao", fontSize = 12.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
                        val sports = listOf(
                            "FOOTBALL" to "⚽ Bóng đá",
                            "BADMINTON" to "🏸 Cầu lông",
                            "PICKLEBALL" to "🏓 Pickleball",
                            "TENNIS" to "🎾 Tennis",
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(sports) { (code, lbl) ->
                                val active = sportType == code
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        sportType = code
                                        val currentObj = courts.firstOrNull { it.id == selectedCourtId }
                                        if (currentObj == null || !courtMatchesSport(currentObj, code)) {
                                            courts.firstOrNull { courtMatchesSport(it, code) }?.let {
                                                selectedCourtId = it.id
                                            }
                                        }
                                    },
                                    label = { Text(lbl, fontSize = 12.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it; errorMsg = null },
                            label = { Text("Tên giải đấu *") },
                            placeholder = { Text("VD: Cúp Tứ Hùng Sân 7 Mùa Đông") },
                            isError = titleInvalid,
                            supportingText = if (titleInvalid) {
                                { Text("Vui lòng nhập tên giải đấu", color = ProColors.Rose) }
                            } else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )

                        // Gợi ý tên nhanh theo môn
                        val titlePresets = remember(sportType) {
                            when (sportType) {
                                "BADMINTON" -> listOf("Giải Cầu Lông Mở Rộng", "Cúp Đôi Nam Nữ Cuối Tuần")
                                "PICKLEBALL" -> listOf("Pickleball Open Cup", "Giao Lưu Pickleball Trình 3.5+")
                                "TENNIS" -> listOf("Giải Quần Vợt Mùa Đông", "Cúp Tennis Phong Trào")
                                else -> listOf("Cúp Bóng Đá Sân 7 Mở Rộng", "Giải Phủi Giao Hữu Cuối Tuần")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(titlePresets) { preset ->
                                AssistChip(
                                    onClick = { title = preset; errorMsg = null },
                                    label = { Text(preset, fontSize = 11.5.sp) },
                                )
                            }
                        }

                        Text("Cơ sở sân tổ chức *", fontSize = 12.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCourtPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEEF4FF),
                            border = BorderStroke(1.dp, ProColors.Primary.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = ProColors.Primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = selectedCourtObj?.name ?: "Chọn cơ sở sân tổ chức",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = ProColors.Ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = selectedCourtObj?.let { "${it.sportType} · ${it.address}" }
                                            ?: "Bấm để tìm & chọn chi nhánh (${courts.size} cơ sở)",
                                        fontSize = 11.5.sp,
                                        color = ProColors.SubInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Đổi",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProColors.Primary,
                                )
                            }
                        }
                    }
                }

                // SECTION 2: LỊCH THI ĐẤU (CHỌN BẰNG LỊCH THẬT & CHIP GIỜ)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Thời gian tổ chức", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Ngày bắt đầu
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { pickingDateFor = "START" },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, ProColors.Primary.copy(alpha = 0.35f)),
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(15.dp))
                                        Text("Ngày bắt đầu", fontSize = 11.sp, color = ProColors.SubInk)
                                    }
                                    Text(startDate.format(dateDisplayFmt), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                }
                            }

                            // Ngày kết thúc
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { pickingDateFor = "END" },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, ProColors.Primary.copy(alpha = 0.35f)),
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(15.dp))
                                        Text("Ngày kết thúc", fontSize = 11.sp, color = ProColors.SubInk)
                                    }
                                    Text(endDate.format(dateDisplayFmt), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                }
                            }
                        }

                        Text("Giờ khai mạc", fontSize = 12.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(timeOptions) { t ->
                                val active = startTime == t
                                FilterChip(
                                    selected = active,
                                    onClick = { startTime = t; errorMsg = null },
                                    label = { Text(t, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }

                        Text("Giờ bế mạc", fontSize = 12.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(timeOptions) { t ->
                                val active = endTime == t
                                FilterChip(
                                    selected = active,
                                    onClick = { endTime = t; errorMsg = null },
                                    label = { Text(t, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFFEEF4FF),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Diễn ra $daySpan ngày: ${startDate.format(dateDisplayFmt)} $startTime → ${endDate.format(dateDisplayFmt)} $endTime",
                                    fontSize = 12.sp,
                                    color = ProColors.Primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // SECTION 3: THỂ THỨC & QUY MÔ ĐỘI
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Thể thức & Quy mô đội", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        val formats = listOf(
                            Triple("KNOCKOUT", "Loại trực tiếp", "Thua là loại ngay, nhanh gọn trong 1 ngày"),
                            Triple("GROUP_KNOCKOUT", "Vòng bảng + Knockout", "Chia bảng tính điểm, chọn đội mạnh vào bán kết"),
                            Triple("ROUND_ROBIN", "Vòng tròn tính điểm", "Tất cả các đội đá vòng tròn, đội điểm cao nhất vô địch"),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            formats.forEach { (code, lbl, desc) ->
                                val sel = formatType == code
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { formatType = code },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sel) Color(0xFFEEF4FF) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (sel) ProColors.Primary else ProColors.Border),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(lbl, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Ink)
                                            Text(desc, fontSize = 11.5.sp, color = ProColors.SubInk)
                                        }
                                        if (sel) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Text("Số lượng đội tối đa", fontSize = 12.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(4, 6, 8, 12, 16)) { count ->
                                val sel = maxTeams == count
                                FilterChip(
                                    selected = sel,
                                    onClick = { maxTeams = count },
                                    label = { Text("$count đội", fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }

                        val structureSummary = remember(formatType, maxTeams) {
                            when (formatType) {
                                "ROUND_ROBIN" -> {
                                    val totalMatches = maxTeams * (maxTeams - 1) / 2
                                    "1 bảng tổng · Mỗi đội đá ${maxTeams - 1} trận (tổng $totalMatches trận tính điểm)"
                                }
                                "GROUP_KNOCKOUT" -> when {
                                    maxTeams >= 12 -> "4 bảng (A–D) · Top 2 mỗi bảng vào Tứ kết → Bán kết → Chung kết"
                                    maxTeams >= 6 -> "2 bảng (A–B) · Top 2 mỗi bảng vào Bán kết → Tranh hạng 3 & Chung kết"
                                    else -> "1 bảng vòng tròn · Top 4 vào Bán kết → Chung kết"
                                }
                                else -> "Loại trực tiếp · ${maxTeams - 1} trận (tự động đẩy đội thắng vào vòng sau)"
                            }
                        }
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Cơ cấu dự kiến: $structureSummary",
                                fontSize = 11.5.sp,
                                color = ProColors.Emerald,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // SECTION 4: LỆ PHÍ, GIẢI THƯỞNG & BAN TỔ CHỨC
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("4. Lệ phí, Giải thưởng & Điều lệ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Miễn phí lệ phí tham gia", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ProColors.Ink)
                            Switch(checked = isFree, onCheckedChange = { isFree = it })
                        }

                        if (!isFree) {
                            OutlinedTextField(
                                value = entryFeeStr,
                                onValueChange = { entryFeeStr = it.filter(Char::isDigit); errorMsg = null },
                                label = { Text("Lệ phí mỗi đội (VNĐ) *") },
                                isError = feeInvalid,
                                supportingText = if (feeInvalid) {
                                    { Text("Nhập lệ phí > 0 hoặc bật Miễn phí", color = ProColors.Rose) }
                                } else null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    200_000 to "200k",
                                    500_000 to "500k",
                                    1_000_000 to "1 triệu",
                                    2_000_000 to "2 triệu",
                                ).forEach { (amt, lbl) ->
                                    item {
                                        AssistChip(
                                            onClick = { entryFeeStr = amt.toString(); errorMsg = null },
                                            label = { Text(lbl, fontSize = 11.5.sp) },
                                        )
                                    }
                                }
                            }
                            val feeVal = entryFeeStr.toIntOrNull() ?: 0
                            if (feeVal > 0) {
                                Text(
                                    text = "Tổng quỹ lệ phí dự kiến: ${vndLong(feeVal.toLong() * maxTeams)} đ ($maxTeams đội × ${vndInt(feeVal)} đ)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ProColors.Primary,
                                )
                            }
                        }

                        OutlinedTextField(
                            value = prizePool,
                            onValueChange = { prizePool = it },
                            label = { Text("Cơ cấu giải thưởng") },
                            placeholder = { Text("VD: Nhất: Cúp + 5tr · Nhì: 2tr · Ba: 1tr") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "Cúp + 5.000.000đ + Huy chương",
                                "Cúp + 10.000.000đ + Cờ lưu niệm",
                                "Cúp + Voucher đặt sân miễn phí",
                            ).forEach { p ->
                                item {
                                    AssistChip(onClick = { prizePool = p }, label = { Text(p, fontSize = 11.5.sp) })
                                }
                            }
                        }

                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it; errorMsg = null },
                            label = { Text("Hotline Ban tổ chức") },
                            isError = phoneInvalid,
                            supportingText = if (phoneInvalid) {
                                { Text("Số điện thoại cần 9–11 chữ số", color = ProColors.Rose) }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Điều lệ & ghi chú giải đấu") },
                            placeholder = { Text("VD: Mỗi đội tối đa 12 cầu thủ, bốc thăm chia bảng trước 2 ngày...") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }

            // Sticky Error Banner (luôn hiển thị ngay trên nút bấm dù đang cuộn ở đâu)
            if (errorMsg != null) {
                Surface(
                    color = ProColors.RoseBg,
                    border = BorderStroke(1.dp, ProColors.Rose.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMsg!!,
                        color = ProColors.Rose,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }
            }

            // Sticky Bottom CTA
            HorizontalDivider(color = ProColors.Border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.38f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Hủy", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        submitted = true
                        if (title.isBlank()) {
                            errorMsg = "Vui lòng nhập tên giải đấu."
                            return@Button
                        }
                        if (selectedCourtId.isBlank()) {
                            errorMsg = "Vui lòng chọn cơ sở sân tổ chức."
                            return@Button
                        }
                        val sDt = LocalDateTime.of(startDate, LocalTime.parse(startTime))
                        val eDt = LocalDateTime.of(endDate, LocalTime.parse(endTime))
                        if (!eDt.isAfter(sDt)) {
                            errorMsg = "Thời gian bế mạc phải sau thời gian khai mạc."
                            return@Button
                        }
                        val fee = if (isFree) 0 else (entryFeeStr.toIntOrNull() ?: 0)
                        if (!isFree && fee <= 0) {
                            errorMsg = "Vui lòng nhập lệ phí mỗi đội (> 0 đ) hoặc bật Miễn phí."
                            return@Button
                        }
                        if (contactPhone.isNotBlank() && phoneDigits.length !in 9..11) {
                            errorMsg = "Số hotline Ban tổ chức không hợp lệ (cần 9–11 chữ số)."
                            return@Button
                        }
                        onSave(
                            title.trim(),
                            selectedCourtId,
                            sDt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")),
                            eDt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")),
                            maxTeams,
                            fee,
                            prizePool.trim(),
                            contactPhone.trim(),
                            description.trim(),
                            sportType,
                            formatType,
                        )
                    },
                    modifier = Modifier.weight(0.62f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text(
                        if (initial == null) "Tạo giải đấu ngay" else "Lưu thay đổi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }

    // Dialog chọn cơ sở sân gọn nhẹ có tìm kiếm + lọc theo môn
    if (showCourtPicker) {
        var courtQuery by remember { mutableStateOf("") }
        var filterBySport by remember(sportType) { mutableStateOf(true) }
        val filteredCourts = remember(courts, courtQuery, filterBySport, sportType) {
            val q = courtQuery.trim().lowercase()
            courts.filter { c ->
                val matchSport = !filterBySport || courtMatchesSport(c, sportType)
                val matchQuery = q.isEmpty() ||
                    c.name.lowercase().contains(q) ||
                    c.address.lowercase().contains(q) ||
                    c.sportType.lowercase().contains(q)
                matchSport && matchQuery
            }
        }

        AlertDialog(
            onDismissRequest = { showCourtPicker = false },
            containerColor = Color.White,
            title = {
                Text("Chọn cơ sở tổ chức", fontWeight = FontWeight.Bold, fontSize = 16.5.sp, color = ProColors.Ink)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = courtQuery,
                        onValueChange = { courtQuery = it },
                        placeholder = { Text("Tìm tên sân, địa chỉ...", fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filterBySport,
                            onClick = { filterBySport = true },
                            label = { Text("Đúng môn ($sportDisplayLabel)", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ProColors.Primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                        FilterChip(
                            selected = !filterBySport,
                            onClick = { filterBySport = false },
                            label = { Text("Tất cả (${courts.size})", fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ProColors.Primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (filteredCourts.isEmpty()) {
                            item {
                                Text(
                                    text = "Không tìm thấy cơ sở phù hợp. Thử chuyển sang \"Tất cả\".",
                                    fontSize = 12.5.sp,
                                    color = ProColors.Muted,
                                    modifier = Modifier.padding(vertical = 16.dp),
                                )
                            }
                        } else {
                            items(filteredCourts, key = { it.id }) { c ->
                                val sel = selectedCourtId == c.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedCourtId = c.id
                                            showCourtPicker = false
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sel) Color(0xFFEEF4FF) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (sel) ProColors.Primary else ProColors.Border),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = if (sel) ProColors.Primary else ProColors.Muted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(c.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Ink)
                                            Text("${c.sportType} · ${c.address}", fontSize = 11.5.sp, color = ProColors.SubInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        if (sel) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCourtPicker = false }) { Text("Đóng") }
            },
        )
    }

    // Material 3 DatePickerDialog thật cho Ngày bắt đầu / Ngày kết thúc
    if (pickingDateFor != null) {
        val currentTarget = if (pickingDateFor == "START") startDate else endDate
        val initialMillis = remember(currentTarget) {
            currentTarget.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { pickingDateFor = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            if (pickingDateFor == "START") {
                                startDate = picked
                                if (endDate.isBefore(picked)) endDate = picked
                            } else {
                                endDate = picked
                            }
                            errorMsg = null
                        }
                        pickingDateFor = null
                    },
                ) { Text("Chọn ngày", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pickingDateFor = null }) { Text("Hủy") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// =========================================================================
// 3. QUẢN LÝ DANH SÁCH ĐỘI THAM GIA GIẢI ĐẤU (TOURNAMENT TEAMS SHEET)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentTeamsSheet(
    tournament: OwnerTournamentItem,
    onDismiss: () -> Unit,
    onAddTeam: (teamName: String, captainName: String, captainPhone: String, feePaid: Boolean, note: String) -> Unit,
    onToggleFee: (teamId: String) -> Unit,
    onDeleteTeam: (teamId: String) -> Unit,
    onGenerateSchedule: () -> Unit,
    onAdvanceKnockout: () -> Unit,
    onUpdateMatchScore: (matchId: String, homeScore: Int, awayScore: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddTeamDialog by remember { mutableStateOf(false) }
    var activeTab by remember(tournament.id) {
        mutableIntStateOf(if (tournament.matches.isNotEmpty()) 1 else 0)
    } // 0: Đội, 1: BXH & Nhánh, 2: Lịch đấu

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tournament.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = ProColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${tournament.registeredTeamsCount}/${tournament.maxTeams} đội · ${formatLabel(tournament.formatType)}",
                        fontSize = 12.5.sp,
                        color = ProColors.SubInk,
                    )
                }
                if (activeTab == 0) {
                    Button(
                        onClick = { showAddTeamDialog = true },
                        enabled = tournament.registeredTeamsCount < tournament.maxTeams,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Thêm đội", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3-tab switcher: Đội | BXH | Lịch & Tỉ số
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ProColors.Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        0 to "Đội (${tournament.teams.size})",
                        1 to "BXH & Nhánh",
                        2 to "Lịch đấu (${tournament.matches.size})",
                    ).forEach { (idx, lbl) ->
                        val sel = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (sel) ProColors.Primary else Color.Transparent)
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = lbl,
                                fontSize = 11.5.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (sel) Color.White else ProColors.SubInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                1 -> TournamentStandingsContent(
                    tournament = tournament,
                    onUpdateScore = onUpdateMatchScore,
                    modifier = Modifier.weight(1f),
                )
                2 -> TournamentMatchesContent(
                    tournament = tournament,
                    canManageSchedule = true,
                    onGenerateSchedule = onGenerateSchedule,
                    onAdvanceKnockout = onAdvanceKnockout,
                    onUpdateScore = onUpdateMatchScore,
                    modifier = Modifier.weight(1f),
                )
                else -> {
            if (tournament.entryFee > 0) {
                Surface(
                    color = Color(0xFFEEF4FF),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Đã đóng lệ phí: ${tournament.paidTeamsCount}/${tournament.registeredTeamsCount} đội",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProColors.Ink,
                        )
                        Text(
                            "${vndLong(tournament.collectedFee)} đ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ProColors.Primary,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                if (tournament.teams.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Chưa có đội nào đăng ký",
                            subtitle = "Bấm \"+ Thêm đội\" ở góc trên để ghi danh đội tham gia và theo dõi thu lệ phí.",
                        )
                    }
                } else {
                    items(tournament.teams.indices.toList(), key = { idx -> tournament.teams[idx].id }) { idx ->
                        val team: TournamentTeamItem = tournament.teams[idx]
                        ProCard {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ProColors.PrimarySoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${idx + 1}", fontWeight = FontWeight.Bold, color = ProColors.Primary, fontSize = 13.sp)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(team.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                        if (team.groupName.isNotBlank()) {
                                            Surface(color = ProColors.PrimarySoft, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    "Bảng ${team.groupName}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ProColors.Primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    val cap = listOfNotNull(
                                        team.captainName.takeIf { it.isNotBlank() }?.let { "ĐT: $it" },
                                        team.captainPhone.takeIf { it.isNotBlank() },
                                    ).joinToString(" · ")
                                    if (cap.isNotBlank()) {
                                        Text(cap, fontSize = 12.sp, color = ProColors.SubInk)
                                    }
                                    if (team.note.isNotBlank()) {
                                        Text(team.note, fontSize = 11.5.sp, color = ProColors.Muted)
                                    }
                                }
                                if (tournament.entryFee > 0) {
                                    ProStatusDotPill(
                                        text = if (team.feePaid) "Đã đóng" else "Chưa đóng",
                                        dotColor = if (team.feePaid) ProColors.Emerald else ProColors.Amber,
                                        textColor = if (team.feePaid) ProColors.Emerald else ProColors.Amber,
                                        bgColor = if (team.feePaid) ProColors.EmeraldBg else ProColors.AmberBg,
                                        onClick = { onToggleFee(team.id) },
                                    )
                                }
                                IconButton(onClick = { onDeleteTeam(team.id) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa đội", tint = ProColors.Rose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
                }
            }
        }
    }

    if (showAddTeamDialog) {
        var teamName by remember { mutableStateOf("") }
        var captainName by remember { mutableStateOf("") }
        var captainPhone by remember { mutableStateOf("") }
        var feePaid by remember { mutableStateOf(tournament.entryFee == 0) }
        var note by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddTeamDialog = false },
            containerColor = Color.White,
            title = { Text("Thêm đội tham gia", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it; err = null },
                        label = { Text("Tên đội *") },
                        placeholder = { Text("VD: FC Sao Vàng") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = captainName,
                        onValueChange = { captainName = it },
                        label = { Text("Tên đội trưởng") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = captainPhone,
                        onValueChange = { captainPhone = it },
                        label = { Text("SĐT liên hệ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (tournament.entryFee > 0) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Đã đóng lệ phí (${vndInt(tournament.entryFee)} đ)", fontSize = 13.sp)
                            Switch(checked = feePaid, onCheckedChange = { feePaid = it })
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú (màu áo, bảng đấu...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (err != null) {
                        Text(err!!, color = ProColors.Rose, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (teamName.isBlank()) {
                            err = "Vui lòng nhập tên đội."
                            return@Button
                        }
                        showAddTeamDialog = false
                        onAddTeam(teamName.trim(), captainName.trim(), captainPhone.trim(), feePaid, note.trim())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) { Text("Thêm đội") }
            },
            dismissButton = {
                TextButton(onClick = { showAddTeamDialog = false }) { Text("Hủy") }
            },
        )
    }
}
