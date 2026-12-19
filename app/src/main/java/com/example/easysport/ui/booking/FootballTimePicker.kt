package com.example.easysport.ui.booking

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Session
import com.example.easysport.data.model.SlotAvailabilityStatus
import com.example.easysport.data.model.TimeSlot
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsMotion
import com.example.easysport.ui.common.LocalAppLanguage
import com.example.easysport.ui.common.tr

private val BookedSlotBg = Color(0xFFE7ECF3)
private val BookedSlotText = Color(0xFF64748B)

/**
 * Bộ chọn khung giờ thuê theo buổi (Sáng / Chiều / Tối) thống nhất với UI EasySport:
 * - Hàng tab chọn buổi có chiều cao đồng nhất và dòng riêng "Đã chọn X ca" cân đối bên dưới.
 * - Một khối lưới chọn ca duy nhất (2 cột thoáng mắt), phân biệt rõ Còn trống / Đã chọn / Đang giữ / Đã đặt.
 */
@Composable
fun FootballTimePicker(
    slots: List<TimeSlot>,
    selected: Set<String>,
    recurring: Boolean = false,
    onSelect: (Set<String>) -> Unit,
) {
    var session by remember { mutableStateOf(Session.MORNING) }
    val currentLang = LocalAppLanguage.current

    // 1. Chọn buổi: Sáng / Chiều / Tối
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Session.entries.forEach { item ->
            val active = session == item
            val sessionSlots = slots.filter { it.session == item }
            val countInSession = sessionSlots.count { it.label in selected && (recurring || it.isAvailable) }
            val sessionTitle = LanguageStore.sessionTitle(item, currentLang)
            val rangeLabel = if (sessionSlots.isNotEmpty()) {
                "${sessionSlots.first().start}–${sessionSlots.last().end}"
            } else {
                item.range
            }

            val tabBg by animateColorAsState(
                targetValue = if (active) EsColors.Primary else EsColors.Surface,
                animationSpec = tween(220, easing = EsMotion.SmoothEasing),
                label = "sessionTabBg"
            )
            val tabBorder by animateColorAsState(
                targetValue = if (active) EsColors.Primary else EsColors.Border,
                animationSpec = tween(220, easing = EsMotion.SmoothEasing),
                label = "sessionTabBorder"
            )
            val titleColor by animateColorAsState(
                targetValue = if (active) Color.White else EsColors.Title,
                animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                label = "sessionTabTitle"
            )
            val subColor by animateColorAsState(
                targetValue = if (active) Color.White.copy(alpha = 0.88f) else EsColors.Body,
                animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                label = "sessionTabSub"
            )

            Surface(
                onClick = { session = item },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(14.dp),
                color = tabBg,
                border = BorderStroke(1.dp, tabBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = sessionTitle,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = rangeLabel,
                        fontSize = 11.sp,
                        color = subColor,
                    )
                    AnimatedVisibility(
                        visible = countInSession > 0,
                        enter = expandVertically(tween(180)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) Color.White else EsColors.SurfaceTint)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) Color.White else EsColors.Primary.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tr("Đã chọn $countInSession ca", "$countInSession selected"),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EsColors.Primary,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = TextStyle(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        lineHeight = 12.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    // 2. Khung chọn ca thống nhất (không còn lặp 2 lần thanh kéo + hàng ô nhỏ)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = EsColors.Surface,
        border = BorderStroke(1.dp, EsColors.Border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Chọn khung giờ", "Select time slots"),
                        color = EsColors.Title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    val sessionDisplay = LanguageStore.sessionTitle(session, currentLang).lowercase()
                    Text(
                        text = tr(
                            "Buổi $sessionDisplay · chạm để chọn một hoặc nhiều ca",
                            "Session: $sessionDisplay · tap to select slots"
                        ),
                        color = EsColors.Body,
                        fontSize = 12.sp,
                    )
                }

                AnimatedVisibility(
                    visible = selected.isNotEmpty(),
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150)),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EsColors.SurfaceTint)
                            .border(1.dp, EsColors.Primary.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tr("${selected.size} ca đã chọn", "${selected.size} selected"),
                            color = EsColors.Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 14.sp,
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            AnimatedContent(
                targetState = session,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    (slideInHorizontally(tween(240, easing = EsMotion.SmoothEasing)) { w ->
                        if (forward) (w * 0.16f).toInt() else -(w * 0.16f).toInt()
                    } + fadeIn(tween(200, easing = EsMotion.SmoothEasing))) togetherWith
                        (slideOutHorizontally(tween(180, easing = EsMotion.SmoothEasing)) { w ->
                            if (forward) -(w * 0.12f).toInt() else (w * 0.12f).toInt()
                        } + fadeOut(tween(150))) using SizeTransform(clip = false)
                },
                label = "sessionSlotsGridTransition"
            ) { activeSession ->
                val activeSlots = slots.filter { it.session == activeSession }
                if (activeSlots.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, EsColors.Border, RoundedCornerShape(14.dp))
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val activeName = LanguageStore.sessionTitle(activeSession, currentLang).lowercase()
                        Text(
                            text = tr(
                                "Không có khung giờ khả dụng trong buổi $activeName.",
                                "No slots available for $activeName."
                            ),
                            color = EsColors.Body,
                            fontSize = 13.sp,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        activeSlots.chunked(2).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowSlots.forEach { slot ->
                                    TimeSlotCard(
                                        slot = slot,
                                        isSelected = slot.label in selected && (recurring || slot.isAvailable),
                                        recurring = recurring,
                                        modifier = Modifier.weight(1f),
                                        onToggle = {
                                            val next = if (slot.label in selected) selected - slot.label else selected + slot.label
                                            onSelect(next)
                                        },
                                    )
                                }
                                if (rowSlots.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = EsColors.Border)
            Spacer(Modifier.height(10.dp))

            // Chú thích trạng thái đồng bộ với palette toàn app
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SlotLegendChip(color = Color.White, borderColor = EsColors.Border, label = tr("Còn trống", "Available"))
                SlotLegendChip(color = EsColors.Primary, borderColor = EsColors.Primary, label = tr("Đã chọn", "Selected"))
                SlotLegendChip(color = EsColors.WarningBg, borderColor = EsColors.Warning, label = tr("Đang giữ", "On hold"))
                SlotLegendChip(color = BookedSlotBg, borderColor = Color(0xFFCBD5E1), label = tr("Đã đặt", "Booked"))
            }

            AnimatedVisibility(
                visible = selected.isNotEmpty(),
                enter = expandVertically(tween(180)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
            ) {
                Column {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = { onSelect(emptySet()) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = EsColors.Danger,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tr("Xóa chọn tất cả (${selected.size} ca)", "Clear all (${selected.size})"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EsColors.Danger,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeSlotCard(
    slot: TimeSlot,
    isSelected: Boolean,
    recurring: Boolean,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
) {
    val isHeld = !isSelected && slot.status == SlotAvailabilityStatus.HELD
    val isBooked = !isSelected && slot.status == SlotAvailabilityStatus.BOOKED
    val isOccupied = isHeld || isBooked

    val targetBg = when {
        isHeld -> EsColors.WarningBg
        isBooked -> BookedSlotBg
        isSelected -> EsColors.Primary
        else -> Color.White
    }
    val targetBorder = when {
        isHeld -> EsColors.Warning.copy(alpha = 0.45f)
        isBooked -> Color(0xFFD5DCE6)
        isSelected -> EsColors.Primary
        else -> EsColors.Border
    }
    val targetTitle = when {
        isHeld -> EsColors.Warning
        isBooked -> BookedSlotText
        isSelected -> Color.White
        else -> EsColors.Title
    }
    val targetSub = when {
        isHeld -> EsColors.Warning
        isBooked -> BookedSlotText
        isSelected -> Color.White.copy(alpha = 0.92f)
        else -> EsColors.Body
    }

    val bg by animateColorAsState(targetBg, tween(180, easing = EsMotion.SmoothEasing), label = "slotBg")
    val border by animateColorAsState(targetBorder, tween(180, easing = EsMotion.SmoothEasing), label = "slotBorder")
    val titleColor by animateColorAsState(targetTitle, tween(160), label = "slotTitle")
    val subColor by animateColorAsState(targetSub, tween(160), label = "slotSub")

    val statusText = when {
        recurring && !slot.isAvailable -> if (isSelected) tr("Đã chọn · Tuần đầu bận", "Selected · Week 1 busy") else tr("Tuần đầu bận", "Week 1 busy")
        isHeld -> tr("Đang giữ", "On hold")
        isBooked -> tr("Đã đặt", "Booked")
        isSelected -> tr("Đã chọn", "Selected")
        else -> tr("Còn trống", "Available")
    }
    val statusIcon = when {
        isHeld -> Icons.Outlined.HourglassTop
        isBooked -> Icons.Outlined.Lock
        isSelected -> Icons.Rounded.CheckCircle
        else -> Icons.Outlined.RadioButtonUnchecked
    }

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(if (isSelected) 1.5.dp else 1.dp, border, shape)
            .semantics {
                contentDescription = "${slot.label}, $statusText"
                this.selected = isSelected
            }
            .clickable(enabled = recurring || !isOccupied, onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = slot.label,
                    fontSize = 13.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else if (isOccupied) subColor else EsColors.Disabled,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = statusText,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected || isHeld) FontWeight.SemiBold else FontWeight.Normal,
                color = subColor,
            )
        }
    }
}

@Composable
private fun SlotLegendChip(
    color: Color,
    borderColor: Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, borderColor, CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = EsColors.Body,
            fontWeight = FontWeight.Medium,
        )
    }
}
