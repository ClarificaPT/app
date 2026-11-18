package com.example.clarifica.core.ui.data.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class PinManager(context: Context) {

    // Create Master Key in Android KeyStore
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    // init  EncryptedSharedPreferences
    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_app_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun savePin(pin: String) {
        sharedPreferences.edit()
            .putString("USER_PIN", pin)
            .apply()
    }

    fun getPin(): String? {
        return sharedPreferences.getString("USER_PIN", null)
    }

    fun clearPin() {
        sharedPreferences.edit()
            .remove("USER_PIN")
            .apply()
    }
}