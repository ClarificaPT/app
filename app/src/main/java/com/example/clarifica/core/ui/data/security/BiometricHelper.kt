package com.example.clarifica.core.ui.data.security

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

object BiometricHelper {

    private const val TAG = "BiometricHelper"

    // have support?
    fun canAuthenticate(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)
        // Apenas BIOMETRIC_STRONG (ou WEAK), não DEVICE_CREDENTIAL, pois já temos o nosso próprio PIN
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        
        return when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                Log.d(TAG, "canAuthenticate: Sucesso! Hardware existe e utilizador tem biometria.")
                true
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                Log.e(TAG, "canAuthenticate: Erro - Não há hardware biométrico no dispositivo.")
                false
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Log.e(TAG, "canAuthenticate: Erro - Hardware biométrico não está disponível neste momento.")
                false
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                Log.e(TAG, "canAuthenticate: Erro - O utilizador não registou biometria nem PIN no sistema Android.")
                false
            }
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> {
                Log.e(TAG, "canAuthenticate: Erro - O dispositivo necessita de uma atualização de segurança.")
                false
            }
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> {
                Log.e(TAG, "canAuthenticate: Erro - Tipo de biometria não suportada.")
                false
            }
            BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> {
                Log.e(TAG, "canAuthenticate: Erro - Status desconhecido.")
                false
            }
            else -> {
                Log.e(TAG, "canAuthenticate: Erro - Falha genérica.")
                false
            }
        }
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Autenticação",
        subtitle: String = "Use a sua biometria para entrar na aplicação",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // Pode falhar e o utilizador tentar de novo.
                    // Normalmente não chamamos o onError logo aqui para ele poder colocar o dedo novamente.
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancelar")
            // Exigimos apenas Biometria. Se falhar ou cancelar, cai para o ecrã do nosso PIN
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}