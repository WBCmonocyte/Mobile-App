package com.example.easysport.ui.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.*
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
import com.example.easysport.data.model.InventoryItemModel
import com.example.easysport.data.model.InventoryTransactionModel
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.common.ProductThumbnail
import com.example.easysport.ui.common.vnd

@Composable
internal fun StaffInventoryTab(
    branchName: String,
    items: List<InventoryItemModel>,
    transactions: List<InventoryTransactionModel>,
    onOpenPos: () -> Unit = {},
    onRestock: (item: InventoryItemModel, quantity: Int, note: String) -> Unit,
    onAdjust: (item: InventoryItemModel, mode: String, quantity: Int, note: String) -> Unit,
) {
    var activeSection by remember { mutableStateOf("STOCK") } // STOCK | HISTORY
    var searchQuery by remember { mutableStateOf("") }
    var filterKey by remember { mutableStateOf("ALL") } // ALL | LOW | DRINK | EQUIPMENT | ACCESSORY
    var restockTarget by remember { mutableStateOf<InventoryItemModel?>(null) }
    var adjustTarget by remember { mutableStateOf<InventoryItemModel?>(null) }

    val lowStockCount = remember(items) { items.count { it.lowStock } }
    val totalUnits = remember(items) { items.sumOf { it.stockQuantity } }

    val filteredItems = remember(items, searchQuery, filterKey) {
        val q = searchQuery.trim().lowercase()
        items.filter { it ->
            val matchFilter = when (filterKey) {
                "LOW" -> it.lowStock
                "DRINK" -> it.category.equals("DRINK", ignoreCase = true)
                "EQUIPMENT" -> it.category.equals("EQUIPMENT", ignoreCase = true)
                "ACCESSORY" -> it.category.equals("ACCESSORY", ignoreCase = true)
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                it.name.lowercase().contains(q) ||
                it.sku.lowercase().contains(q) ||
                it.barcode.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. Hero Summary Card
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
                            Text("Kho hàng chi nhánh", fontSize = 12.sp, color = Color.White.copy(alpha = 0.78f))
                            Text(
                                branchName.ifBlank { "Chi nhánh đang trực" },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ProStatusDotPill(
                            text = if (lowStockCount > 0) "$lowStockCount sắp hết" else "Tồn ổn định",
                            dotColor = if (lowStockCount > 0) Color(0xFFFCA5A5) else Color(0xFF34D399),
                            textColor = Color.White,
                            bgColor = if (lowStockCount > 0) Color(0xFFEF4444).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f),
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
                            Text("Số mặt hàng", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                            Text("${items.size} mã", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tổng tồn kho", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                            Text("$totalUnits sp", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Cần nhập thêm", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                            Text(
                                "$lowStockCount mã",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (lowStockCount > 0) Color.Black else Color(0xFF6EE7B7),
                                modifier = if (lowStockCount > 0) {
                                    Modifier.background(ProColors.RoseBg, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp)
                                } else Modifier,
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenPos,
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
                            Icon(Icons.Rounded.PointOfSale, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Chuyển nhanh sang Quầy POS bán hàng",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        // 2. Segmented Switcher: Tồn kho vs Lịch sử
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
                        "STOCK" to "Tồn kho (${items.size})",
                        "HISTORY" to "Lịch sử kho (${transactions.size})",
                    ).forEach { (code, label) ->
                        val active = activeSection == code
                        Surface(
                            color = if (active) ProColors.Primary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeSection = code },
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else ProColors.SubInk,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        if (activeSection == "STOCK") {
            // Search box
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm tên sản phẩm, mã SKU...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProColors.Muted) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Xóa", tint = ProColors.Muted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf(
                        "ALL" to "Tất cả",
                        "LOW" to "Sắp hết ($lowStockCount)",
                        "DRINK" to "Nước uống",
                        "EQUIPMENT" to "Dụng cụ",
                        "ACCESSORY" to "Phụ kiện",
                    )
                    items(filters) { (key, label) ->
                        val active = filterKey == key
                        FilterChip(
                            selected = active,
                            onClick = { filterKey = key },
                            label = {
                                Text(
                                    label,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (key == "LOW") ProColors.Rose else ProColors.Primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (items.isEmpty()) "Kho hàng chi nhánh đang trống" else "Không tìm thấy sản phẩm phù hợp",
                        subtitle = if (items.isEmpty()) {
                            "Chủ sân có thể thêm danh mục nước uống và dụng cụ cho chi nhánh này."
                        } else {
                            "Thử đổi từ khóa tìm kiếm hoặc bỏ bộ lọc nhóm hàng."
                        },
                    )
                }
            } else {
                items(filteredItems, key = { "st_inv_${it.id}" }) { item ->
                    StaffInventoryItemCard(
                        item = item,
                        onRestockClick = { restockTarget = item },
                        onAdjustClick = { adjustTarget = item },
                    )
                }
            }
        } else {
            if (transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Chưa có lịch sử xuất nhập kho",
                        subtitle = "Các thao tác nhập hàng, bán POS, kiểm kê hoặc báo hao hụt sẽ hiển thị tại đây.",
                    )
                }
            } else {
                items(transactions, key = { "st_tx_${it.id}" }) { tx ->
                    StaffInventoryTxCard(tx = tx)
                }
            }
        }
    }

    restockTarget?.let { target ->
        StaffRestockDialog(
            item = target,
            onDismiss = { restockTarget = null },
            onConfirm = { qty, note ->
                restockTarget = null
                onRestock(target, qty, note)
            },
        )
    }

    adjustTarget?.let { target ->
        StaffAdjustInventoryDialog(
            item = target,
            onDismiss = { adjustTarget = null },
            onConfirm = { mode, qty, note ->
                adjustTarget = null
                onAdjust(target, mode, qty, note)
            },
        )
    }
}

@Composable
private fun StaffInventoryItemCard(
    item: InventoryItemModel,
    onRestockClick: () -> Unit,
    onAdjustClick: () -> Unit,
) {
    val categoryLabel = when (item.category.uppercase()) {
        "DRINK" -> "Nước uống"
        "EQUIPMENT" -> "Dụng cụ"
        "ACCESSORY" -> "Phụ kiện"
        else -> item.category
    }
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
    val stockText = when {
        item.stockQuantity <= 0 -> "Hết hàng"
        item.lowStock -> "Sắp hết · ${item.stockQuantity}"
        else -> "Còn ${item.stockQuantity} ${item.unit}"
    }
    val stockProgress = if (item.minAlertThreshold > 0) {
        (item.stockQuantity.toFloat() / (item.minAlertThreshold * 3f)).coerceIn(0f, 1f)
    } else if (item.stockQuantity > 0) 1f else 0f

    ProCard(accentBorderColor = if (item.stockQuantity <= 0) ProColors.Rose.copy(alpha = 0.45f) else if (item.lowStock) ProColors.Amber.copy(alpha = 0.45f) else null) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProductThumbnail(
                    imageUrl = item.imageUrl,
                    category = item.category,
                    size = 50.dp,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = ProColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "$categoryLabel · Bán ${item.sellPrice.vnd()} đ / ${item.unit}",
                        fontSize = 12.sp,
                        color = ProColors.SubInk,
                    )
                    if (item.sku.isNotBlank()) {
                        Text("SKU: ${item.sku}", fontSize = 11.sp, color = ProColors.Muted)
                    }
                }
                ProStatusDotPill(
                    text = stockText,
                    dotColor = stockColor,
                    textColor = stockColor,
                    bgColor = stockBg,
                )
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

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRestockClick,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nhập thêm", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onAdjustClick,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, tint = ProColors.SubInk, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Kiểm / Hủy", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                }
            }
        }
    }
}

