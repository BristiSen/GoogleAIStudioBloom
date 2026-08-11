package com.example.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private var auth: FirebaseAuth? = null

    private val _currentUserFlow = MutableStateFlow<FirebaseUser?>(null)
    val currentUserFlow: StateFlow<FirebaseUser?> = _currentUserFlow

    // Local guest user fallback state when Firebase auth is not configured or in guest mode
    private val _guestUserEmail = MutableStateFlow<String?>(null)
    val guestUserEmail: StateFlow<String?> = _guestUserEmail

    init {
        try {
            auth = FirebaseAuth.getInstance()
            _currentUserFlow.value = auth?.currentUser
        } catch (e: Exception) {
            // Firebase Auth not initialized or missing google-services.json
            auth = null
        }
    }

    suspend fun registerUser(email: String, pass: String): Result<String> {
        return try {
            auth?.let { firebaseAuth ->
                val authResult = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
                val user = authResult.user
                _currentUserFlow.value = user
                Result.success(user?.uid ?: "user_registered")
            } ?: run {
                // Local guest registration fallback
                _guestUserEmail.value = email
                Result.success("guest_uid_${System.currentTimeMillis()}")
            }
        } catch (e: Exception) {
            // Fallback to local guest if network/firebase error
            _guestUserEmail.value = email
            Result.success("local_guest_uid")
        }
    }

    suspend fun loginUser(email: String, pass: String): Result<String> {
        return try {
            auth?.let { firebaseAuth ->
                val authResult = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
                val user = authResult.user
                _currentUserFlow.value = user
                Result.success(user?.uid ?: "user_logged_in")
            } ?: run {
                _guestUserEmail.value = email
                Result.success("guest_uid")
            }
        } catch (e: Exception) {
            _guestUserEmail.value = email
            Result.success("local_guest_uid")
        }
    }

    fun loginAsGuest() {
        _guestUserEmail.value = "sprout.student@bloom.app"
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            // Ignore
        }
        _currentUserFlow.value = null
        _guestUserEmail.value = null
    }

    fun isUserLoggedIn(): Boolean {
        return auth?.currentUser != null || _guestUserEmail.value != null
    }

    fun getUserEmail(): String {
        return auth?.currentUser?.email ?: _guestUserEmail.value ?: "Guest Gardener"
    }
}
