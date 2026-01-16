package com.example.toko_kita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kita.repository.UserRepository
import com.example.toko_kita.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repo: UserRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui.asStateFlow()

    init {
        // ✅ Auto-login: baca session dari DataStore
        viewModelScope.launch {
            session.userIdFlow.collect { userId ->
                _ui.value = _ui.value.copy(
                    isLoggedIn = (userId != null),
                    isCheckingSession = false
                )
            }
        }
    }

    fun setUsername(v: String) { _ui.value = _ui.value.copy(username = v, error = null) }
    fun setPassword(v: String) { _ui.value = _ui.value.copy(password = v, error = null) }

    fun initDefaultOwner() {
        viewModelScope.launch { repo.ensureDefaultOwner() }
    }

    fun login() {
        val username = ui.value.username.trim()
        val password = ui.value.password

        if (username.isBlank() || password.isBlank()) {
            _ui.value = _ui.value.copy(error = "Username & password wajib diisi.")
            return
        }

        viewModelScope.launch {
            _ui.value = _ui.value.copy(isLoading = true, error = null)

            val user = repo.login(username, password)
            if (user == null) {
                _ui.value = _ui.value.copy(isLoading = false, error = "Login gagal.")
                return@launch
            }

            // ✅ simpan session -> otomatis bikin isLoggedIn true lewat collect
            session.saveSession(user.id, user.role)

            _ui.value = _ui.value.copy(
                isLoading = false,
                password = ""
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            session.clearSession()
            _ui.value = _ui.value.copy(
                username = "",
                password = "",
                isLoading = false,
                error = null,
                isLoggedIn = false,
                isCheckingSession = false
            )
        }
    }
}
