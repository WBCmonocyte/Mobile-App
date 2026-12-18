package com.example.easysport.ui.news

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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.repository.UserStore
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.common.TournamentMatchesContent
import com.example.easysport.ui.common.TournamentStandingsContent
import com.example.easysport.ui.common.vnd
import com.example.easysport.ui.staff.EmptyStateCard
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun formatPublicTourDate(iso: String): String {
    if (iso.isBlank()) return "Chưa rõ thời gian"
    return try {
        val dt = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
        dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm"))
    } catch (_: Exception) {
        iso.take(16).replace("T", " ")
    }
}

private fun formatLabelVi(formatType: String): String = when (formatType.uppercase()) {
    "ROUND_ROBIN" -> "Vòng tròn tính điểm"
    "GROUP_KNOCKOUT" -> "Vòng bảng + Playoffs"
    else -> "Loại trực tiếp"
}

private fun sportLabelVi(sportType: String): String = when (sportType.uppercase()) {
    "FOOTBALL", "BÓNG ĐÁ" -> "Bóng đá"
    "BADMINTON", "CẦU LÔNG" -> "Cầu lông"
    "PICKLEBALL" -> "Pickleball"
    "TENNIS" -> "Tennis"
    "BASKETBALL", "BÓNG RỔ" -> "Bóng rổ"
    else -> sportType.ifBlank { "Thể thao" }
}

