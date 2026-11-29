package com.example.easysport

import com.example.easysport.data.model.Amenity
import com.example.easysport.data.model.Session
import com.example.easysport.data.repository.AppLanguage
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.ui.login.LoginViewModel
import com.example.easysport.ui.signup.SignUpViewModel
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageStoreTest {

    @After
    fun tearDown() {
        LanguageStore.setLanguage(AppLanguage.VI)
    }

    @Test
    fun languageStore_switchesBetweenVietnameseAndEnglish() {
        LanguageStore.setLanguage(AppLanguage.VI)
        assertEquals(AppLanguage.VI, LanguageStore.language.value)
        assertEquals("Đăng nhập", LanguageStore.tr("Đăng nhập", "Sign in"))
        assertEquals("Bóng đá", LanguageStore.sportLabel("Bóng đá"))
        assertEquals("Sáng", LanguageStore.sessionTitle(Session.MORNING))
        assertEquals("Đèn", LanguageStore.amenityLabel(Amenity.LIGHT))

        LanguageStore.setLanguage(AppLanguage.EN)
        assertEquals(AppLanguage.EN, LanguageStore.language.value)
        assertEquals("Sign in", LanguageStore.tr("Đăng nhập", "Sign in"))
        assertEquals("Football", LanguageStore.sportLabel("Bóng đá"))
        assertEquals("Badminton", LanguageStore.sportLabel("Cầu lông"))
        assertEquals("Morning", LanguageStore.sessionTitle(Session.MORNING))
        assertEquals("Lighting", LanguageStore.amenityLabel(Amenity.LIGHT))
    }

    @Test
    fun loginAndSignUpValidationRespectsSelectedLanguage() {
        LanguageStore.setLanguage(AppLanguage.EN)

        val loginVm = LoginViewModel(FakeTestAuthRepository())
        loginVm.login("", "123456")
        assertEquals("Please enter your email address", loginVm.uiState.value.errorMessage)

        val signUpVm = SignUpViewModel(FakeTestAuthRepository(), Dispatchers.Unconfined)
        signUpVm.next()
        assertEquals("Please enter your full name.", signUpVm.state.value.errors.fullName)
        assertEquals("Please select your date of birth.", signUpVm.state.value.errors.dob)

        LanguageStore.toggle()
        assertEquals(AppLanguage.VI, LanguageStore.language.value)
    }
}
