package com.example.labx.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/**
 * Gestiona las SharedPreferences para la sesión de Admin y Usuario usando StateFlow para ser reactivo.
 *
 * Autor: Prof. Sting Adams Parra Silva
 * (Modificado para incluir sesión de Cliente y reactividad con Flows)
 */
class PreferenciasManager(context: Context) {

    private val sharedPreferences =
        context.getSharedPreferences("LabXPrefs", Context.MODE_PRIVATE)

    // --- Claves para SharedPreferences ---
    private companion object {
        const val KEY_ADMIN_USERNAME = "admin_username"
        const val KEY_USUARIO_EMAIL = "usuario_email"
    }

    // --- StateFlow para la sesión de ADMIN ---
    private val _adminUsername = MutableStateFlow(sharedPreferences.getString(KEY_ADMIN_USERNAME, null))
    val adminUsername: StateFlow<String?> = _adminUsername

    // --- StateFlow para la sesión de USUARIO ---
    private val _userEmail = MutableStateFlow(sharedPreferences.getString(KEY_USUARIO_EMAIL, null))
    val isUserLoggedIn: Flow<Boolean> = _userEmail.map { it != null }

    // --- Funciones para manipular la sesión de ADMIN ---

    fun guardarSesionAdmin(username: String) {
        sharedPreferences.edit {
            putString(KEY_ADMIN_USERNAME, username)
        }
        _adminUsername.value = username
    }

    fun limpiarSesionAdmin() { // Renamed from cerrarSesionAdmin to match NavGraph
        sharedPreferences.edit {
            remove(KEY_ADMIN_USERNAME)
        }
        _adminUsername.value = null
    }

    // --- Funciones para manipular la sesión de USUARIO ---

    fun guardarSesionUsuario(email: String) {
        sharedPreferences.edit {
            putString(KEY_USUARIO_EMAIL, email)
        }
        _userEmail.value = email
    }

    fun limpiarSesionUsuario() { // Renamed from cerrarSesionUsuario
        sharedPreferences.edit {
            remove(KEY_USUARIO_EMAIL)
        }
        _userEmail.value = null
    }
    
    // --- Getters for synchronous access if needed elsewhere, though flow is preferred ---
    fun obtenerEmailUsuario(): String? {
        return _userEmail.value
    }

    // --- Métodos de validación (pueden permanecer como están) ---

    fun validarCredencialesAdmin(user: String, pass: String): Boolean {
        // En una app real, esto no estaría hardcodeado.
        return user == "admin" && pass == "admin123"
    }

    fun validarCredencialesUsuario(email: String, pass: String): Boolean {
        // Simulación. En una app real, se usaría Room.
        return true // Simulación para que siempre funcione el login
    }
}