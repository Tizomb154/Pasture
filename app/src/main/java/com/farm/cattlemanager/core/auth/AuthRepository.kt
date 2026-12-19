package com.farm.cattlemanager.core.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import android.util.Base64
import com.google.gson.JsonParser

interface AuthRepository {
    val currentUser: FirebaseUser?
    val authState: kotlinx.coroutines.flow.StateFlow<FirebaseUser?>
    suspend fun signInAnonymously(): FirebaseUser
    suspend fun signOut()
    suspend fun getIdToken(forceRefresh: Boolean): String?
    suspend fun isCurrentUserAdmin(): Boolean
}

class DefaultAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    private val _authState = MutableStateFlow<FirebaseUser?>(firebaseAuth.currentUser)
    override val authState: kotlinx.coroutines.flow.StateFlow<FirebaseUser?> = _authState.asStateFlow()

    init {
        firebaseAuth.addAuthStateListener { auth ->
            _authState.value = auth.currentUser
        }
    }

    override suspend fun signInAnonymously(): FirebaseUser {
        val result = firebaseAuth.signInAnonymously().await()
        return result.user!!
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun getIdToken(forceRefresh: Boolean): String? {
        val user = firebaseAuth.currentUser
        if (user == null) return null
        val result = user.getIdToken(forceRefresh).await()
        return result.token
    }

    override suspend fun isCurrentUserAdmin(): Boolean {
        val user = firebaseAuth.currentUser
        if (user == null) return false

        // Get ID token with custom claims
        val result = user.getIdToken(false).await()
        val token = result.token ?: return false

        // Decode JWT to check custom claim 'role' == 'ADMIN'
        // JWT format: header.payload.signature
        val parts = token.split(".")
        if (parts.size != 3) return false

        val payload = parts[1]
        // Add padding if needed
        val paddedPayload = payload.padEnd(payload.length + (4 - payload.length % 4) % 4, '=')
        val decoded = Base64.decode(paddedPayload, Base64.URL_SAFE)
        val json = String(decoded, kotlin.text.Charsets.UTF_8)

        // Parse JSON to check role claim
        try {
            val role = JsonParser.parseString(json).asJsonObject.get("role")?.asString
            return role == "ADMIN"
        } catch (e: Exception) {
            return false
        }
    }
}

sealed class FarmRole {
    object ADMIN : FarmRole()
    object WORKER : FarmRole()
}

data class FarmMembership(
    val farmId: String,
    val userId: String,
    val role: FarmRole,
    val joinedAt: Long = System.currentTimeMillis()
)