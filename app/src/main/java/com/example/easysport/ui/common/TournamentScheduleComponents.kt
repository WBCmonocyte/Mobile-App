package com.example.easysport.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.model.TournamentMatchItem
import com.example.easysport.ui.staff.EmptyStateCard
import kotlin.math.abs

private fun computeTeamForm(teamId: String, matches: List<TournamentMatchItem>): List<String> {
    if (teamId.isBlank()) return emptyList()
    return matches
        .filter {
            it.status.equals("FINISHED", ignoreCase = true) &&
                it.homeScore != null && it.awayScore != null &&
                (it.homeTeamId == teamId || it.awayTeamId == teamId)
        }
        .takeLast(5)
        .map { m ->
            val isHome = m.homeTeamId == teamId
            val myScore = if (isHome) m.homeScore!! else m.awayScore!!
            val oppScore = if (isHome) m.awayScore!! else m.homeScore!!
            when {
                myScore > oppScore -> "T"
                myScore < oppScore -> "B"
                else -> "H"
            }
        }
}

@Composable
private fun TeamFormBadges(
    form: List<String>,
    darkSurface: Boolean = false,
) {
    if (form.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        form.forEach { res ->
            val bg = when (res) {
                "T" -> Color(0xFF10B981)
                "B" -> Color(0xFFEF4444)
                else -> if (darkSurface) Color(0xFF64748B) else Color(0xFF94A3B8)
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = res,
                    color = Color.White,
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
            }
        }
    }
}

@Composable
private fun TeamMonogramBadge(
    teamName: String,
    size: Dp = 24.dp,
    muted: Boolean = false,
) {
    val clean = teamName.trim()
    val initials = remember(clean) {
        val rawParts = clean.split(" ").filter { it.isNotBlank() }
        // Bỏ tiền tố chung như "FC", "CLB", "Đội" để chữ viết tắt có ý nghĩa (VD: "FC Sao Vàng" -> "SV")
        val meaningful = rawParts.dropWhile {
            it.equals("fc", ignoreCase = true) ||
                it.equals("clb", ignoreCase = true) ||
                it.equals("đội", ignoreCase = true)
        }.ifEmpty { rawParts }
        when {
            meaningful.size >= 2 -> "${meaningful.first().first()}${meaningful.last().first()}".uppercase()
            meaningful.size == 1 && meaningful[0].length >= 2 -> meaningful[0].take(2).uppercase()
            meaningful.isNotEmpty() -> meaningful[0].uppercase()
            else -> "?"
        }
    }
    val isPlaceholder = clean.isEmpty() || clean.startsWith("Chờ") || clean.startsWith("Miễn")
    val bg = if (muted || isPlaceholder) Color(0xFFF1F5F9) else ProColors.PrimarySoft
    val fg = if (muted || isPlaceholder) ProColors.Muted else ProColors.Primary

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = fg,
            fontSize = (size.value * 0.38f).sp,
            lineHeight = (size.value * 0.38f).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
    }
}

