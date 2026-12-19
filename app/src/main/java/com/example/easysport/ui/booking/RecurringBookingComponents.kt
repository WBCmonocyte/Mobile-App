package com.example.easysport.ui.booking

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.RecurringComboOption
import com.example.easysport.data.model.RecurringPackagePreview
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsMotion
import com.example.easysport.ui.common.tr
import com.example.easysport.ui.common.vnd

@Composable
fun BookingModeSegmentedToggle(
    isRecurring: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EsColors.Surface)
            .border(1.dp, EsColors.Border, RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        @Composable
        fun OptionTab(label: String, active: Boolean, onClick: () -> Unit) {
            val bg by animateColorAsState(
                targetValue = if (active) EsColors.Primary else Color.Transparent,
                animationSpec = tween(220, easing = EsMotion.SmoothEasing),
                label = "segTabBg"
            )
            val fg by animateColorAsState(
                targetValue = if (active) Color.White else EsColors.Title,
                animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                label = "segTabFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(onClick = onClick)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = fg,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
        OptionTab(tr("Đặt một buổi", "Single session"), !isRecurring) { onChange(false) }
        OptionTab(tr("Đặt lịch cố định", "Recurring package"), isRecurring) { onChange(true) }
    }
}

@Composable
fun RecurringComboSelector(
    selectedCombo: RecurringComboOption,
    onSelect: (RecurringComboOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            tr("Bạn muốn chơi bao nhiêu tuần?", "Choose recurring combo"),
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = EsColors.Title,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RecurringComboOption.values().forEach { combo ->
                val active = combo == selectedCombo
                val bg by animateColorAsState(
                    targetValue = if (active) EsColors.SurfaceTint else EsColors.Surface,
                    animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                    label = "comboBg"
                )
                val border by animateColorAsState(
                    targetValue = if (active) EsColors.Primary else EsColors.Border,
                    animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                    label = "comboBorder"
                )
                val badgeText = if (combo.discountPercent > 0) {
                    tr("Giảm ${combo.discountPercent}%", "-${combo.discountPercent}%")
                } else {
                    tr("Giá chuẩn", "Standard")
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(combo) },
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, border),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            tr("${combo.sessionCount} buổi", "${combo.sessionCount} sessions"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (active) EsColors.Primary else EsColors.Title,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                combo.discountPercent > 0 && active -> EsColors.Primary
                                combo.discountPercent > 0 -> EsColors.SuccessBg
                                else -> EsColors.SurfaceTint
                            },
                        ) {
                            Text(
                                badgeText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    combo.discountPercent > 0 && active -> Color.White
                                    combo.discountPercent > 0 -> EsColors.Success
                                    else -> EsColors.Body
                                },
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecurringPackagePreviewPanel(
    preview: RecurringPackagePreview?,
    isLoading: Boolean,
    errorMessage: String?,
    selectedCombo: RecurringComboOption = RecurringComboOption.WEEKLY_12,
) {
    val comboSessions = preview?.totalSessions ?: selectedCombo.sessionCount
    if (isLoading) {
        Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = EsColors.Primary)
            Spacer(Modifier.width(10.dp))
            Text(tr("Đang kiểm tra $comboSessions buổi…", "Checking $comboSessions dates…"), color = EsColors.Body)
        }
        return
    }
    if (errorMessage != null) {
        Text(errorMessage, color = EsColors.Danger)
        return
    }
    if (preview == null) return

    val busy = preview.busyDates.size
    val free = comboSessions - busy
    val allowed = preview.canCheckout
    val accent = when {
        !allowed -> EsColors.Danger
        busy > 0 -> Color(0xFF915000)
        else -> EsColors.Success
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = EsColors.Surface,
        border = BorderStroke(1.dp, EsColors.Border)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${preview.fieldDetail} · ${preview.weekdayLabel}", color = EsColors.Title,
                fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(preview.timeRange, color = EsColors.Body, fontSize = 14.sp)
            Column(
                Modifier.fillMaxWidth().background(accent.copy(alpha = 0.08f), RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(when {
                    !allowed -> tr("$busy buổi bận · Cần đổi lịch", "$busy busy dates · Change schedule")
                    busy > 0 -> tr("$free buổi tại sân · $busy buổi vào ví", "$free on court · $busy make-up credits")
                    else -> tr("Cả $free buổi đều trống", "All $free dates available")
                }, fontWeight = FontWeight.Bold, color = accent, fontSize = 15.sp)
                if (busy > 0) {
                    Text(if (allowed) tr(
                        "Sau khi thanh toán, bạn có thể đặt lại $busy buổi bận trong Ví EasySport → Buổi đặt bù. Giá Combo giữ nguyên.",
                        "After payment, use $busy credits in EasySport Wallet → Make-up sessions. The combo price stays the same."
                    ) else tr("Chỉ được chuyển tối đa 2 buổi vào ví. Hãy chọn ngày bắt đầu hoặc giờ chơi khác.",
                        "Only 2 dates can become credits. Choose another start date or time."),
                        fontSize = 13.sp, lineHeight = 19.sp, color = EsColors.Body)
                }
            }
            preview.sessions.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { item ->
                        val ink = if (item.available) EsColors.Success else accent
                        Row(
                            Modifier.weight(1f).background(ink.copy(alpha = 0.065f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(if (item.available) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null, tint = ink, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(item.sessionDate, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = EsColors.Title)
                                Text(when {
                                    item.available -> tr("Còn trống", "Available")
                                    allowed -> tr("Bận · Vào ví", "Busy · Credit")
                                    else -> tr("Đã bận", "Busy")
                                }, color = ink, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = EsColors.Border)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tr("Combo $comboSessions buổi", "$comboSessions sessions"), color = EsColors.Body)
                Text("${preview.totalPrice.vnd()} đ", color = EsColors.Primary, fontWeight = FontWeight.Bold)
            }
            if (preview.discountAmount > 0) {
                Text(tr("Tiết kiệm ${preview.discountAmount.vnd()} đ (${preview.discountPercent}%)",
                    "Save ${preview.discountAmount.vnd()} đ (${preview.discountPercent}%)"),
                    color = EsColors.Success, fontSize = 13.sp)
            }
        }
    }
}
