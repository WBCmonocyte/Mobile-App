package com.example.easysport.ui.owner

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalContext
import com.example.easysport.data.remote.StaffOwnerApiClient
import com.example.easysport.ui.common.ProductThumbnail
import com.example.easysport.ui.common.compressPickedImage
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.BranchRevenueItem
import com.example.easysport.data.model.InventoryItemModel
import com.example.easysport.data.model.OwnerSupplierItem
import com.example.easysport.data.model.InventoryTransactionModel
import com.example.easysport.data.model.OwnerInventoryData
import com.example.easysport.data.model.OwnerInventoryStatsData
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProHeroBrush
import com.example.easysport.ui.common.ProKpiCard
import com.example.easysport.ui.common.ProSectionHeader
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.common.vnd
import com.example.easysport.ui.staff.EmptyStateCard
import java.text.NumberFormat
import java.util.Locale

internal fun Long.vndLong(): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(this)
}

@Composable
internal fun OwnerInventoryTab(
    inventoryData: OwnerInventoryData?,
    branches: List<BranchRevenueItem>,
    selectedBranchId: String?,
    onSelectBranch: (String?) -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (InventoryItemModel) -> Unit,
    onRestockItem: (InventoryItemModel) -> Unit,
    onAdjustItem: (InventoryItemModel) -> Unit,
    onWastageItem: (InventoryItemModel) -> Unit,
    onTransferItem: (InventoryItemModel) -> Unit,
    onDeleteItem: (InventoryItemModel) -> Unit,
    onSyncCatalog: (targetCourtId: String) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("ALL") } // ALL | DRINK | EQUIPMENT | ACCESSORY | LOW
    var txTypeFilter by remember { mutableStateOf("ALL") } // ALL | IMPORT | SALE | TRANSFER | WASTAGE | ADJUST
    var subMode by remember { mutableStateOf("STOCK") } // STOCK | HISTORY

    val items = inventoryData?.items ?: emptyList()
    val transactions = inventoryData?.transactions ?: emptyList()
    val lowStockItems = remember(items) { items.filter { it.lowStock } }

    val filteredItems = remember(items, searchQuery, categoryFilter) {
        val q = searchQuery.trim().lowercase()
        items.filter { item ->
            val catOk = when (categoryFilter) {
                "ALL" -> true
                "LOW" -> item.lowStock || item.stockQuantity <= 0
                else -> item.category.equals(categoryFilter, ignoreCase = true)
            }
            val searchOk = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.courtName.lowercase().contains(q) ||
                item.sku.lowercase().contains(q) ||
                item.barcode.lowercase().contains(q) ||
                item.supplierName.lowercase().contains(q) ||
                item.category.lowercase().contains(q)
            catOk && searchOk
        }
    }

    val filteredTransactions = remember(transactions, txTypeFilter) {
        when (txTypeFilter) {
            "ALL" -> transactions
            "TRANSFER" -> transactions.filter { it.type == "TRANSFER_OUT" || it.type == "TRANSFER_IN" }
            "WASTAGE" -> transactions.filter { it.type == "WASTAGE" || it.type == "DAMAGE" || it.type == "EXPIRED" || it.type == "INTERNAL_USE" }
            "ADJUST" -> transactions.filter { it.type == "ADJUST" || it.type == "AUDIT" }
            else -> transactions.filter { it.type == txTypeFilter }
        }
    }

    val branchOptions = remember(branches) {
        branches.map { Triple(it.courtId, it.courtName, it.address.ifBlank { "${it.fieldCount} sân con" }) }
    }
    val selectedBranchObj = remember(branches, selectedBranchId) {
        branches.firstOrNull { it.courtId == selectedBranchId }
    }
    val totalRetailValue = remember(items) {
        items.sumOf { it.stockQuantity.toLong() * it.sellPrice.toLong() }
    }
    val outOfStockCount = remember(items) { items.count { it.stockQuantity <= 0 } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (branchOptions.isNotEmpty()) {
            item {
                OwnerBranchOptionSelectorBar(
                    options = branchOptions,
                    selectedId = selectedBranchId,
                    allowAll = true,
                    allLabel = "Tất cả chi nhánh",
                    subtitleWhenAll = "Đang xem tổng kho toàn hệ thống · Chạm để lọc sân",
                    actionLabel = "Đổi kho",
                    onSelect = onSelectBranch,
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF1D4ED8))
                        )
                    )
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (selectedBranchObj != null) "Kho chi nhánh đang chọn" else "Tổng quan kho toàn hệ thống",
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.78f),
                            )
                            Text(
                                selectedBranchObj?.courtName ?: "Tất cả ${branches.size} chi nhánh",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ProStatusDotPill(
                            text = when {
                                outOfStockCount > 0 -> "$outOfStockCount hết hàng"
                                lowStockItems.isNotEmpty() -> "${lowStockItems.size} sắp hết"
                                else -> "Tồn ổn định"
                            },
                            dotColor = when {
                                outOfStockCount > 0 -> Color(0xFFFCA5A5)
                                lowStockItems.isNotEmpty() -> Color(0xFFFCD34D)
                                else -> Color(0xFF34D399)
                            },
                            textColor = Color.White,
                            bgColor = when {
                                outOfStockCount > 0 -> Color(0xFFEF4444).copy(alpha = 0.35f)
                                lowStockItems.isNotEmpty() -> Color(0xFFF59E0B).copy(alpha = 0.32f)
                                else -> Color.White.copy(alpha = 0.16f)
                            },
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.13f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Mã / Tổng tồn", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${inventoryData?.totalItems ?: items.size} mã · ${inventoryData?.totalUnits ?: 0}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Giá trị vốn", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${(inventoryData?.totalStockValue ?: 0L).vndLong()}đ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF93C5FD),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Bán dự kiến", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "${totalRetailValue.vndLong()}đ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF6EE7B7),
                            )
                        }
                    }

                    if (selectedBranchId != null) {
                        Surface(
                            onClick = { onSyncCatalog(selectedBranchId) },
                            shape = RoundedCornerShape(11.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    "Đồng bộ danh mục hàng chuẩn sang chi nhánh này",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "STOCK" to "Tồn kho (${items.size})",
                        "HISTORY" to "Lịch sử Nhập/Xuất (${transactions.size})",
                    ).forEach { (code, label) ->
                        val active = subMode == code
                        Surface(
                            color = if (active) ProColors.Primary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { subMode = code }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else ProColors.SubInk,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        when (subMode) {
            "STOCK" -> {
                if (lowStockItems.isNotEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ProColors.RoseBg),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ProColors.Rose.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ProColors.Rose, modifier = Modifier.size(18.dp))
                                    Text(
                                        "Cảnh báo sắp hết hàng (${lowStockItems.size} món)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = ProColors.Rose
                                    )
                                }
                                lowStockItems.take(4).forEach { low ->
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "• ${low.name} (${low.courtName}): còn ${low.stockQuantity} ${low.unit}",
                                            fontSize = 12.5.sp,
                                            color = ProColors.Ink,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        TextButton(
                                            onClick = { onRestockItem(low) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("+ Nhập", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Tìm tên, SKU, mã vạch, nhà cung cấp...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProColors.Muted) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Xóa")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ProColors.Primary,
                            unfocusedBorderColor = ProColors.Border,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "ALL" to "Tất cả",
                            "DRINK" to "Đồ uống",
                            "EQUIPMENT" to "Dụng cụ",
                            "ACCESSORY" to "Phụ kiện",
                            "LOW" to "Sắp hết (${lowStockItems.size})",
                        ).forEach { (code, label) ->
                            item {
                                FilterChip(
                                    selected = categoryFilter == code,
                                    onClick = { categoryFilter = code },
                                    label = { Text(label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Danh sách mặt hàng (${filteredItems.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = ProColors.Ink
                        )
                        Button(
                            onClick = onAddItem,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Thêm món", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (filteredItems.isEmpty()) {
                    item {
                        ProCard {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (items.isEmpty() && selectedBranchObj != null)
                                        "Kho ${selectedBranchObj.courtName} đang trống"
                                    else "Chưa có mặt hàng phù hợp",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ProColors.Ink,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = if (items.isEmpty() && selectedBranchObj != null)
                                        "Nhân viên trực chi nhánh này sẽ chưa thấy hàng trên POS. Bấm đồng bộ để sao chép ngay danh mục chuẩn."
                                    else "Thử đổi từ khóa tìm kiếm hoặc bấm '+ Thêm món' để nhập mặt hàng mới.",
                                    fontSize = 12.5.sp,
                                    color = ProColors.Muted,
                                    textAlign = TextAlign.Center,
                                )
                                if (items.isEmpty() && selectedBranchId != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = { onSyncCatalog(selectedBranchId) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                                    ) {
                                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Đồng bộ danh mục chuẩn ngay", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredItems, key = { it.id }) { item ->
                        val stockColor = when {
                            item.stockQuantity <= 0 -> ProColors.Rose
                            item.lowStock -> ProColors.Amber
                            else -> ProColors.Emerald
                        }
                        val stockBg = when {
                            item.stockQuantity <= 0 -> ProColors.RoseBg
                            item.lowStock -> ProColors.AmberBg
                            else -> ProColors.EmeraldBg
                        }
                        val stockLabel = when {
                            item.stockQuantity <= 0 -> "Hết hàng"
                            item.lowStock -> "Sắp hết: ${item.stockQuantity} ${item.unit}"
                            else -> "Còn ${item.stockQuantity} ${item.unit}"
                        }
                        val catLabel = when (item.category) {
                            "EQUIPMENT" -> "Dụng cụ"
                            "ACCESSORY" -> "Phụ kiện"
                            else -> "Đồ uống"
                        }
                        val unitProfit = item.sellPrice - item.importPrice
                        val marginPct = if (item.sellPrice > 0 && item.importPrice > 0) {
                            ((unitProfit * 100) / item.sellPrice).coerceIn(-99, 99)
                        } else null
                        val stockProgress = if (item.minAlertThreshold > 0) {
                            (item.stockQuantity.toFloat() / (item.minAlertThreshold * 3f)).coerceIn(0f, 1f)
                        } else if (item.stockQuantity > 0) 1f else 0f

                        ProCard(accentBorderColor = if (item.stockQuantity <= 0) ProColors.Rose.copy(alpha = 0.45f) else if (item.lowStock) ProColors.Amber.copy(alpha = 0.45f) else null) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(
                                        imageUrl = item.imageUrl,
                                        category = item.category,
                                        size = 50.dp,
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = ProColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${item.courtName} · $catLabel",
                                            fontSize = 12.sp,
                                            color = ProColors.SubInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    ProStatusDotPill(stockLabel, stockColor, stockColor, stockBg)
                                }

                                if (item.sku.isNotBlank() || item.supplierName.isNotBlank()) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (item.sku.isNotBlank()) {
                                            Row(
                                                Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(ProColors.PrimarySoft)
                                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(13.dp))
                                                Text(item.sku, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                                            }
                                        }
                                        if (item.supplierName.isNotBlank()) {
                                            Text(
                                                "NCC: ${item.supplierName}",
                                                fontSize = 11.5.sp,
                                                color = ProColors.Muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ProColors.Surface)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Nhập: ${item.importPrice.vnd()} đ", fontSize = 12.sp, color = ProColors.SubInk)
                                    Text("Bán: ${item.sellPrice.vnd()} đ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                                    if (item.category == "DRINK" || item.category == "ACCESSORY") {
                                        val marginSuffix = marginPct?.let { " ($it%)" } ?: ""
                                        Text(
                                            "Lãi: ${if (unitProfit >= 0) "+" else ""}${unitProfit.vnd()}đ$marginSuffix",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (unitProfit >= 0) ProColors.Emerald else ProColors.Rose
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { stockProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = stockColor,
                                    trackColor = ProColors.Surface,
                                )

                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onRestockItem(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Nhập kho", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = { onTransferItem(item) },
                                        enabled = item.stockQuantity > 0 && branches.size > 1,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Chuyển kho", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onWastageItem(item) },
                                        enabled = item.stockQuantity > 0,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ProColors.Rose)
                                    ) {
                                        Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Xuất hủy", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = { onAdjustItem(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Kiểm kê", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    IconButton(onClick = { onEditItem(item) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Sửa", tint = ProColors.SubInk, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteItem(item) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa", tint = ProColors.Rose, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    ProSectionHeader("Nhật ký biến động kho")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "ALL" to "Tất cả",
                            "IMPORT" to "Nhập kho",
                            "SALE" to "Bán POS",
                            "TRANSFER" to "Chuyển kho",
                            "WASTAGE" to "Xuất hủy",
                            "ADJUST" to "Kiểm kê",
                        ).forEach { (code, label) ->
                            item {
                                FilterChip(
                                    selected = txTypeFilter == code,
                                    onClick = { txTypeFilter = code },
                                    label = { Text(label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
                if (filteredTransactions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Chưa có giao dịch kho phù hợp",
                            subtitle = "Các lần nhập, bán POS, chuyển kho, xuất hủy hoặc kiểm kê sẽ tự động ghi lại tại đây."
                        )
                    }
                } else {
                    items(filteredTransactions, key = { it.id }) { tx ->
                        val (typeLabel, typeColor, typeBg) = when (tx.type) {
                            "IMPORT" -> Triple("Nhập kho", ProColors.Emerald, ProColors.EmeraldBg)
                            "SALE" -> Triple("Bán POS", ProColors.Primary, ProColors.PrimarySoft)
                            "TRANSFER_OUT" -> Triple("Chuyển đi", ProColors.Amber, ProColors.AmberBg)
                            "TRANSFER_IN" -> Triple("Nhận chuyển", ProColors.Sky, ProColors.SkyBg)
                            "WASTAGE" -> Triple("Hao hụt (NV)", ProColors.Rose, ProColors.RoseBg)
                            "DAMAGE" -> Triple("Hàng hỏng", ProColors.Rose, ProColors.RoseBg)
                            "EXPIRED" -> Triple("Hết hạn", ProColors.Rose, ProColors.RoseBg)
                            "INTERNAL_USE" -> Triple("Dùng nội bộ", ProColors.Amber, ProColors.AmberBg)
                            "AUDIT" -> Triple("Kiểm kê (NV)", ProColors.Sky, ProColors.SkyBg)
                            else -> Triple("Kiểm kê", ProColors.Amber, ProColors.AmberBg)
                        }
                        val deltaStr = if (tx.quantityDelta > 0) "+${tx.quantityDelta}" else "${tx.quantityDelta}"
                        ProCard {
                            Row(
                                Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(typeBg)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(deltaStr, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = typeColor)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            tx.itemName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = ProColors.Ink,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ProStatusDotPill(typeLabel, typeColor, typeColor, typeBg)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text("Tồn sau GD: ${tx.stockAfter} · ${tx.createdBy}", fontSize = 12.sp, color = ProColors.SubInk)
                                    if (tx.note.isNotBlank()) {
                                        Text(tx.note, fontSize = 11.5.sp, color = ProColors.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RestockInventoryDialog(
    item: InventoryItemModel,
    initialQuantity: Int = 24,
    suppliers: List<OwnerSupplierItem> = emptyList(),
    onQuickAddSupplier: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onConfirm: (quantity: Int, unitCost: Int, note: String, supplierName: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var qtyText by remember(item.id, initialQuantity) { mutableStateOf(initialQuantity.toString()) }
    var costText by remember(item.id) { mutableStateOf(item.importPrice.toString()) }
    var supplierName by remember(item.id) { mutableStateOf(item.supplierName) }
    var note by remember(item.id) { mutableStateOf("Nhập thêm hàng vào kho") }

    val qty = qtyText.toIntOrNull() ?: 0
    val cost = costText.toIntOrNull() ?: item.importPrice
    val totalSpend = qty.toLong() * cost.toLong()
    val stockAfter = item.stockQuantity + qty

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .navigationBarsPadding(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Nhập kho: ${item.name}", fontWeight = FontWeight.Bold, fontSize = 17.5.sp, color = ProColors.Ink)
                    Text("Tồn hiện tại: ${item.stockQuantity} ${item.unit} · ${item.courtName}", fontSize = 12.sp, color = ProColors.SubInk)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = ProColors.Muted)
                }
            }
            HorizontalDivider(color = ProColors.Border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // SECTION 1: SỐ LƯỢNG & GIÁ VỐN
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Số lượng & Giá vốn nhập", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(12, 24, 48, 100).forEach { preset ->
                                val sel = qty == preset
                                FilterChip(
                                    selected = sel,
                                    onClick = { qtyText = preset.toString() },
                                    label = { Text("+$preset", fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = qtyText,
                                onValueChange = { qtyText = it.filter(Char::isDigit) },
                                label = { Text("Số lượng (${item.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = costText,
                                onValueChange = { costText = it.filter(Char::isDigit) },
                                label = { Text("Giá vốn (đ/${item.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Surface(
                            color = Color(0xFFEEF4FF),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("Thành tiền phiếu nhập", fontSize = 11.5.sp, color = ProColors.SubInk)
                                    Text("Tồn sau nhập: $stockAfter ${item.unit}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                                }
                                Text(
                                    "${String.format("%,d", totalSpend).replace(',', '.')} đ",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ProColors.Primary,
                                )
                            }
                        }
                    }
                }

                // SECTION 2: NHÀ CUNG CẤP & GHI CHÚ
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Nhà cung cấp & Ghi chú phiếu nhập", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        SupplierPickerField(
                            selectedSupplierName = supplierName,
                            suppliers = suppliers,
                            onSelectSupplier = { supplierName = it },
                            onQuickAddSupplier = onQuickAddSupplier,
                            label = "Chọn nhà cung cấp",
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Nhập định kỳ tuần", "Bổ sung hàng sắp hết", "Nhập hàng cuối tuần").forEach { preset ->
                                item {
                                    AssistChip(onClick = { note = preset }, label = { Text(preset, fontSize = 11.5.sp) })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Ghi chú phiếu nhập") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            HorizontalDivider(color = ProColors.Border)
            Row(
                Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.35f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Hủy", fontWeight = FontWeight.SemiBold) }
                Button(
                    enabled = qty > 0,
                    onClick = { onConfirm(qty, cost, note.trim(), supplierName.trim()) },
                    modifier = Modifier.weight(0.65f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text("Xác nhận nhập kho", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
internal fun WastageInventoryDialog(
    item: InventoryItemModel,
    onDismiss: () -> Unit,
    onConfirm: (quantity: Int, reasonType: String, note: String) -> Unit,
) {
    var qtyText by remember { mutableStateOf("1") }
    var reasonType by remember { mutableStateOf("DAMAGE") }
    var note by remember { mutableStateOf("Hư hỏng / rơi vỡ tại quầy") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Xuất hủy / Tiêu hao: ${item.name}", fontWeight = FontWeight.Bold, color = ProColors.Rose, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tồn hiện tại: ${item.stockQuantity} ${item.unit} · Giá vốn: ${item.importPrice.vnd()} đ", fontSize = 12.5.sp, color = ProColors.SubInk)
                Text("Loại xuất kho", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "DAMAGE" to "Hỏng hóc / Vỡ",
                        "EXPIRED" to "Hết hạn",
                        "INTERNAL_USE" to "Dùng nội bộ",
                    ).forEach { (code, label) ->
                        item {
                            FilterChip(
                                selected = reasonType == code,
                                onClick = {
                                    reasonType = code
                                    note = when (code) {
                                        "EXPIRED" -> "Hàng quá hạn sử dụng"
                                        "INTERNAL_USE" -> "Nhân viên dùng / Tài trợ giải sân"
                                        else -> "Hư hỏng / rơi vỡ tại quầy"
                                    }
                                },
                                label = { Text(label, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                    label = { Text("Số lượng xuất (tối đa ${item.stockQuantity})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Lý do chi tiết") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val qty = qtyText.toIntOrNull() ?: 0
            TextButton(
                enabled = qty in 1..item.stockQuantity,
                onClick = { onConfirm(qty, reasonType, note.trim()) }
            ) {
                Text("Xác nhận xuất hủy", color = ProColors.Rose, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = EsColors.Body) }
        }
    )
}

@Composable
internal fun TransferInventoryDialog(
    item: InventoryItemModel,
    branches: List<BranchRevenueItem>,
    onDismiss: () -> Unit,
    onConfirm: (targetCourtId: String, quantity: Int, note: String) -> Unit,
) {
    val targetBranches = remember(branches, item.courtId) {
        branches.filter { it.courtId != item.courtId }
    }
    var targetCourtId by remember(targetBranches) {
        mutableStateOf(targetBranches.firstOrNull()?.courtId ?: "")
    }
    var qtyText by remember { mutableStateOf(minOf(10, item.stockQuantity).coerceAtLeast(1).toString()) }
    var note by remember { mutableStateOf("Điều chuyển bổ sung hàng giữa chi nhánh") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Điều chuyển kho: ${item.name}", fontWeight = FontWeight.Bold, color = EsColors.Title, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Từ kho: ${item.courtName} (còn ${item.stockQuantity} ${item.unit})", fontSize = 12.5.sp, color = ProColors.SubInk)
                if (targetBranches.isEmpty()) {
                    Text("Chưa có chi nhánh khác để điều chuyển.", color = ProColors.Rose, fontSize = 13.sp)
                } else {
                    Text("Chuyển đến chi nhánh:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
                    val targetOpts = remember(targetBranches) {
                        targetBranches.map { Triple(it.courtId, it.courtName, it.address.ifBlank { "${it.fieldCount} sân con" }) }
                    }
                    OwnerBranchOptionSelectorBar(
                        options = targetOpts,
                        selectedId = targetCourtId,
                        allowAll = false,
                        actionLabel = "Chọn sân",
                        onSelect = { id -> if (id != null) targetCourtId = id },
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text("Số lượng chuyển (${item.unit}, tối đa ${item.stockQuantity})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú điều chuyển") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            val qty = qtyText.toIntOrNull() ?: 0
            TextButton(
                enabled = targetCourtId.isNotBlank() && qty in 1..item.stockQuantity,
                onClick = { onConfirm(targetCourtId, qty, note.trim()) }
            ) {
                Text("Chuyển kho ngay", color = EsColors.Primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = EsColors.Body) }
        }
    )
}

@Composable
internal fun AdjustInventoryDialog(
    item: InventoryItemModel,
    onDismiss: () -> Unit,
    onConfirm: (newStock: Int, note: String) -> Unit,
) {
    var stockText by remember { mutableStateOf(item.stockQuantity.toString()) }
    var note by remember { mutableStateOf("Kiểm kê thực tế tại quầy") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Kiểm kê: ${item.name}", fontWeight = FontWeight.Bold, color = EsColors.Title, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Số lượng trên hệ thống: ${item.stockQuantity} ${item.unit}", fontSize = 12.5.sp, color = ProColors.SubInk)
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter(Char::isDigit) },
                    label = { Text("Số lượng thực tế đếm được") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Lý do điều chỉnh") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val ns = stockText.toIntOrNull()
            TextButton(
                enabled = ns != null && ns >= 0,
                onClick = { if (ns != null) onConfirm(ns, note.trim()) }
            ) {
                Text("Lưu kiểm kê", color = EsColors.Primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = EsColors.Body) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InventoryItemFormDialog(
    existing: InventoryItemModel?,
    branches: List<BranchRevenueItem>,
    defaultBranchId: String?,
    suppliers: List<OwnerSupplierItem> = emptyList(),
    onQuickAddSupplier: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (
        courtId: String,
        name: String,
        category: String,
        unit: String,
        importPrice: Int,
        sellPrice: Int,
        stockQuantity: Int,
        minAlert: Int,
        sku: String,
        barcode: String,
        supplierName: String,
        imageUrl: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCourtId by remember {
        mutableStateOf(existing?.courtId ?: defaultBranchId ?: branches.firstOrNull()?.courtId ?: "court_thanh_phat")
    }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "DRINK") }
    var unit by remember { mutableStateOf(existing?.unit ?: "chai") }
    var importPriceText by remember { mutableStateOf((existing?.importPrice ?: 8000).toString()) }
    var sellPriceText by remember { mutableStateOf((existing?.sellPrice ?: 15000).toString()) }
    var stockText by remember { mutableStateOf((existing?.stockQuantity ?: 24).toString()) }
    var minAlertText by remember { mutableStateOf((existing?.minAlertThreshold ?: 10).toString()) }
    var sku by remember { mutableStateOf(existing?.sku ?: "") }
    var barcode by remember { mutableStateOf(existing?.barcode ?: "") }
    var supplierName by remember { mutableStateOf(existing?.supplierName ?: "") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }
    var isUploadingImage by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploadingImage = true
                val bytes = compressPickedImage(context, uri)
                if (bytes == null) {
                    Toast.makeText(context, "Không thể đọc ảnh đã chọn.", Toast.LENGTH_SHORT).show()
                } else {
                    StaffOwnerApiClient.uploadOwnerImage(bytes, "product.jpg")
                        .onSuccess { uploadedUrl ->
                            imageUrl = uploadedUrl
                            Toast.makeText(context, "Đã tải ảnh sản phẩm lên thành công", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure { err ->
                            Toast.makeText(context, err.message ?: "Lỗi tải ảnh lên", Toast.LENGTH_LONG).show()
                        }
                }
                isUploadingImage = false
            }
        }
    }

    val imp = importPriceText.toIntOrNull() ?: 0
    val sell = sellPriceText.toIntOrNull() ?: 0
    val stk = stockText.toIntOrNull() ?: 0
    val minA = minAlertText.toIntOrNull() ?: 10
    val nameInvalid = submitted && name.isBlank()
    val unitInvalid = submitted && unit.isBlank()
    val sellInvalid = submitted && sell <= 0
    val grossProfit = sell - imp
    val marginPct = if (sell > 0) ((grossProfit * 100.0) / sell).toInt() else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (existing == null) "Thêm mặt hàng vào kho" else "Chỉnh sửa mặt hàng",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ProColors.Ink,
                    )
                    Text(
                        "Thiết lập giá vốn, giá bán POS và nhà cung cấp chuẩn",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = ProColors.Muted)
                }
            }
            HorizontalDivider(color = ProColors.Border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // SECTION 1: THÔNG TIN HÀNG HÓA
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Thông tin sản phẩm", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)

                        // Ảnh sản phẩm (chọn từ thư viện máy hoặc dán URL)
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ProductThumbnail(
                                imageUrl = imageUrl,
                                category = category,
                                size = 64.dp,
                                cornerRadius = 14.dp,
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        enabled = !isUploadingImage,
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        if (isUploadingImage) {
                                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            if (isUploadingImage) "Đang tải..." else "Chọn ảnh từ máy",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    if (imageUrl.isNotBlank()) {
                                        TextButton(
                                            onClick = { imageUrl = "" },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text("Xóa ảnh", fontSize = 12.sp, color = ProColors.Rose)
                                        }
                                    }
                                }
                                Text(
                                    "Hiển thị trên Quầy POS & Kho hàng (tối đa 3MB)",
                                    fontSize = 11.sp,
                                    color = ProColors.Muted,
                                )
                            }
                        }
                        OutlinedTextField(
                            value = imageUrl,
                            onValueChange = { imageUrl = it },
                            label = { Text("Hoặc dán link ảnh (tuỳ chọn)") },
                            placeholder = { Text("https://... hoặc /uploads/...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (existing == null && branches.isNotEmpty()) {
                            Text("Chi nhánh lưu kho", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ProColors.SubInk)
                            val formBranchOpts = remember(branches) {
                                branches.map { Triple(it.courtId, it.courtName, it.address.ifBlank { "${it.fieldCount} sân con" }) }
                            }
                            OwnerBranchOptionSelectorBar(
                                options = formBranchOpts,
                                selectedId = selectedCourtId,
                                allowAll = false,
                                actionLabel = "Chọn sân",
                                onSelect = { id -> if (id != null) selectedCourtId = id },
                            )
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMsg = null },
                            label = { Text("Tên mặt hàng *") },
                            placeholder = { Text("VD: Nước điện giải Revive Chanh Muối") },
                            isError = nameInvalid,
                            supportingText = if (nameInvalid) {
                                { Text("Vui lòng nhập tên mặt hàng", color = ProColors.Rose) }
                            } else null,
                            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("DRINK" to "🥤 Đồ uống", "EQUIPMENT" to "⚽ Dụng cụ", "ACCESSORY" to "🎽 Phụ kiện").forEach { (code, label) ->
                                val sel = category == code
                                FilterChip(
                                    selected = sel,
                                    onClick = { category = code },
                                    label = { Text(label, fontSize = 11.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("chai", "lon", "hộp", "ống", "cái", "bộ").forEach { u ->
                                item {
                                    AssistChip(onClick = { unit = u }, label = { Text(u, fontSize = 11.5.sp) })
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = { unit = it },
                                label = { Text("Đơn vị tính *") },
                                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = minAlertText,
                                onValueChange = { minAlertText = it.filter(Char::isDigit) },
                                label = { Text("Cảnh báo tồn <=") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // SECTION 2: GIÁ VỐN, GIÁ BÁN & LỢI NHUẬN
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Giá vốn, Giá bán & Tồn kho", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = importPriceText,
                                onValueChange = { importPriceText = it.filter(Char::isDigit) },
                                label = { Text("Giá nhập (đ)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = sellPriceText,
                                onValueChange = { sellPriceText = it.filter(Char::isDigit) },
                                label = { Text("Giá bán POS (đ)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Surface(
                            color = if (grossProfit >= 0) ProColors.EmeraldBg else ProColors.RoseBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Lãi gộp ước tính / $unit", fontSize = 12.sp, color = ProColors.Ink)
                                Text(
                                    "${grossProfit.vnd()} đ ($marginPct%)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (grossProfit >= 0) ProColors.Emerald else ProColors.Rose,
                                )
                            }
                        }
                        if (existing == null) {
                            OutlinedTextField(
                                value = stockText,
                                onValueChange = { stockText = it.filter(Char::isDigit) },
                                label = { Text("Số lượng tồn ban đầu") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // SECTION 3: MÃ SKU & NHÀ CUNG CẤP
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("3. Mã quản lý & Nhà cung cấp", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = sku,
                                onValueChange = { sku = it },
                                label = { Text("Mã SKU") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = barcode,
                                onValueChange = { barcode = it },
                                label = { Text("Mã vạch") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        SupplierPickerField(
                            selectedSupplierName = supplierName,
                            suppliers = suppliers,
                            onSelectSupplier = { supplierName = it },
                            onQuickAddSupplier = onQuickAddSupplier,
                            label = "Nhà cung cấp (chọn từ danh mục)",
                        )
                    }
                }
            }

            if (errorMsg != null) {
                Surface(
                    color = ProColors.RoseBg,
                    border = BorderStroke(1.dp, ProColors.Rose.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        errorMsg!!,
                        color = ProColors.Rose,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }
            }

            HorizontalDivider(color = ProColors.Border)
            Row(
                Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.35f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Hủy", fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = {
                        submitted = true
                        if (name.isBlank()) {
                            errorMsg = "Vui lòng nhập tên mặt hàng."
                            return@Button
                        }
                        if (unit.isBlank()) {
                            errorMsg = "Vui lòng nhập đơn vị tính (chai, lon, cái...)."
                            return@Button
                        }
                        if (sell <= 0) {
                            errorMsg = "Giá bán phải lớn hơn 0 đ."
                            return@Button
                        }
                        onSave(
                            selectedCourtId, name.trim(), category, unit.trim(),
                            imp, sell, stk, minA, sku.trim(), barcode.trim(), supplierName.trim(), imageUrl.trim()
                        )
                    },
                    modifier = Modifier.weight(0.65f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text(
                        if (existing == null) "Thêm vào kho" else "Lưu thay đổi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}
