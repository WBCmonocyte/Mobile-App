package com.example.easysport.data.repository

import com.example.easysport.data.remote.PaymentApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Đồng bộ số lượng thông báo chưa đọc toàn ứng dụng để chấm xanh trên chuông Home luôn chính xác.
 */
object NotificationBadgeStore {

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    fun setCount(count: Int) {
        _unreadCount.value = count.coerceAtLeast(0)
    }

    fun clear() {
        _unreadCount.value = 0
    }

    fun refresh() {
        val token = PaymentApiClient.authToken
        if (token.isNullOrBlank()) {
            _unreadCount.value = 0
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            PaymentApiClient.getUnreadNotificationCount()
                .onSuccess { count ->
                    if (token == PaymentApiClient.authToken) {
                        _unreadCount.value = count.coerceAtLeast(0)
                    }
                }
        }
    }
}