@Composable
fun TournamentChampionBanner(
    tournament: OwnerTournamentItem,
    modifier: Modifier = Modifier,
) {
    if (tournament.championName.isBlank()) return
    val thirdPlaceName = remember(tournament.matches) {
        val tm = tournament.matches.firstOrNull {
            it.stage.equals("THIRD_PLACE", ignoreCase = true) && it.status.equals("FINISHED", ignoreCase = true)
        }
        if (tm != null && tm.homeScore != null && tm.awayScore != null) {
            if (tm.homeScore >= tm.awayScore) tm.homeTeamName else tm.awayTeamName
        } else ""
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF1D4ED8))
                )
            )
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B).copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "VÔ ĐỊCH · CHAMPION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFBBF24),
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = tournament.championName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (tournament.runnerUpName.isNotBlank() || thirdPlaceName.isNotBlank()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (tournament.runnerUpName.isNotBlank()) {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Text("🥈 Á quân", fontSize = 10.5.sp, color = Color(0xFFCBD5E1), fontWeight = FontWeight.SemiBold)
                                Text(
                                    tournament.runnerUpName,
                                    fontSize = 12.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (thirdPlaceName.isNotBlank()) {
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Text("🥉 Hạng Ba", fontSize = 10.5.sp, color = Color(0xFFFDE68A), fontWeight = FontWeight.SemiBold)
                                Text(
                                    thirdPlaceName,
                                    fontSize = 12.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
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
}

@Composable
fun TournamentStandingsContent(
    tournament: OwnerTournamentItem,
    onUpdateScore: ((matchId: String, homeScore: Int, awayScore: Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val grouped = remember(tournament.standings) {
        tournament.standings.groupBy { it.groupName.ifBlank { "A" } }
    }
    val knockoutMatches = remember(tournament.matches) {
        tournament.matches.filter { !it.stage.equals("GROUP", ignoreCase = true) }
    }
    val hasKnockoutMatches = knockoutMatches.isNotEmpty()
    var editingMatch by remember { mutableStateOf<TournamentMatchItem?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (tournament.championName.isNotBlank()) {
            item {
                TournamentChampionBanner(tournament = tournament)
            }
        }

        // 1. SƠ ĐỒ NHÁNH ĐẤU PLAYOFFS / KNOCKOUT (ngay trong tab BXH & Nhánh giống HLTV / LoL Esports)
        if (hasKnockoutMatches) {
            item {
                ProCard {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                                Text("Nhánh đấu Playoffs", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ProColors.Ink)
                            }
                            Text(
                                text = "Vuốt ngang · Bấm xem trận",
                                fontSize = 10.5.sp,
                                color = ProColors.Muted,
                            )
                        }
                        KnockoutBracketTreeView(
                            knockoutMatches = knockoutMatches,
                            onMatchClick = { m ->
                                if (onUpdateScore != null && m.homeTeamId.isNotBlank() && m.awayTeamId.isNotBlank()) {
                                    editingMatch = m
                                }
                            },
                        )
                    }
                }
            }
        }

        // 2. BẢNG XẾP HẠNG VÒNG BẢNG (hoặc BXH tổng)
        if (grouped.isEmpty() && !hasKnockoutMatches) {
            item {
                EmptyStateCard(
                    title = "Chưa có bảng xếp hạng & nhánh đấu",
                    subtitle = "Chuyển sang tab \"Lịch đấu\" và bấm \"Bốc thăm & Tạo lịch\" để chia bảng, tạo nhánh và bắt đầu tính điểm.",
                )
            }
        } else {
            val isGroupKnockout = tournament.formatType.equals("GROUP_KNOCKOUT", ignoreCase = true)
            grouped.forEach { (groupName, rows) ->
                item(key = "group_$groupName") {
                    ProCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (grouped.size == 1 && !isGroupKnockout) "Bảng xếp hạng tổng" else "Vòng bảng · Bảng $groupName",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = ProColors.Ink,
                                )
                                if (isGroupKnockout) {
                                    Surface(color = ProColors.EmeraldBg, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            text = "Top 2 → Playoffs",
                                            fontSize = 10.5.sp,
                                            color = ProColors.Emerald,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            // Table Header: # | Đội | Tr | HS | Đ
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ProColors.Surface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("#", Modifier.width(24.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, textAlign = TextAlign.Center)
                                Text("Đội tuyển", Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted)
                                Text("Tr", Modifier.width(26.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, textAlign = TextAlign.Center)
                                Text("HS", Modifier.width(34.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, textAlign = TextAlign.Center)
                                Text("Đ", Modifier.width(30.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary, textAlign = TextAlign.Center)
                            }
                            rows.forEachIndexed { idx, row ->
                                val isQualifying = isGroupKnockout && row.rank <= 2
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isQualifying) Color(0xFFF0FDF4) else Color.Transparent)
                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(22.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(if (isQualifying) ProColors.Emerald else Color.Transparent),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${row.rank}",
                                        modifier = Modifier.width(18.dp),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isQualifying) ProColors.Emerald else ProColors.SubInk,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    TeamMonogramBadge(teamName = row.teamName, size = 24.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = row.teamName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ProColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "${row.goalsFor}:${row.goalsAgainst}",
                                                fontSize = 10.5.sp,
                                                color = ProColors.Muted,
                                            )
                                            val form = remember(row.teamId, tournament.matches) {
                                                computeTeamForm(row.teamId, tournament.matches)
                                            }
                                            TeamFormBadges(form = form)
                                        }
                                    }
                                    Text("${row.played}", Modifier.width(26.dp), fontSize = 12.5.sp, color = ProColors.SubInk, textAlign = TextAlign.Center)
                                    val hsStr = if (row.goalDiff > 0) "+${row.goalDiff}" else "${row.goalDiff}"
                                    val hsColor = when {
                                        row.goalDiff > 0 -> ProColors.Emerald
                                        row.goalDiff < 0 -> ProColors.Rose
                                        else -> ProColors.Muted
                                    }
                                    Text(hsStr, Modifier.width(34.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = hsColor, textAlign = TextAlign.Center)
                                    Text(
                                        text = "${row.points}",
                                        modifier = Modifier.width(30.dp),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProColors.Primary,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                if (isGroupKnockout && idx == 1 && rows.size > 2) {
                                    HorizontalDivider(
                                        color = ProColors.Emerald.copy(alpha = 0.4f),
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingMatch != null) {
        val liveMatch = tournament.matches.firstOrNull { it.id == editingMatch!!.id } ?: editingMatch!!
        TournamentMatchDetailSheet(
            tournament = tournament,
            match = liveMatch,
            onDismiss = { editingMatch = null },
            onSaveScore = if (onUpdateScore != null) {
                { hs, aScore -> onUpdateScore(liveMatch.id, hs, aScore) }
            } else null,
        )
    }
}

@Composable
fun TournamentMatchesContent(
    tournament: OwnerTournamentItem,
    canManageSchedule: Boolean,
    onGenerateSchedule: (() -> Unit)? = null,
    onAdvanceKnockout: (() -> Unit)? = null,
    onUpdateScore: ((matchId: String, homeScore: Int, awayScore: Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var stageFilter by remember { mutableStateOf("ALL") }
    var editingMatch by remember { mutableStateOf<TournamentMatchItem?>(null) }
    var confirmRegenerate by remember { mutableStateOf(false) }
    var confirmAdvanceKnockout by remember { mutableStateOf(false) }

    val hasGroupMatches = remember(tournament.matches) {
        tournament.matches.any { it.stage.equals("GROUP", ignoreCase = true) }
    }
    val knockoutMatches = remember(tournament.matches) {
        tournament.matches.filter { !it.stage.equals("GROUP", ignoreCase = true) }
    }
    val hasKnockoutMatches = knockoutMatches.isNotEmpty()
    val anyMatchFinished = remember(tournament.matches) {
        tournament.matches.any { it.status.equals("FINISHED", ignoreCase = true) }
    }
    val anyKnockoutFinished = remember(knockoutMatches) {
        knockoutMatches.any { it.status.equals("FINISHED", ignoreCase = true) }
    }
    val showDrawButton = canManageSchedule && onGenerateSchedule != null && !anyMatchFinished
    val showPlayoffsButton = canManageSchedule &&
        tournament.formatType.equals("GROUP_KNOCKOUT", ignoreCase = true) &&
        hasGroupMatches &&
        onAdvanceKnockout != null &&
        !anyKnockoutFinished &&
        tournament.championName.isBlank()
    val distinctGroups = remember(tournament.matches) {
        tournament.matches.mapNotNull { it.groupName.takeIf { g -> g.isNotBlank() } }.distinct().sorted()
    }

    val filteredMatches = remember(tournament.matches, stageFilter) {
        when (stageFilter) {
            "ALL" -> tournament.matches
            "KNOCKOUT" -> knockoutMatches
            else -> tournament.matches.filter { it.stage.equals("GROUP", ignoreCase = true) && it.groupName == stageFilter }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (tournament.championName.isNotBlank()) {
            item {
                TournamentChampionBanner(tournament = tournament)
            }
        }

        if (showDrawButton || showPlayoffsButton) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showDrawButton && onGenerateSchedule != null) {
                        Button(
                            onClick = {
                                if (tournament.matches.isEmpty()) onGenerateSchedule() else confirmRegenerate = true
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (tournament.matches.isEmpty()) "Bốc thăm & Tạo lịch" else "Bốc thăm lại",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                    if (showPlayoffsButton && onAdvanceKnockout != null) {
                        OutlinedButton(
                            onClick = {
                                if (!hasKnockoutMatches) onAdvanceKnockout() else confirmAdvanceKnockout = true
                            },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProColors.Emerald),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ProColors.Emerald),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (hasKnockoutMatches) "Cập nhật Playoffs" else "Lên vòng Playoffs",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (tournament.matches.isNotEmpty()) {
            item {
                val filters = buildList {
                    add("ALL" to "Tất cả (${tournament.matches.size})")
                    if (hasKnockoutMatches) add("KNOCKOUT" to "Playoffs")
                    distinctGroups.forEach { g -> add(g to "Bảng $g") }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { (key, label) ->
                        val active = stageFilter == key
                        FilterChip(
                            selected = active,
                            onClick = { stageFilter = key },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ProColors.Primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }
        }

        if (tournament.matches.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Chưa có lịch thi đấu",
                    subtitle = if (canManageSchedule) {
                        "Khi đã ghi danh đủ đội (tối thiểu 2 đội, hoặc 4 đội với Vòng bảng + Knockout), bấm \"Bốc thăm & Tạo lịch\" phía trên."
                    } else {
                        "Chủ sân chưa bốc thăm & tạo lịch cho giải đấu này."
                    },
                )
            }
        } else if (filteredMatches.isNotEmpty()) {
            items(filteredMatches, key = { it.id }) { match ->
                TournamentMatchCard(
                    match = match,
                    onClick = {
                        if (match.homeTeamId.isNotBlank() && match.awayTeamId.isNotBlank()) {
                            editingMatch = match
                        }
                    },
                )
            }
        }
    }

    editingMatch?.let { m ->
        val liveMatch = tournament.matches.firstOrNull { it.id == m.id } ?: m
        TournamentMatchDetailSheet(
            tournament = tournament,
            match = liveMatch,
            onDismiss = { editingMatch = null },
            onSaveScore = if (onUpdateScore != null) {
                { hs, aScore -> onUpdateScore(liveMatch.id, hs, aScore) }
            } else null,
        )
    }

    if (confirmRegenerate && onGenerateSchedule != null) {
        AlertDialog(
            onDismissRequest = { confirmRegenerate = false },
            containerColor = Color.White,
            title = { Text("Bốc thăm & tạo lịch lại?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink) },
            text = {
                Text(
                    "Toàn bộ lịch thi đấu và tỉ số đã nhập của giải này sẽ bị xóa để chia lại bảng & lịch mới (danh sách đội đăng ký vẫn được giữ nguyên).",
                    fontSize = 13.sp,
                    color = ProColors.SubInk,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmRegenerate = false
                        onGenerateSchedule()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Rose),
                ) { Text("Bốc thăm lại", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRegenerate = false }) { Text("Hủy") }
            },
        )
    }

    if (confirmAdvanceKnockout && onAdvanceKnockout != null) {
        AlertDialog(
            onDismissRequest = { confirmAdvanceKnockout = false },
            containerColor = Color.White,
            title = { Text("Cập nhật lại nhánh Playoffs?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink) },
            text = {
                Text(
                    "Kết quả Vòng bảng vẫn giữ nguyên, nhưng các trận Bán kết / Chung kết hiện tại sẽ được tạo lại theo Top 2 mới nhất của BXH.",
                    fontSize = 13.sp,
                    color = ProColors.SubInk,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmAdvanceKnockout = false
                        onAdvanceKnockout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) { Text("Cập nhật", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmAdvanceKnockout = false }) { Text("Hủy") }
            },
        )
    }
}

/**
 * Sơ đồ cây nhánh đấu ngang kiểu HLTV / Liquipedia / LoL Esports:
 * Tứ kết (4) ──▶ Bán kết (2) ──▶ Chung kết (1) + Tranh hạng 3
 */
@Composable
private fun KnockoutBracketTreeView(
    knockoutMatches: List<TournamentMatchItem>,
    onMatchClick: (TournamentMatchItem) -> Unit,
) {
    val quarters = remember(knockoutMatches) { knockoutMatches.filter { it.stage.equals("QUARTER", ignoreCase = true) } }
    val semis = remember(knockoutMatches) { knockoutMatches.filter { it.stage.equals("SEMI", ignoreCase = true) } }
    val finalMatch = remember(knockoutMatches) { knockoutMatches.firstOrNull { it.stage.equals("FINAL", ignoreCase = true) } }
    val thirdMatch = remember(knockoutMatches) { knockoutMatches.firstOrNull { it.stage.equals("THIRD_PLACE", ignoreCase = true) } }

    val nodeWidth = 182.dp
    val nodeHeight = 92.dp
    val baseGap = 14.dp
    val connectorWidth = 26.dp

    // Tính chiều cao tổng cột đầu tiên để căn giữa các cột sau chuẩn xác như cây nhánh
    val totalBracketHeight = when {
        quarters.isNotEmpty() -> (nodeHeight * 4) + (baseGap * 3)
        semis.isNotEmpty() -> (nodeHeight * 2) + baseGap
        else -> nodeHeight + 16.dp
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // CỘT 1: TỨ KẾT (nếu có)
            if (quarters.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BracketColumnHeader("TỨ KẾT", ProColors.Sky, ProColors.SkyBg)
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.height(totalBracketHeight),
                        verticalArrangement = Arrangement.spacedBy(baseGap),
                    ) {
                        quarters.forEach { m ->
                            BracketMatchNode(
                                match = m,
                                width = nodeWidth,
                                height = nodeHeight,
                                onClick = { onMatchClick(m) },
                            )
                        }
                    }
                }
                if (semis.isNotEmpty()) {
                    Column {
                        Spacer(Modifier.height(30.dp))
                        BracketConnectorColumn(
                            pairCount = 2,
                            totalHeight = totalBracketHeight,
                            width = connectorWidth,
                        )
                    }
                }
            }

            // CỘT 2: BÁN KẾT (nếu có)
            if (semis.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BracketColumnHeader("BÁN KẾT", Color(0xFF4F46E5), Color(0xFFEEF2FF))
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.height(totalBracketHeight),
                        verticalArrangement = Arrangement.SpaceAround,
                    ) {
                        semis.forEach { m ->
                            BracketMatchNode(
                                match = m,
                                width = nodeWidth,
                                height = nodeHeight,
                                onClick = { onMatchClick(m) },
                            )
                        }
                    }
                }
                if (finalMatch != null) {
                    Column {
                        Spacer(Modifier.height(30.dp))
                        BracketConnectorColumn(
                            pairCount = 1,
                            totalHeight = totalBracketHeight,
                            width = connectorWidth,
                        )
                    }
                }
            }

            // CỘT 3: CHUNG KẾT (căn giữa chuẩn xác với nhánh Bán kết)
            if (finalMatch != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BracketColumnHeader("CHUNG KẾT", Color(0xFFB45309), Color(0xFFFEF3C7))
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.height(totalBracketHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        BracketMatchNode(
                            match = finalMatch,
                            width = nodeWidth,
                            height = nodeHeight,
                            isFinal = true,
                            onClick = { onMatchClick(finalMatch) },
                        )
                    }
                }
            }
        }

        // Trận Tranh hạng 3 đặt gọn bên dưới nhánh chính (không bao giờ bị cắt chữ)
        if (thirdMatch != null) {
            HorizontalDivider(color = ProColors.Border)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BracketColumnHeader("TRANH HẠNG 3", ProColors.Amber, ProColors.AmberBg)
                TournamentMatchCard(
                    match = thirdMatch,
                    onClick = { onMatchClick(thirdMatch) },
                )
            }
        }
    }
}

@Composable
private fun BracketColumnHeader(title: String, textColor: Color, bgColor: Color) {
    Surface(color = bgColor, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun BracketConnectorColumn(
    pairCount: Int,
    totalHeight: Dp,
    width: Dp,
) {
    val lineColor = Color(0xFFCBD5E1)
    Canvas(modifier = Modifier.width(width).height(totalHeight)) {
        val stroke = 2.dp.toPx()
        val midX = size.width * 0.5f
        val segH = size.height / pairCount
        for (i in 0 until pairCount) {
            val topY = segH * i + segH * 0.25f
            val botY = segH * i + segH * 0.75f
            val centerY = segH * i + segH * 0.5f
            // Nhánh trên ngang ra giữa
            drawLine(lineColor, Offset(0f, topY), Offset(midX, topY), stroke)
            // Nhánh dưới ngang ra giữa
            drawLine(lineColor, Offset(0f, botY), Offset(midX, botY), stroke)
            // Trục dọc nối 2 nhánh
            drawLine(lineColor, Offset(midX, topY), Offset(midX, botY), stroke)
            // Nhánh kết quả đi vào cột tiếp theo
            drawLine(lineColor, Offset(midX, centerY), Offset(size.width, centerY), stroke)
        }
    }
}

@Composable
private fun BracketMatchNode(
    match: TournamentMatchItem,
    width: Dp,
    height: Dp,
    isFinal: Boolean = false,
    onClick: () -> Unit,
) {
    val isFinished = match.status.equals("FINISHED", ignoreCase = true)
    val isPlayable = match.homeTeamId.isNotBlank() && match.awayTeamId.isNotBlank()
    val homeWon = isFinished && (match.homeScore ?: 0) > (match.awayScore ?: 0)
    val awayWon = isFinished && (match.awayScore ?: 0) > (match.homeScore ?: 0)

    Surface(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .then(if (isPlayable) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (isFinal) 1.5.dp else 1.dp,
            color = if (isFinal) Color(0xFFF59E0B) else if (isFinished) ProColors.Primary.copy(alpha = 0.35f) else ProColors.Border,
        ),
        shadowElevation = if (isFinal) 3.dp else 1.dp,
    ) {
        Column(Modifier.fillMaxSize()) {
            if (match.scheduledAt.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ProColors.Surface)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = match.scheduledAt,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProColors.SubInk,
                    )
                    Text(
                        text = if (isFinished) "FT" else "Sắp đá",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFinished) ProColors.Emerald else ProColors.Primary,
                    )
                }
                HorizontalDivider(color = ProColors.Border, thickness = 0.6.dp)
            }
            BracketTeamRow(
                teamName = match.homeTeamName,
                score = if (isFinished) match.homeScore else null,
                isWinner = homeWon,
                isLoser = awayWon,
                isPlaceholder = match.homeTeamId.isBlank(),
                modifier = Modifier.weight(1f),
            )
            HorizontalDivider(color = ProColors.Border, thickness = 0.8.dp)
            BracketTeamRow(
                teamName = match.awayTeamName,
                score = if (isFinished) match.awayScore else null,
                isWinner = awayWon,
                isLoser = homeWon,
                isPlaceholder = match.awayTeamId.isBlank(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BracketTeamRow(
    teamName: String,
    score: Int?,
    isWinner: Boolean,
    isLoser: Boolean,
    isPlaceholder: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isWinner) Color(0xFFF0FDF4) else Color.Transparent)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TeamMonogramBadge(
            teamName = teamName,
            size = 20.dp,
            muted = isLoser || isPlaceholder,
        )
        Text(
            text = teamName,
            modifier = Modifier.weight(1f),
            fontSize = 11.5.sp,
            fontWeight = if (isWinner) FontWeight.ExtraBold else FontWeight.Medium,
            color = when {
                isWinner -> ProColors.Ink
                isLoser || isPlaceholder -> ProColors.Muted
                else -> ProColors.Ink
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    when {
                        isWinner -> ProColors.Emerald
                        score != null -> ProColors.Surface
                        else -> Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = score?.toString() ?: "–",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = when {
                    isWinner -> Color.White
                    score != null -> ProColors.SubInk
                    else -> ProColors.Muted
                },
            )
        }
    }
}

@Composable
private fun TournamentMatchCard(
    match: TournamentMatchItem,
    onClick: () -> Unit,
) {
    val isFinished = match.status.equals("FINISHED", ignoreCase = true)
    val isPlayable = match.homeTeamId.isNotBlank() && match.awayTeamId.isNotBlank()
    val homeWon = isFinished && (match.homeScore ?: 0) > (match.awayScore ?: 0)
    val awayWon = isFinished && (match.awayScore ?: 0) > (match.homeScore ?: 0)

    val (stageLabel, stageColor, stageBg) = when (match.stage.uppercase()) {
        "FINAL" -> Triple("Chung kết", Color(0xFFB45309), Color(0xFFFEF3C7))
        "THIRD_PLACE" -> Triple("Tranh hạng 3", ProColors.Amber, ProColors.AmberBg)
        "SEMI" -> Triple("Bán kết", Color(0xFF4F46E5), Color(0xFFEEF2FF))
        "QUARTER" -> Triple("Tứ kết", ProColors.Sky, ProColors.SkyBg)
        else -> Triple(
            if (match.groupName.isNotBlank()) "Bảng ${match.groupName} · Lượt ${match.roundNumber}" else "Vòng ${match.roundNumber}",
            ProColors.Primary,
            ProColors.PrimarySoft,
        )
    }

    ProCard(
        accentBorderColor = if (match.stage.equals("FINAL", ignoreCase = true)) Color(0xFFF59E0B) else null,
        onClick = if (isPlayable) onClick else null,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = stageBg, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = stageLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = stageColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    if (match.scheduledAt.isNotBlank()) {
                        Text(
                            text = match.scheduledAt,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProColors.SubInk,
                        )
                    }
                }
                Text(
                    text = when {
                        isFinished -> "FT · Chi tiết"
                        isPlayable -> "Xem trận"
                        else -> "Chờ đội vòng trước"
                    },
                    fontSize = 11.sp,
                    color = if (isFinished) ProColors.Emerald else if (isPlayable) ProColors.Primary else ProColors.Muted,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // 3 cột đối xứng kiểu HLTV / FotMob kèm logo monogram
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = match.homeTeamName,
                        modifier = Modifier.weight(1f, fill = false),
                        textAlign = TextAlign.End,
                        fontSize = 13.sp,
                        fontWeight = if (homeWon) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (homeWon) ProColors.Emerald else if (match.homeTeamId.isBlank()) ProColors.Muted else ProColors.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    TeamMonogramBadge(teamName = match.homeTeamName, size = 24.dp, muted = awayWon)
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFinished) ProColors.Primary else ProColors.Surface,
                    modifier = Modifier.widthIn(min = 62.dp),
                ) {
                    Text(
                        text = if (isFinished && match.homeScore != null && match.awayScore != null) {
                            "${match.homeScore} - ${match.awayScore}"
                        } else {
                            "VS"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isFinished) Color.White else ProColors.SubInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    TeamMonogramBadge(teamName = match.awayTeamName, size = 24.dp, muted = homeWon)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = match.awayTeamName,
                        modifier = Modifier.weight(1f, fill = false),
                        textAlign = TextAlign.Start,
                        fontSize = 13.sp,
                        fontWeight = if (awayWon) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (awayWon) ProColors.Emerald else if (match.awayTeamId.isBlank()) ProColors.Muted else ProColors.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TournamentMatchDetailSheet(
    tournament: OwnerTournamentItem,
    match: TournamentMatchItem,
    onDismiss: () -> Unit,
    onSaveScore: ((homeScore: Int, awayScore: Int) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showScoreDialog by remember { mutableStateOf(false) }

    val isFinished = match.status.equals("FINISHED", ignoreCase = true)
    val isPlayable = match.homeTeamId.isNotBlank() && match.awayTeamId.isNotBlank()
    val homeWon = isFinished && (match.homeScore ?: 0) > (match.awayScore ?: 0)
    val awayWon = isFinished && (match.awayScore ?: 0) > (match.homeScore ?: 0)

    val homeTeam = remember(tournament.teams, match.homeTeamId) {
        tournament.teams.firstOrNull { it.id == match.homeTeamId }
    }
    val awayTeam = remember(tournament.teams, match.awayTeamId) {
        tournament.teams.firstOrNull { it.id == match.awayTeamId }
    }
    val homeStanding = remember(tournament.standings, match.homeTeamId) {
        tournament.standings.firstOrNull { it.teamId == match.homeTeamId }
    }
    val awayStanding = remember(tournament.standings, match.awayTeamId) {
        tournament.standings.firstOrNull { it.teamId == match.awayTeamId }
    }

    val stageLabel = when (match.stage.uppercase()) {
        "FINAL" -> "Chung kết"
        "THIRD_PLACE" -> "Tranh hạng 3"
        "SEMI" -> "Bán kết"
        "QUARTER" -> "Tứ kết"
        else -> if (match.groupName.isNotBlank()) "Bảng ${match.groupName} · Lượt ${match.roundNumber}" else "Vòng ${match.roundNumber}"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. HERO SCOREBOARD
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Giải & Vòng đấu
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "${tournament.title} · $stageLabel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }

                    // 3 cột trung tâm: Đội nhà | Tỉ số lớn | Đội khách
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TeamMonogramBadge(teamName = match.homeTeamName, size = 46.dp, muted = awayWon)
                            Text(
                                text = match.homeTeamName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (homeWon) Color(0xFF6EE7B7) else Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (homeStanding != null) {
                                Text(
                                    text = "#${homeStanding.rank} · ${homeStanding.points}đ",
                                    fontSize = 11.sp,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                )
                            }
                            TeamFormBadges(
                                form = remember(match.homeTeamId, tournament.matches) {
                                    computeTeamForm(match.homeTeamId, tournament.matches)
                                },
                                darkSurface = true,
                            )
                        }

                        Column(
                            modifier = Modifier.widthIn(min = 86.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (isFinished && match.homeScore != null && match.awayScore != null) {
                                    "${match.homeScore} - ${match.awayScore}"
                                } else {
                                    "VS"
                                },
                                fontSize = if (isFinished) 28.sp else 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Surface(
                                color = if (isFinished) Color(0xFF10B981).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (isFinished) "KẾT THÚC" else "SẮP ĐÁ",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isFinished) Color(0xFF6EE7B7) else Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TeamMonogramBadge(teamName = match.awayTeamName, size = 46.dp, muted = homeWon)
                            Text(
                                text = match.awayTeamName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (awayWon) Color(0xFF6EE7B7) else Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (awayStanding != null) {
                                Text(
                                    text = "#${awayStanding.rank} · ${awayStanding.points}đ",
                                    fontSize = 11.sp,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                )
                            }
                            TeamFormBadges(
                                form = remember(match.awayTeamId, tournament.matches) {
                                    computeTeamForm(match.awayTeamId, tournament.matches)
                                },
                                darkSurface = true,
                            )
                        }
                    }

                    // Ngày giờ & Địa điểm
                    if (match.scheduledAt.isNotBlank() || tournament.courtName.isNotBlank()) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (match.scheduledAt.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                                    Text(match.scheduledAt, fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Medium, maxLines = 1)
                                }
                            }
                            if (tournament.courtName.isNotBlank()) {
                                Row(
                                    modifier = Modifier.weight(1f, fill = false),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                                    Text(
                                        tournament.courtName,
                                        fontSize = 11.5.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. SO SÁNH CHỈ SỐ & ĐỐI ĐẦU
            if (homeStanding != null && awayStanding != null) {
                val homeWinRate = if (homeStanding.played > 0) (homeStanding.won * 100 / homeStanding.played) else 0
                val awayWinRate = if (awayStanding.played > 0) (awayStanding.won * 100 / awayStanding.played) else 0
                val homeGd = homeStanding.goalsFor - homeStanding.goalsAgainst
                val awayGd = awayStanding.goalsFor - awayStanding.goalsAgainst
                val prevH2H = remember(tournament.matches, match.id, match.homeTeamId, match.awayTeamId) {
                    tournament.matches.filter { m ->
                        m.id != match.id &&
                            m.status.equals("FINISHED", ignoreCase = true) &&
                            ((m.homeTeamId == match.homeTeamId && m.awayTeamId == match.awayTeamId) ||
                                (m.homeTeamId == match.awayTeamId && m.awayTeamId == match.homeTeamId))
                    }
                }
                ProCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("So sánh chỉ số & Đối đầu", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ProColors.Ink)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(ProColors.Primary))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(ProColors.Emerald))
                            }
                        }
                        MatchStatBarRow("Điểm số", homeStanding.points, awayStanding.points, "${homeStanding.points}", "${awayStanding.points}")
                        MatchStatBarRow("Bàn thắng", homeStanding.goalsFor, awayStanding.goalsFor, "${homeStanding.goalsFor}", "${awayStanding.goalsFor}")
                        MatchStatBarRow(
                            "Hiệu số (HS)",
                            (homeGd + 20).coerceAtLeast(1),
                            (awayGd + 20).coerceAtLeast(1),
                            if (homeGd > 0) "+$homeGd" else "$homeGd",
                            if (awayGd > 0) "+$awayGd" else "$awayGd",
                        )
                        MatchStatBarRow("Tỉ lệ thắng", homeWinRate, awayWinRate, "$homeWinRate%", "$awayWinRate%")
                        if (prevH2H.isNotEmpty()) {
                            HorizontalDivider(color = ProColors.Border)
                            Text("Lịch sử gặp nhau trong giải", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                            prevH2H.forEach { pm ->
                                Surface(
                                    color = ProColors.Surface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "${pm.homeTeamName}  ${pm.homeScore} - ${pm.awayScore}  ${pm.awayTeamName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ProColors.Ink,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. THÔNG TIN ĐỘI TRƯỞNG & MÀU ÁO
            if (homeTeam != null || awayTeam != null) {
                ProCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Thông tin 2 đội thi đấu", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ProColors.Ink)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MatchTeamInfoBox(
                                teamName = match.homeTeamName,
                                accentColor = ProColors.Primary,
                                captain = homeTeam?.captainName.orEmpty(),
                                phone = homeTeam?.captainPhone.orEmpty(),
                                note = homeTeam?.note.orEmpty(),
                                checkedIn = homeTeam?.checkedIn == true,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            MatchTeamInfoBox(
                                teamName = match.awayTeamName,
                                accentColor = ProColors.Emerald,
                                captain = awayTeam?.captainName.orEmpty(),
                                phone = awayTeam?.captainPhone.orEmpty(),
                                note = awayTeam?.note.orEmpty(),
                                checkedIn = awayTeam?.checkedIn == true,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            }

            // 4. NÚT CẬP NHẬT TỈ SỐ (chỉ hiện với Chủ sân / Nhân viên)
            if (isPlayable && onSaveScore != null) {
                Button(
                    onClick = { showScoreDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Icon(Icons.Rounded.SportsScore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isFinished) "Chỉnh sửa tỉ số trận đấu" else "Nhập tỉ số trận đấu",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }

    if (showScoreDialog && onSaveScore != null) {
        MatchScoreDialog(
            match = match,
            onDismiss = { showScoreDialog = false },
            onSave = { hs, aScore ->
                showScoreDialog = false
                onSaveScore(hs, aScore)
            },
        )
    }
}

@Composable
private fun MatchStatBarRow(
    label: String,
    leftNum: Int,
    rightNum: Int,
    leftText: String,
    rightText: String,
) {
    val total = (leftNum + rightNum).coerceAtLeast(1)
    val leftRatio = (leftNum.toFloat() / total.toFloat()).coerceIn(0.08f, 0.92f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(leftText, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = ProColors.Primary)
            Text(label, fontSize = 11.5.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
            Text(rightText, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = ProColors.Emerald)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(ProColors.Surface),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(leftRatio)
                    .fillMaxHeight()
                    .background(ProColors.Primary),
            )
            Box(
                modifier = Modifier
                    .weight(1f - leftRatio)
                    .fillMaxHeight()
                    .background(ProColors.Emerald),
            )
        }
    }
}

@Composable
private fun MatchStatCompareRow(label: String, leftVal: String, rightVal: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(leftVal, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Primary, modifier = Modifier.width(64.dp), textAlign = TextAlign.Start)
        Text(label, fontSize = 12.sp, color = ProColors.SubInk, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(rightVal, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Primary, modifier = Modifier.width(64.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun MatchTeamInfoBox(
    teamName: String,
    accentColor: Color,
    captain: String,
    phone: String,
    note: String,
    checkedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ProColors.Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ProColors.Border),
        modifier = modifier,
    ) {
        Column(
            Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(accentColor))
                Text(teamName, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = ProColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (captain.isNotBlank()) {
                Text("ĐT: $captain", fontSize = 11.sp, color = ProColors.SubInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (phone.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(11.dp))
                    Text(phone, fontSize = 11.sp, color = ProColors.Primary, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
            if (note.isNotBlank()) {
                Text(note, fontSize = 10.5.sp, color = ProColors.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.weight(1f, fill = false))
            Surface(
                color = if (checkedIn) ProColors.EmeraldBg else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = if (checkedIn) "✓ Đã check-in" else "Chưa check-in",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (checkedIn) ProColors.Emerald else ProColors.SubInk,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun MatchScoreDialog(
    match: TournamentMatchItem,
    onDismiss: () -> Unit,
    onSave: (homeScore: Int, awayScore: Int) -> Unit,
) {
    var homeScore by remember(match.id) { mutableIntStateOf(match.homeScore ?: 0) }
    var awayScore by remember(match.id) { mutableIntStateOf(match.awayScore ?: 0) }
    val isKnockout = !match.stage.equals("GROUP", ignoreCase = true)
    val invalidTie = isKnockout && homeScore == awayScore

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.SportsScore, contentDescription = null, tint = ProColors.Primary)
                Text("Cập nhật tỉ số", fontWeight = FontWeight.Bold, fontSize = 16.5.sp, color = ProColors.Ink)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ScoreStepperRow(
                    teamName = match.homeTeamName,
                    score = homeScore,
                    onDec = { if (homeScore > 0) homeScore-- },
                    onInc = { homeScore++ },
                )
                HorizontalDivider(color = ProColors.Border)
                ScoreStepperRow(
                    teamName = match.awayTeamName,
                    score = awayScore,
                    onDec = { if (awayScore > 0) awayScore-- },
                    onInc = { awayScore++ },
                )
                if (invalidTie) {
                    Text(
                        text = "Trận loại trực tiếp cần phân thắng bại (nhập tỉ số sau luân lưu nếu hòa).",
                        fontSize = 12.sp,
                        color = ProColors.Rose,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(homeScore, awayScore) },
                enabled = !invalidTie,
                colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
            ) {
                Text("Lưu tỉ số", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

@Composable
private fun ScoreStepperRow(
    teamName: String,
    score: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TeamMonogramBadge(teamName = teamName, size = 28.dp)
            Text(
                text = teamName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ProColors.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = onDec, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "Giảm", modifier = Modifier.size(18.dp))
            }
            Text(
                text = "$score",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = ProColors.Primary,
                modifier = Modifier.width(30.dp),
                textAlign = TextAlign.Center,
            )
            FilledTonalIconButton(onClick = onInc, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Tăng", modifier = Modifier.size(18.dp))
            }
        }
    }
}
