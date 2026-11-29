package com.example.easysport

import com.example.easysport.data.model.PaymentMethod
import com.example.easysport.data.repository.NotificationBadgeStore
import com.example.easysport.data.repository.PaymentReturnBus
import com.example.easysport.data.repository.PendingPaymentState
import com.example.easysport.data.repository.PendingPaymentStore
import com.example.easysport.ui.common.EsMotion
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingPaymentAndNotificationTest {

    @org.junit.Before
    fun setUp() {
        PendingPaymentStore.elapsedTimeProvider = { 10_000L }
    }

    @After
    fun tearDown() {
        PendingPaymentStore.clear()
        PendingPaymentStore.elapsedTimeProvider = { android.os.SystemClock.elapsedRealtime() }
        NotificationBadgeStore.clear()
    }

    private fun sampleState(syncServerMs: Long = 1_000_000L, syncElapsedMs: Long = 10_000L): PendingPaymentState {
        return PendingPaymentState(
            bookingId = "BK_123",
            courtId = "court_1",
            courtName = "Sân bóng Thành Phát",
            fieldDetail = "Sân 7",
            timeRange = "18:00 - 19:30",
            dateLabel = "28/11/2026",
            amountToPay = 300_000,
            totalPrice = 300_000,
            depositAmount = 90_000,
            remainingAmount = 0,
            paymentMethod = PaymentMethod.QR_TRANSFER,
            checkoutUrl = "https://example.com/checkout",
            orderInvoiceNumber = "ES123",
            paymentDeadlineEpochMs = syncServerMs + 300_000L,
            verificationDeadlineEpochMs = syncServerMs + 360_000L,
            syncServerEpochMs = syncServerMs,
            syncElapsedRealtime = syncElapsedMs,
            holdStatus = "AWAITING_PAYMENT",
        )
    }

    @Test
    fun remainingPaymentSeconds_countsDownAndExpiresAt5Minutes() {
        val state = sampleState(syncServerMs = 1_000_000L, syncElapsedMs = 10_000L)
        assertEquals(300, PendingPaymentStore.remainingPaymentSeconds(state, 10_000L))
        assertEquals(120, PendingPaymentStore.remainingPaymentSeconds(state, 190_000L))
        assertEquals(0, PendingPaymentStore.remainingPaymentSeconds(state, 310_000L))
    }

    @Test
    fun updateFromStatus_clearsPendingWhenPaidOrExpired() {
        val state = sampleState(syncServerMs = 1_000_000L, syncElapsedMs = 10_000L)
        PendingPaymentStore.setPending(state)
        assertNotNull(PendingPaymentStore.activePending.value)

        PendingPaymentStore.updateFromStatus(
            bookingId = "BK_123",
            serverNowIso = null,
            paymentDeadlineIso = null,
            verificationDeadlineIso = null,
            holdStatus = "CONFIRMED",
            isPaid = true,
            isDepositPaid = false,
            isExpired = false,
            bookingStatus = "PAID",
            paymentStatus = "PAID",
        )
        assertNull(PendingPaymentStore.activePending.value)
    }

    @Test
    fun clearIfExpired_removesExpiredPendingHold() {
        val state = sampleState(syncServerMs = 1_000_000L, syncElapsedMs = 10_000L)
        PendingPaymentStore.setPending(state)
        assertFalse(PendingPaymentStore.clearIfExpired(100_000L))
        assertNotNull(PendingPaymentStore.activePending.value)
        assertTrue(PendingPaymentStore.clearIfExpired(310_000L))
        assertNull(PendingPaymentStore.activePending.value)
    }

    @Test
    fun notificationBadgeStore_updatesUnreadCountCleanly() {
        NotificationBadgeStore.setCount(3)
        assertEquals(3, NotificationBadgeStore.unreadCount.value)
        NotificationBadgeStore.setCount(-5)
        assertEquals(0, NotificationBadgeStore.unreadCount.value)
    }

    @Test
    fun esMotion_distinguishesTabRoutesFromDetailRoutes() {
        assertTrue(EsMotion.isBottomTabTransition("home", "map?sport={sport}"))
        assertTrue(EsMotion.isBottomTabTransition("news", "account"))
        assertFalse(EsMotion.isBottomTabTransition("home", "court/{courtId}"))
        assertFalse(EsMotion.isBottomTabTransition("court/{courtId}", "payment"))
    }

    @Test
    fun paymentReturnBus_emitsDeepLinkStatusAndInvoice() {
        PaymentReturnBus.emit("success", "ES_2026_001")
        val event = PaymentReturnBus.latestEvent.value
        assertNotNull(event)
        assertEquals("success", event?.status)
        assertEquals("ES_2026_001", event?.invoice)
    }
}
