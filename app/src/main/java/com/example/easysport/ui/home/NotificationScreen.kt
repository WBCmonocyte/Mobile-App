package com.example.easysport.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.TimerOff
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsMotion
import com.example.easysport.ui.common.EsTopBar
import com.example.easysport.ui.common.tr

enum class NotificationType {
    BOOKING, REMINDER, PAYMENT, PROMOTION, TOURNAMENT, EXPIRED, SYSTEM
}

data class AppNotification @JvmOverloads constructor(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val createdAt: String = "",
    val type: NotificationType,
    val isRead: Boolean = false,
    val targetBookingId: String? = null,
    val rawType: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    onOpenBooking: (String) -> Unit = {},
    onOpenTournaments: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenRecurring: () -> Unit = {},
    viewModel: NotificationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = NotificationViewModel.Factory()
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val notifications = (uiState as? NotifUiState.Success)?.items ?: emptyList()
    val hasUnread = notifications.any { !it.isRead }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            EsTopBar(
                title = tr("Thông báo", "Notifications"),
                onBack = onBack,
                trailing = {
                    AnimatedVisibility(
                        visible = hasUnread,
                        enter = scaleIn(tween(180)) + fadeIn(tween(180)),
                        exit = scaleOut(tween(150)) + fadeOut(tween(150)),
                    ) {
                        IconButton(onClick = { viewModel.markAllRead() }) {
                            Icon(
                                Icons.Outlined.DoneAll,
                                contentDescription = tr("Đã đọc tất cả", "Mark all read"),
                                tint = EsColors.Primary
                            )
                        }
                    }
                }
            )

            AnimatedContent(
                targetState = uiState,
                transitionSpec = { EsMotion.crossFadeTransform() },
                modifier = Modifier.weight(1f),
                label = "notifStateTransition"
            ) { state ->
                when (state) {
                    is NotifUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EsColors.Primary)
                        }
                    }

                    is NotifUiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = null,
                                    tint = EsColors.Body,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = state.message,
                                    color = EsColors.Body,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 32.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.retry() },
                                    colors = ButtonDefaults.buttonColors(containerColor = EsColors.Primary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(tr("Thử lại", "Retry"), color = Color.White)
                                }
                            }
                        }
                    }

                    is NotifUiState.Empty -> {
                        PullToRefreshBox(
                            isRefreshing = false,
                            onRefresh = { viewModel.load() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = EsColors.Body,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        tr("Bạn chưa có thông báo", "No notifications yet"),
                                        color = EsColors.Body,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    is NotifUiState.Success -> {
                        PullToRefreshBox(
                            isRefreshing = false,
                            onRefresh = { viewModel.load() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.items, key = { it.id }) { notif ->
                                    NotificationItem(
                                        notification = notif,
                                        modifier = Modifier.animateItem(),
                                        onClick = {
                                            viewModel.markRead(notif.id)
                                            when {
                                                notif.type == NotificationType.TOURNAMENT -> onOpenTournaments()
                                                notif.rawType == "WALLET_REFUND" -> onOpenWallet()
                                                notif.rawType.startsWith("RECURRING_") || notif.rawType == "WEATHER_POSTPONED" ->
                                                    onOpenRecurring()
                                                notif.targetBookingId != null -> onOpenBooking(notif.targetBookingId)
                                            }
                                        }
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
private fun NotificationItem(
    notification: AppNotification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, iconBg, iconTint) = when (notification.type) {
        NotificationType.BOOKING -> Triple(Icons.Outlined.SportsSoccer, EsColors.SurfaceTint, EsColors.Primary)
        NotificationType.REMINDER -> Triple(Icons.Outlined.ConfirmationNumber, EsColors.WarningBg, EsColors.Warning)
        NotificationType.PAYMENT -> Triple(Icons.Outlined.Payments, EsColors.SuccessBg, EsColors.Success)
        NotificationType.PROMOTION -> Triple(Icons.Outlined.LocalOffer, Color(0xFFFEECEC), Color(0xFFE53935))
        NotificationType.TOURNAMENT -> Triple(Icons.Outlined.EmojiEvents, Color(0xFFFFF8E1), Color(0xFFD97706))
        NotificationType.EXPIRED -> Triple(Icons.Outlined.TimerOff, Color(0xFFFEF2F2), EsColors.Danger)
        NotificationType.SYSTEM -> Triple(Icons.Outlined.Notifications, EsColors.Surface, EsColors.Title)
    }

    val itemBg by animateColorAsState(
        targetValue = if (notification.isRead) Color.White else EsColors.Surface.copy(alpha = 0.72f),
        animationSpec = tween(250),
        label = "notifItemBg"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(itemBg)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    color = EsColors.Title,
                    fontSize = 15.sp,
                    fontWeight = if (notification.isRead) FontWeight.SemiBold else FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AnimatedVisibility(
                    visible = !notification.isRead,
                    enter = scaleIn(tween(180)) + fadeIn(),
                    exit = scaleOut(tween(180)) + fadeOut(),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(8.dp)
                            .background(EsColors.Primary, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = notification.body,
                color = if (notification.isRead) EsColors.Body else EsColors.Title.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = notification.timeAgo,
                color = EsColors.Body.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NotificationPreview() {
    NotificationScreen(onBack = {})
}
