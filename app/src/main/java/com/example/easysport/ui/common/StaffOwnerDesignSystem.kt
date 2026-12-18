package com.example.easysport.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.easysport.data.repository.AppLanguage
import com.example.easysport.data.repository.LanguageStore
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Bộ thành phần giao diện dùng chung cho Nhân viên & Chủ sân,
 * đồng bộ hoàn toàn bảng màu EasySport (`EsColors`) và header nhẹ nhàng của giao diện Khách hàng.
 */
object ProColors {
    val Canvas = EsColors.Surface
    val HeroStart = EsColors.Primary
    val HeroMid = Color(0xFF4472B4)
    val HeroEnd = Color(0xFF5683BC)
    val Primary = EsColors.Primary
    val PrimarySoft = EsColors.SurfaceTint
    val Ink = EsColors.Title
    val SubInk = Color(0xFF4B5E75)
    val Muted = EsColors.Body
    val Border = EsColors.Border
    val Surface = EsColors.Surface
    val Emerald = EsColors.Success
    val EmeraldBg = EsColors.SuccessBg
    val Amber = EsColors.Warning
    val AmberBg = EsColors.WarningBg
    val Rose = EsColors.Danger
    val RoseBg = Color(0xFFFDECEC)
    val Sky = EsColors.Primary
    val SkyBg = EsColors.SurfaceTint
    val Violet = Color(0xFF5B6CA8)
    val VioletBg = EsColors.SurfaceTint
}

val ProHeroBrush: Brush = Brush.linearGradient(
    colors = listOf(ProColors.HeroStart, ProColors.HeroMid, ProColors.HeroEnd)
)

@Composable
fun ProCard(
    modifier: Modifier = Modifier,
    accentBorderColor: Color? = null,
    containerColor: Color = Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val baseModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = baseModifier.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.5.dp,
        border = BorderStroke(1.dp, accentBorderColor ?: ProColors.Border),
    ) {
        Column(content = content)
    }
}

@Composable
fun ProStatusDotPill(
    text: String,
    dotColor: Color,
    textColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = clickableModifier,
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                color = textColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ProAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    bgColor: Color = ProColors.PrimarySoft,
    textColor: Color = ProColors.Primary,
) {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val initials = when {
        parts.isEmpty() -> "ES"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = textColor,
            fontSize = (size.value * 0.36f).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
fun ProTopBar(
    title: String,
    subtitle: String,
    @Suppress("UNUSED_PARAMETER") roleBadge: String = "",
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onBack: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    unreadNotificationCount: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val currentLang = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Surface(
                    color = EsColors.Surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProColors.Border.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("Quay lại", "Back"),
                            tint = EsColors.Title,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            } else {
                EsLogoMark(markSize = 38.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = EsColors.Title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = EsColors.Body,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (onNotificationsClick != null) {
                    RoleNotificationBellButton(
                        unreadCount = unreadNotificationCount,
                        onClick = onNotificationsClick,
                        modifier = Modifier.size(38.dp),
                    )
                }
                if (onProfileClick != null) {
                    Surface(
                        color = ProColors.PrimarySoft,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ProColors.Primary.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = tr("Tài khoản cá nhân", "Profile"),
                                tint = ProColors.Primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
                Box {
                    Surface(
                        color = EsColors.Surface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ProColors.Border.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { menuExpanded = true },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = EsColors.Primary,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = tr("Tùy chọn", "More options"),
                                    tint = EsColors.Title,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = Color.White,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = tr("Làm mới dữ liệu", "Refresh data"),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ProColors.Ink,
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                            },
                            enabled = !isRefreshing,
                            onClick = {
                                menuExpanded = false
                                onRefresh()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (currentLang == AppLanguage.VI) "Ngôn ngữ: Tiếng Việt → EN" else "Language: English → VI",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ProColors.Ink,
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = ProColors.Sky, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                menuExpanded = false
                                LanguageStore.toggle()
                            },
                        )
                        HorizontalDivider(color = ProColors.Border.copy(alpha = 0.7f))
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = tr("Đăng xuất", "Log out"),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EsColors.Danger,
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = EsColors.Danger, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                menuExpanded = false
                                onLogout()
                            },
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = EsColors.Border.copy(alpha = 0.75f))
    }
}

@Composable
fun EsSegmentedControl(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EsColors.Surface)
            .border(1.dp, EsColors.Border, RoundedCornerShape(12.dp))
            .padding(3.dp),
    ) {
        @Composable
        fun Segment(text: String, active: Boolean, onClick: () -> Unit, segModifier: Modifier) {
            Box(
                modifier = segModifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) Color.White else Color.Transparent)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    color = if (active) EsColors.Primary else EsColors.Body,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Segment(leftLabel, isLeftSelected, onSelectLeft, Modifier.weight(1f))
        Segment(rightLabel, !isLeftSelected, onSelectRight, Modifier.weight(1f))
    }
}

@Composable
fun ProKpiCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    ProCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                color = ProColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = ProColors.Muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ProSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = ProColors.Ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!actionText.isNullOrBlank() && onAction != null) {
            Text(
                text = actionText,
                color = ProColors.Primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }
    }
}

/**
 * Dải lịch 7 ngày (T2..CN) dạng ô vuông bo góc hiện đại,
 * dùng chung cho cả Chủ sân và Nhân viên, kết hợp với DatePickerDialog.
 */
@Composable
fun ProWeekDayStrip(
    weekMonday: LocalDate,
    selectedDateStr: String?,
    todayStr: String,
    dotColorForDate: (String) -> Color = { Color.Transparent },
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val weekdayLabels = remember { listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN") }
    val days = remember(weekMonday) {
        (0L..6L).map { offset ->
            val d = weekMonday.plusDays(offset)
            d to d.format(dateFmt)
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        days.forEachIndexed { idx, (date, dateStr) ->
            val isSelected = selectedDateStr == dateStr
            val isToday = dateStr == todayStr
            val dotColor = dotColorForDate(dateStr)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = weekdayLabels[idx],
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) ProColors.Primary else ProColors.Muted,
                    textAlign = TextAlign.Center,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                isSelected -> ProColors.Primary
                                isToday -> Color(0xFFF3F6FA)
                                else -> Color(0xFFF3F6FA)
                            }
                        )
                        .then(
                            if (isToday && !isSelected) {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = ProColors.Primary.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                            } else Modifier
                        )
                        .clickable { onSelectDate(dateStr) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            fontSize = 15.5.sp,
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) Color.White else ProColors.Ink,
                        )
                        if (dotColor != Color.Transparent) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else dotColor),
                            )
                        }
                    }
                }
            }
        }
    }
}
