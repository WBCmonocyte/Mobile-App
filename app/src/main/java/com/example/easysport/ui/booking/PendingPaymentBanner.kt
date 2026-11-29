package com.example.easysport.ui.booking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.repository.PendingPaymentState
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsMotion
import com.example.easysport.ui.common.tr
import com.example.easysport.ui.common.vnd

/**
 * Thẻ nổi hiển thị khi người dùng đã bấm thanh toán nhưng thoát ra/quay lại
 * trong cửa sổ 5 phút giữ sân. Tự động ẩn khi hết 5 phút hoặc khi thanh toán thành công.
 */
@Composable
fun PendingPaymentFloatingBanner(
    pending: PendingPaymentState?,
    remainingSeconds: Int,
    visible: Boolean,
    onResumePayment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible && pending != null && remainingSeconds > 0,
        enter = slideInVertically(
            animationSpec = tween(300, easing = EsMotion.SmoothEasing),
            initialOffsetY = { it }
        ) + fadeIn(tween(240)),
        exit = slideOutVertically(
            animationSpec = tween(240, easing = EsMotion.SmoothEasing),
            targetOffsetY = { it }
        ) + fadeOut(tween(180)),
        modifier = modifier,
    ) {
        if (pending != null) {
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            val countdown = String.format("%02d:%02d", minutes, seconds)
            val isUrgent = remainingSeconds <= 60

            val accentColor by animateColorAsState(
                targetValue = if (isUrgent) EsColors.Danger else EsColors.Warning,
                animationSpec = tween(300),
                label = "pendingAccent"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isUrgent) Color(0xFFFFF5F5) else Color(0xFFFFFBF0),
                animationSpec = tween(300),
                label = "pendingBg"
            )

            val pulseTransition = rememberInfiniteTransition(label = "pendingPulse")
            val pulseAlpha by pulseTransition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(900),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseAlpha"
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onResumePayment),
                shape = RoundedCornerShape(18.dp),
                color = bgColor,
                shadowElevation = 10.dp,
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HourglassTop,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .size(21.dp)
                                .alpha(pulseAlpha),
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = tr("Thanh toán đang chờ", "Pending payment"),
                                color = EsColors.Title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = countdown,
                                    color = accentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${pending.courtName} • ${pending.amountToPay.vnd()} đ",
                            color = EsColors.Body,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EsColors.Primary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = tr("Tiếp tục", "Resume"),
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
