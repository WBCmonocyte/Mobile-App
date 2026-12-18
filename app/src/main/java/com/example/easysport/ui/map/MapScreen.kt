package com.example.easysport.ui.map

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker as OsmMarker
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easysport.data.model.Court
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.data.repository.SampleData
import com.example.easysport.location.LocationHelper
import com.example.easysport.ui.common.EsBottomBar
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsLogoMark
import com.example.easysport.ui.common.LocalAppLanguage
import com.example.easysport.ui.common.oneDecimal
import com.example.easysport.ui.common.tr
import com.example.easysport.ui.home.HomeTab
import com.example.easysport.util.CourtDistanceConstants
import com.example.easysport.util.CourtDistanceUtils
import com.example.easysport.util.CourtWithDistance
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun MapScreen(
    initialSport: String? = null,
    onTabSelected: (HomeTab) -> Unit = {},
    onOpenCourt: (String) -> Unit = {},
) {
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        MapScreenPreviewContent(onTabSelected = onTabSelected, onOpenCourt = onOpenCourt)
        return
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Khởi tạo ViewModel
    val viewModel: MapViewModel = androidx.lifecycle.viewmodel.compose.viewModel(key = "map:${initialSport.orEmpty()}", factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return MapViewModel(initialSport) as T
        }
    })
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Launcher xin quyền vị trí
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onPermissionResult(granted, context)
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            if (com.example.easysport.data.repository.CourtStore.courts.value.isEmpty()) {
                com.example.easysport.data.repository.CourtStore.refresh(context)
            }
            viewModel.refreshLocation(context)
            kotlinx.coroutines.awaitCancellation()
        }
    }

    // Tọa độ tâm mặc định: ưu tiên sân đầu tiên hoặc Tân Bình, TP. HCM (10.8016, 106.6508)
    val defaultCenter = remember(uiState.filteredCourts) {
        val firstWithCoord = uiState.filteredCourts.firstOrNull { it.hasCoordinates }
        if (firstWithCoord != null) {
            LatLng(firstWithCoord.court.latitude!!, firstWithCoord.court.longitude!!)
        } else {
            LatLng(10.8016, 106.6508)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultCenter, 13.5f)
    }

    // Trạng thái bản đồ đã sẵn sàng
    var isMapLoaded by remember { mutableStateOf(false) }
    var osmMapRef by remember { mutableStateOf<MapView?>(null) }

    // Di chuyển camera khi người dùng chủ động chọn sân (tap marker) hoặc khi bản đồ vừa load xong
    LaunchedEffect(uiState.userInitiatedCourtId, isMapLoaded, uiState.hasMapsApiKey) {
        val courtId = uiState.userInitiatedCourtId ?: return@LaunchedEffect
        val selected = uiState.filteredCourts.firstOrNull { it.court.id == courtId }
        if (selected != null && selected.hasCoordinates) {
            if (uiState.hasMapsApiKey) {
                if (!isMapLoaded) return@LaunchedEffect
                try {
                    cameraPositionState.animate(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(selected.court.latitude!!, selected.court.longitude!!),
                            15f
                        )
                    )
                } catch (_: Exception) {}
            } else {
                osmMapRef?.controller?.animateTo(
                    GeoPoint(selected.court.latitude!!, selected.court.longitude!!),
                    15.5,
                    450L
                )
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding(),
    ) {
        // 1. Header ứng dụng
        MapHeader(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))

        // 2. Thanh tìm kiếm
        MapSearchBar(
            query = uiState.searchQuery,
            onQueryChange = viewModel::onSearchQueryChanged,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        // 3. Thanh filter môn thể thao
        SportFilterChips(
            selectedSport = uiState.selectedSport,
            onSelectSport = viewModel::onSportSelected,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(10.dp))

        // 4. Khung bản đồ Google Maps và các lớp phủ thông tin
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(EsColors.Surface)
        ) {
            var mapMounted by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(180)
                mapMounted = true
            }

            if (mapMounted) {
                if (uiState.hasMapsApiKey) {
                    // Google Maps thật (khi có MAPS_API_KEY)
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        contentPadding = PaddingValues(bottom = 220.dp),
                        properties = MapProperties(
                            isMyLocationEnabled = uiState.isLocationPermissionGranted && uiState.hasUserLocation
                        ),
                        uiSettings = MapUiSettings(
                            myLocationButtonEnabled = false,
                            zoomControlsEnabled = false,
                            compassEnabled = true,
                            mapToolbarEnabled = false
                        ),
                        onMapLoaded = {
                            isMapLoaded = true
                        }
                    ) {
                        val markerIcons = remember(context) {
                            buildMap {
                                MarkerSportKind.entries.forEach { kind ->
                                    put(kind to false, createCourtMarkerBitmap(context, kind, isSelected = false))
                                    put(kind to true, createCourtMarkerBitmap(context, kind, isSelected = true))
                                }
                            }
                        }

                        uiState.filteredCourts.forEach { item ->
                            if (item.hasCoordinates) {
                                val pos = LatLng(item.court.latitude!!, item.court.longitude!!)
                                val isSelected = item.court.id == uiState.selectedCourtId
                                val sportKind = resolveMarkerSportKind(item.court.sportType)
                                Marker(
                                    state = rememberMarkerState(key = item.court.id, position = pos),
                                    title = item.court.name,
                                    snippet = "${item.court.sportType} · ${item.formattedDistance}",
                                    icon = markerIcons[sportKind to isSelected],
                                    anchor = androidx.compose.ui.geometry.Offset(0.5f, 1.0f),
                                    zIndex = if (isSelected) 2f else 1f,
                                    onClick = {
                                        viewModel.onCourtSelected(item.court.id)
                                        true
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // Fallback OpenStreetMap miễn phí (không cần Google Maps API Key)
                    CustomerOsmMapView(
                        courts = uiState.filteredCourts,
                        selectedCourtId = uiState.selectedCourtId,
                        defaultCenter = GeoPoint(defaultCenter.latitude, defaultCenter.longitude),
                        userLocation = if (uiState.hasUserLocation) GeoPoint(uiState.userLat!!, uiState.userLng!!) else null,
                        onSelectCourt = { viewModel.onCourtSelected(it) },
                        onMapRefReady = { osmMapRef = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = EsColors.Primary,
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }

            // Nhãn nổi góc trên: Trạng thái vị trí & Số lượng sân gần bạn
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Nhãn vị trí người dùng
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (uiState.hasUserLocation) EsColors.Primary else Color(0xFF94A3B8),
                                    CircleShape
                                )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.hasUserLocation) "Vị trí của bạn" else "Chưa xác định vị trí",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                // Nhãn số lượng sân tìm thấy
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
                ) {
                    val selectedSportDisplay = LanguageStore.sportLabel(uiState.selectedSport, LocalAppLanguage.current).lowercase()
                    Text(
                        text = if (uiState.filteredCourts.isEmpty()) {
                            tr("Không tìm thấy sân ${uiState.selectedSport.lowercase()}", "No $selectedSportDisplay courts found")
                        } else if (uiState.hasUserLocation) {
                            tr("${uiState.nearbyCourtsCount} sân ${uiState.selectedSport.lowercase()} gần bạn", "${uiState.nearbyCourtsCount} $selectedSportDisplay court(s) nearby")
                        } else {
                            tr("${uiState.nearbyCourtsCount} sân ${uiState.selectedSport.lowercase()} trong hệ thống", "${uiState.nearbyCourtsCount} $selectedSportDisplay court(s) available")
                        },
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Thông báo hỗ trợ định vị (nếu chưa có quyền hoặc GPS tắt)
                if (uiState.locationNotice != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(0.5.dp, Color(0xFFCBD5E1))
                    ) {
                        Text(
                            text = uiState.locationNotice!!,
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Nút định vị GPS góc dưới bên phải
            IconButton(
                onClick = {
                    if (!LocationHelper.hasLocationPermission(context)) {
                        locationPermissionLauncher.launch(LocationHelper.REQUIRED_PERMISSIONS)
                    } else if (!LocationHelper.isGpsEnabled(context)) {
                        Toast.makeText(context, "Dịch vụ định vị GPS đang tắt trên máy.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.refreshLocation(context)
                        if (uiState.hasUserLocation) {
                            if (uiState.hasMapsApiKey && isMapLoaded) {
                                coroutineScope.launch {
                                    try {
                                        cameraPositionState.animate(
                                            CameraUpdateFactory.newLatLngZoom(
                                                LatLng(uiState.userLat!!, uiState.userLng!!),
                                                15f
                                            )
                                        )
                                    } catch (_: Exception) {}
                                }
                            } else if (!uiState.hasMapsApiKey) {
                                osmMapRef?.controller?.animateTo(
                                    GeoPoint(uiState.userLat!!, uiState.userLng!!),
                                    15.0,
                                    450L
                                )
                            }
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 226.dp)
                    .size(46.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
            ) {
                if (uiState.isLoadingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = EsColors.Primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.GpsFixed,
                        contentDescription = "Định vị vị trí hiện tại",
                        tint = if (uiState.hasUserLocation) EsColors.Primary else Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Dòng ghi chú khoảng cách ước tính
            Text(
                text = "${CourtDistanceConstants.DISTANCE_ESTIMATE_NOTE} · Bán kính 5 km",
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 200.dp)
            )

            // Thẻ xem trước sân bên dưới (hoặc Empty State khi không tìm thấy sân nào)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val selectedItem = uiState.selectedCourtWithDistance
                if (selectedItem != null) {
                    CourtMapPreviewCard(
                        item = selectedItem,
                        onViewCourt = { onOpenCourt(selectedItem.court.id) }
                    )
                } else {
                    EmptyCourtsCard(
                        sport = uiState.selectedSport,
                        query = uiState.searchQuery
                    )
                }
            }
        }

        // 5. Thanh điều hướng dưới cùng
        EsBottomBar(selected = HomeTab.MAP, onSelected = onTabSelected)
    }
}

// ---------------------------------------------------------------------
@Composable
private fun MapHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = tr("Bản đồ", "Map"),
            color = EsColors.Title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            EsLogoMark(markSize = 30.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Easy Sport",
                color = Color(0xFF64748B),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

// ---------------------------------------------------------------------
@Composable
private fun MapSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Tìm kiếm",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = tr("Tìm sân hoặc khu vực", "Search court or area"),
                        color = Color(0xFF94A3B8),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = EsColors.Title, fontSize = 15.sp),
                    cursorBrush = SolidColor(EsColors.Primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Xóa",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
@Composable
private fun SportFilterChips(
    selectedSport: String,
    onSelectSport: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sports = listOf("Bóng đá", "Cầu lông", "Pickleball")
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        sports.forEach { sport ->
            val isSelected = (sport == selectedSport)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) EsColors.Primary else Color(0xFFF1F5F9),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectSport(sport) }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = LanguageStore.sportLabel(sport, LocalAppLanguage.current),
                        color = if (isSelected) Color.White else Color(0xFF334155),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
@Composable
private fun CourtMapPreviewCard(
    item: CourtWithDistance,
    onViewCourt: () -> Unit,
) {
    val court = item.court
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(court.imageRes),
                    contentDescription = court.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = court.name,
                        color = EsColors.Title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = EsColors.Star,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        val distanceText = item.distanceKm?.let { " · ${item.formattedDistance}" } ?: ""
                        Text(
                            text = "${court.rating.oneDecimal()} (${court.reviewCount})$distanceText",
                            color = Color(0xFF475569),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${court.sportType} · ${if (court.indoor) "Trong nhà" else "Ngoài trời"}",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = court.address,
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onViewCourt,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EsColors.Primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Xem sân",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------
@Composable
private fun EmptyCourtsCard(
    sport: String,
    query: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.SearchOff,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Không tìm thấy sân phù hợp",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = EsColors.Title
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (query.isNotBlank()) "Không có sân $sport nào khớp từ khóa '$query'."
                else "Chưa có sân $sport nào trong bán kính tìm kiếm.",
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ---------------------------------------------------------------------
@Composable
private fun MapScreenPreviewContent(
    onTabSelected: (HomeTab) -> Unit = {},
    onOpenCourt: (String) -> Unit = {},
) {
    val sampleCourt = SampleData.courts.first()
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding(),
    ) {
        MapHeader(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        MapSearchBar(query = "", onQueryChange = {}, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))
        SportFilterChips(selectedSport = "Cầu lông", onSelectSport = {}, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            Text("Google Maps Preview Mode", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                CourtMapPreviewCard(
                    item = CourtWithDistance(sampleCourt, 1.2),
                    onViewCourt = {}
                )
            }
        }
        EsBottomBar(selected = HomeTab.MAP, onSelected = onTabSelected)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MapPreview() {
    MapScreen()
}

internal enum class MarkerSportKind {
    FOOTBALL,
    BADMINTON,
    PICKLEBALL,
    OTHER_BALL,
}

internal fun resolveMarkerSportKind(sportType: String?): MarkerSportKind {
    val normalized = java.text.Normalizer
        .normalize(sportType.orEmpty().trim().lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace('đ', 'd')
    return when {
        normalized.contains("bong da") || normalized.contains("football") || normalized.contains("soccer") ->
            MarkerSportKind.FOOTBALL
        normalized.contains("cau long") || normalized.contains("badminton") ->
            MarkerSportKind.BADMINTON
        normalized.contains("pickleball") || normalized.contains("pickle") ->
            MarkerSportKind.PICKLEBALL
        else -> MarkerSportKind.OTHER_BALL
    }
}

/**
 * Tạo BitmapDescriptor hình giọt nước cho ghim sân:
 * - Giữ nguyên ghim màu xanh #3B82C4 (thường) và #1D4E89 (đang chọn), viền trắng 2.5dp
 * - Biểu tượng trắng theo môn thể thao: quả bóng (Bóng đá), quả cầu lông (Cầu lông), vợt (Pickleball)
 * - Neo tại chóp dưới (0.5f, 1.0f)
 */
internal fun createCourtMarkerBitmap(
    context: android.content.Context,
    sportKind: MarkerSportKind,
    isSelected: Boolean
): com.google.android.gms.maps.model.BitmapDescriptor {
    return try {
        val density = context.resources.displayMetrics.density
        val widthDp = if (isSelected) 42f else 36f
        val heightDp = if (isSelected) 56f else 48f
        val w = (widthDp * density).toInt().coerceAtLeast(1)
        val h = (heightDp * density).toInt().coerceAtLeast(1)

        val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)

        val strokeWidth = 2.5f * density
        val radius = (w - strokeWidth * 2) / 2f
        val centerX = w / 2f
        val centerY = radius + strokeWidth
        val tipX = w / 2f
        val tipY = h - strokeWidth

        // Đường nét hình giọt nước: vòng tròn phía trên kết nối tới chóp nhọn phía dưới
        val path = android.graphics.Path().apply {
            moveTo(tipX, tipY)
            arcTo(
                android.graphics.RectF(
                    centerX - radius,
                    centerY - radius,
                    centerX + radius,
                    centerY + radius
                ),
                140f,
                260f,
                false
            )
            lineTo(tipX, tipY)
            close()
        }

        // Đổ bóng nhẹ phía dưới chóp
        val shadowPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(45, 0, 0, 0)
            style = android.graphics.Paint.Style.FILL
        }
        canvas.drawCircle(tipX, tipY - 1f, 3f * density, shadowPaint)

        // Tô màu thân ghim: #1D4E89 khi chọn, #3B82C4 khi thường
        val fillColor = if (isSelected) 0xFF1D4E89.toInt() else 0xFF3B82C4.toInt()
        val fillPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = android.graphics.Paint.Style.FILL
        }
        canvas.drawPath(path, fillPaint)

        // Viền trắng bao quanh ghim
        val strokePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
        }
        canvas.drawPath(path, strokePaint)

        val whiteStroke = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            this.strokeWidth = 1.6f * density
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
        }
        val whiteFill = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.FILL
        }

        when (sportKind) {
            MarkerSportKind.FOOTBALL -> {
                // Quả bóng đá: viền tròn + ngũ giác đặc ở tâm + 5 rãnh nối ra ngoài
                val iconRadius = radius * 0.48f
                canvas.drawCircle(centerX, centerY, iconRadius, whiteStroke)

                val pentR = iconRadius * 0.36f
                val pentPath = android.graphics.Path()
                val seamPaint = android.graphics.Paint(whiteStroke).apply {
                    this.strokeWidth = 1.15f * density
                }
                for (i in 0 until 5) {
                    val angle = Math.toRadians((-90 + i * 72).toDouble())
                    val px = centerX + (pentR * kotlin.math.cos(angle)).toFloat()
                    val py = centerY + (pentR * kotlin.math.sin(angle)).toFloat()
                    if (i == 0) pentPath.moveTo(px, py) else pentPath.lineTo(px, py)
                    val outerX = centerX + (iconRadius * 0.96f * kotlin.math.cos(angle)).toFloat()
                    val outerY = centerY + (iconRadius * 0.96f * kotlin.math.sin(angle)).toFloat()
                    canvas.drawLine(px, py, outerX, outerY, seamPaint)
                }
                pentPath.close()
                canvas.drawPath(pentPath, whiteFill)
            }

            MarkerSportKind.BADMINTON -> {
                // Quả cầu lông (theo hình SportIcons.Badminton): đế cầu tròn dưới + chùm lông xòe trên
                val scale = (radius * 1.15f) / 24f
                fun sx(v: Float) = centerX + (v - 12f) * scale
                fun sy(v: Float) = centerY + (v - 12.5f) * scale

                val featherStroke = android.graphics.Paint(whiteStroke).apply {
                    this.strokeWidth = 1.45f * density
                }
                val skirtPath = android.graphics.Path().apply {
                    moveTo(sx(5f), sy(3.5f))
                    lineTo(sx(19f), sy(3.5f))
                    lineTo(sx(15f), sy(15.5f))
                    lineTo(sx(9f), sy(15.5f))
                    close()
                }
                canvas.drawPath(skirtPath, featherStroke)

                val ribStroke = android.graphics.Paint(whiteStroke).apply {
                    this.strokeWidth = 1.1f * density
                }
                canvas.drawLine(sx(9f), sy(3.5f), sx(11f), sy(15.5f), ribStroke)
                canvas.drawLine(sx(15f), sy(3.5f), sx(13f), sy(15.5f), ribStroke)
                canvas.drawLine(sx(7f), sy(9.2f), sx(17f), sy(9.2f), ribStroke)

                val corkRect = android.graphics.RectF(sx(9f), sy(13.2f), sx(15f), sy(20.6f))
                canvas.drawArc(corkRect, 0f, 180f, true, whiteFill)
            }

            MarkerSportKind.PICKLEBALL -> {
                // Vợt Pickleball: mặt vợt bo tròn có lỗ đặc trưng + cán vợt dưới
                val scale = (radius * 1.15f) / 24f
                fun px(v: Float) = centerX + (v - 12f) * scale
                fun py(v: Float) = centerY + (v - 12f) * scale

                val paddleRect = android.graphics.RectF(px(5.2f), py(2.2f), px(18.8f), py(15.6f))
                val corner = 4.2f * scale
                val paddleTint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(45, 255, 255, 255)
                    style = android.graphics.Paint.Style.FILL
                }
                canvas.drawRoundRect(paddleRect, corner, corner, paddleTint)
                canvas.drawRoundRect(paddleRect, corner, corner, whiteStroke)

                // Cán vợt đặc màu trắng phía dưới
                val handleRect = android.graphics.RectF(px(10.3f), py(15.6f), px(13.7f), py(21.8f))
                canvas.drawRoundRect(handleRect, 1.3f * scale, 1.3f * scale, whiteFill)

                // 4 chấm nhỏ đặc trưng trên mặt vợt pickleball
                val holeR = 0.9f * scale
                canvas.drawCircle(px(9.6f), py(6.8f), holeR, whiteFill)
                canvas.drawCircle(px(14.4f), py(6.8f), holeR, whiteFill)
                canvas.drawCircle(px(9.6f), py(10.8f), holeR, whiteFill)
                canvas.drawCircle(px(14.4f), py(10.8f), holeR, whiteFill)
            }

            MarkerSportKind.OTHER_BALL -> {
                // Bóng thể thao chung (Tennis / khác)
                val iconRadius = radius * 0.46f
                canvas.drawCircle(centerX, centerY, iconRadius, whiteStroke)
                val seamPaint = android.graphics.Paint(whiteStroke).apply {
                    this.strokeWidth = 1.25f * density
                }
                val leftArc = android.graphics.RectF(
                    centerX - iconRadius * 1.35f,
                    centerY - iconRadius * 0.72f,
                    centerX - iconRadius * 0.12f,
                    centerY + iconRadius * 0.72f
                )
                val rightArc = android.graphics.RectF(
                    centerX + iconRadius * 0.12f,
                    centerY - iconRadius * 0.72f,
                    centerX + iconRadius * 1.35f,
                    centerY + iconRadius * 0.72f
                )
                canvas.drawArc(leftArc, -75f, 150f, false, seamPaint)
                canvas.drawArc(rightArc, 105f, 150f, false, seamPaint)
            }
        }

        com.google.android.gms.maps.model.BitmapDescriptorFactory.fromBitmap(bitmap)
    } catch (e: Exception) {
        val hue = if (isSelected) {
            com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE
        } else {
            com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_BLUE
        }
        com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(hue)
    }
}


private val CUSTOMER_OSM_TILE_SOURCE = XYTileSource(
    "OsmEasySportCustomer",
    1,
    19,
    256,
    ".png",
    arrayOf("https://tile.openstreetmap.org/"),
    "© OpenStreetMap contributors"
)

private fun ensureCustomerOsmConfigured(context: Context) {
    val cfg = Configuration.getInstance()
    cfg.userAgentValue = "EasySportCustomerApp/1.0 (Android)"
    val basePath = File(context.cacheDir, "osmdroid")
    val tileCache = File(basePath, "tiles")
    if (!tileCache.exists()) tileCache.mkdirs()
    cfg.osmdroidBasePath = basePath
    cfg.osmdroidTileCache = tileCache
}

private fun customerSportPinColor(sportType: String?): Int = when (resolveMarkerSportKind(sportType)) {
    MarkerSportKind.FOOTBALL -> 0xFF059669.toInt()
    MarkerSportKind.BADMINTON -> 0xFF0284C7.toInt()
    MarkerSportKind.PICKLEBALL -> 0xFFD97706.toInt()
    else -> 0xFF1D4ED8.toInt()
}

private fun createCustomerOsmPin(context: Context, fillColorInt: Int, isSelected: Boolean): Drawable {
    val density = context.resources.displayMetrics.density
    val sizePx = ((if (isSelected) 38f else 26f) * density).toInt().coerceAtLeast(26)
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    if (isSelected) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColorInt
            alpha = 72
        }
        c.drawCircle(cx, cy, sizePx * 0.48f, haloPaint)
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    val outerRadius = if (isSelected) sizePx * 0.35f else sizePx * 0.43f
    c.drawCircle(cx, cy, outerRadius, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColorInt }
    c.drawCircle(cx, cy, outerRadius - 2.3f * density, fillPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    c.drawCircle(cx, cy, outerRadius * 0.33f, dotPaint)

    return BitmapDrawable(context.resources, bmp)
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun CustomerOsmMapView(
    courts: List<CourtWithDistance>,
    selectedCourtId: String?,
    defaultCenter: GeoPoint,
    userLocation: GeoPoint?,
    onSelectCourt: (String) -> Unit,
    onMapRefReady: (MapView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember { ensureCustomerOsmConfigured(context); true }

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    val onSelectState by rememberUpdatedState(onSelectCourt)
    var hasInitializedCenter by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            mapViewRef?.onPause()
            mapViewRef?.onDetach()
        }
    }

    AndroidView(
        factory = { ctx ->
            ensureCustomerOsmConfigured(ctx)
            MapView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setTileSource(CUSTOMER_OSM_TILE_SOURCE)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(13.2)
                controller.setCenter(userLocation ?: defaultCenter)
                onResume()
                mapViewRef = this
                onMapRefReady(this)
            }
        },
        update = { mv ->
            mapViewRef = mv
            onMapRefReady(mv)
            mv.overlays.clear()

            if (userLocation != null) {
                val meMarker = OsmMarker(mv).apply {
                    position = userLocation
                    setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                    title = "Vị trí của bạn"
                    icon = createCustomerOsmPin(context, 0xFF2563EB.toInt(), true)
                }
                mv.overlays.add(meMarker)
            }

            courts.forEach { item ->
                if (!item.hasCoordinates) return@forEach
                val isSel = item.court.id == selectedCourtId
                val m = OsmMarker(mv).apply {
                    position = GeoPoint(item.court.latitude!!, item.court.longitude!!)
                    setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
                    title = item.court.name
                    snippet = "${item.court.sportType} · ${item.formattedDistance}"
                    icon = createCustomerOsmPin(context, customerSportPinColor(item.court.sportType), isSel)
                    setOnMarkerClickListener { marker, _ ->
                        onSelectState(item.court.id)
                        marker.showInfoWindow()
                        true
                    }
                }
                mv.overlays.add(m)
            }

            if (!hasInitializedCenter) {
                hasInitializedCenter = true
                mv.controller.setCenter(userLocation ?: defaultCenter)
            }
            mv.invalidate()
        },
        modifier = modifier,
    )
}
