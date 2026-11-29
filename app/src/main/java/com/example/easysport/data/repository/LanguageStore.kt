package com.example.easysport.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.easysport.data.model.Amenity
import com.example.easysport.data.model.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String) {
    VI("VI"),
    EN("EN"),
}

/**
 * Lưu trữ ngôn ngữ toàn ứng dụng (VI / EN) bền vững qua SharedPreferences riêng
 * để không bị đặt lại khi người dùng đăng xuất.
 */
object LanguageStore {
    private const val PREF_NAME = "easysport_settings"
    private const val KEY_LANGUAGE = "app_language"

    private var prefs: SharedPreferences? = null
    private val _language = MutableStateFlow(AppLanguage.VI)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val saved = prefs?.getString(KEY_LANGUAGE, AppLanguage.VI.code)
            _language.value = AppLanguage.entries.firstOrNull {
                it.code.equals(saved, ignoreCase = true)
            } ?: AppLanguage.VI
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        prefs?.edit()?.putString(KEY_LANGUAGE, lang.code)?.apply()
    }

    fun toggle() {
        setLanguage(if (_language.value == AppLanguage.VI) AppLanguage.EN else AppLanguage.VI)
    }

    fun tr(vi: String, en: String): String =
        if (_language.value == AppLanguage.EN) en else vi

    fun sportLabel(sportVi: String, lang: AppLanguage = _language.value): String {
        if (lang == AppLanguage.VI) return sportVi
        return when (sportVi.trim().lowercase()) {
            "bóng đá", "bong da" -> "Football"
            "cầu lông", "cau long" -> "Badminton"
            "pickleball" -> "Pickleball"
            "tennis" -> "Tennis"
            else -> sportVi
        }
    }

    fun sessionTitle(session: Session, lang: AppLanguage = _language.value): String {
        if (lang == AppLanguage.VI) return session.title
        return when (session) {
            Session.MORNING -> "Morning"
            Session.AFTERNOON -> "Afternoon"
            Session.EVENING -> "Evening"
        }
    }

    fun amenityLabel(amenity: Amenity, lang: AppLanguage = _language.value): String {
        if (lang == AppLanguage.VI) return amenity.label
        return when (amenity) {
            Amenity.LIGHT -> "Lighting"
            Amenity.PARKING -> "Parking"
            Amenity.WIFI -> "Wi-Fi"
            Amenity.DRINKS -> "Drinks"
        }
    }
}