@Composable
private fun StaffInventoryTxCard(tx: InventoryTransactionModel) {
    val (typeLabel, color, bg) = when (tx.type.uppercase()) {
        "IMPORT" -> Triple("Nhập kho", ProColors.Emerald, ProColors.EmeraldBg)
        "SALE" -> Triple("Bán POS", ProColors.Primary, ProColors.PrimarySoft)
        "WASTAGE" -> Triple("Hao hụt", ProColors.Rose, ProColors.RoseBg)
        "AUDIT" -> Triple("Kiểm kê", ProColors.Sky, ProColors.SkyBg)
        "TRANSFER_IN" -> Triple("Nhận điều chuyển", ProColors.Emerald, ProColors.EmeraldBg)
        "TRANSFER_OUT" -> Triple("Xuất điều chuyển", ProColors.Amber, ProColors.AmberBg)
        else -> Triple(tx.type, ProColors.SubInk, ProColors.Surface)
    }
    val deltaText = if (tx.quantityDelta >= 0) "+${tx.quantityDelta}" else "${tx.quantityDelta}"
    val timeShort = remember(tx.createdAt) {
        tx.createdAt.replace("T", " ").take(16)
    }

    ProCard {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(deltaText, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = color)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        tx.itemName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = ProColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(typeLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                }
                if (tx.note.isNotBlank()) {
                    Text(tx.note, fontSize = 11.5.sp, color = ProColors.SubInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    "Tồn sau GD: ${tx.stockAfter} · ${tx.createdBy.ifBlank { "NV" }} · $timeShort",
                    fontSize = 10.5.sp,
                    color = ProColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StaffRestockDialog(
    item: InventoryItemModel,
    onDismiss: () -> Unit,
    onConfirm: (quantity: Int, note: String) -> Unit,
) {
    var qtyText by remember { mutableStateOf("12") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text("Nhập thêm hàng", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink)
                Text("${item.name} · Hiện còn ${item.stockQuantity} ${item.unit}", fontSize = 12.sp, color = ProColors.Muted)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(6, 12, 24, 48).forEach { preset ->
                        FilterChip(
                            selected = qtyText == "$preset",
                            onClick = { qtyText = "$preset"; errorMsg = null },
                            label = { Text("+$preset", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                    label = { Text("Số lượng nhập (${item.unit}) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg, color = ProColors.Rose) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (VD: Nhập 1 thùng đầu ca)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.toIntOrNull() ?: 0
                    if (qty <= 0) {
                        errorMsg = "Vui lòng nhập số lượng lớn hơn 0"
                    } else {
                        onConfirm(qty, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
            ) {
                Text("Xác nhận nhập", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

@Composable
private fun StaffAdjustInventoryDialog(
    item: InventoryItemModel,
    onDismiss: () -> Unit,
    onConfirm: (mode: String, quantity: Int, note: String) -> Unit,
) {
    var mode by remember { mutableStateOf("AUDIT") } // AUDIT | WASTAGE
    var qtyText by remember(mode) { mutableStateOf(if (mode == "AUDIT") "${item.stockQuantity}" else "1") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text("Kiểm kê / Báo hao hụt", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink)
                Text("${item.name} · Hệ thống: ${item.stockQuantity} ${item.unit}", fontSize = 12.sp, color = ProColors.Muted)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AUDIT" to "Kiểm kê thực tế", "WASTAGE" to "Báo hỏng / hủy").forEach { (code, label) ->
                        val active = mode == code
                        Surface(
                            color = if (active) (if (code == "WASTAGE") ProColors.Rose else ProColors.Primary) else ProColors.Surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { mode = code; errorMsg = null },
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else ProColors.Ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                    label = {
                        Text(
                            if (mode == "AUDIT") "Số lượng đếm thực tế (${item.unit}) *"
                            else "Số lượng hỏng / hao hụt (${item.unit}) *",
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg, color = ProColors.Rose) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Lý do / Ghi chú") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.toIntOrNull()
                    when {
                        qty == null -> errorMsg = "Vui lòng nhập số hợp lệ"
                        mode == "WASTAGE" && qty <= 0 -> errorMsg = "Số lượng hao hụt phải > 0"
                        mode == "WASTAGE" && qty > item.stockQuantity -> errorMsg = "Không thể lớn hơn tồn hiện tại (${item.stockQuantity})"
                        else -> onConfirm(mode, qty, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == "WASTAGE") ProColors.Rose else ProColors.Primary,
                ),
            ) {
                Text(if (mode == "WASTAGE") "Ghi nhận hao hụt" else "Lưu kiểm kê", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
