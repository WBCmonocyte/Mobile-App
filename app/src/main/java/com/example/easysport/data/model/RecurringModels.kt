package com.example.easysport.data.model

data class RecurringSessionPreviewItem(
    val sessionIndex: Int,
    val sessionDate: String,
    val weekdayLabel: String,
    val timeRange: String,
    val fieldDetail: String,
    val unitPrice: Int,
    val available: Boolean,
    val conflictStatus: String? = null,
    val conflictMessage: String? = null,
)

data class RecurringConflictItem(
    val slot: String,
    val status: String,
    val expiresAt: String? = null,
    val dateLabel: String? = null,
    val sessionIndex: Int? = null,
)

enum class RecurringComboOption(
    val packageType: String,
    val sessionCount: Int,
    val discountPercent: Int,
) {
    WEEKLY_6("WEEKLY_6", 6, 0),
    WEEKLY_8("WEEKLY_8", 8, 5),
    WEEKLY_12("WEEKLY_12", 12, 7);

    fun computeDiscountedTotal(baseUnitPrice: Int): Int {
        val safeUnit = baseUnitPrice.coerceAtLeast(0)
        val original = safeUnit * sessionCount
        val discount = original * discountPercent / 100
        return original - discount
    }

    fun computeDiscountAmount(baseUnitPrice: Int): Int {
        val safeUnit = baseUnitPrice.coerceAtLeast(0)
        val original = safeUnit * sessionCount
        return original * discountPercent / 100
    }

    fun computeDiscountedUnitPrice(baseUnitPrice: Int): Int =
        if (sessionCount > 0) computeDiscountedTotal(baseUnitPrice) / sessionCount else 0

    companion object {
        fun fromPackageType(type: String?): RecurringComboOption =
            values().firstOrNull { it.packageType.equals(type, ignoreCase = true) } ?: WEEKLY_12
    }
}

data class RecurringPackagePreview(
    val courtId: String,
    val courtName: String,
    val fieldId: String,
    val fieldDetail: String,
    val packageType: String,
    val packageTitle: String,
    val startDate: String,
    val weekdayLabel: String,
    val timeRange: String,
    val slots: List<String>,
    val totalSessions: Int,
    val unitPrice: Int,
    val totalPrice: Int,
    val allAvailable: Boolean,
    val sessions: List<RecurringSessionPreviewItem>,
    val conflictingSessions: List<RecurringConflictItem>,
    val walletBalance: Int? = null,
    val discountPercent: Int = 0,
    val originalUnitPrice: Int = unitPrice,
    val originalTotalPrice: Int = totalPrice,
    val discountAmount: Int = 0,
) {
    val busyDates get() = sessions.filterNot { it.available }.map { it.sessionDate }
    val canCheckout get() = sessions.size == totalSessions && totalSessions > 0 && busyDates.size < 3
}

data class RecurringCheckoutResult(
    val packageId: String,
    val holdId: String? = null,
    val creditCount: Int = 0,
    val bookingId: String? = null,
    val paymentId: String? = null,
    val orderInvoiceNumber: String? = null,
    val checkoutUrl: String? = null,
    val status: String,
    val holdStatus: String? = null,
    val paymentMethod: String,
    val amount: Int,
    val unitPrice: Int,
    val totalPrice: Int,
    val totalSessions: Int,
    val expiresAt: String? = null,
    val paymentDeadline: String? = null,
    val verificationDeadline: String? = null,
    val serverNow: String? = null,
    val packageTitle: String = "3 tháng · 12 buổi · 1 buổi/tuần",
    val startDate: String = "",
    val weekdayLabel: String = "",
    val timeRange: String = "",
    val discountPercent: Int = 0,
    val originalUnitPrice: Int = unitPrice,
    val originalTotalPrice: Int = totalPrice,
    val discountAmount: Int = 0,
)

data class RecurringSessionItem(
    val id: String,
    val packageId: String,
    val sessionIndex: Int,
    val sessionDate: String,
    val timeRange: String,
    val fieldDetail: String,
    val bookingId: String? = null,
    val status: String,
    val unitPriceSnapshot: Int,
    val paidAmountSnapshot: Int,
    val refundedAmount: Int,
    val rescheduledToDate: String? = null,
    val replacementBookingId: String? = null,
    val resolutionType: String? = null,
    val resolutionNote: String? = null,
)

