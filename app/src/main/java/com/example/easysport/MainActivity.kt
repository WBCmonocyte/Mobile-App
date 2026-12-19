package com.example.easysport

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.data.repository.PaymentReturnBus
import com.example.easysport.ui.common.LocalAppLanguage
import com.example.easysport.ui.navigation.AppNavHost
import com.example.easysport.ui.theme.EasySportTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageStore.init(applicationContext)
        com.example.easysport.data.repository.UserStore.init(applicationContext)
        handlePaymentReturnIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
        )
        setContent {
            val appLanguage by LanguageStore.language.collectAsStateWithLifecycle()
            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                EasySportTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AppNavHost()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePaymentReturnIntent(intent)
    }

    private fun handlePaymentReturnIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "easysport" && data.host == "payment-return") {
            PaymentReturnBus.emit(
                status = data.getQueryParameter("status"),
                invoice = data.getQueryParameter("invoice"),
            )
            // Tránh phát lại sự kiện cũ nếu Activity bị recreate
            intent.data = null
        }
    }
}
