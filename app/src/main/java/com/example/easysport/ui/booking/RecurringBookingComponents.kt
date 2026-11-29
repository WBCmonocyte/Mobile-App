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
import androidx.compose.ui.text.style.TextDecoration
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
            tr("Chọn gói combo lịch cố định", "Choose recurring combo"),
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
                    tr("Giảm 0%", "0% off")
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
    val comboDiscount = preview?.discountPercent ?: selectedCombo.discountPercent
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EsColors.SurfaceTint,
            border = BorderStroke(1.dp, EsColors.Primary.copy(alpha = 0.25f))
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (comboDiscount > 0) {
                        tr(
                            "Combo $comboSessions buổi · 1 buổi/tuần (Giảm $comboDiscount%)",
                            "$comboSessions-session combo · 1/week (-$comboDiscount%)"
                        )
                    } else {
                        tr(
                            "Combo $comboSessions buổi · 1 buổi/tuần",
                            "$comboSessions-session combo · 1/week"
                        )
                    },
                    color = EsColors.Primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(
                        "Sinh đúng $comboSessions ngày cùng thứ liên tiếp (giờ Việt Nam). Chỉ cho thanh toán khi đủ $comboSessions buổi trống.",
                        "Generates $comboSessions consecutive weekly sessions. Checkout opens only when all $comboSessions dates are available."
                    ),
                    color = EsColors.Body,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        if (isLoading) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = EsColors.Primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    tr("Đang kiểm tra trống cả $comboSessions buổi...", "Checking availability for all $comboSessions sessions..."),
                    fontSize = 13.sp,
                    color = EsColors.Body
                )
            }
        } else if (errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF2F2)
            ) {
                Text(errorMessage, color = EsColors.Danger, fontSize = 12.5.sp, modifier = Modifier.padding(10.dp))
            }
        } else if (preview != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (preview.allAvailable) EsColors.Surface else Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, if (preview.allAvailable) EsColors.Border else EsColors.Danger.copy(alpha = 0.45f))
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            "${preview.fieldDetail} · ${preview.weekdayLabel}",
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = EsColors.Title,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${preview.unitPrice.vnd()} đ/buổi",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = EsColors.Primary,
                                softWrap = false,
                                maxLines = 1,
                            )
                            if (preview.discountPercent > 0 && preview.originalUnitPrice > preview.unitPrice) {
                                Text(
                                    "${preview.originalUnitPrice.vnd()} đ",
                                    fontSize = 11.sp,
                                    color = EsColors.Disabled,
                                    textDecoration = TextDecoration.LineThrough,
                                    softWrap = false,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    if (preview.discountPercent > 0 && preview.discountAmount > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                tr("Giá gốc (${preview.totalSessions} buổi)", "Original (${preview.totalSessions} sessions)"),
                                fontSize = 12.5.sp,
                                color = EsColors.Body,
                            )
                            Text(
                                "${preview.originalTotalPrice.vnd()} đ",
                                fontSize = 12.5.sp,
                                color = EsColors.Disabled,
                                textDecoration = TextDecoration.LineThrough,
                                softWrap = false,
                                maxLines = 1,
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                tr("Giảm giá combo (-${preview.discountPercent}%)", "Combo discount (-${preview.discountPercent}%)"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EsColors.Success,
                            )
                            Text(
                                "-${preview.discountAmount.vnd()} đ",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EsColors.Success,
                                softWrap = false,
                                maxLines = 1,
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr("Tổng gói (${preview.totalSessions} buổi)", "Package total (${preview.totalSessions} sessions)"),
                            fontSize = 13.sp,
                            color = EsColors.Body,
                        )
                        Text(
                            "${preview.totalPrice.vnd()} đ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = EsColors.Title,
                            softWrap = false,
                            maxLines = 1,
                        )
                    }

                    if (!preview.allAvailable) {
                        val firstBad = preview.conflictingSessions.firstOrNull()
                        Text(
                            tr(
                                "Có ${preview.conflictingSessions.size} buổi bị trùng lịch" +
                                    (firstBad?.let { " (ví dụ ${it.dateLabel} · ${it.slot})" } ?: "") +
                                    ". Vui lòng đổi ngày bắt đầu hoặc khung giờ.",
                                "${preview.conflictingSessions.size} session(s) have conflicts" +
                                    (firstBad?.let { " (e.g. ${it.dateLabel} · ${it.slot})" } ?: "") +
                                    ". Please choose another start date or time slot."
                            ),
                            color = EsColors.Danger,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            tr(
                                "✓ Cả ${preview.totalSessions} buổi đều trống, sẵn sàng thanh toán trọn gói!",
                                "✓ All ${preview.totalSessions} sessions are available and ready for checkout!"
                            ),
                            color = EsColors.Success,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = EsColors.Border, modifier = Modifier.padding(vertical = 4.dp))
                    preview.sessions.forEach { s ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    if (s.available) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (s.available) EsColors.Success else EsColors.Danger,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Buổi ${s.sessionIndex}: ${s.sessionDate} · ${s.timeRange}",
                                    fontSize = 12.5.sp,
                                    color = if (s.available) EsColors.Title else EsColors.Danger,
                                    fontWeight = if (s.available) FontWeight.Normal else FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (s.available) "${s.unitPrice.vnd()} đ" else (s.conflictStatus ?: tr("Trùng lịch", "Conflict")),
                                fontSize = 12.sp,
                                color = if (s.available) EsColors.Body else EsColors.Danger,
                                fontWeight = FontWeight.Medium,
                                softWrap = false,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
