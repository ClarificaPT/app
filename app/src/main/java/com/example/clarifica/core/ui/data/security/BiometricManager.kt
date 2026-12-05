package com.example.clarifica.core.ui.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricManager as AndroidBiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("secure_biometric_storage", Context.MODE_PRIVATE)

    fun canAuthenticate(): Boolean {
        val biometricManager = AndroidBiometricManager.from(context)
        return biometricManager.canAuthenticate(AndroidBiometricManager.Authenticators.BIOMETRIC_STRONG or AndroidBiometricManager.Authenticators.BIOMETRIC_WEAK) == AndroidBiometricManager.BIOMETRIC_SUCCESS
    }

    fun isBiometricEnabled(uid: String): Boolean {
        return prefs.getBoolean("biometric_enabled_$uid", false)
    }

    fun setBiometricEnabled(uid: String, enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled_$uid", enabled).apply()
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String = "Desbloquear Clarifica",
        subtitle: String = "Confirme a sua identidade com biometria",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Usar PIN")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}