@Composable
internal fun CustomerTournamentCard(
    tournament: OwnerTournamentItem,
    onOpenDetail: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenCourt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (stLabel, stColor, stBg) = when (tournament.status.uppercase()) {
        "ONGOING" -> Triple("Đang diễn ra", ProColors.Emerald, ProColors.EmeraldBg)
        "ENDED" -> Triple("Đã kết thúc", ProColors.SubInk, ProColors.Surface)
        else -> Triple("Đang mở đăng ký", ProColors.Primary, ProColors.PrimarySoft)
    }
    val isFull = tournament.registeredTeamsCount >= tournament.maxTeams
    val canRegister = tournament.status.equals("UPCOMING", ignoreCase = true) && !tournament.registeredByMe && !isFull
    val ratio = if (tournament.maxTeams > 0) {
        (tournament.registeredTeamsCount.toFloat() / tournament.maxTeams.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (tournament.registeredByMe) 1.5.dp else 1.dp,
            color = if (tournament.registeredByMe) ProColors.Emerald.copy(alpha = 0.55f) else ProColors.Border,
        ),
        shadowElevation = 2.dp,
        modifier = modifier.width(305.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top badges: status + sport/format
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProStatusDotPill(text = stLabel, dotColor = stColor, textColor = stColor, bgColor = stBg)
                Surface(
                    color = ProColors.Surface,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "${sportLabelVi(tournament.sportType)} · ${formatLabelVi(tournament.formatType)}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProColors.SubInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            // Title & Venue
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = tournament.title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ProColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onOpenCourt() },
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(14.dp))
                    Text(
                        text = tournament.courtName.ifBlank { "Cụm sân EasySport" },
                        fontSize = 12.sp,
                        color = ProColors.Primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(13.dp))
                    Text(
                        text = formatPublicTourDate(tournament.startsAt),
                        fontSize = 11.5.sp,
                        color = ProColors.SubInk,
                        maxLines = 1,
                    )
                }
            }

            // Prize & Fee compact strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ProColors.Surface)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Lệ phí", fontSize = 10.sp, color = ProColors.Muted)
                    Text(
                        text = if (tournament.entryFee > 0) "${tournament.entryFee.vnd()} đ" else "Miễn phí",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Ink,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Giải thưởng", fontSize = 10.sp, color = ProColors.Muted)
                    Text(
                        text = tournament.prizePool.ifBlank { "Cúp & Huy chương" },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Amber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Registered Progress / My Team Banner
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (tournament.registeredByMe) "✓ Đã đăng ký (${tournament.myTeamName})" else "Số đội tham gia",
                        fontSize = 11.5.sp,
                        fontWeight = if (tournament.registeredByMe) FontWeight.Bold else FontWeight.Medium,
                        color = if (tournament.registeredByMe) ProColors.Emerald else ProColors.SubInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${tournament.registeredTeamsCount}/${tournament.maxTeams} đội",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFull) ProColors.Rose else ProColors.Primary,
                    )
                }
                LinearProgressIndicator(
                    progress = { ratio },
                    color = if (tournament.registeredByMe) ProColors.Emerald else ProColors.Primary,
                    trackColor = ProColors.Surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
            }

            // Action Buttons
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ProColors.Primary),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Text(
                        text = if (tournament.matches.isNotEmpty()) "BXH & Lịch" else "Chi tiết",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Primary,
                        maxLines = 1,
                    )
                }
                if (canRegister) {
                    Button(
                        onClick = onOpenRegister,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Text("Đăng ký đội", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                } else if (tournament.championName.isNotBlank()) {
                    Surface(
                        color = ProColors.AmberBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = "🏆 ${tournament.championName}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProColors.Amber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerTournamentDetailSheet(
    tournament: OwnerTournamentItem,
    onDismiss: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenCourt: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Mặc định mở thẳng tab BXH & Nhánh nếu giải đã có lịch đấu
    var selectedTab by remember(tournament.id) {
        mutableStateOf(if (tournament.matches.isNotEmpty()) "STANDINGS" else "TEAMS")
    }
    val isFull = tournament.registeredTeamsCount >= tournament.maxTeams
    val canRegister = tournament.status.equals("UPCOMING", ignoreCase = true) && !tournament.registeredByMe && !isFull

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Tournament Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF1D4ED8))
                        )
                    )
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val statusText = when (tournament.status.uppercase()) {
                            "ONGOING" -> "Đang diễn ra"
                            "ENDED" -> "Đã kết thúc"
                            else -> "Đang mở đăng ký"
                        }
                        ProStatusDotPill(
                            text = statusText,
                            dotColor = if (tournament.status.equals("ONGOING", true)) Color(0xFF34D399) else Color(0xFF93C5FD),
                            textColor = Color.White,
                            bgColor = Color.White.copy(alpha = 0.16f),
                        )
                        Text(
                            text = "${tournament.registeredTeamsCount}/${tournament.maxTeams} đội",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF93C5FD),
                        )
                    }
                    Text(
                        text = tournament.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenCourt() },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                            Text(
                                text = tournament.courtName,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = if (tournament.entryFee > 0) "Phí: ${tournament.entryFee.vnd()} đ" else "Miễn phí",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                        )
                    }

                    if (tournament.registeredByMe) {
                        Surface(
                            color = Color(0xFF10B981).copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "✓ Đội của bạn: ${tournament.myTeamName}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6EE7B7),
                                )
                                Text(
                                    text = if (tournament.myTeamFeePaid) "Đã đóng phí" else "Đóng tại quầy",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }
                    } else if (canRegister) {
                        Button(
                            onClick = onOpenRegister,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Đăng ký đội tham gia ngay", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                }
            }

            // 2. 3-Tab Switcher: BXH & Nhánh | Lịch & Tỉ số | Đội tham gia
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ProColors.Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        "STANDINGS" to "BXH & Nhánh",
                        "MATCHES" to "Lịch (${tournament.matches.size})",
                        "TEAMS" to "Đội (${tournament.registeredTeamsCount})",
                    ).forEach { (code, label) ->
                        val active = selectedTab == code
                        Surface(
                            color = if (active) ProColors.Primary else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { selectedTab = code },
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else ProColors.SubInk,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                            )
                        }
                    }
                }
            }

            // 3. Tab Body (Reusing full HLTV / World Cup Read-Only Components!)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    "STANDINGS" -> TournamentStandingsContent(
                        tournament = tournament,
                        onUpdateScore = null,
                    )

                    "MATCHES" -> TournamentMatchesContent(
                        tournament = tournament,
                        canManageSchedule = false,
                        onGenerateSchedule = null,
                        onAdvanceKnockout = null,
                        onUpdateScore = null,
                    )

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                        ) {
                            if (tournament.description.isNotBlank()) {
                                item {
                                    ProCard {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Thể lệ & Thông tin giải", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Ink)
                                            Text(tournament.description, fontSize = 12.5.sp, color = ProColors.SubInk)
                                            if (tournament.prizePool.isNotBlank()) {
                                                Text("Giải thưởng: ${tournament.prizePool}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Amber)
                                            }
                                        }
                                    }
                                }
                            }
                            if (tournament.teams.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "Chưa có đội đăng ký",
                                        subtitle = "Hãy là đội đầu tiên ghi danh tham gia giải đấu này!",
                                    )
                                }
                            } else {
                                items(tournament.teams.withIndex().toList(), key = { "cust_tm_${it.value.id}" }) { (idx, tm) ->
                                    val isMyTeam = tournament.registeredByMe && tm.teamName.equals(tournament.myTeamName, ignoreCase = true)
                                    ProCard(accentBorderColor = if (isMyTeam) ProColors.Emerald else null) {
                                        Row(
                                            Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isMyTeam) ProColors.EmeraldBg else ProColors.PrimarySoft),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    "${idx + 1}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isMyTeam) ProColors.Emerald else ProColors.Primary,
                                                )
                                            }
                                            Column(Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(tm.teamName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                                    if (isMyTeam) {
                                                        ProStatusDotPill("Đội của bạn", ProColors.Emerald, ProColors.Emerald, ProColors.EmeraldBg)
                                                    }
                                                }
                                                Text(
                                                    buildString {
                                                        if (tm.captainName.isNotBlank()) append("Đội trưởng: ${tm.captainName}")
                                                        if (tm.groupName.isNotBlank()) {
                                                            if (isNotEmpty()) append(" · ")
                                                            append("Bảng ${tm.groupName}")
                                                        }
                                                    }.ifBlank { "Đã ghi danh" },
                                                    fontSize = 11.5.sp,
                                                    color = ProColors.SubInk,
                                                )
                                            }
                                            if (tm.checkedIn) {
                                                Text("✓ Check-in", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Emerald)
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerTournamentRegisterSheet(
    tournament: OwnerTournamentItem,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (teamName: String, captainName: String, captainPhone: String, note: String, paymentMethod: String) -> Unit,
) {
    val currentUser by UserStore.currentUser.collectAsState()
    var teamName by remember { mutableStateOf("") }
    var captainName by remember { mutableStateOf(currentUser?.name.orEmpty()) }
    var captainPhone by remember { mutableStateOf(currentUser?.phone.orEmpty()) }
    var note by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(if (tournament.entryFee > 0) "WALLET" else "COUNTER") }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Đăng ký tham gia giải đấu", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ProColors.Ink)
            Surface(
                color = ProColors.Surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(tournament.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                    Text(
                        "${tournament.courtName} · Còn ${tournament.maxTeams - tournament.registeredTeamsCount} suất",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                    )
                    Text(
                        if (tournament.entryFee > 0) "Lệ phí: ${tournament.entryFee.vnd()} đ / đội" else "Lệ phí: Miễn phí",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Primary,
                    )
                }
            }

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                Surface(
                    color = ProColors.RoseBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = displayError,
                        color = ProColors.Rose,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it; localError = null },
                label = { Text("Tên đội bóng / VĐV *") },
                placeholder = { Text("VD: FC Sao Vàng") },
                isError = localError != null && teamName.trim().length < 2,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = captainName,
                    onValueChange = { captainName = it },
                    label = { Text("Đội trưởng") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = captainPhone,
                    onValueChange = { captainPhone = it },
                    label = { Text("Số điện thoại") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Màu áo / Ghi chú (tuỳ chọn)") },
                placeholder = { Text("VD: Áo đỏ, quần trắng") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (tournament.entryFee > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Phương thức đóng lệ phí", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ProColors.Ink)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "WALLET" to "Ví EasySport",
                            "COUNTER" to "Đóng tại quầy",
                        ).forEach { (code, label) ->
                            val active = paymentMethod == code
                            Surface(
                                onClick = { paymentMethod = code },
                                color = if (active) ProColors.PrimarySoft else ProColors.Surface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, if (active) ProColors.Primary else ProColors.Border),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) ProColors.Primary else ProColors.Ink,
                                    )
                                    Text(
                                        if (code == "WALLET") "Trừ ví & xác nhận ngay" else "Thanh toán khi check-in",
                                        fontSize = 10.5.sp,
                                        color = ProColors.Muted,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                enabled = !isSubmitting,
                onClick = {
                    if (teamName.trim().length < 2) {
                        localError = "Vui lòng nhập tên đội (tối thiểu 2 ký tự)."
                    } else {
                        onSubmit(
                            teamName.trim(),
                            captainName.trim(),
                            captainPhone.trim(),
                            note.trim(),
                            paymentMethod,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (isSubmitting) "Đang gửi đăng ký..." else "Xác nhận đăng ký đội",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                )
            }
        }
    }
}
