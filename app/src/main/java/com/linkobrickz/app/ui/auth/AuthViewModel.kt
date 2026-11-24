package com.linkobrickz.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.linkobrickz.app.data.UserRepository

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val users = UserRepository()
    private val _user = MutableStateFlow(auth.currentUser)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener { _user.value = it.currentUser }

    init {
        auth.addAuthStateListener(listener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
    }

    fun signIn(email: String, password: String) =
        authenticate { auth.signInWithEmailAndPassword(email.trim(), password) }

    fun register(name: String, email: String, password: String) = viewModelScope.launch {
        _ui.value = AuthUiState(loading = true)
        try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            users.createProfile(result.user!!.uid, name.trim(), email.trim())
            _ui.value = AuthUiState()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _ui.value = AuthUiState(error = e.toMessage())
        }
    }

    fun signOut() = auth.signOut()

    fun clearError() {
        _ui.update { it.copy(error = null) }
    }

    private fun authenticate(block: () -> Task<AuthResult>) = viewModelScope.launch {
        _ui.value = AuthUiState(loading = true)
        try {
            block().await()
            _ui.value = AuthUiState()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _ui.value = AuthUiState(error = e.toMessage())
        }
    }

    private fun Exception.toMessage() = when (this) {
        is FirebaseAuthWeakPasswordException -> "Passwort zu schwach (min. 6 Zeichen)."
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "E-Mail oder Passwort ist falsch."
        is FirebaseAuthUserCollisionException -> "Diese E-Mail ist schon registriert."
        else -> "Fehler: ${localizedMessage ?: "unbekannt"}"
    }
}