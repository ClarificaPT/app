package com.example.clarifica.core.data.auth

import android.content.Context
import com.example.clarifica.BuildConfig
import com.example.clarifica.core.ui.data.preferences.UserPreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface AuthRepository {
    val currentUserId: String?
    fun isAuthenticated(): Boolean
    suspend fun signInAndCreateProfileIfMissing(idToken: String, sex: String, age: Int): Result<String>
    suspend fun signInAndVerifyExistingProfile(idToken: String): Result<String>
    suspend fun checkProfileExists(uid: String): Boolean
}

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    @param:ApplicationContext private val context: Context,
    private val userPreferencesManager: UserPreferencesManager
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override fun isAuthenticated(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun signInAndCreateProfileIfMissing(
        idToken: String,
        sex: String,
        age: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user ?: throw IllegalStateException("Firebase User é nulo após autenticação com Google.")

            val userRef = db.collection("users").document(user.uid)
            val snapshot = userRef.get().await()

            if (snapshot.exists()) {
                // Account already exists! Do not overwrite. Return failure so ViewModel can redirect to Login.
                return@withContext Result.failure(IllegalStateException("Esta conta Google já tem um perfil Clarifica registado. Utilize 'Já tenho conta'."))
            }

            val ageGroup = calculateAgeGroup(age)
            val userData = hashMapOf(
                "sex" to sex,
                "ageGroup" to ageGroup,
                "appVersion" to BuildConfig.VERSION_NAME,
                "platform" to "Android",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(userData).await()

            Result.success(user.uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInAndVerifyExistingProfile(
        idToken: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user ?: throw IllegalStateException("Firebase User é nulo após autenticação com Google.")

            val userRef = db.collection("users").document(user.uid)
            val snapshot = userRef.get().await()

            if (!snapshot.exists()) {
                // Profile doesn't exist yet! Sign out and return failure.
                auth.signOut()
                return@withContext Result.failure(IllegalStateException("Nenhuma conta Clarifica encontrada para esta conta Google. Por favor, crie uma conta."))
            }

            Result.success(user.uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkProfileExists(uid: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.exists()
        } catch (e: Exception) {
            false
        }
    }

    private fun calculateAgeGroup(age: Int): String {
        return when {
            age < 18 -> "<18"
            age in 18..29 -> "18-29"
            age in 30..49 -> "30-49"
            age in 50..64 -> "50-64"
            else -> "65+"
        }
    }
}
