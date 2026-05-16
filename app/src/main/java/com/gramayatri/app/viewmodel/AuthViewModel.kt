package com.gramayatri.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.gramayatri.app.data.models.UserProfile
import com.gramayatri.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val user: FirebaseUser) : AuthState()
    object Unauthenticated : AuthState()
}

sealed class AuthEvent {
    data class Success(val message: String) : AuthEvent()
    data class Error(val message: String) : AuthEvent()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _event = MutableSharedFlow<AuthEvent>()
    val event: SharedFlow<AuthEvent> = _event.asSharedFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.authState.collect { user ->
                if (user != null) {
                    _authState.value = AuthState.Authenticated(user)
                    loadUserProfile(user.uid)
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.signInWithEmail(email, password)
                .onSuccess { _event.emit(AuthEvent.Success("Logged in successfully")) }
                .onFailure { _event.emit(AuthEvent.Error(it.message ?: "Login failed")) }
            _isLoading.value = false
        }
    }

    fun registerWithEmail(email: String, password: String, name: String, phone: String, village: String) {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.registerWithEmail(email, password, name, phone, village)
                .onSuccess { _event.emit(AuthEvent.Success("Account created!")) }
                .onFailure { _event.emit(AuthEvent.Error(it.message ?: "Registration failed")) }
            _isLoading.value = false
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.signInWithGoogle(idToken)
                .onSuccess { _event.emit(AuthEvent.Success("Signed in with Google")) }
                .onFailure { _event.emit(AuthEvent.Error(it.message ?: "Google sign-in failed")) }
            _isLoading.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.sendPasswordReset(email)
                .onSuccess { _event.emit(AuthEvent.Success("Reset email sent to $email")) }
                .onFailure { _event.emit(AuthEvent.Error(it.message ?: "Failed to send reset email")) }
            _isLoading.value = false
        }
    }

    fun signOut() = authRepository.signOut()

    private fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            authRepository.getUserProfile(userId)
                .onSuccess { _userProfile.value = it }
                .onFailure { /* use Firebase user data as fallback */ }
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.updateUserProfile(profile)
                .onSuccess {
                    _userProfile.value = profile
                    _event.emit(AuthEvent.Success("Profile updated!"))
                }
                .onFailure { _event.emit(AuthEvent.Error(it.message ?: "Update failed")) }
            _isLoading.value = false
        }
    }
}
