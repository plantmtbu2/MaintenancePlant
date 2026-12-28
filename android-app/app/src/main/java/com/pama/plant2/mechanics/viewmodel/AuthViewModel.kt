package com.pama.plant2.mechanics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pama.plant2.mechanics.data.local.prefs.SecureSessionManager
import com.pama.plant2.mechanics.data.repository.MaintenanceRepository
import com.pama.plant2.mechanics.domain.model.ActivityLogActionType
import com.pama.plant2.mechanics.domain.model.AuthUser
import com.pama.plant2.mechanics.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sessionManager: SecureSessionManager,
    private val repository: MaintenanceRepository
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = sessionManager.currentUser

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun clearError() {
        _authError.value = null
    }

    fun loginAsUser(nameInput: String) {
        val cleanName = nameInput.trim()
        if (cleanName.isEmpty()) {
            _authError.value = "Masukkan Nama Mekanik / Inspector terlebih dahulu."
            return
        }
        val user = AuthUser(
            role = UserRole.USER,
            username = cleanName.lowercase().replace(Regex("\\s+"), "_"),
            displayName = cleanName,
            loginTime = java.time.Instant.now().toString(),
            sessionId = "SES-${UUID.randomUUID().toString().take(8)}"
        )
        sessionManager.saveUser(user)
        _authError.value = null
        viewModelScope.launch {
            repository.appendActivityLog(
                user = user,
                actionType = ActivityLogActionType.LOGIN,
                module = "AUTH",
                description = "Login sebagai Mekanik/User: ${user.displayName}"
            )
        }
    }

    fun loginAsAdmin(password: String, displayNameInput: String = "Administrator Plant 2") {
        val expected = sessionManager.getAdminPassword()
        if (password.trim() != expected) {
            _authError.value = "Kata sandi Admin tidak sesuai."
            return
        }
        val cleanName = displayNameInput.trim().ifBlank { "Administrator Plant 2" }
        val user = AuthUser(
            role = UserRole.ADMIN,
            username = "admin",
            displayName = cleanName,
            loginTime = java.time.Instant.now().toString(),
            sessionId = "SES-${UUID.randomUUID().toString().take(8)}"
        )
        sessionManager.saveUser(user)
        _authError.value = null
        viewModelScope.launch {
            repository.appendActivityLog(
                user = user,
                actionType = ActivityLogActionType.LOGIN,
                module = "AUTH",
                description = "Login sebagai Admin: ${user.displayName}"
            )
        }
    }

    fun updateProfile(newDisplayName: String, switchToAdminPassword: String? = null): Boolean {
        val current = sessionManager.currentUser.value ?: return false
        val cleanName = newDisplayName.trim()
        if (cleanName.isEmpty()) {
            _authError.value = "Nama tampilan tidak boleh kosong."
            return false
        }
        val nextRole = if (!switchToAdminPassword.isNullOrBlank()) {
            if (switchToAdminPassword.trim() != sessionManager.getAdminPassword()) {
                _authError.value = "Password Admin salah."
                return false
            }
            UserRole.ADMIN
        } else {
            current.role
        }
        val updated = current.copy(
            role = nextRole,
            displayName = cleanName
        )
        sessionManager.saveUser(updated)
        _authError.value = null
        viewModelScope.launch {
            repository.appendActivityLog(
                user = updated,
                actionType = ActivityLogActionType.SWITCH_PROFILE,
                module = "AUTH",
                description = "Profil diperbarui menjadi ${updated.displayName} (${updated.role.label})"
            )
        }
        return true
    }

    fun switchToUserRole(newDisplayName: String) {
        val current = sessionManager.currentUser.value ?: return
        val updated = current.copy(
            role = UserRole.USER,
            displayName = newDisplayName.trim().ifBlank { current.displayName }
        )
        sessionManager.saveUser(updated)
        viewModelScope.launch {
            repository.appendActivityLog(
                user = updated,
                actionType = ActivityLogActionType.SWITCH_PROFILE,
                module = "AUTH",
                description = "Beralih peran ke Mekanik/User: ${updated.displayName}"
            )
        }
    }

    fun changeAdminPassword(oldPass: String, newPass: String): Result<Unit> {
        if (oldPass.trim() != sessionManager.getAdminPassword()) {
            return Result.failure(IllegalArgumentException("Password Admin lama salah."))
        }
        if (newPass.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Password baru minimal 4 karakter."))
        }
        sessionManager.setAdminPassword(newPass.trim())
        viewModelScope.launch {
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.SETTINGS,
                module = "AUTH",
                description = "Admin mengubah password login Admin"
            )
        }
        return Result.success(Unit)
    }

    fun resetAdminPasswordToDefault() {
        sessionManager.resetAdminPassword()
        viewModelScope.launch {
            repository.appendActivityLog(
                user = sessionManager.currentUser.value,
                actionType = ActivityLogActionType.SETTINGS,
                module = "AUTH",
                description = "Password Admin di-reset ke default"
            )
        }
    }

    fun logout() {
        val current = sessionManager.currentUser.value
        sessionManager.saveUser(null)
        viewModelScope.launch {
            repository.appendActivityLog(
                user = current,
                actionType = ActivityLogActionType.LOGOUT,
                module = "AUTH",
                description = "Logout dari sesi"
            )
        }
    }
}
