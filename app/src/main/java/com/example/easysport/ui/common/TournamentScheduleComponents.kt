package com.example.easysport.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SportsScore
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
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.model.TournamentMatchItem
import com.example.easysport.data.model.TournamentStandingRow
import com.example.easysport.ui.staff.EmptyStateCard

@Composable
fun TournamentChampionBanner(
    championName: String,
    runnerUpName: String,
    modifier: Modifier = Modifier,
) {
    if (championName.isBlank()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF3C7)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "NHÀ VÔ ĐỊCH GIẢI ĐẤU",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFB45309),
                    letterSpacing = 0.6.sp,
                )
                Text(
                    text = championName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ProColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (runnerUpName.isNotBlank()) {
                    Text(
                        text = "Á quân: $runnerUpName",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentStandingsContent(
    tournament: OwnerTournamentItem,
    modifier: Modifier = Modifier,
) {
    val grouped = remember(tournament.standings) {
        tournament.standings.groupBy { it.groupName.ifBlank { "A" } }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (tournament.championName.isNotBlank()) {
            item {
                TournamentChampionBanner(
                    championName = tournament.championName,
                    runnerUpName = tournament.runnerUpName,
                )
            }
        }
        if (grouped.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Chưa có bảng xếp hạng",
                    subtitle = if (tournament.formatType == "KNOCKOUT") {
                        "Thể thức Loại trực tiếp không dùng bảng điểm — xem trực tiếp tại tab Lịch & Tỉ số."
                    } else {
                        "Hãy bấm \"Bốc thăm & Tạo lịch\" ở tab Lịch & Tỉ số để chia bảng và bắt đầu tính điểm."
                    },
                )
            }
        } else {
            val isGroupKnockout = tournament.formatType.equals("GROUP_KNOCKOUT", ignoreCase = true)
            grouped.forEach { (groupName, rows) ->
                item(key = "group_$groupName") {
                    ProCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (grouped.size == 1 && !isGroupKnockout) "Bảng xếp hạng tổng" else "Bảng $groupName",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = ProColors.Ink,
                                )
                                if (isGroupKnockout) {
                                    Text(
                                        text = "Top 2 vào Knockout",
                                        fontSize = 11.sp,
                                        color = ProColors.Emerald,
                                        fontWeight = FontWeight.SemiBold,
                                    )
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
                                Text("Đội bóng", Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted)
                                Text("Tr", Modifier.width(28.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, textAlign = TextAlign.Center)
                                Text("HS", Modifier.width(34.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Muted, textAlign = TextAlign.Center)
                                Text("Đ", Modifier.width(32.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary, textAlign = TextAlign.Center)
                            }
                            rows.forEach { row ->
                                val isQualifying = isGroupKnockout && row.rank <= 2
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isQualifying) Color(0xFFF0FDF4) else Color.Transparent)
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(18.dp)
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
                                    Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                                        Text(
                                            text = row.teamName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ProColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${row.won}T · ${row.drawn}H · ${row.lost}B (${row.goalsFor}-${row.goalsAgainst})",
                                            fontSize = 10.5.sp,
                                            color = ProColors.Muted,
                                        )
                                    }
                                    Text("${row.played}", Modifier.width(28.dp), fontSize = 12.5.sp, color = ProColors.SubInk, textAlign = TextAlign.Center)
                                    val hsStr = if (row.goalDiff > 0) "+${row.goalDiff}" else "${row.goalDiff}"
                                    Text(hsStr, Modifier.width(34.dp), fontSize = 12.5.sp, color = ProColors.SubInk, textAlign = TextAlign.Center)
                                    Text(
                                        text = "${row.points}",
                                        modifier = Modifier.width(32.dp),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProColors.Primary,
                                        textAlign = TextAlign.Center,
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

@Composable
fun TournamentMatchesContent(
    tournament: OwnerTournamentItem,
    canManageSchedule: Boolean,
    onGenerateSchedule: (() -> Unit)? = null,
    onAdvanceKnockout: (() -> Unit)? = null,
    onUpdateScore: (matchId: String, homeScore: Int, awayScore: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var stageFilter by remember { mutableStateOf("ALL") }
    var editingMatch by remember { mutableStateOf<TournamentMatchItem?>(null) }

    val hasGroupMatches = remember(tournament.matches) {
        tournament.matches.any { it.stage.equals("GROUP", ignoreCase = true) }
    }
    val hasKnockoutMatches = remember(tournament.matches) {
        tournament.matches.any { !it.stage.equals("GROUP", ignoreCase = true) }
    }
    val distinctGroups = remember(tournament.matches) {
        tournament.matches.mapNotNull { it.groupName.takeIf { g -> g.isNotBlank() } }.distinct().sorted()
    }

    val filteredMatches = remember(tournament.matches, stageFilter) {
        when (stageFilter) {
            "ALL" -> tournament.matches
            "KNOCKOUT" -> tournament.matches.filter { !it.stage.equals("GROUP", ignoreCase = true) }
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
                TournamentChampionBanner(
                    championName = tournament.championName,
                    runnerUpName = tournament.runnerUpName,
                )
            }
        }

        if (canManageSchedule && onGenerateSchedule != null) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onGenerateSchedule,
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
                    if (tournament.formatType.equals("GROUP_KNOCKOUT", ignoreCase = true) && hasGroupMatches && onAdvanceKnockout != null) {
                        OutlinedButton(
                            onClick = onAdvanceKnockout,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProColors.Emerald),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ProColors.Emerald),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (hasKnockoutMatches) "Cập nhật Knockout" else "Lên vòng Knockout",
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
                    distinctGroups.forEach { g -> add(g to "Bảng $g") }
                    if (hasKnockoutMatches) add("KNOCKOUT" to "Loại trực tiếp")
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

        if (filteredMatches.isEmpty()) {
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
        } else {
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
        MatchScoreDialog(
            match = m,
            onDismiss = { editingMatch = null },
            onSave = { hs, aScore ->
                editingMatch = null
                onUpdateScore(m.id, hs, aScore)
            },
        )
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
                Surface(color = stageBg, shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = stageLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = stageColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = when {
                        isFinished -> "Kết thúc · Bấm sửa"
                        isPlayable -> "Bấm nhập tỉ số"
                        else -> "Chờ đội vòng trước"
                    },
                    fontSize = 11.sp,
                    color = if (isFinished) ProColors.Emerald else if (isPlayable) ProColors.Primary else ProColors.Muted,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // 3 cột đối xứng kiểu FotMob: Đội nhà | Tỉ số / VS | Đội khách
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = match.homeTeamName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                    fontSize = 13.5.sp,
                    fontWeight = if (homeWon) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (homeWon) ProColors.Emerald else if (match.homeTeamId.isBlank()) ProColors.Muted else ProColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFinished) ProColors.Primary else ProColors.Surface,
                    modifier = Modifier.widthIn(min = 66.dp),
                ) {
                    Text(
                        text = if (isFinished && match.homeScore != null && match.awayScore != null) {
                            "${match.homeScore}  -  ${match.awayScore}"
                        } else {
                            "VS"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isFinished) Color.White else ProColors.SubInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }

                Text(
                    text = match.awayTeamName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    fontSize = 13.5.sp,
                    fontWeight = if (awayWon) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (awayWon) ProColors.Emerald else if (match.awayTeamId.isBlank()) ProColors.Muted else ProColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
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
        Text(
            text = teamName,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = ProColors.Ink,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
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
