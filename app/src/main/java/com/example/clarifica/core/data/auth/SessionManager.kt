package com.example.clarifica.core.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface SessionManager {
    fun getCurrentUser(): FirebaseUser?
    fun isAuthenticated(): Boolean
    fun getCurrentUid(): String?
    fun observeAuthState(): Flow<FirebaseUser?>
    suspend fun getIdToken(forceRefresh: Boolean = false): String?
    suspend fun signOut()
}

@Singleton
class SessionManagerImpl @Inject constructor(
    private val auth: FirebaseAuth
) : SessionManager {

    override fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    override fun isAuthenticated(): Boolean {
        return auth.currentUser != null
    }

    override fun getCurrentUid(): String? {
        return auth.currentUser?.uid
    }

    override fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override suspend fun getIdToken(forceRefresh: Boolean): String? {
        return try {
            val user = auth.currentUser ?: return null
            val result = user.getIdToken(forceRefresh).await()
            result.token
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }
}
