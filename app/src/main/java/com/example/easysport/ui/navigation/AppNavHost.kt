package com.example.easysport.ui.navigation

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.easysport.data.model.BookingRequest
import com.example.easysport.data.model.RecurringCheckoutResult
import com.example.easysport.data.remote.PaymentApiClient
import com.example.easysport.data.repository.BookingStore
import com.example.easysport.data.repository.CourtStore
import com.example.easysport.data.repository.NotificationBadgeStore
import com.example.easysport.data.repository.PaymentReturnBus
import com.example.easysport.data.repository.PendingPaymentState
import com.example.easysport.data.repository.PendingPaymentStore
import com.example.easysport.data.repository.UserStore
import com.example.easysport.ui.account.AccountScreen
import com.example.easysport.ui.booking.BookingDetailScreen
import com.example.easysport.ui.booking.CourtDetailScreen
import com.example.easysport.ui.booking.CourtSearchScreen
import com.example.easysport.ui.booking.PaymentScreen
import com.example.easysport.ui.booking.PendingPaymentFloatingBanner
import com.example.easysport.ui.common.EsColors
import com.example.easysport.ui.common.EsMotion
import com.example.easysport.ui.common.EsPrimaryButton
import com.example.easysport.ui.home.HomeScreen
import com.example.easysport.ui.home.HomeTab
import com.example.easysport.ui.home.NotificationScreen
import com.example.easysport.ui.login.LoginRoute
import com.example.easysport.ui.map.MapScreen
import com.example.easysport.ui.news.NewsScreen
import com.example.easysport.ui.owner.OwnerDashboardScreen
import com.example.easysport.ui.recurring.MyRecurringPackagesScreen
import com.example.easysport.ui.recurring.RecurringPaymentScreen
import com.example.easysport.ui.signup.SignUpRoute
import com.example.easysport.ui.staff.StaffDashboardScreen
import com.example.easysport.ui.wallet.WalletScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val MAP = "map"
    const val MAP_WITH_SPORT = "map?sport={sport}"
    const val ACCOUNT = "account"
    const val NEWS = "news"
    const val SEARCH = "search"
    const val PAYMENT = "payment"
    const val WALLET = "wallet"
    const val RECURRING_PACKAGES = "recurring_packages"
    const val RECURRING_PAYMENT = "recurring_payment/{packageId}"
    const val NOTIFICATIONS = "notifications"
    const val COURT = "court/{courtId}"
    const val BOOKING = "booking/{bookingId}"
    const val STAFF_DASHBOARD = "staff_dashboard"
    const val OWNER_DASHBOARD = "owner_dashboard"

    fun court(id: String) = "court/$id"
    fun booking(id: String) = "booking/$id"
    fun recurringPayment(packageId: String) = "recurring_payment/$packageId"
    fun map(sport: String? = null) = if (sport != null) "map?sport=${android.net.Uri.encode(sport)}" else "map"
}

