package com.example.easysport.data.repository

import android.os.SystemClock
import com.example.easysport.data.model.BookingRequest
import com.example.easysport.data.model.PaymentMethod
import com.example.easysport.data.remote.PaymentApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

data class PendingPaymentState(
    val bookingId: String,
    val courtId: String,
    val courtName: String,
    val fieldDetail: String,
    val timeRange: String,
    val dateLabel: String,
    val amountToPay: Int,
    val totalPrice: Int,
    val depositAmount: Int,
    val remainingAmount: Int,
    val paymentMethod: PaymentMethod,
    val checkoutUrl: String,
    val orderInvoiceNumber: String,
    val paymentDeadlineEpochMs: Long,
    val verificationDeadlineEpochMs: Long,
    val syncServerEpochMs: Long,
    val syncElapsedRealtime: Long,
    val holdStatus: String = "AWAITING_PAYMENT",
    val bookingRequest: BookingRequest? = null,
)

data class PaymentReturnEvent(
    val seq: Long,
    val status: String,
    val invoice: String? = null,
)

/** Sự kiện deep link khi người dùng bấm "Quay lại ứng dụng EasySport" từ cổng thanh toán. */
object PaymentReturnBus {
    private var nextSeq = 1L
    private val _latestEvent = MutableStateFlow<PaymentReturnEvent?>(null)
    val latestEvent: StateFlow<PaymentReturnEvent?> = _latestEvent.asStateFlow()

    fun emit(status: String?, invoice: String?) {
        val normalized = status?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: "success"
        _latestEvent.value = PaymentReturnEvent(
            seq = nextSeq++,
            status = normalized,
            invoice = invoice?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}

/**
 * Lưu trạng thái đơn đang chờ thanh toán trong cửa sổ 5 phút giữ sân
 * để hiển thị phần nổi "Thanh toán đang chờ" khi người dùng quay lại hoặc thoát ra màn khác.
 */
object PendingPaymentStore {

    internal var elapsedTimeProvider: () -> Long = { SystemClock.elapsedRealtime() }

    private val _activePending = MutableStateFlow<PendingPaymentState?>(null)
    val activePending: StateFlow<PendingPaymentState?> = _activePending.asStateFlow()

    fun setPending(state: PendingPaymentState) {
        if (remainingPaymentSeconds(state, elapsedTimeProvider()) <= 0) {
            _activePending.value = null
            return
        }
        _activePending.value = state
    }

    fun updateFromStatus(
        bookingId: String,
        serverNowIso: String?,
        paymentDeadlineIso: String?,
        verificationDeadlineIso: String?,
        holdStatus: String?,
        isPaid: Boolean,
        isDepositPaid: Boolean,
        isExpired: Boolean,
        bookingStatus: String,
        paymentStatus: String?,
    ) {
        val current = _activePending.value ?: return
        if (current.bookingId != bookingId) return

        if (isPaid || isDepositPaid || isExpired ||
            holdStatus in listOf("CONFIRMED", "EXPIRED", "RELEASED", "REVIEW_REQUIRED") ||
            bookingStatus in listOf("PAID", "DEPOSIT_PAID", "EXPIRED", "CANCELLED", "REVIEW_REQUIRED") ||
            paymentStatus == "FAILED"
        ) {
            _activePending.value = null
            return
        }

        val sNow = parseIso(serverNowIso)
        val pDead = parseIso(paymentDeadlineIso)
        val vDead = parseIso(verificationDeadlineIso)
        if (sNow != null && pDead != null && vDead != null) {
            val updated = current.copy(
                paymentDeadlineEpochMs = pDead,
                verificationDeadlineEpochMs = vDead,
                syncServerEpochMs = sNow,
                syncElapsedRealtime = elapsedTimeProvider(),
                holdStatus = holdStatus ?: current.holdStatus,
            )
            if (remainingPaymentSeconds(updated, elapsedTimeProvider()) <= 0 || updated.holdStatus != "AWAITING_PAYMENT") {
                _activePending.value = null
            } else {
                _activePending.value = updated
            }
        }
    }

    fun remainingPaymentSeconds(
        state: PendingPaymentState,
        elapsedNowMs: Long = elapsedTimeProvider(),
    ): Int {
        if (state.holdStatus != "AWAITING_PAYMENT") return 0
        val currentServerNow = state.syncServerEpochMs + (elapsedNowMs - state.syncElapsedRealtime)
        return ((state.paymentDeadlineEpochMs - currentServerNow + 999L) / 1000L).toInt().coerceAtLeast(0)
    }

    fun clearIfExpired(elapsedNowMs: Long = elapsedTimeProvider()): Boolean {
        val current = _activePending.value ?: return false
        if (remainingPaymentSeconds(current, elapsedNowMs) <= 0) {
            _activePending.value = null
            return true
        }
        return false
    }

    fun clear() {
        _activePending.value = null
    }

    fun refreshFromBackend() {
        if (PaymentApiClient.authToken.isNullOrBlank()) {
            _activePending.value = null
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            PaymentApiClient.getActivePendingHold().onSuccess { dto ->
                if (dto == null) {
                    val existing = _activePending.value
                    if (existing != null && remainingPaymentSeconds(existing) <= 0) {
                        _activePending.value = null
                    }
                    return@onSuccess
                }
                val sNow = parseIso(dto.serverNowIso) ?: return@onSuccess
                val pDead = parseIso(dto.paymentDeadlineIso) ?: return@onSuccess
                val vDead = parseIso(dto.verificationDeadlineIso) ?: (pDead + 60_000L)
                val existingReq = _activePending.value?.takeIf { it.bookingId == dto.bookingId }?.bookingRequest
                val state = PendingPaymentState(
                    bookingId = dto.bookingId,
                    courtId = dto.courtId,
                    courtName = dto.courtName,
                    fieldDetail = dto.fieldDetail,
                    timeRange = dto.timeRange,
                    dateLabel = dto.dateLabel,
                    amountToPay = dto.amount,
                    totalPrice = dto.totalPrice,
                    depositAmount = dto.depositAmount,
                    remainingAmount = dto.remainingAmount,
                    paymentMethod = dto.paymentMethod,
                    checkoutUrl = dto.checkoutUrl,
                    orderInvoiceNumber = dto.orderInvoiceNumber,
                    paymentDeadlineEpochMs = pDead,
                    verificationDeadlineEpochMs = vDead,
                    syncServerEpochMs = sNow,
                    syncElapsedRealtime = elapsedTimeProvider(),
                    holdStatus = dto.holdStatus,
                    bookingRequest = existingReq,
                )
                setPending(state)
            }
        }
    }

    fun parseIso(isoStr: String?): Long? {
        if (isoStr.isNullOrBlank()) return null
        return try {
            Instant.parse(isoStr).toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}
