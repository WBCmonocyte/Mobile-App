package com.example.easysport.ui.owner

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Court
import com.example.easysport.data.model.OwnerSupplierItem
import com.example.easysport.data.model.OwnerTournamentItem
import com.example.easysport.data.model.SupplierLinkedItem
import com.example.easysport.ui.common.ProCard
import com.example.easysport.ui.common.ProColors
import com.example.easysport.ui.common.ProKpiCard
import com.example.easysport.ui.common.ProSectionHeader
import com.example.easysport.ui.common.ProStatusDotPill
import com.example.easysport.ui.staff.EmptyStateCard
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private fun supplierCategoryLabel(cat: String): String = when (cat.uppercase()) {
    "DRINK" -> "Đồ uống"
    "GEAR" -> "Dụng cụ thể thao"
    "EQUIPMENT" -> "Vật tư sân"
    else -> "Tổng hợp"
}

private fun formatVndNumber(amount: Int): String {
    return String.format("%,d", amount).replace(',', '.')
}

private fun formatVndLong(amount: Long): String {
    return String.format("%,d", amount).replace(',', '.')
}

private fun formatIsoToDisplay(localIso: String): String {
    if (localIso.isBlank()) return "—"
    return runCatching {
        val dt = LocalDateTime.parse(localIso)
        dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }.getOrElse { localIso.replace('T', ' ') }
}

// =========================================================================
// 0. COMPONENT CHỌN NHÀ CUNG CẤP DÙNG CHUNG (CHO NHẬP HÀNG & THÊM MẶT HÀNG)
// =========================================================================

