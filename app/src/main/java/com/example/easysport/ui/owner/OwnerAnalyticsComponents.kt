package com.example.easysport.ui.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.DailyRevenuePoint
import com.example.easysport.data.model.HourlyRevenueStat
import com.example.easysport.data.model.InventoryItemModel
import com.example.easysport.data.model.OwnerInventoryStatsData
import com.example.easysport.data.model.OwnerOverviewData
import com.example.easysport.data.model.TopCustomerStat
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProHeroBrush
import com.example.easysport.ui.common.ProKpiCard
import com.example.easysport.ui.common.ProSectionHeader
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.staff.EmptyStateCard
import java.text.NumberFormat
import java.util.Locale

private fun Long.vndFormat(): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(this)
}

private fun Long.vndShort(): String {
    return when {
        this >= 1_000_000_000L -> String.format(Locale.US, "%.1ftỷ", this / 1_000_000_000.0)
        this >= 1_000_000L -> {
            val v = this / 1_000_000.0
            if (v % 1.0 == 0.0) "${v.toInt()}tr" else String.format(Locale.US, "%.1ftr", v)
        }
        this >= 1_000L -> "${this / 1_000L}k"
        else -> "$this"
    }
}

private data class DonutSlice(
    val label: String,
    val value: Long,
    val color: Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OwnerAnalyticsScreen(
    overview: OwnerOverviewData?,
    inventoryStats: OwnerInventoryStatsData?,
    inventoryItems: List<InventoryItemModel>,
    selectedPeriod: String,
    customStartDate: String? = null,
    customEndDate: String? = null,
    onSelectPeriod: (String) -> Unit,
    onSelectCustomRange: (startIso: String, endIso: String) -> Unit = { _, _ -> },
    selectedBranchId: String?,
    onSelectBranch: (String?) -> Unit,
    onQuickReorder: (InventoryItemModel, Int) -> Unit,
    onGoToInventory: () -> Unit,
) {
    if (overview == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ProColors.Primary)
        }
        return
    }

    var reportSection by remember { mutableStateOf("OVERVIEW") } // OVERVIEW | BRANCHES | INVENTORY
    var showAllBranches by remember { mutableStateOf(false) }
    var invStatsFocus by remember { mutableStateOf("ALL") } // ALL | CATEGORY | TOP | BRANCH | REORDER
    var showDateRangeDialog by remember { mutableStateOf(false) }

    val shortFmt = remember { DateTimeFormatter.ofPattern("dd/MM") }
    val fullFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val customRangeLabel = remember(customStartDate, customEndDate) {
        val s = customStartDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val e = customEndDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        when {
            s != null && e != null -> "${s.format(shortFmt)} - ${e.format(shortFmt)}"
            s != null -> "Từ ${s.format(fullFmt)}"
            e != null -> "Đến ${e.format(fullFmt)}"
            else -> "Tùy chọn ngày"
        }
    }

    val periodLabel = when (selectedPeriod) {
        "TODAY" -> "Hôm nay"
        "WEEK" -> "Tuần này"
        "MONTH" -> "Tháng này"
        "CUSTOM" -> customRangeLabel
        else -> "Tất cả thời gian"
    }

    val today = remember { LocalDate.now() }
    val periodSubLabel = remember(selectedPeriod, customStartDate, customEndDate) {
        when (selectedPeriod) {
            "TODAY" -> today.format(fullFmt)
            "WEEK" -> {
                val ws = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                "${ws.format(shortFmt)} – ${ws.plusDays(6).format(fullFmt)}"
            }
            "MONTH" -> {
                val ms = today.withDayOfMonth(1)
                val me = today.withDayOfMonth(today.lengthOfMonth())
                "${ms.format(shortFmt)} – ${me.format(fullFmt)}"
            }
            "CUSTOM" -> {
                val s = customStartDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                val e = customEndDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                if (s != null && e != null) "${s.format(fullFmt)} – ${e.format(fullFmt)}" else customRangeLabel
            }
            else -> "Toàn bộ lịch sử giao dịch"
        }
    }

    val peakHour = remember(overview.hourlyStats) {
        overview.hourlyStats.maxByOrNull { it.revenue }?.takeIf { it.revenue > 0L }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Unified Single-Row Period Selector Bar (shared with Cashbox)
        item {
            OwnerPeriodSelectorBar(
                selectedPeriod = selectedPeriod,
                customStartDate = customStartDate,
                customEndDate = customEndDate,
                onClick = { showDateRangeDialog = true },
            )
        }

        // 2. 3-Tab Executive Switcher
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProColors.Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        "OVERVIEW" to "Tổng quan",
                        "BRANCHES" to "Chi nhánh",
                        "INVENTORY" to "Lãi lỗ & Kho",
                    ).forEach { (code, label) ->
                        val active = reportSection == code
                        Surface(
                            color = if (active) ProColors.Primary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { reportSection = code },
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else ProColors.SubInk,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        when (reportSection) {
            "OVERVIEW" -> {
                // Hero Executive Revenue Card
                item {
                    ExecutiveRevenueHeroCard(
                        overview = overview,
                        periodLabel = periodLabel,
                    )
                }

                // 2x2 Operational KPI Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnalyticsMiniKpiCard(
                                icon = Icons.Rounded.CheckCircle,
                                iconTint = ProColors.Emerald,
                                iconBg = ProColors.EmeraldBg,
                                title = "Tỷ lệ hoàn thành",
                                value = "${overview.completionRate}%",
                                subtitle = "${overview.completedBookings}/${overview.totalBookings} đơn",
                                modifier = Modifier.weight(1f),
                            )
                            AnalyticsMiniKpiCard(
                                icon = Icons.Rounded.Cancel,
                                iconTint = ProColors.Rose,
                                iconBg = ProColors.RoseBg,
                                title = "Đơn đã hủy",
                                value = "${overview.cancelledBookings} đơn",
                                subtitle = "Tỷ lệ ${overview.cancellationRate}%",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnalyticsMiniKpiCard(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                iconTint = ProColors.Primary,
                                iconBg = ProColors.PrimarySoft,
                                title = "Giá trị TB / đơn",
                                value = "${overview.averageOrderValue.vndShort()} đ",
                                subtitle = "AOV thực thu",
                                modifier = Modifier.weight(1f),
                            )
                            AnalyticsMiniKpiCard(
                                icon = Icons.Rounded.Bolt,
                                iconTint = ProColors.Amber,
                                iconBg = ProColors.AmberBg,
                                title = "Khung giờ vàng",
                                value = peakHour?.label ?: "Chưa có",
                                subtitle = if (peakHour != null) "${peakHour.revenue.vndShort()} đ · ${peakHour.bookingCount} đơn" else "Chưa có dữ liệu",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // 7-Day Interactive Stacked Revenue Trend Chart
                item {
                    DailyRevenueTrendChartCard(dailyTrend = overview.dailyTrend)
                }

                // Dual Donut Charts: Payment Channels & Revenue Sources
                item {
                    DualBreakdownDonutCard(overview = overview)
                }

                // Peak Hours Vertical Bar Chart
                item {
                    PeakHoursBarChartCard(hourlyStats = overview.hourlyStats)
                }
            }

            "BRANCHES" -> {
                // Active vs All Branches Toggle
                val sortedBranches = overview.branchRevenues.sortedByDescending { it.revenue }
                val activeBranches = sortedBranches.filter { it.revenue > 0L || it.bookingCount > 0 }
                val displayedBranches = if (showAllBranches || activeBranches.isEmpty()) sortedBranches else activeBranches
                val maxBranchRev = sortedBranches.maxOfOrNull { it.revenue }.takeIf { (it ?: 0L) > 0L } ?: 1L
                val totalAllBranchRev = sortedBranches.sumOf { it.revenue }.coerceAtLeast(1L)

                item {
                    val hasHiddenBranches = activeBranches.isNotEmpty() && activeBranches.size < sortedBranches.size
                    ProSectionHeader(
                        title = "Hiệu quả theo chi nhánh",
                        actionText = if (hasHiddenBranches) {
                            if (showAllBranches) "Chỉ có doanh thu (${activeBranches.size})" else "Tất cả (${sortedBranches.size})"
                        } else null,
                        onAction = if (hasHiddenBranches) {
                            { showAllBranches = !showAllBranches }
                        } else null,
                    )
                }

                if (displayedBranches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Chưa có chi nhánh",
                            subtitle = "Thêm chi nhánh sân để theo dõi doanh thu và hiệu suất khai thác.",
                        )
                    }
                } else {
                    items(displayedBranches.withIndex().toList(), key = { "an_br_${it.value.courtId}" }) { (idx, br) ->
                        val ratio = (br.revenue.toFloat() / maxBranchRev.toFloat()).coerceIn(0f, 1f)
                        val sharePct = ((br.revenue * 100.0) / totalAllBranchRev).toInt()
                        val courtRatio = if (br.revenue > 0L) (br.courtRevenue.toFloat() / br.revenue.toFloat()).coerceIn(0f, 1f) else 0f
                        ProCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        RankMedalBadge(rank = idx + 1)
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                br.courtName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = ProColors.Ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "${br.sportType} · ${br.fieldCount} sân con · ${br.bookingCount} đơn",
                                                fontSize = 11.5.sp,
                                                color = ProColors.Muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${br.revenue.vndFormat()} đ",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.5.sp,
                                            color = if (br.revenue > 0L) ProColors.Primary else ProColors.Muted,
                                        )
                                        if (br.revenue > 0L) {
                                            Text(
                                                "$sharePct% tổng thu",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ProColors.Emerald,
                                            )
                                        }
                                    }
                                }
                                // Stacked mini progress bar (Court vs POS)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ProColors.Surface),
                                ) {
                                    if (ratio > 0f) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth(ratio.coerceAtLeast(0.03f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(999.dp)),
                                        ) {
                                            if (courtRatio > 0f) {
                                                Box(
                                                    Modifier
                                                        .weight(courtRatio.coerceAtLeast(0.01f))
                                                        .fillMaxHeight()
                                                        .background(ProColors.Primary),
                                                )
                                            }
                                            if (1f - courtRatio > 0.01f) {
                                                Box(
                                                    Modifier
                                                        .weight((1f - courtRatio).coerceAtLeast(0.01f))
                                                        .fillMaxHeight()
                                                        .background(ProColors.Emerald),
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ProColors.Surface)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        "Tiền sân: ${br.courtRevenue.vndFormat()} đ",
                                        fontSize = 11.5.sp,
                                        color = ProColors.SubInk,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        "POS: ${br.posRevenue.vndFormat()} đ",
                                        fontSize = 11.5.sp,
                                        color = ProColors.Emerald,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Field Ranking
                val fields = overview.fieldRevenues
                item {
                    Spacer(Modifier.height(4.dp))
                    ProSectionHeader("Top sân con hiệu suất cao")
                }
                if (fields.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Chưa có dữ liệu theo sân con",
                            subtitle = "Khi có đơn đặt sân trong kỳ, hệ thống sẽ xếp hạng từng sân con tại đây.",
                        )
                    }
                } else {
                    val maxFieldRev = fields.maxOfOrNull { it.totalRevenue }.takeIf { (it ?: 0L) > 0L } ?: 1L
                    items(fields.withIndex().toList(), key = { "an_fld_${it.value.courtId}_${it.value.fieldName}_${it.index}" }) { (idx, f) ->
                        val ratio = (f.totalRevenue.toFloat() / maxFieldRev.toFloat()).coerceIn(0f, 1f)
                        ProCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        RankMedalBadge(rank = idx + 1)
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                f.fieldName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = ProColors.Ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "${f.courtName} · ${f.bookingCount} lượt đặt",
                                                fontSize = 11.5.sp,
                                                color = ProColors.Muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Text(
                                        "${f.totalRevenue.vndFormat()} đ",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = ProColors.Primary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = ProColors.Emerald,
                                    trackColor = ProColors.Surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Thuê sân: ${f.courtRevenue.vndFormat()} đ", fontSize = 11.5.sp, color = ProColors.SubInk)
                                    Text("Dịch vụ: ${f.serviceRevenue.vndFormat()} đ", fontSize = 11.5.sp, color = ProColors.Emerald, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                // Top Loyal Customers
                val topCustomers = overview.topCustomers
                item {
                    Spacer(Modifier.height(4.dp))
                    ProSectionHeader("Khách hàng thân thiết (Top chi tiêu)")
                }
                if (topCustomers.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Chưa có dữ liệu khách hàng trong kỳ",
                            subtitle = "Khách đặt sân thường xuyên sẽ xuất hiện ở bảng xếp hạng VIP này.",
                        )
                    }
                } else {
                    items(topCustomers.withIndex().toList(), key = { "an_cust_${it.value.phone}_${it.index}" }) { (idx, cust) ->
                        TopCustomerRowCard(rank = idx + 1, customer = cust)
                    }
                }
            }

            else -> {
                // INVENTORY & P&L TAB
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedBranchId == null,
                                onClick = { onSelectBranch(null) },
                                label = { Text("Tất cả chi nhánh", fontSize = 12.sp) },
                            )
                        }
                        items(overview.branchRevenues.filter { it.revenue > 0L || it.courtId == selectedBranchId }.ifEmpty { overview.branchRevenues.take(8) }) { b ->
                            FilterChip(
                                selected = selectedBranchId == b.courtId,
                                onClick = { onSelectBranch(b.courtId) },
                                label = { Text(b.courtName, fontSize = 12.sp) },
                            )
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "ALL" to "Tổng hợp",
                            "CATEGORY" to "Nhóm hàng",
                            "TOP" to "Top bán chạy",
                            "BRANCH" to "Theo chi nhánh",
                            "REORDER" to "Cần nhập (${inventoryStats?.reorderSuggestions?.size ?: 0})",
                        ).forEach { (code, label) ->
                            item {
                                val active = invStatsFocus == code
                                FilterChip(
                                    selected = active,
                                    onClick = { invStatsFocus = code },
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

                item {
                    AnalyticsInventoryHeroCard(stats = inventoryStats)
                }

                if (invStatsFocus == "ALL") {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProKpiCard(
                                icon = Icons.Rounded.ShoppingBag,
                                iconTint = ProColors.Primary,
                                iconBg = ProColors.PrimarySoft,
                                value = "${inventoryStats?.totalSoldUnits ?: 0} sp",
                                label = "Đã xuất bán POS",
                                modifier = Modifier.weight(1f),
                            )
                            ProKpiCard(
                                icon = Icons.Rounded.LocalShipping,
                                iconTint = ProColors.Sky,
                                iconBg = ProColors.SkyBg,
                                value = "${(inventoryStats?.totalImportSpend ?: 0L).vndShort()} đ",
                                label = "Chi nhập (${inventoryStats?.totalImportedUnits ?: 0} sp)",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProKpiCard(
                                icon = Icons.Rounded.ReportProblem,
                                iconTint = ProColors.Rose,
                                iconBg = ProColors.RoseBg,
                                value = "${(inventoryStats?.totalWastageCost ?: 0L).vndShort()} đ",
                                label = "Hao hụt (${inventoryStats?.totalWastageUnits ?: 0} sp)",
                                modifier = Modifier.weight(1f),
                            )
                            ProKpiCard(
                                icon = Icons.Rounded.SwapHoriz,
                                iconTint = ProColors.Amber,
                                iconBg = ProColors.AmberBg,
                                value = "${inventoryStats?.totalTransferCount ?: 0} phiếu",
                                label = "Điều chuyển kho",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                val cats = inventoryStats?.categoryBreakdown ?: emptyList()
                if ((invStatsFocus == "ALL" || invStatsFocus == "CATEGORY") && cats.isNotEmpty()) {
                    item { ProSectionHeader("Cơ cấu vốn tồn kho & doanh thu theo nhóm") }
                    item {
                        val slices = cats.map { c ->
                            DonutSlice(
                                label = c.label,
                                value = c.stockValue.coerceAtLeast(0L),
                                color = when (c.category) {
                                    "EQUIPMENT" -> ProColors.Amber
                                    "ACCESSORY" -> ProColors.Sky
                                    else -> ProColors.Emerald
                                },
                            )
                        }
                        val totalStockVal = cats.sumOf { it.stockValue }.coerceAtLeast(1L)
                        ProCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    AnalyticsDonutChart(
                                        slices = slices,
                                        centerTitle = "${cats.sumOf { it.stockUnits }}",
                                        centerSubtitle = "tồn kho",
                                        size = 96.dp,
                                        strokeWidth = 13.dp,
                                    )
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        cats.forEach { c ->
                                            val pct = ((c.stockValue * 100.0) / totalStockVal).toInt()
                                            val dotColor = when (c.category) {
                                                "EQUIPMENT" -> ProColors.Amber
                                                "ACCESSORY" -> ProColors.Sky
                                                else -> ProColors.Emerald
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                                                        Text(c.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Ink)
                                                    }
                                                    Text("$pct%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = dotColor)
                                                }
                                                Text(
                                                    "Vốn ${c.stockValue.vndShort()} đ · Bán ${c.soldUnits} sp (${c.revenue.vndShort()} đ)",
                                                    fontSize = 11.sp,
                                                    color = ProColors.SubInk,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val topSelling = inventoryStats?.topSelling ?: emptyList()
                if (invStatsFocus == "ALL" || invStatsFocus == "TOP") {
                    item { ProSectionHeader("Top sản phẩm bán chạy nhất") }
                    if (topSelling.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Chưa có dữ liệu bán hàng trong kỳ",
                                subtitle = "Khi nhân viên bán hàng qua quầy POS, thống kê top bán chạy sẽ hiển thị tại đây.",
                            )
                        }
                    } else {
                        items(topSelling.withIndex().toList(), key = { "an_top_${it.value.itemId}" }) { (idx, top) ->
                            ProCard {
                                Row(
                                    Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RankMedalBadge(rank = idx + 1)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            top.itemName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = ProColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "${top.courtName} · Bán ${top.soldUnits} ${top.unit} · Tồn ${top.currentStock}",
                                            fontSize = 11.5.sp,
                                            color = ProColors.SubInk,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${top.revenue.vndFormat()} đ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = ProColors.Primary,
                                        )
                                        Text(
                                            "Lãi +${top.profit.vndFormat()} đ",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ProColors.Emerald,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val branchStats = inventoryStats?.branchBreakdown ?: emptyList()
                if ((invStatsFocus == "ALL" || invStatsFocus == "BRANCH") && branchStats.isNotEmpty()) {
                    item { ProSectionHeader("Hiệu quả kho theo chi nhánh") }
                    items(branchStats, key = { "an_inv_br_${it.courtId}" }) { br ->
                        ProCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(br.courtName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ProColors.Ink)
                                    if (br.lowStockCount > 0) {
                                        ProStatusDotPill("${br.lowStockCount} sắp hết", ProColors.Rose, ProColors.Rose, ProColors.RoseBg)
                                    } else {
                                        ProStatusDotPill("Ổn định", ProColors.Emerald, ProColors.Emerald, ProColors.EmeraldBg)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Tồn: ${br.stockUnits} sp (${br.itemCount} mã)", fontSize = 12.sp, color = ProColors.SubInk)
                                    Text("Vốn lưu kho: ${br.stockValue.vndFormat()} đ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                                }
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ProColors.Surface)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Doanh thu: ${br.revenue.vndFormat()} đ", fontSize = 12.sp, color = ProColors.Primary, fontWeight = FontWeight.SemiBold)
                                    Text("Lãi gộp: +${br.profit.vndFormat()} đ", fontSize = 12.sp, color = ProColors.Emerald, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                val suggestions = inventoryStats?.reorderSuggestions ?: emptyList()
                if (invStatsFocus == "ALL" || invStatsFocus == "REORDER") {
                    if (suggestions.isNotEmpty()) {
                        item {
                            ProSectionHeader(
                                title = "Gợi ý nhập hàng (${suggestions.size})",
                                actionText = "Mở Kho hàng →",
                                onAction = onGoToInventory,
                            )
                        }
                        items(suggestions, key = { "an_sug_${it.itemId}" }) { sug ->
                            val matchedItem = inventoryItems.firstOrNull { it.id == sug.itemId }
                            ProCard(accentBorderColor = ProColors.Amber.copy(alpha = 0.4f)) {
                                Row(
                                    Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(sug.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                                        Text(
                                            "${sug.courtName} · Còn ${sug.currentStock} / Ngưỡng ${sug.minAlertThreshold} ${sug.unit}",
                                            fontSize = 12.sp,
                                            color = ProColors.Rose,
                                        )
                                        Text(
                                            "Đề xuất nhập +${sug.suggestedQty} ${sug.unit} (dự kiến ${sug.estimatedCost.vndFormat()} đ)",
                                            fontSize = 12.sp,
                                            color = ProColors.SubInk,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                    if (matchedItem != null) {
                                        Button(
                                            onClick = { onQuickReorder(matchedItem, sug.suggestedQty) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                                        ) {
                                            Text("+ Nhập", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (invStatsFocus == "REORDER") {
                        item {
                            EmptyStateCard(
                                title = "Tất cả mặt hàng đều đủ tồn kho",
                                subtitle = "Chưa có sản phẩm nào chạm ngưỡng cảnh báo nhập thêm.",
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDateRangeDialog) {
        AnalyticsDateRangeBottomSheet(
            selectedPeriod = selectedPeriod,
            initialStart = customStartDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ?: LocalDate.now().minusDays(6),
            initialEnd = customEndDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ?: LocalDate.now(),
            onDismiss = { showDateRangeDialog = false },
            onSelectQuickPeriod = { periodKey ->
                showDateRangeDialog = false
                onSelectPeriod(periodKey)
            },
            onApplyCustomRange = { sDate, eDate ->
                showDateRangeDialog = false
                onSelectCustomRange(sDate.toString(), eDate.toString())
            },
        )
    }
}

@Composable
internal fun OwnerPeriodSelectorBar(
    selectedPeriod: String,
    customStartDate: String?,
    customEndDate: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    val shortFmt = remember { DateTimeFormatter.ofPattern("dd/MM") }
    val fullFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    val periodTitle = when (selectedPeriod) {
        "TODAY" -> "Hôm nay"
        "WEEK" -> "Tuần này"
        "MONTH" -> "Tháng này"
        "CUSTOM" -> "Khoảng tùy chọn"
        else -> "Tất cả thời gian"
    }
    val periodSub = remember(selectedPeriod, customStartDate, customEndDate) {
        when (selectedPeriod) {
            "TODAY" -> today.format(fullFmt)
            "WEEK" -> {
                val ws = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                "${ws.format(shortFmt)} – ${ws.plusDays(6).format(fullFmt)}"
            }
            "MONTH" -> {
                val ms = today.withDayOfMonth(1)
                val me = today.withDayOfMonth(today.lengthOfMonth())
                "${ms.format(shortFmt)} – ${me.format(fullFmt)}"
            }
            "CUSTOM" -> {
                val s = customStartDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                val e = customEndDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                when {
                    s != null && e != null && s == e -> s.format(fullFmt)
                    s != null && e != null -> "${s.format(fullFmt)} – ${e.format(fullFmt)}"
                    s != null -> "Từ ${s.format(fullFmt)}"
                    else -> "Tùy chọn ngày"
                }
            }
            else -> "Toàn bộ lịch sử giao dịch"
        }
    }

    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProColors.Border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ProColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.DateRange,
                    contentDescription = null,
                    tint = ProColors.Primary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = periodTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProColors.Ink,
                    maxLines = 1,
                )
                Text(
                    text = periodSub,
                    fontSize = 11.5.sp,
                    color = ProColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                color = ProColors.PrimarySoft,
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        "Chọn kỳ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProColors.Primary,
                    )
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = ProColors.Primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnalyticsDateRangeBottomSheet(
    selectedPeriod: String,
    initialStart: LocalDate,
    initialEnd: LocalDate,
    onDismiss: () -> Unit,
    onSelectQuickPeriod: (String) -> Unit,
    onApplyCustomRange: (LocalDate, LocalDate) -> Unit,
) {
    var startDate by remember { mutableStateOf(initialStart) }
    var endDate by remember { mutableStateOf(if (initialEnd.isBefore(initialStart)) initialStart else initialEnd) }
    var pickingTarget by remember { mutableStateOf<String?>(null) } // "START" | "END" | null
    val fullFmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val today = remember { LocalDate.now() }
    val daysCount = remember(startDate, endDate) {
        (java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1L).coerceAtLeast(1L)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "Chọn kỳ báo cáo",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ProColors.Ink,
            )

            // 1-Tap Quick Period Grid (2 rows x 3 cols — zero horizontal scrolling!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPeriodTile("Tất cả", selectedPeriod == "ALL", Modifier.weight(1f)) {
                        onSelectQuickPeriod("ALL")
                    }
                    QuickPeriodTile("Hôm nay", selectedPeriod == "TODAY", Modifier.weight(1f)) {
                        onSelectQuickPeriod("TODAY")
                    }
                    QuickPeriodTile("Tuần này", selectedPeriod == "WEEK", Modifier.weight(1f)) {
                        onSelectQuickPeriod("WEEK")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPeriodTile("Tháng này", selectedPeriod == "MONTH", Modifier.weight(1f)) {
                        onSelectQuickPeriod("MONTH")
                    }
                    QuickPeriodTile(
                        "7 ngày qua",
                        selectedPeriod == "CUSTOM" && startDate == today.minusDays(6) && endDate == today,
                        Modifier.weight(1f),
                    ) {
                        onApplyCustomRange(today.minusDays(6), today)
                    }
                    QuickPeriodTile(
                        "30 ngày qua",
                        selectedPeriod == "CUSTOM" && startDate == today.minusDays(29) && endDate == today,
                        Modifier.weight(1f),
                    ) {
                        onApplyCustomRange(today.minusDays(29), today)
                    }
                }
            }

            HorizontalDivider(color = ProColors.Border)

            // Custom Date Range Section
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Hoặc chọn khoảng ngày tùy chỉnh",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProColors.Ink,
                )
                ProStatusDotPill(
                    text = "$daysCount ngày",
                    dotColor = ProColors.Primary,
                    textColor = ProColors.Primary,
                    bgColor = ProColors.PrimarySoft,
                )
            }

            // Two Clean Clickable Date Fields: Từ ngày -> Đến ngày
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DateRangeFieldCard(
                    label = "Từ ngày",
                    value = startDate.format(fullFmt),
                    onClick = { pickingTarget = "START" },
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = ProColors.Muted,
                    modifier = Modifier.size(18.dp),
                )
                DateRangeFieldCard(
                    label = "Đến ngày",
                    value = endDate.format(fullFmt),
                    onClick = { pickingTarget = "END" },
                    modifier = Modifier.weight(1f),
                )
            }

            // Action Buttons
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                ) {
                    Text("Đóng", fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                }
                Button(
                    onClick = { onApplyCustomRange(startDate, endDate) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text("Áp dụng khoảng ngày", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

    if (pickingTarget != null) {
        val isStart = pickingTarget == "START"
        val current = if (isStart) startDate else endDate
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickingTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val ms = pickerState.selectedDateMillis
                        if (ms != null) {
                            val picked = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                            if (isStart) {
                                startDate = picked
                                if (endDate.isBefore(picked)) endDate = picked
                            } else {
                                endDate = picked
                                if (startDate.isAfter(picked)) startDate = picked
                            }
                        }
                        pickingTarget = null
                    },
                ) {
                    Text("Chọn", fontWeight = FontWeight.Bold, color = ProColors.Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingTarget = null }) {
                    Text("Đóng")
                }
            },
        ) {
            DatePicker(
                state = pickerState,
                showModeToggle = false,
            )
        }
    }
}

@Composable
private fun QuickPeriodTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ProColors.Primary else ProColors.Surface,
        border = BorderStroke(1.dp, if (selected) ProColors.Primary else ProColors.Border),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else ProColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DateRangeFieldCard(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ProColors.Surface,
        border = BorderStroke(1.dp, ProColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ProColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = ProColors.Primary,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 11.sp, color = ProColors.Muted)
                Text(
                    value,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProColors.Ink,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ExecutiveRevenueHeroCard(
    overview: OwnerOverviewData,
    periodLabel: String,
) {
    val heroBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF1D4ED8)),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(heroBrush)
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Tổng doanh thu · $periodLabel",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f),
                )
                ProStatusDotPill(
                    text = "${overview.totalBookings} đơn",
                    dotColor = Color(0xFF34D399),
                    textColor = Color.White,
                    bgColor = Color.White.copy(alpha = 0.16f),
                )
            }
            Text(
                "${overview.totalRevenue.vndFormat()} đ",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-0.5).sp,
            )

            // 3-Column Glassmorphic Breakdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Tiền thuê sân", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${overview.courtRevenue.vndShort()} đ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93C5FD),
                    )
                }
                Box(
                    Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.18f)),
                )
                Column(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                ) {
                    Text("Dịch vụ & POS", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${overview.posRevenue.vndShort()} đ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6EE7B7),
                    )
                }
                Box(
                    Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.18f)),
                )
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text("Đang đá", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${overview.activeBookings} trận",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMiniKpiCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    ProCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                }
                Text(
                    title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = ProColors.SubInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                value,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ProColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                fontSize = 11.sp,
                color = ProColors.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DailyRevenueTrendChartCard(
    dailyTrend: List<DailyRevenuePoint>,
) {
    val defaultSelectedIdx = remember(dailyTrend) {
        val peak = dailyTrend.indices.maxByOrNull { dailyTrend[it].totalRevenue }
        if (peak != null && dailyTrend[peak].totalRevenue > 0L) peak else dailyTrend.lastIndex.coerceAtLeast(0)
    }
    var selectedIdx by remember(dailyTrend) { mutableIntStateOf(defaultSelectedIdx) }
    val selected = dailyTrend.getOrNull(selectedIdx)
    val maxVal = remember(dailyTrend) {
        dailyTrend.maxOfOrNull { it.totalRevenue }.takeIf { (it ?: 0L) > 0L } ?: 1L
    }

    ProCard {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Xu hướng doanh thu 7 ngày", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ProColors.Ink)
                    Text("Chạm vào từng cột để xem chi tiết ngày", fontSize = 11.sp, color = ProColors.Muted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(color = ProColors.Primary, label = "Sân")
                    LegendDot(color = ProColors.Emerald, label = "POS")
                }
            }

            if (dailyTrend.isEmpty()) {
                Text("Chưa có dữ liệu doanh thu 7 ngày gần nhất.", fontSize = 12.5.sp, color = ProColors.Muted)
            } else {
                // Interactive Tooltip Banner for Selected Day
                if (selected != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ProColors.Surface)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "${selected.dayLabel}, ${selected.label} · ${selected.bookingCount} đơn",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProColors.SubInk,
                            )
                            Text(
                                "Sân: ${selected.courtRevenue.vndShort()} đ  ·  POS: ${selected.posRevenue.vndShort()} đ",
                                fontSize = 11.sp,
                                color = ProColors.Muted,
                            )
                        }
                        Text(
                            "${selected.totalRevenue.vndFormat()} đ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ProColors.Primary,
                        )
                    }
                }

                // Vertical Stacked Bar Chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    dailyTrend.forEachIndexed { idx, pt ->
                        val isSel = idx == selectedIdx
                        val totalRatio = (pt.totalRevenue.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val courtRatio = if (pt.totalRevenue > 0L) (pt.courtRevenue.toFloat() / pt.totalRevenue.toFloat()).coerceIn(0f, 1f) else 0f
                        val posRatio = (1f - courtRatio).coerceIn(0f, 1f)

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedIdx = idx }
                                .padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text(
                                text = if (pt.totalRevenue > 0L) pt.totalRevenue.vndShort() else "",
                                fontSize = 9.5.sp,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSel) ProColors.Primary else ProColors.Muted,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                // Subtle background rail
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) ProColors.PrimarySoft else ProColors.Surface),
                                )
                                // Stacked fill bar
                                if (pt.totalRevenue > 0L) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(totalRatio.coerceAtLeast(0.08f))
                                            .clip(RoundedCornerShape(6.dp)),
                                    ) {
                                        if (posRatio > 0.01f) {
                                            Box(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .weight(posRatio)
                                                    .background(if (isSel) ProColors.Emerald else ProColors.Emerald.copy(alpha = 0.72f)),
                                            )
                                        }
                                        if (courtRatio > 0.01f) {
                                            Box(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .weight(courtRatio)
                                                    .background(if (isSel) ProColors.Primary else ProColors.Primary.copy(alpha = 0.78f)),
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = pt.dayLabel,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSel) ProColors.Primary else ProColors.Ink,
                                maxLines = 1,
                            )
                            Text(
                                text = pt.label,
                                fontSize = 9.sp,
                                color = ProColors.Muted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DualBreakdownDonutCard(overview: OwnerOverviewData) {
    val cashVal = overview.cashRevenue.coerceAtLeast(0L)
    val qrVal = overview.qrRevenue.coerceAtLeast(0L)
    val walletVal = overview.walletRevenue.coerceAtLeast(0L)
    val sumChannels = (cashVal + qrVal + walletVal).coerceAtLeast(1L)
    val cashPct = ((cashVal * 100.0) / sumChannels).toInt()
    val qrPct = ((qrVal * 100.0) / sumChannels).toInt()
    val walletPct = (100 - cashPct - qrPct).coerceAtLeast(0)

    val courtVal = overview.courtRevenue.coerceAtLeast(0L)
    val posVal = overview.posRevenue.coerceAtLeast(0L)
    val sumSrc = (courtVal + posVal).coerceAtLeast(1L)
    val courtPct = ((courtVal * 100.0) / sumSrc).toInt()
    val posPct = (100 - courtPct).coerceAtLeast(0)

    val channelSlices = buildList {
        add(DonutSlice("Tiền mặt", cashVal, Color(0xFF3B82F6)))
        add(DonutSlice("VietQR", qrVal, ProColors.Emerald))
        if (walletVal > 0L) add(DonutSlice("Ví", walletVal, ProColors.Amber))
    }
    val sourceSlices = listOf(
        DonutSlice("Thuê sân", courtVal, ProColors.Primary),
        DonutSlice("Quầy POS", posVal, ProColors.Emerald),
    )

    ProCard {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Cơ cấu dòng tiền & nguồn thu", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ProColors.Ink)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Left: Payment Channels
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Kênh thanh toán", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                    AnalyticsDonutChart(
                        slices = channelSlices,
                        centerTitle = if (qrVal >= cashVal) "$qrPct%" else "$cashPct%",
                        centerSubtitle = if (qrVal >= cashVal) "VietQR" else "Tiền mặt",
                        size = 94.dp,
                        strokeWidth = 12.dp,
                    )
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DonutLegendRow(Color(0xFF3B82F6), "Tiền mặt", "${cashVal.vndShort()} đ", "$cashPct%")
                        DonutLegendRow(ProColors.Emerald, "VietQR", "${qrVal.vndShort()} đ", "$qrPct%")
                        if (walletVal > 0L) {
                            DonutLegendRow(ProColors.Amber, "Ví", "${walletVal.vndShort()} đ", "$walletPct%")
                        }
                    }
                }

                Box(
                    Modifier
                        .width(1.dp)
                        .height(175.dp)
                        .background(ProColors.Border),
                )

                // Right: Revenue Source
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Nguồn doanh thu", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                    AnalyticsDonutChart(
                        slices = sourceSlices,
                        centerTitle = "$courtPct%",
                        centerSubtitle = "Thuê sân",
                        size = 94.dp,
                        strokeWidth = 12.dp,
                    )
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DonutLegendRow(ProColors.Primary, "Thuê sân", "${courtVal.vndShort()} đ", "$courtPct%")
                        DonutLegendRow(ProColors.Emerald, "Dịch vụ/POS", "${posVal.vndShort()} đ", "$posPct%")
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsDonutChart(
    slices: List<DonutSlice>,
    centerTitle: String,
    centerSubtitle: String,
    size: Dp = 96.dp,
    strokeWidth: Dp = 12.dp,
) {
    val total = slices.sumOf { it.value.coerceAtLeast(0L) }
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            if (total <= 0L) {
                drawArc(
                    color = Color(0xFFE2E8F0),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx),
                )
            } else {
                var startAngle = -90f
                val nonZero = slices.filter { it.value > 0L }
                val gapDeg = if (nonZero.size > 1) 3.5f else 0f
                nonZero.forEach { slice ->
                    val sweep = (slice.value.toFloat() / total.toFloat()) * 360f
                    val drawSweep = (sweep - gapDeg).coerceAtLeast(2f)
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = drawSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt),
                    )
                    startAngle += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (total > 0L) centerTitle else "0%",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ProColors.Ink,
                lineHeight = 16.sp,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
                text = centerSubtitle,
                fontSize = 9.5.sp,
                color = ProColors.Muted,
                maxLines = 1,
                lineHeight = 11.sp,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
        }
    }
}

@Composable
private fun DonutLegendRow(
    color: Color,
    label: String,
    amount: String,
    pct: String,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(color))
            Text(label, fontSize = 11.sp, color = ProColors.SubInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("$amount ($pct)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ProColors.Ink, maxLines = 1)
    }
}

@Composable
private fun PeakHoursBarChartCard(hourlyStats: List<HourlyRevenueStat>) {
    val maxRev = remember(hourlyStats) {
        hourlyStats.maxOfOrNull { it.revenue }.takeIf { (it ?: 0L) > 0L } ?: 1L
    }
    val peakBucket = remember(hourlyStats) {
        hourlyStats.maxByOrNull { it.revenue }?.takeIf { it.revenue > 0L }?.bucket
    }

    ProCard {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Phân bổ doanh thu theo khung giờ", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = ProColors.Ink)
                    Text("Xác định khung giờ vàng để tối ưu giá sân", fontSize = 11.sp, color = ProColors.Muted)
                }
                if (peakBucket != null) {
                    ProStatusDotPill("★ ${peakBucket}h", ProColors.Amber, ProColors.Amber, ProColors.AmberBg)
                }
            }

            if (hourlyStats.isEmpty()) {
                Text("Chưa có dữ liệu khung giờ.", fontSize = 12.5.sp, color = ProColors.Muted)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    hourlyStats.forEach { h ->
                        val isPeak = h.bucket == peakBucket && h.revenue > 0L
                        val ratio = (h.revenue.toFloat() / maxRev.toFloat()).coerceIn(0f, 1f)
                        val barColor = if (isPeak) ProColors.Amber else ProColors.Primary
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text(
                                text = if (h.revenue > 0L) h.revenue.vndShort() else "-",
                                fontSize = 9.5.sp,
                                fontWeight = if (isPeak) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isPeak) ProColors.Amber else ProColors.SubInk,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(ProColors.Surface),
                                )
                                if (h.revenue > 0L) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(ratio.coerceAtLeast(0.1f)),
                                    ) {
                                        drawRoundRect(
                                            color = barColor,
                                            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = h.bucket,
                                fontSize = 10.sp,
                                fontWeight = if (isPeak) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isPeak) ProColors.Amber else ProColors.Ink,
                                maxLines = 1,
                            )
                            Text(
                                text = "${h.bookingCount} đơn",
                                fontSize = 9.sp,
                                color = ProColors.Muted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCustomerRowCard(rank: Int, customer: TopCustomerStat) {
    val initials = remember(customer.name) {
        val parts = customer.name.trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "KH"
        }
    }
    ProCard {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RankMedalBadge(rank = rank)
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(ProColors.PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    initials,
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ProColors.Primary,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    customer.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = ProColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    buildString {
                        if (customer.phone.isNotBlank()) append("${customer.phone} · ")
                        append("${customer.bookingCount} lượt đặt")
                    },
                    fontSize = 11.5.sp,
                    color = ProColors.Muted,
                )
            }
            Text(
                "${customer.totalSpent.vndFormat()} đ",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = ProColors.Emerald,
            )
        }
    }
}

@Composable
private fun RankMedalBadge(rank: Int) {
    val (bg, fg) = when (rank) {
        1 -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        2 -> Color(0xFFE2E8F0) to Color(0xFF334155)
        3 -> Color(0xFFFFEDD5) to Color(0xFFC2410C)
        else -> ProColors.PrimarySoft to ProColors.Primary
    }
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "#$rank",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            lineHeight = 12.sp,
            color = fg,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = ProColors.SubInk, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AnalyticsInventoryHeroCard(stats: OwnerInventoryStatsData?) {
    val revenue = stats?.totalRevenue ?: 0L
    val cogs = stats?.totalCogs ?: 0L
    val profit = stats?.grossProfit ?: 0L
    val margin = stats?.profitMarginPercent ?: 0.0
    val potentialRev = stats?.totalPotentialRevenue ?: 0L

    ProCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProHeroBrush)
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Lợi nhuận gộp hàng hóa", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.85f))
                        Text(
                            "${profit.vndFormat()} đ",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                            Text(
                                "Biên $margin%",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Doanh thu bán", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                        Text("${revenue.vndShort()} đ", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text("Giá vốn (COGS)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                        Text("${cogs.vndShort()} đ", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDE68A))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Dự thu hàng tồn", fontSize = 11.sp, color = Color.White.copy(alpha = 0.78f))
                        Text("${potentialRev.vndShort()} đ", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7))
                    }
                }
            }
        }
    }
}
