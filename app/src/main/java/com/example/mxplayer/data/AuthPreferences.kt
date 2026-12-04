package com.example.mxplayer.data

import android.content.Context
import android.content.SharedPreferences

class AuthPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mx_player_auth_prefs", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", true)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var isGuestMode: Boolean
        get() = prefs.getBoolean("is_guest_mode", false)
        set(value) = prefs.edit().putBoolean("is_guest_mode", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "Khadeer Baba") ?: "Khadeer Baba"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "khadeer.baba@company.com") ?: "khadeer.baba@company.com"
        set(value) = prefs.edit().putString("user_email", value).apply()

    var savedPin: String?
        get() = prefs.getString("user_pin", null)
        set(value) = prefs.edit().putString("user_pin", value).apply()

    val isPinSet: Boolean
        get() = !savedPin.isNullOrBlank()

    var userPhone: String
        get() = prefs.getString("user_phone", "") ?: ""
        set(value) = prefs.edit().putString("user_phone", value).apply()

    var petName: String
        get() = prefs.getString("security_pet_name", "") ?: ""
        set(value) = prefs.edit().putString("security_pet_name", value).apply()

    var dateOfBirth: String
        get() = prefs.getString("security_dob", "") ?: ""
        set(value) = prefs.edit().putString("security_dob", value).apply()

    val hasSecurityDetails: Boolean
        get() = petName.isNotBlank() && dateOfBirth.isNotBlank()

    val isRegisteredUser: Boolean
        get() = isLoggedIn && !isGuestMode

    fun login(email: String, name: String = "Khadeer Baba") {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putBoolean("is_guest_mode", false)
            .putString("user_email", email)
            .putString("user_name", name)
            .apply()
    }

    fun register(email: String, name: String, petName: String, dateOfBirth: String) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putBoolean("is_guest_mode", false)
            .putString("user_email", email.trim())
            .putString("user_name", name.trim())
            .putString("security_pet_name", petName.trim())
            .putString("security_dob", dateOfBirth.trim())
            .apply()
    }

    fun loginWithPhone(phone: String, name: String = "User") {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putBoolean("is_guest_mode", false)
            .putString("user_phone", phone)
            .putString("user_email", "$phone@mxplayer.app")
            .putString("user_name", if (name == "User") "User $phone" else name)
            .apply()
    }

    fun saveSecurityDetails(petName: String, dateOfBirth: String) {
        prefs.edit()
            .putString("security_pet_name", petName.trim())
            .putString("security_dob", dateOfBirth.trim())
            .apply()
    }

    fun verifySecurityDetails(inputPetName: String, inputDateOfBirth: String): Boolean {
        if (!hasSecurityDetails) return false
        return inputPetName.trim().equals(petName.trim(), ignoreCase = true) &&
                inputDateOfBirth.trim().equals(dateOfBirth.trim(), ignoreCase = true)
    }

    fun enterGuestMode() {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putBoolean("is_guest_mode", true)
            .apply()
    }

    fun logout() {
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .putBoolean("is_guest_mode", false)
            .apply()
    }

    fun setPin(pin: String) {
        prefs.edit().putString("user_pin", pin).apply()
    }

    fun verifyPin(inputPin: String): Boolean {
        val current = savedPin ?: return false
        return inputPin == current
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        if (verifyPin(oldPin)) {
            setPin(newPin)
            return true
        }
        return false
    }

    fun getUserProfile(): UserProfile {
        return UserProfile(
            name = if (isGuestMode) "Guest User" else userName,
            email = if (isGuestMode) "guest@mxplayer.app" else userEmail,
            isVip = !isGuestMode,
            watchTimeHours = 42.5f,
            videosWatchedCount = 128,
            totalPlaylists = 8,
            storageUsedGb = 100.0f,
            storageTotalGb = 128.0f
        )
    }
}
