package com.kutirakone.feature.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.kutirakone.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

sealed class AuthUiState {
    object Idle : AuthUiState()
    object LoadingOtp : AuthUiState()
    object LoadingEmailAuth : AuthUiState()
    data class OtpSent(val verificationId: String, val phoneNumber: String) : AuthUiState()
    object Verifying : AuthUiState()
    data class Authenticated(val userProfile: UserProfile) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun sendOtp(phoneNumber: String, activity: Activity) {
        val e164Regex = "^\\+[1-9]\\d{1,14}$".toRegex()
        if (!phoneNumber.matches(e164Regex)) {
            _uiState.value = AuthUiState.Error("Invalid phone number format")
            return
        }

        _uiState.value = AuthUiState.LoadingOtp

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onAutoVerified(credential)
            }
            override fun onVerificationFailed(e: FirebaseException) {
                _uiState.value = AuthUiState.Error(e.message ?: "Verification failed")
            }
            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                _uiState.value = AuthUiState.OtpSent(verificationId, phoneNumber)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
            
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyOtp(verificationId: String, smsCode: String) {
        _uiState.value = AuthUiState.Verifying
        val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
        signInWithCredential(credential)
    }

    fun signInWithGoogle(idToken: String) {
        _uiState.value = AuthUiState.Verifying
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        signInWithCredential(credential)
    }

    fun onAutoVerified(credential: PhoneAuthCredential) {
        _uiState.value = AuthUiState.Verifying
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: com.google.firebase.auth.AuthCredential) {
        viewModelScope.launch {
            try {
                val authResult = auth.signInWithCredential(credential).await()
                val user = authResult.user
                if (user != null) {
                    val profile = UserProfile(
                        uid = user.uid,
                        displayName = user.displayName ?: "User",
                        phoneNumber = user.phoneNumber,
                        photoUrl = user.photoUrl?.toString(),
                        city = "",
                        totalListings = 0,
                        totalSwapsCompleted = 0,
                        rating = null,
                        isVerified = true
                    )
                    _uiState.value = AuthUiState.Authenticated(profile)
                } else {
                    _uiState.value = AuthUiState.Error("Sign in failed")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email and password cannot be empty")
            return
        }
        _uiState.value = AuthUiState.LoadingEmailAuth
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                handleAuthResult(result.user)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Sign in failed")
            }
        }
    }

    fun registerWithEmail(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters")
            return
        }
        _uiState.value = AuthUiState.LoadingEmailAuth
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                handleAuthResult(result.user)
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    private fun handleAuthResult(user: com.google.firebase.auth.FirebaseUser?) {
        if (user != null) {
            val profile = UserProfile(
                uid = user.uid,
                displayName = user.displayName ?: user.email?.substringBefore('@') ?: "User",
                phoneNumber = user.phoneNumber,
                photoUrl = user.photoUrl?.toString(),
                city = "",
                totalListings = 0,
                totalSwapsCompleted = 0,
                rating = null,
                isVerified = user.isEmailVerified
            )
            _uiState.value = AuthUiState.Authenticated(profile)
        } else {
            _uiState.value = AuthUiState.Error("Authentication failed")
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
