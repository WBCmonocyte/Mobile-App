package com.example.easysport.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.remember
import com.example.easysport.R
import com.example.easysport.data.model.Court
import com.example.easysport.data.model.courtPhoto
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Amenity
import java.util.Locale

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import com.example.easysport.data.repository.AppLanguage
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.ui.home.HomeTab

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.VI }

@Composable
fun tr(vi: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.EN) en else vi

@Composable
fun LanguageTogglePill(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val currentLang = LocalAppLanguage.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = EsColors.Surface,
        border = BorderStroke(1.dp, EsColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLanguage.entries.forEach { lang ->
                val active = lang == currentLang
                val bg by animateColorAsState(
                    targetValue = if (active) EsColors.Primary else Color.Transparent,
                    animationSpec = tween(180, easing = EsMotion.SmoothEasing),
                    label = "langBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (active) Color.White else EsColors.Body,
                    animationSpec = tween(160),
                    label = "langFg"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable { LanguageStore.setLanguage(lang) }
                        .padding(
                            horizontal = if (compact) 8.dp else 10.dp,
                            vertical = if (compact) 4.dp else 5.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lang.code,
                        color = fg,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 14.sp,
                        ),
                    )
                }
            }
        }
    }
}

object EsColors {
    val Primary = Color(0xFF3B6698)
    val Title = Color(0xFF1A2E46)
    val Body = Color(0xFF748398)
    val Surface = Color(0xFFF4F7FB)
    val SurfaceTint = Color(0xFFEBF2FA)
    val Border = Color(0xFFE2E8F0)
    val Disabled = Color(0xFFA5AFBD)
    val Star = Color(0xFFD19A3D)
    val Danger = Color(0xFFC34E50)
    val DangerBorder = Color(0xFFE8BDBF)
    val Success = Color(0xFF1E8E3E)
    val SuccessBg = Color(0xFFE6F4EA)
    val Warning = Color(0xFFB26A00)
    val WarningBg = Color(0xFFFFF3DC)
}

// ---------- Định dạng ----------
/** 300000 -> "300.000" */
fun Int.vnd(): String = "%,d".format(Locale.GERMANY, this)

/** 1.2 -> "1.2" (luôn dùng dấu chấm như thiết kế). */
fun Double.oneDecimal(): String = String.format(Locale.US, "%.1f", this)

fun Amenity.icon(): ImageVector = when (this) {
    Amenity.LIGHT -> Icons.Outlined.Lightbulb
    Amenity.PARKING -> Icons.Outlined.DirectionsCar
    Amenity.WIFI -> Icons.Outlined.Wifi
    Amenity.DRINKS -> Icons.Outlined.LocalDrink
}

// ---------- Thành phần ----------
@Composable
fun EsTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backTint: Color = EsColors.Title,
    trailing: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 12.dp),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Quay lại", "Back"), tint = backTint)
            }
        }
        Text(
            text = title,
            color = EsColors.Title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center),
        )
        Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
    }
}

@Composable
fun EsSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = EsColors.Title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier,
    )
}

@Composable
fun EsPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 52.dp,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EsColors.Primary,
            contentColor = Color.White,
            disabledContainerColor = EsColors.Primary.copy(alpha = 0.5f),
            disabledContentColor = Color.White,
        ),
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun CourtImage(
    court: Court,
    modifier: Modifier = Modifier,
    corner: Dp = 14.dp,
    showCover: Boolean = false,
) {
    // Không dùng ID tài nguyên lưu trong Room vì chúng có thể đổi sau khi cập nhật APK.
    val photo = remember(court.id, court.sportType, court.indoor) {
        courtPhoto(court.id, court.sportType, court.indoor)
    }
    val clipped = modifier.clip(RoundedCornerShape(corner))
    if (photo == null) {
        Box(clipped.background(EsColors.SurfaceTint), contentAlignment = Alignment.Center) {
            Icon(sportIcon(court.sportType), court.sportType, tint = EsColors.Primary)
        }
        return
    }
    Box(clipped) {
        Image(
            painter = painterResource(if (showCover) photo.cover else photo.thumbnail),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (showCover) {
            Text(
                text = tr("Ảnh minh họa", "Illustrative photo"),
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                    .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
    }
}

/** filled = true: sao đặc màu chủ đạo (màn tìm kiếm); false: sao viền vàng (màn Home). */
@Composable
fun RatingRow(
    rating: Double,
    reviewCount: Int,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    if (reviewCount <= 0) {
        Text(tr("Chưa đánh giá", "No reviews"), color = EsColors.Body, fontSize = 12.sp, modifier = modifier)
        return
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (filled) Icons.Rounded.Star else Icons.Outlined.StarBorder,
            contentDescription = null,
            tint = if (filled) EsColors.Primary else EsColors.Star,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$rating",
            color = if (filled) EsColors.Primary else EsColors.Title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(4.dp))
        Text("($reviewCount)", color = EsColors.Body, fontSize = 14.sp)
    }
}

@Composable
fun EsLogoMark(modifier: Modifier = Modifier, markSize: Dp = 40.dp) {
    Box(
        modifier = modifier.size(markSize)
            .clip(RoundedCornerShape(markSize * 0.24f))
            .background(Brush.linearGradient(listOf(Color(0xFF1264EB), Color(0xFF082773)))),
    ) {
        // Loại bỏ phần đệm dành cho mặt nạ của launcher trên Android.
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.matchParentSize().scale(108f / 78f),
        )
    }
}

val EsCardShape = RoundedCornerShape(16.dp)

@Composable
fun EsBottomBar(selected: HomeTab, onSelected: (HomeTab) -> Unit) {
    androidx.compose.foundation.layout.Column(Modifier.background(Color.White)) {
        HorizontalDivider(color = EsColors.Border)
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
        ) {
            HomeTab.entries.forEach { tab ->
                val active = tab == selected
                val tabLabel = when (tab) {
                    HomeTab.HOME -> tr("Trang chủ", "Home")
                    HomeTab.MAP -> tr("Bản đồ", "Map")
                    HomeTab.NEWS -> tr("Tin nổi bật", "News")
                    HomeTab.ACCOUNT -> tr("Tài khoản", "Account")
                }
                val itemColor by animateColorAsState(
                    targetValue = if (active) EsColors.Primary else EsColors.Body,
                    animationSpec = tween(200, easing = EsMotion.SmoothEasing),
                    label = "bottomBarTint"
                )
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelected(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        tab.icon, tabLabel,
                        tint = itemColor,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tabLabel,
                        color = itemColor,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

