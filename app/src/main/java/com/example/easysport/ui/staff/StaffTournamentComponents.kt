package com.example.easysport.ui.staff

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.model.TournamentTeamItem
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProKpiCard
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.common.TournamentMatchesContent
import com.example.easysport.ui.common.TournamentStandingsContent
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private fun staffSportLabel(code: String): String = when (code.uppercase()) {
    "FOOTBALL" -> "⚽ Bóng đá"
    "BADMINTON" -> "🏸 Cầu lông"
    "PICKLEBALL" -> "🏓 Pickleball"
    "TENNIS" -> "🎾 Tennis"
    else -> "🏆 Thể thao"
}

private fun staffFormatLabel(code: String): String = when (code.uppercase()) {
    "GROUP_KNOCKOUT" -> "Vòng bảng + Knockout"
    "ROUND_ROBIN" -> "Vòng tròn tính điểm"
    else -> "Loại trực tiếp"
}

private fun staffVnd(v: Int): String = String.format("%,d", v).replace(',', '.')
private fun staffVndLong(v: Long): String = String.format("%,d", v).replace(',', '.')

private fun staffFormatDateTime(localIso: String): String {
    if (localIso.isBlank()) return "—"
    return runCatching {
        LocalDateTime.parse(localIso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm"))
    }.getOrElse { localIso.replace('T', ' ') }
}

private data class StaffTourBadge(val label: String, val dot: Color, val text: Color, val bg: Color)

@Composable
fun StaffTournamentsTab(
    tournaments: List<OwnerTournamentItem>,
    onRegisterTeam: (tournamentId: String, teamName: String, captainName: String, captainPhone: String, feePaid: Boolean, note: String) -> Unit,
    onToggleFee: (tournamentId: String, teamId: String) -> Unit,
    onToggleCheckIn: (tournamentId: String, teamId: String) -> Unit,
    onUpdateMatchScore: (tournamentId: String, matchId: String, homeScore: Int, awayScore: Int) -> Unit = { _, _, _, _ -> },
) {
    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf("ALL") }
    var activeTournamentId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(tournaments, statusFilter) {
        if (statusFilter == "ALL") tournaments
        else tournaments.filter { it.status.equals(statusFilter, ignoreCase = true) }
    }

    val activeCount = remember(tournaments) { tournaments.count { it.status == "UPCOMING" || it.status == "ONGOING" } }
    val checkedInTotal = remember(tournaments) { tournaments.sumOf { t -> t.teams.count { it.checkedIn } } }
    val registeredTotal = remember(tournaments) { tournaments.sumOf { it.registeredTeamsCount } }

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
                    value = "$activeCount giải",
                    label = "Sắp / Đang diễn ra",
                    modifier = Modifier.weight(1f),
                )
                ProKpiCard(
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = ProColors.Emerald,
                    iconBg = ProColors.EmeraldBg,
                    value = "$checkedInTotal / $registeredTotal",
                    label = "Đội đã check-in",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text(
                text = "Hỗ trợ giải đấu tại quầy (${filtered.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = ProColors.Ink,
            )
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
                        label = { Text(label, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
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
                    title = "Chưa có giải đấu nào",
                    subtitle = "Khi Chủ sân tạo giải đấu mới, nhân viên sẽ thấy lịch giải tại đây để ghi danh đội, thu lệ phí và check-in đội đến thi đấu.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { t ->
                val badge = when (t.status) {
                    "ONGOING" -> StaffTourBadge("Đang diễn ra", ProColors.Emerald, ProColors.Emerald, ProColors.EmeraldBg)
                    "ENDED" -> StaffTourBadge("Đã kết thúc", ProColors.Muted, ProColors.Muted, ProColors.Surface)
                    else -> StaffTourBadge("Sắp diễn ra", ProColors.Amber, ProColors.Amber, ProColors.AmberBg)
                }
                val checkedInCount = t.teams.count { it.checkedIn }
                val progress = if (t.maxTeams > 0) (t.registeredTeamsCount.toFloat() / t.maxTeams).coerceIn(0f, 1f) else 0f

                ProCard(onClick = { activeTournamentId = t.id }) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(t.title, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = ProColors.Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ProStatusDotPill(badge.label, badge.dot, badge.text, badge.bg)
                            Surface(color = ProColors.PrimarySoft, shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    text = staffSportLabel(t.sportType),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ProColors.Primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(15.dp))
                                Text(t.courtName.ifBlank { t.courtId }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(15.dp))
                                Text(
                                    "${staffFormatDateTime(t.startsAtLocal)} → ${staffFormatDateTime(t.endsAtLocal)}",
                                    fontSize = 12.sp,
                                    color = ProColors.SubInk,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(15.dp))
                                Text("Thể thức: ${staffFormatLabel(t.formatType)}", fontSize = 12.sp, color = ProColors.SubInk)
                            }
                        }

                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        "Đăng ký: ${t.registeredTeamsCount}/${t.maxTeams} · Check-in: $checkedInCount",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ProColors.Ink,
                                    )
                                    Text(
                                        if (t.entryFee > 0) "${staffVnd(t.entryFee)} đ/đội" else "Miễn phí",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ProColors.Emerald,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                    color = if (progress >= 1f) ProColors.Emerald else ProColors.Primary,
                                    trackColor = Color(0xFFE2E8F0),
                                )
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { activeTournamentId = t.id },
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEEF4FF),
                                    contentColor = ProColors.Primary,
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Ghi danh & Check-in", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            if (t.contactPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${t.contactPhone.replace(" ", "")}"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                ) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("BTC", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeTour = remember(tournaments, activeTournamentId) {
        tournaments.firstOrNull { it.id == activeTournamentId }
    }
    if (activeTour != null) {
        StaffTournamentTeamsSheet(
            tournament = activeTour,
            onDismiss = { activeTournamentId = null },
            onRegisterTeam = { name, cap, phone, paid, note ->
                onRegisterTeam(activeTour.id, name, cap, phone, paid, note)
            },
            onToggleFee = { teamId -> onToggleFee(activeTour.id, teamId) },
            onToggleCheckIn = { teamId -> onToggleCheckIn(activeTour.id, teamId) },
            onUpdateMatchScore = { mId, hs, aScore -> onUpdateMatchScore(activeTour.id, mId, hs, aScore) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffTournamentTeamsSheet(
    tournament: OwnerTournamentItem,
    onDismiss: () -> Unit,
    onRegisterTeam: (teamName: String, captainName: String, captainPhone: String, feePaid: Boolean, note: String) -> Unit,
    onToggleFee: (teamId: String) -> Unit,
    onToggleCheckIn: (teamId: String) -> Unit,
    onUpdateMatchScore: (matchId: String, homeScore: Int, awayScore: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddDialog by remember { mutableStateOf(false) }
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
                        "${tournament.registeredTeamsCount}/${tournament.maxTeams} đội · Check-in: ${tournament.teams.count { it.checkedIn }}",
                        fontSize = 12.5.sp,
                        color = ProColors.SubInk,
                    )
                }
                if (activeTab == 0) {
                    Button(
                        onClick = { showAddDialog = true },
                        enabled = tournament.registeredTeamsCount < tournament.maxTeams && tournament.status != "ENDED",
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ghi danh đội", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    canManageSchedule = false,
                    onUpdateScore = onUpdateMatchScore,
                    modifier = Modifier.weight(1f),
                )
                else -> {
            if (tournament.entryFee > 0) {
                Surface(color = Color(0xFFEEF4FF), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Đã thu lệ phí: ${tournament.paidTeamsCount}/${tournament.registeredTeamsCount} đội",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProColors.Ink,
                        )
                        Text(
                            "${staffVndLong(tournament.collectedFee)} đ",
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
                            title = "Chưa có đội đăng ký",
                            subtitle = "Nhân viên có thể bấm \"+ Ghi danh đội\" khi đội bóng đến đăng ký trực tiếp tại quầy.",
                        )
                    }
                } else {
                    items(tournament.teams.indices.toList(), key = { idx -> tournament.teams[idx].id }) { idx ->
                        val team: TournamentTeamItem = tournament.teams[idx]
                        ProCard {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape).background(ProColors.PrimarySoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("${idx + 1}", fontWeight = FontWeight.Bold, color = ProColors.Primary, fontSize = 13.sp)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(team.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                        val cap = listOfNotNull(
                                            team.captainName.takeIf { it.isNotBlank() }?.let { "ĐT: $it" },
                                            team.captainPhone.takeIf { it.isNotBlank() },
                                        ).joinToString(" · ")
                                        if (cap.isNotBlank()) {
                                            Text(cap, fontSize = 12.sp, color = ProColors.SubInk)
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (tournament.entryFee > 0) {
                                        ProStatusDotPill(
                                            text = if (team.feePaid) "Đã thu lệ phí" else "Thu lệ phí",
                                            dotColor = if (team.feePaid) ProColors.Emerald else ProColors.Amber,
                                            textColor = if (team.feePaid) ProColors.Emerald else ProColors.Amber,
                                            bgColor = if (team.feePaid) ProColors.EmeraldBg else ProColors.AmberBg,
                                            onClick = { onToggleFee(team.id) },
                                        )
                                    }
                                    ProStatusDotPill(
                                        text = if (team.checkedIn) "✓ Đã check-in" else "Check-in đội",
                                        dotColor = if (team.checkedIn) ProColors.Primary else ProColors.Muted,
                                        textColor = if (team.checkedIn) ProColors.Primary else ProColors.Ink,
                                        bgColor = if (team.checkedIn) ProColors.PrimarySoft else ProColors.Surface,
                                        onClick = { onToggleCheckIn(team.id) },
                                    )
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

    if (showAddDialog) {
        var teamName by remember { mutableStateOf("") }
        var captainName by remember { mutableStateOf("") }
        var captainPhone by remember { mutableStateOf("") }
        var feePaid by remember { mutableStateOf(tournament.entryFee == 0) }
        var note by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color.White,
            title = { Text("Ghi danh đội tại quầy", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamName,
                        onValueChange = { teamName = it; err = null },
                        label = { Text("Tên đội *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = captainName,
                        onValueChange = { captainName = it },
                        label = { Text("Đội trưởng") },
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
                            Text("Đã đóng lệ phí (${staffVnd(tournament.entryFee)} đ)", fontSize = 13.sp)
                            Switch(checked = feePaid, onCheckedChange = { feePaid = it })
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (err != null) Text(err!!, color = ProColors.Rose, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (teamName.isBlank()) {
                            err = "Vui lòng nhập tên đội."
                            return@Button
                        }
                        showAddDialog = false
                        onRegisterTeam(teamName.trim(), captainName.trim(), captainPhone.trim(), feePaid, note.trim())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) { Text("Ghi danh") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Hủy") }
            },
        )
    }
}
