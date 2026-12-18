package com.example.easysport.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.ui.home.AppNotification
import com.example.easysport.ui.staff.EmptyStateCard

@Composable
fun RoleNotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    tint: Color = ProColors.Ink,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = if (unreadCount > 0) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                contentDescription = "Thông báo",
                tint = if (unreadCount > 0) ProColors.Primary else tint,
            )
        }
        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .defaultMinSize(minWidth = 17.dp, minHeight = 17.dp)
                    .clip(CircleShape)
                    .background(ProColors.Rose)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (unreadCount > 9) "9+" else "$unreadCount",
                    color = Color.White,
                    fontSize = 9.5.sp,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleNotificationInboxSheet(
    title: String,
    notifications: List<AppNotification>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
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
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ProColors.Ink)
                    Text(
                        if (unreadCount > 0) "$unreadCount thông báo chưa đọc" else "Bạn đã xem hết thông báo",
                        fontSize = 12.sp,
                        color = if (unreadCount > 0) ProColors.Primary else ProColors.Muted,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Đọc hết", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = ProColors.SubInk)
                    }
                }
            }

            if (isLoading && notifications.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ProColors.Primary)
                }
            } else if (notifications.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        title = "Chưa có thông báo nào",
                        subtitle = "Thông báo về ca trực, bàn giao két, đặt sân và giải đấu sẽ xuất hiện tại đây.",
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        RoleNotificationRowCard(
                            notif = notif,
                            onClick = {
                                if (!notif.isRead) onMarkRead(notif.id)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleNotificationRowCard(
    notif: AppNotification,
    onClick: () -> Unit,
) {
    val typeStr = notif.rawType.ifBlank { notif.type.name }
    val (icon, tint, bg) = when {
        typeStr.contains("SHIFT_REPORT_CONFIRMED", true) ->
            Triple(Icons.Rounded.CheckCircle, ProColors.Emerald, ProColors.EmeraldBg)
        typeStr.contains("SHIFT_REPORT_REJECTED", true) ->
            Triple(Icons.Rounded.ReportProblem, ProColors.Rose, ProColors.RoseBg)
        typeStr.contains("SHIFT_REPORT", true) ->
            Triple(Icons.Rounded.AccountBalanceWallet, ProColors.Amber, ProColors.AmberBg)
        typeStr.contains("SHIFT", true) ->
            Triple(Icons.Rounded.CalendarMonth, ProColors.Sky, ProColors.SkyBg)
        typeStr.contains("TOURNAMENT", true) ->
            Triple(Icons.Rounded.EmojiEvents, ProColors.Amber, ProColors.AmberBg)
        typeStr.contains("BOOKING", true) ->
            Triple(Icons.Rounded.SportsSoccer, ProColors.Emerald, ProColors.EmeraldBg)
        else ->
            Triple(Icons.Rounded.Notifications, ProColors.Primary, ProColors.PrimarySoft)
    }

    val timeShort = remember(notif.timeAgo, notif.createdAt) {
        notif.timeAgo.ifBlank { notif.createdAt.replace("T", " ").take(16) }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (notif.isRead) Color.White else Color(0xFFF0F7FF),
        border = BorderStroke(
            width = 1.dp,
            color = if (notif.isRead) ProColors.Border else ProColors.Primary.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = notif.title,
                        fontWeight = if (notif.isRead) FontWeight.SemiBold else FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = ProColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!notif.isRead) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ProColors.Primary),
                        )
                    }
                }
                Text(
                    text = notif.body,
                    fontSize = 12.sp,
                    color = ProColors.SubInk,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (timeShort.isNotBlank()) {
                    Text(
                        text = timeShort,
                        fontSize = 10.5.sp,
                        color = ProColors.Muted,
                    )
                }
            }
        }
    }
}