@Composable
fun SupplierPickerField(
    selectedSupplierName: String,
    suppliers: List<OwnerSupplierItem>,
    onSelectSupplier: (String) -> Unit,
    onQuickAddSupplier: (() -> Unit)? = null,
    label: String = "Nhà cung cấp",
) {
    var showPicker by remember { mutableStateOf(false) }
    val matched = remember(selectedSupplierName, suppliers) {
        suppliers.firstOrNull { it.name.equals(selectedSupplierName.trim(), ignoreCase = true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ProColors.SubInk)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showPicker = true },
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, if (selectedSupplierName.isNotBlank()) ProColors.Primary.copy(alpha = 0.45f) else ProColors.Border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = if (selectedSupplierName.isNotBlank()) Color(0xFF0D9488) else ProColors.Muted,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = selectedSupplierName.ifBlank { "Chọn nhà cung cấp từ danh mục..." },
                            fontSize = 13.5.sp,
                            fontWeight = if (selectedSupplierName.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedSupplierName.isNotBlank()) ProColors.Ink else ProColors.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (matched != null) {
                            val sub = listOfNotNull(
                                supplierCategoryLabel(matched.category),
                                matched.phone.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                            Text(sub, fontSize = 11.sp, color = ProColors.SubInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = ProColors.Muted)
            }
        }
    }

    if (showPicker) {
        var search by remember { mutableStateOf("") }
        val activeSuppliers = remember(suppliers, search) {
            val q = search.trim().lowercase()
            suppliers.filter { s ->
                q.isEmpty() || s.name.lowercase().contains(q) || s.phone.lowercase().contains(q)
            }.sortedByDescending { it.active }
        }

        AlertDialog(
            onDismissRequest = { showPicker = false },
            containerColor = Color.White,
            title = {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Chọn nhà cung cấp", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink)
                    if (onQuickAddSupplier != null) {
                        TextButton(
                            onClick = {
                                showPicker = false
                                onQuickAddSupplier()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Thêm mới", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Tìm tên hoặc SĐT NCC...", fontSize = 12.5.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Column(
                        modifier = Modifier
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (activeSuppliers.isEmpty()) {
                            Text(
                                "Chưa có nhà cung cấp nào. Hãy bấm \"+ Thêm mới\" để tạo danh mục nhà cung cấp.",
                                fontSize = 12.5.sp,
                                color = ProColors.Muted,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        } else {
                            activeSuppliers.forEach { sup ->
                                val isSel = sup.name.equals(selectedSupplierName.trim(), ignoreCase = true)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onSelectSupplier(sup.name)
                                            showPicker = false
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) Color(0xFFEEF4FF) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) ProColors.Primary else ProColors.Border,
                                    ),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = sup.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = ProColors.Ink,
                                            )
                                            val info = listOfNotNull(
                                                supplierCategoryLabel(sup.category),
                                                sup.phone.takeIf { it.isNotBlank() },
                                                if (!sup.active) "Tạm ngưng" else null,
                                            ).joinToString(" · ")
                                            Text(info, fontSize = 11.5.sp, color = ProColors.SubInk)
                                        }
                                        if (isSel) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = ProColors.Primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (selectedSupplierName.isNotBlank()) {
                    TextButton(onClick = {
                        onSelectSupplier("")
                        showPicker = false
                    }) {
                        Text("Bỏ chọn", color = ProColors.Rose)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Đóng") }
            },
        )
    }
}

// =========================================================================
// 1. QUẢN LÝ NHÀ CUNG CẤP (OWNER SUPPLIERS TAB)
// =========================================================================

@Composable
fun OwnerSuppliersTab(
    suppliers: List<OwnerSupplierItem>,
    onAddSupplier: () -> Unit,
    onEditSupplier: (OwnerSupplierItem) -> Unit,
    onDeleteSupplier: (OwnerSupplierItem) -> Unit,
    onQuickRestockLinkedItem: (itemId: String) -> Unit = {},
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var detailSupplier by remember { mutableStateOf<OwnerSupplierItem?>(null) }

    val filtered = remember(suppliers, query, selectedCategory) {
        val q = query.trim().lowercase()
        suppliers.filter { s ->
            val matchCat = selectedCategory == "ALL" || s.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                s.name.lowercase().contains(q) ||
                s.phone.lowercase().contains(q) ||
                s.address.lowercase().contains(q) ||
                s.notes.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    val activeCount = remember(suppliers) { suppliers.count { it.active } }
    val totalSpendAll = remember(suppliers) { suppliers.sumOf { it.totalImportSpend } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProKpiCard(
                    icon = Icons.Rounded.LocalShipping,
                    iconTint = Color(0xFF0D9488),
                    iconBg = Color(0xFFCCFBF1),
                    value = "$activeCount/${suppliers.size}",
                    label = "NCC đang hợp tác",
                    modifier = Modifier.weight(1f),
                )
                ProKpiCard(
                    icon = Icons.Rounded.Payments,
                    iconTint = ProColors.Primary,
                    iconBg = ProColors.PrimarySoft,
                    value = "${formatVndLong(totalSpendAll)} đ",
                    label = "Tổng chi nhập hàng",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Đối tác nhà cung cấp (${filtered.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = ProColors.Ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onAddSupplier,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Thêm NCC", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tìm tên, SĐT, địa chỉ nhà cung cấp...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ProColors.Muted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ProColors.Primary,
                    unfocusedBorderColor = ProColors.Border,
                ),
            )
        }

        item {
            val categories = listOf(
                "ALL" to "Tất cả",
                "DRINK" to "Đồ uống",
                "GEAR" to "Dụng cụ",
                "EQUIPMENT" to "Vật tư sân",
                "MIXED" to "Tổng hợp",
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (key, label) ->
                    val active = selectedCategory == key
                    FilterChip(
                        selected = active,
                        onClick = { selectedCategory = key },
                        label = {
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ProColors.Primary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Chưa có nhà cung cấp phù hợp",
                    subtitle = "Bấm \"+ Thêm NCC\" để tạo danh mục nhà cung cấp và chọn trực tiếp khi nhập kho.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { supplier ->
                ProCard(onClick = { detailSupplier = supplier }) {
                    Column(
                        Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = supplier.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ProColors.Ink,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProStatusDotPill(
                                        text = supplierCategoryLabel(supplier.category),
                                        dotColor = Color(0xFF0D9488),
                                        textColor = Color(0xFF0F766E),
                                        bgColor = Color(0xFFCCFBF1),
                                    )
                                    ProStatusDotPill(
                                        text = if (supplier.active) "Đang hợp tác" else "Tạm ngưng",
                                        dotColor = if (supplier.active) ProColors.Emerald else ProColors.Muted,
                                        textColor = if (supplier.active) ProColors.Emerald else ProColors.Muted,
                                        bgColor = if (supplier.active) ProColors.EmeraldBg else ProColors.Surface,
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditSupplier(supplier) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Sửa", tint = ProColors.Primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteSupplier(supplier) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa", tint = ProColors.Rose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Chỉ số nhập hàng thực tế gắn với kho
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProColors.Border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${supplier.linkedItemsCount} SP", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ProColors.Ink)
                                    Text("Mặt hàng", fontSize = 11.sp, color = ProColors.Muted)
                                }
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${supplier.importOrderCount} đơn", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ProColors.Primary)
                                    Text("Phiếu nhập", fontSize = 11.sp, color = ProColors.Muted)
                                }
                                Column(Modifier.weight(1.3f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "${formatVndLong(supplier.totalImportSpend)} đ",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = ProColors.Emerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text("Tổng giá trị nhập", fontSize = 11.sp, color = ProColors.Muted)
                                }
                            }
                        }

                        if (supplier.phone.isNotBlank() || supplier.address.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (supplier.phone.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = ProColors.Primary, modifier = Modifier.size(14.dp))
                                        Text(supplier.phone, fontSize = 12.5.sp, color = ProColors.Ink, fontWeight = FontWeight.Medium)
                                    }
                                }
                                if (supplier.address.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ProColors.Muted, modifier = Modifier.size(14.dp))
                                        Text(supplier.address, fontSize = 12.sp, color = ProColors.SubInk, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (supplier.lastImportAt.isNotBlank()) {
                            Text(
                                text = "Lần nhập gần nhất: ${supplier.lastImportAt}",
                                fontSize = 11.5.sp,
                                color = ProColors.Muted,
                            )
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { detailSupplier = supplier },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                border = BorderStroke(1.dp, ProColors.Primary.copy(alpha = 0.4f)),
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mặt hàng & Lịch sử", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            if (supplier.phone.isNotBlank()) {
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${supplier.phone.replace(" ", "")}"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.height(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                ) {
                                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Gọi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detailSupplier?.let { sup ->
        SupplierDetailDialog(
            supplier = sup,
            onDismiss = { detailSupplier = null },
            onRestockItem = { itemId ->
                detailSupplier = null
                onQuickRestockLinkedItem(itemId)
            },
        )
    }
}

@Composable
private fun SupplierDetailDialog(
    supplier: OwnerSupplierItem,
    onDismiss: () -> Unit,
    onRestockItem: (String) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Mặt hàng, 1 = Lịch sử nhập

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(supplier.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProColors.Ink)
                val sub = listOfNotNull(
                    supplierCategoryLabel(supplier.category),
                    supplier.phone.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                Text(sub, fontSize = 12.sp, color = ProColors.SubInk)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (supplier.notes.isNotBlank()) {
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            supplier.notes,
                            fontSize = 12.sp,
                            color = ProColors.SubInk,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("Mặt hàng (${supplier.linkedItems.size})", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("Phiếu nhập (${supplier.recentImports.size})", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Column(
                    modifier = Modifier
                        .heightIn(max = 310.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (tab == 0) {
                        if (supplier.linkedItems.isEmpty()) {
                            Text(
                                "Chưa có mặt hàng nào gắn với nhà cung cấp này. Khi thêm hoặc sửa sản phẩm trong Kho hàng, bạn có thể chọn NCC này.",
                                fontSize = 12.5.sp,
                                color = ProColors.Muted,
                            )
                        } else {
                            supplier.linkedItems.forEach { item: SupplierLinkedItem ->
                                Surface(
                                    color = Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (item.lowStock) ProColors.Rose.copy(alpha = 0.4f) else ProColors.Border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProColors.Ink)
                                            Text(
                                                "${item.courtName} · Tồn: ${item.stockQuantity} ${item.unit}",
                                                fontSize = 11.5.sp,
                                                color = if (item.lowStock) ProColors.Rose else ProColors.SubInk,
                                            )
                                            Text(
                                                "Giá nhập: ${formatVndNumber(item.importPrice)} đ/${item.unit}",
                                                fontSize = 11.5.sp,
                                                color = ProColors.Primary,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                        TextButton(
                                            onClick = { onRestockItem(item.id) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text("+ Nhập", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProColors.Primary)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (supplier.recentImports.isEmpty()) {
                            Text(
                                "Chưa có lịch sử phiếu nhập kho nào từ nhà cung cấp này.",
                                fontSize = 12.5.sp,
                                color = ProColors.Muted,
                            )
                        } else {
                            supplier.recentImports.forEach { tx ->
                                Surface(
                                    color = Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ProColors.Border),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                tx.itemName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = ProColors.Ink,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "+${tx.quantityDelta}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = ProColors.Emerald,
                                            )
                                        }
                                        Text(
                                            "Đơn giá: ${formatVndNumber(tx.unitCost)} đ · Thành tiền: ${formatVndLong(tx.totalCost)} đ",
                                            fontSize = 11.5.sp,
                                            color = ProColors.SubInk,
                                        )
                                        if (tx.createdAt.isNotBlank()) {
                                            Text("${tx.createdAt} · ${tx.createdBy}", fontSize = 11.sp, color = ProColors.Muted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierFormDialog(
    initial: OwnerSupplierItem?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        email: String,
        address: String,
        category: String,
        notes: String,
        active: Boolean,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "DRINK") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }

    val nameInvalid = submitted && name.isBlank()
    val phoneDigits = phone.filter(Char::isDigit)
    val phoneInvalid = submitted && phone.isNotBlank() && phoneDigits.length !in 9..11
    val emailInvalid = submitted && email.isNotBlank() && (!email.contains("@") || !email.contains("."))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ProColors.Canvas,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (initial == null) "Thêm nhà cung cấp mới" else "Cập nhật nhà cung cấp",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ProColors.Ink,
                    )
                    Text(
                        text = "Lưu vào danh mục để chọn trực tiếp khi nhập kho & tạo hàng hóa",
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
                // SECTION 1: THÔNG TIN ĐỐI TÁC
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Thông tin đối tác", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMsg = null },
                            label = { Text("Tên nhà cung cấp *") },
                            placeholder = { Text("VD: Đại lý Nước giải khát Hoàng Gia") },
                            isError = nameInvalid,
                            supportingText = if (nameInvalid) {
                                { Text("Vui lòng nhập tên nhà cung cấp", color = ProColors.Rose) }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Nhóm hàng cung cấp", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ProColors.SubInk)
                        val cats = listOf(
                            "DRINK" to "🥤 Đồ uống",
                            "GEAR" to "⚽ Dụng cụ thể thao",
                            "EQUIPMENT" to "🥅 Vật tư sân",
                            "MIXED" to "📦 Tổng hợp",
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(cats) { (k, lbl) ->
                                val sel = category == k
                                FilterChip(
                                    selected = sel,
                                    onClick = { category = k },
                                    label = { Text(lbl, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ProColors.Primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Trạng thái hợp tác", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ProColors.Ink)
                                Text(
                                    if (active) "Đang hoạt động — hiện ưu tiên khi nhập kho" else "Tạm ngưng nhập hàng",
                                    fontSize = 11.5.sp,
                                    color = ProColors.SubInk,
                                )
                            }
                            Switch(checked = active, onCheckedChange = { active = it })
                        }
                    }
                }

                // SECTION 2: LIÊN HỆ & ĐỊA CHỈ
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Thông tin liên hệ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Số điện thoại đặt hàng") },
                            placeholder = { Text("VD: 0903 456 789") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email nhận hóa đơn") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Địa chỉ kho / cửa hàng") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // SECTION 3: CHÍNH SÁCH & GHI CHÚ
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ProColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. Chính sách giao hàng & Công nợ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ProColors.Ink)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Giao sáng 7h", "Công nợ cuối tháng", "Chuyển khoản VietQR", "Chiết khấu sỉ 5%").forEach { tag ->
                                item {
                                    AssistChip(
                                        onClick = {
                                            notes = if (notes.isBlank()) tag else "$notes · $tag"
                                        },
                                        label = { Text("+ $tag", fontSize = 11.5.sp) },
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Ghi chú chi tiết") },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                            errorMsg = "Vui lòng nhập tên nhà cung cấp."
                            return@Button
                        }
                        if (phone.isNotBlank() && phoneDigits.length !in 9..11) {
                            errorMsg = "Số điện thoại liên hệ không hợp lệ (cần 9–11 chữ số)."
                            return@Button
                        }
                        if (email.isNotBlank() && (!email.contains("@") || !email.contains("."))) {
                            errorMsg = "Địa chỉ email không đúng định dạng."
                            return@Button
                        }
                        onSave(name.trim(), phone.trim(), email.trim(), address.trim(), category, notes.trim(), active)
                    },
                    modifier = Modifier.weight(0.65f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProColors.Primary),
                ) {
                    Text(
                        if (initial == null) "Lưu nhà cung cấp" else "Lưu thay đổi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}