data class RecurringCreditItem(
    val id: String,
    val packageId: String,
    val sourceSessionId: String,
    val courtId: String,
    val courtName: String,
    val fieldDetail: String,
    val timeRange: String,
    val slotCount: Int,
    val status: String,
    val expiresAt: String? = null,
    val redeemedBookingId: String? = null,
    val redeemedDate: String? = null,
    val redeemedTimeRange: String? = null,
    val createdAt: String? = null,
)

data class SessionChangeRequestItem(
    val id: String,
    val packageId: String,
    val sessionId: String,
    val userId: String,
    val courtId: String,
    val courtName: String,
    val customerName: String = "",
    val customerPhone: String = "",
    val requestType: String,
    val requestedAction: String? = null,
    val reasonNote: String = "",
    val countsTowardCancelLimit: Boolean = false,
    val status: String = "PENDING",
    val approvedRefundAmount: Int? = null,
    val resolvedOutcome: String? = null,
    val ownerNote: String? = null,
    val resolvedBy: String? = null,
    val createdAt: String? = null,
    val resolvedAt: String? = null,
    val sessionDate: String = "",
    val timeRange: String = "",
    val paidAmountSnapshot: Int = 0,
    val refundedAmount: Int = 0,
    val maxRefundableAmount: Int = 0,
)

data class RecurringPackageSummary(
    val id: String,
    val userId: String,
    val courtId: String,
    val courtName: String,
    val courtAddress: String,
    val fieldId: String,
    val fieldDetail: String,
    val packageType: String,
    val packageTitle: String,
    val startDate: String,
    val weekdayLabel: String,
    val timeRange: String,
    val slotsCsv: String,
    val slotCount: Int,
    val totalSessions: Int,
    val unitPrice: Int,
    val totalPrice: Int,
    val totalPaid: Int,
    val totalRefunded: Int,
    val paymentMethod: String,
    val status: String,
    val holdId: String? = null,
    val paymentId: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val createdAt: String? = null,
    val playedCount: Int = 0,
    val upcomingCount: Int = 0,
    val availableCreditsCount: Int = 0,
)

data class RecurringPackageDetail(
    val pkg: RecurringPackageSummary,
    val sessions: List<RecurringSessionItem>,
    val credits: List<RecurringCreditItem>,
    val changeRequests: List<SessionChangeRequestItem>,
)

data class CancelPreviewResult(
    val sessionId: String,
    val sessionDate: String,
    val timeRange: String,
    val reasonType: String,
    val sessionStatus: String,
    val hoursUntilStart: Double,
    val earlyCancelMinHours: Int,
    val eligibleForEarlyCancel: Boolean,
    val weatherAlreadyConfirmed: Boolean,
    val excessiveCancelTriggered: Boolean,
    val recentSelfCancelCount: Long,
    val excessiveCancelLimit: Int? = null,
    val excessiveCancelWindowDays: Int? = null,
    val nearStartMaxHours: Int? = null,
    val configuredRefundPercent: Int? = null,
    val paidAmountSnapshot: Int,
    val refundedAmount: Int,
    val maxRefundableAmount: Int,
    val requiresOwnerApproval: Boolean,
    val canSlide: Boolean,
    val canKeepCredit: Boolean,
    val canAutoRefund: Boolean,
    val estimatedWalletRefundAmount: Int? = null,
    val proposedSlideDate: String? = null,
    val policyNotice: String,
    val availableActions: List<String>,
)

data class CancelOrPostponeResult(
    val outcome: String,
    val message: String,
    val proposedSlideDate: String? = null,
)

data class OwnerRecurringSessionItem(
    val sessionId: String,
    val packageId: String,
    val courtId: String,
    val courtName: String,
    val fieldDetail: String,
    val sessionIndex: Int,
    val sessionDate: String,
    val timeRange: String,
    val status: String,
    val customerName: String,
    val customerPhone: String,
)