@Composable
fun AppNavHost(
    nav: NavHostController = rememberNavController(),
    startDestination: String? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Khởi tạo dữ liệu & đồng bộ trạng thái thông báo + đơn chờ thanh toán
    LaunchedEffect(Unit) {
        CourtStore.refresh(context)
        BookingStore.refresh()
        NotificationBadgeStore.refresh()
        PendingPaymentStore.refreshFromBackend()
    }

    val resolvedStartDestination = remember {
        startDestination ?: if (UserStore.isLoggedIn()) {
            when (UserStore.getUser()?.role?.uppercase()) {
                "STAFF" -> Routes.STAFF_DASHBOARD
                "OWNER" -> Routes.OWNER_DASHBOARD
                else -> Routes.HOME
            }
        } else Routes.LOGIN
    }

    var paymentRequest by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<BookingRequest?>(null) }
    var restoredPendingState by remember { mutableStateOf<PendingPaymentState?>(null) }
    var pendingRecurringResult by remember { mutableStateOf<RecurringCheckoutResult?>(null) }
    var paymentSuccessToast by remember { mutableStateOf<String?>(null) }

    val allBookings by BookingStore.bookings.collectAsStateWithLifecycle()
    val unreadNotifCount by NotificationBadgeStore.unreadCount.collectAsStateWithLifecycle()
    val activePending by PendingPaymentStore.activePending.collectAsStateWithLifecycle()
    val paymentReturnEvent by PaymentReturnBus.latestEvent.collectAsStateWithLifecycle()
    var pendingRemainingSeconds by remember { mutableIntStateOf(0) }

    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Bộ đếm giây monotonic cho phần nổi "Thanh toán đang chờ" trong cửa sổ 5 phút
    LaunchedEffect(activePending) {
        val snapshot = activePending
        if (snapshot == null) {
            pendingRemainingSeconds = 0
            return@LaunchedEffect
        }
        while (true) {
            val sec = PendingPaymentStore.remainingPaymentSeconds(snapshot, SystemClock.elapsedRealtime())
            pendingRemainingSeconds = sec
            if (sec <= 0) {
                PendingPaymentStore.clear()
                delay(1500)
                BookingStore.refresh()
                CourtStore.refresh(context)
                NotificationBadgeStore.refresh()
                break
            }
            delay(1000)
        }
    }

    // Đồng bộ trạng thái thanh toán khi người dùng thoát ra màn khác trong 5 phút giữ sân
    LaunchedEffect(activePending?.bookingId, currentRoute) {
        val pending = activePending ?: return@LaunchedEffect
        if (currentRoute == Routes.PAYMENT) return@LaunchedEffect
        while (PendingPaymentStore.activePending.value?.bookingId == pending.bookingId) {
            PaymentApiClient.getPaymentStatus(pending.bookingId).onSuccess { st ->
                PendingPaymentStore.updateFromStatus(
                    bookingId = pending.bookingId,
                    serverNowIso = st.serverNow,
                    paymentDeadlineIso = st.paymentDeadline,
                    verificationDeadlineIso = st.verificationDeadline,
                    holdStatus = st.holdStatus,
                    isPaid = st.isPaid,
                    isDepositPaid = st.isDepositPaid,
                    isExpired = st.isExpired,
                    bookingStatus = st.bookingStatus,
                    paymentStatus = st.paymentStatus,
                )
                if (st.isPaid || st.isDepositPaid) {
                    BookingStore.refresh()
                    CourtStore.refresh(context)
                    NotificationBadgeStore.refresh()
                    paymentSuccessToast = "Thanh toán đơn ${pending.courtName} thành công!"
                    return@LaunchedEffect
                }
                if (st.isExpired || st.holdStatus in listOf("EXPIRED", "RELEASED") || st.bookingStatus == "CANCELLED") {
                    BookingStore.refresh()
                    CourtStore.refresh(context)
                    NotificationBadgeStore.refresh()
                    return@LaunchedEffect
                }
            }
            delay(3500)
        }
    }

    // Tự động làm mới badge chuông thông báo & kiểm tra pending payment khi quay lại app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && UserStore.isLoggedIn()) {
                NotificationBadgeStore.refresh()
                val pending = PendingPaymentStore.activePending.value
                if (pending != null) {
                    coroutineScope.launch {
                        PaymentApiClient.getPaymentStatus(pending.bookingId).onSuccess { st ->
                            PendingPaymentStore.updateFromStatus(
                                bookingId = pending.bookingId,
                                serverNowIso = st.serverNow,
                                paymentDeadlineIso = st.paymentDeadline,
                                verificationDeadlineIso = st.verificationDeadline,
                                holdStatus = st.holdStatus,
                                isPaid = st.isPaid,
                                isDepositPaid = st.isDepositPaid,
                                isExpired = st.isExpired,
                                bookingStatus = st.bookingStatus,
                                paymentStatus = st.paymentStatus,
                            )
                            if (st.isPaid || st.isDepositPaid) {
                                BookingStore.refresh()
                                CourtStore.refresh(context)
                                NotificationBadgeStore.refresh()
                            }
                        }
                    }
                } else {
                    PendingPaymentStore.refreshFromBackend()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Khi người dùng bấm "Quay lại ứng dụng EasySport" trên trang callback SePay
    LaunchedEffect(paymentReturnEvent?.seq) {
        if (paymentReturnEvent == null || !UserStore.isLoggedIn()) return@LaunchedEffect
        NotificationBadgeStore.refresh()
        BookingStore.refresh()
        CourtStore.refresh(context)
        val pending = PendingPaymentStore.activePending.value
        if (pending != null) {
            PaymentApiClient.getPaymentStatus(pending.bookingId).onSuccess { st ->
                PendingPaymentStore.updateFromStatus(
                    bookingId = pending.bookingId,
                    serverNowIso = st.serverNow,
                    paymentDeadlineIso = st.paymentDeadline,
                    verificationDeadlineIso = st.verificationDeadline,
                    holdStatus = st.holdStatus,
                    isPaid = st.isPaid,
                    isDepositPaid = st.isDepositPaid,
                    isExpired = st.isExpired,
                    bookingStatus = st.bookingStatus,
                    paymentStatus = st.paymentStatus,
                )
                if (st.isPaid || st.isDepositPaid) {
                    BookingStore.refresh()
                    CourtStore.refresh(context)
                    NotificationBadgeStore.refresh()
                    if (currentRoute != Routes.PAYMENT) {
                        paymentSuccessToast = "Thanh toán đơn ${pending.courtName} thành công!"
                    }
                }
            }
        } else {
            PendingPaymentStore.refreshFromBackend()
        }
    }

    LaunchedEffect(paymentSuccessToast) {
        if (paymentSuccessToast != null) {
            delay(3200)
            paymentSuccessToast = null
        }
    }

    val bookingDates = remember(allBookings) {
        val dates = mutableSetOf<LocalDate>()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val dateRegex = Regex("\\b\\d{2}/\\d{2}/\\d{4}\\b")
        allBookings.filter { it.payment in listOf(com.example.easysport.data.model.PaymentStatus.PAID, com.example.easysport.data.model.PaymentStatus.DEPOSIT_PAID) }.forEach { b ->
            val match = dateRegex.find(b.dateLabel)
            if (match != null) {
                try {
                    dates.add(LocalDate.parse(match.value, formatter))
                } catch (_: Exception) {}
            }
        }
        dates
    }
    val upcomingBooking = remember(allBookings) {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val today = LocalDate.now()
        allBookings
            .filter {
                it.payment in listOf(
                    com.example.easysport.data.model.PaymentStatus.PAID,
                    com.example.easysport.data.model.PaymentStatus.DEPOSIT_PAID,
                )
            }
            .mapNotNull { booking ->
                val date = runCatching { LocalDate.parse(booking.dateLabel, formatter) }.getOrNull()
                if (date != null && !date.isBefore(today)) booking to date else null
            }
            .minByOrNull { (booking, date) ->
                val startHour = booking.timeRange.substringBefore(":").toLongOrNull() ?: 0L
                date.toEpochDay() * 1440L + startHour * 60L
            }
            ?.first
    }

    fun navigateToTab(tab: HomeTab) {
        when (tab) {
            HomeTab.HOME -> {
                nav.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) {
                        saveState = true
                        inclusive = false
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            HomeTab.MAP -> {
                nav.navigate(Routes.map()) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            HomeTab.ACCOUNT -> {
                nav.navigate(Routes.ACCOUNT) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            HomeTab.NEWS -> {
                nav.navigate(Routes.NEWS) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    val showFloatingPending = activePending != null &&
        pendingRemainingSeconds > 0 &&
        currentRoute != null &&
        currentRoute != Routes.PAYMENT &&
        currentRoute != Routes.LOGIN &&
        currentRoute != Routes.SIGNUP &&
        currentRoute != Routes.STAFF_DASHBOARD &&
        currentRoute != Routes.OWNER_DASHBOARD

    val floatingBottomOffset by animateDpAsState(
        targetValue = if (EsMotion.isTabRoute(currentRoute)) 86.dp else 16.dp,
        animationSpec = tween(240, easing = EsMotion.SmoothEasing),
        label = "floatingBannerOffset"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        NavHost(
            navController = nav,
            startDestination = resolvedStartDestination,
            enterTransition = { EsMotion.navEnter(this) },
            exitTransition = { EsMotion.navExit(this) },
            popEnterTransition = { EsMotion.navPopEnter(this) },
            popExitTransition = { EsMotion.navPopExit(this) },
        ) {

            composable(Routes.PAYMENT) {
                PaymentScreen(
                    request = paymentRequest ?: restoredPendingState?.bookingRequest,
                    restoredPending = restoredPendingState,
                    onBack = { nav.popBackStack() },
                    onPaymentSuccess = { newBooking ->
                        BookingStore.add(newBooking)
                        PendingPaymentStore.clear()
                        NotificationBadgeStore.refresh()
                        paymentRequest = null
                        restoredPendingState = null
                        nav.navigate(Routes.booking(newBooking.id)) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                NotificationScreen(
                    onBack = {
                        NotificationBadgeStore.refresh()
                        nav.popBackStack()
                    },
                    onOpenBooking = { bookingId ->
                        nav.navigate(Routes.booking(bookingId))
                    },
                    onOpenTournaments = {
                        navigateToTab(HomeTab.NEWS)
                    },
                    onOpenWallet = {
                        nav.navigate(Routes.WALLET)
                    },
                    onOpenRecurring = {
                        nav.navigate(Routes.RECURRING_PACKAGES)
                    },
                )
            }

            composable(Routes.LOGIN) {
                LoginRoute(
                    onLoggedIn = {
                        CourtStore.refresh(context)
                        BookingStore.refresh()
                        NotificationBadgeStore.refresh()
                        PendingPaymentStore.refreshFromBackend()
                        val dest = when (UserStore.getUser()?.role?.uppercase()) {
                            "STAFF" -> Routes.STAFF_DASHBOARD
                            "OWNER" -> Routes.OWNER_DASHBOARD
                            else -> Routes.HOME
                        }
                        nav.navigate(dest) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                    onSignUp = { nav.navigate(Routes.SIGNUP) },
                )
            }

            composable(Routes.STAFF_DASHBOARD) {
                StaffDashboardScreen(
                    onLogout = {
                        UserStore.logout()
                        BookingStore.clear()
                        PendingPaymentStore.clear()
                        NotificationBadgeStore.clear()
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.OWNER_DASHBOARD) {
                OwnerDashboardScreen(
                    onLogout = {
                        UserStore.logout()
                        BookingStore.clear()
                        PendingPaymentStore.clear()
                        NotificationBadgeStore.clear()
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.SIGNUP) {
                SignUpRoute(
                    onComplete = { user ->
                        UserStore.update(user)
                        CourtStore.refresh(context)
                        BookingStore.refresh()
                        NotificationBadgeStore.refresh()
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onSignIn = { nav.popBackStack() },
                )
            }

            composable(Routes.HOME) {
                val courts by CourtStore.courts.collectAsStateWithLifecycle()
                val isRefreshing by CourtStore.isRefreshing.collectAsStateWithLifecycle()
                val lastError by CourtStore.lastError.collectAsStateWithLifecycle()

                HomeScreen(
                    courts = courts,
                    upcoming = upcomingBooking,
                    allBookings = allBookings,
                    bookingDates = bookingDates,
                    unreadNotificationCount = unreadNotifCount,
                    isRefreshing = isRefreshing,
                    errorMessage = lastError,
                    onRefresh = {
                        CourtStore.refresh(context)
                        BookingStore.refresh()
                        NotificationBadgeStore.refresh()
                    },
                    onBookCourt = { nav.navigate(Routes.SEARCH) },
                    onOpenBooking = { id -> nav.navigate(Routes.booking(id)) },
                    onCourtClick = { id -> nav.navigate(Routes.court(id)) },
                    onNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                    onOpenMap = { sport ->
                        nav.navigate(Routes.map(sport)) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenProfile = { navigateToTab(HomeTab.ACCOUNT) },
                    onOpenWallet = { nav.navigate(Routes.WALLET) },
                    onOpenRecurring = { nav.navigate(Routes.RECURRING_PACKAGES) },
                    onTabSelected = ::navigateToTab,
                )
            }

            composable(
                route = Routes.MAP_WITH_SPORT,
                arguments = listOf(navArgument("sport") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                val sport = entry.arguments?.getString("sport")
                MapScreen(
                    initialSport = sport,
                    onTabSelected = ::navigateToTab,
                    onOpenCourt = { courtId ->
                        nav.navigate(Routes.court(courtId))
                    }
                )
            }

            composable(Routes.ACCOUNT) {
                val user by UserStore.currentUser.collectAsStateWithLifecycle()
                AccountScreen(
                    user = user,
                    bookings = allBookings,
                    onTabSelected = ::navigateToTab,
                    onLogout = {
                        UserStore.logout()
                        BookingStore.clear()
                        PendingPaymentStore.clear()
                        NotificationBadgeStore.clear()
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onOpenBooking = { bookingId ->
                        nav.navigate(Routes.booking(bookingId))
                    },
                    onOpenWallet = { nav.navigate(Routes.WALLET) },
                    onOpenRecurring = { nav.navigate(Routes.RECURRING_PACKAGES) },
                )
            }

            composable(Routes.WALLET) {
                WalletScreen(
                    onBack = { nav.popBackStack() },
                    onOpenRecurring = { nav.navigate(Routes.RECURRING_PACKAGES) },
                )
            }

            composable(Routes.RECURRING_PACKAGES) {
                MyRecurringPackagesScreen(
                    onBack = { nav.popBackStack() },
                    onContinuePayment = { pkgId ->
                        pendingRecurringResult = null
                        nav.navigate(Routes.recurringPayment(pkgId))
                    },
                )
            }

            composable(
                route = Routes.RECURRING_PAYMENT,
                arguments = listOf(navArgument("packageId") { type = NavType.StringType }),
            ) { entry ->
                val pkgId = entry.arguments?.getString("packageId") ?: ""
                RecurringPaymentScreen(
                    packageId = pkgId,
                    initialResult = pendingRecurringResult?.takeIf { it.packageId == pkgId },
                    onBack = { nav.popBackStack() },
                    onPaymentSuccess = {
                        pendingRecurringResult = null
                        NotificationBadgeStore.refresh()
                        nav.navigate(Routes.RECURRING_PACKAGES) {
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    },
                )
            }

            composable(Routes.NEWS) {
                NewsScreen(
                    onTabSelected = ::navigateToTab,
                    onCourtClick = { courtId ->
                        nav.navigate(Routes.court(courtId))
                    }
                )
            }

            composable(Routes.SEARCH) {
                val courts by CourtStore.courts.collectAsStateWithLifecycle()
                CourtSearchScreen(
                    courts = courts,
                    onBack = { nav.popBackStack() },
                    onSearchNearby = {
                        nav.navigate(Routes.map())
                    },
                    onCourtSelected = { id -> nav.navigate(Routes.court(id)) },
                )
            }

            composable(
                route = Routes.COURT,
                arguments = listOf(navArgument("courtId") { type = NavType.StringType }),
            ) { entry ->
                val courtId = entry.arguments?.getString("courtId")
                val courts by CourtStore.courts.collectAsStateWithLifecycle()
                val court = courts.firstOrNull { it.id == courtId }
                if (court != null) {
                    CourtDetailScreen(
                        court = court,
                        onBack = { nav.popBackStack() },
                        onConfirm = { request ->
                            restoredPendingState = null
                            paymentRequest = request
                            nav.navigate(Routes.PAYMENT)
                        },
                        onRecurringConfirm = { res ->
                            pendingRecurringResult = res
                            if (res.status == "ACTIVE") {
                                BookingStore.refresh()
                                NotificationBadgeStore.refresh()
                                nav.navigate(Routes.RECURRING_PACKAGES) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                }
                            } else {
                                nav.navigate(Routes.recurringPayment(res.packageId))
                            }
                        },
                    )
                } else {
                    Surface(Modifier.fillMaxSize()) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Không tìm thấy thông tin sân bóng.", color = EsColors.Title)
                            Spacer(Modifier.height(16.dp))
                            EsPrimaryButton(text = "Quay lại", onClick = { nav.popBackStack() })
                        }
                    }
                }
            }

            composable(
                route = Routes.BOOKING,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType }),
            ) { entry ->
                val bookingId = entry.arguments?.getString("bookingId")
                val booking = allBookings.firstOrNull { it.id == bookingId }
                if (booking != null) {
                    BookingDetailScreen(
                        booking = booking,
                        onBack = { nav.popBackStack() },
                        onCancelBooking = {
                            BookingStore.cancelBooking(booking.id) { success, error ->
                                if (success) {
                                    if (PendingPaymentStore.activePending.value?.bookingId == booking.id) {
                                        PendingPaymentStore.clear()
                                    }
                                    NotificationBadgeStore.refresh()
                                    nav.popBackStack()
                                } else {
                                    android.widget.Toast.makeText(context, error ?: "Không thể hủy lịch", android.widget.Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                    )
                } else {
                    Surface(Modifier.fillMaxSize()) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Không tìm thấy thông tin lịch đặt.", color = EsColors.Title)
                            Spacer(Modifier.height(16.dp))
                            EsPrimaryButton(text = "Quay về", onClick = { nav.popBackStack() })
                        }
                    }
                }
            }
        }

        // Phần nổi "Thanh toán đang chờ" khi user thoát khỏi màn thanh toán trong thời gian giữ sân 5 phút
        PendingPaymentFloatingBanner(
            pending = activePending,
            remainingSeconds = pendingRemainingSeconds,
            visible = showFloatingPending,
            onResumePayment = {
                val snap = activePending ?: return@PendingPaymentFloatingBanner
                restoredPendingState = snap
                paymentRequest = snap.bookingRequest
                nav.navigate(Routes.PAYMENT) {
                    launchSingleTop = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = floatingBottomOffset)
        )

        // Banner thông báo thanh toán thành công khi đang ở màn hình khác
        AnimatedVisibility(
            visible = paymentSuccessToast != null,
            enter = slideInVertically(tween(260, easing = EsMotion.SmoothEasing)) { -it } + fadeIn(),
            exit = slideOutVertically(tween(220, easing = EsMotion.SmoothEasing)) { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EsColors.SuccessBg,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, EsColors.Success.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EsColors.Success, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = paymentSuccessToast ?: "",
                        color = EsColors.Success,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
