package com.example.banklite.ui.theme.security

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

// Esta clase se encarga de validar el login y guardar la sesión de forma segura
class SessionManager(private val context: Context) {

    companion object {
        private const val TAG = "BankLiteLogin"
        private const val PREFS_NAME = "banklite_secure_prefs"
        private const val KEY_USER = "saved_user"
        private const val KEY_LOGGED_IN = "is_logged_in"
    }

    // Creamos la llave maestra usando Android Keystore (API 33 compatible)
    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    // Preferencias cifradas: así los datos de sesión no quedan en texto plano
    private val sharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // Valida usuario y contraseña (acepta caracteres especiales sin tronar la app)
    fun login(usuarioRaw: String, passwordRaw: String): LoginResult {
        val usuario = usuarioRaw.trim()
        val password = passwordRaw

        // Evitamos campos vacíos para no hacer comparaciones nulas o raras
        if (usuario.isEmpty() || password.isEmpty()) {
            Log.w(TAG, "Intento de login con campos vacios")
            return LoginResult(false, "Escribe tu usuario y contraseña.")
        }

        // Credenciales de prueba para la práctica (estilo ejemplo UTP)
        val esValido = usuario == "admin" && password == "B@nkLite#2026!"

        return if (esValido) {
            guardarSesionSegura(usuario)
            Log.d(TAG, "Acceso permitido para el usuario: $usuario")
            LoginResult(true, "Inicio de sesión exitoso en BankLite.")
        } else {
            Log.e(TAG, "Credenciales incorrectas para el usuario: $usuario")
            LoginResult(false, "Usuario o contraseña incorrectos.")
        }
    }

    private fun guardarSesionSegura(usuario: String) {
        // Guardamos solo lo necesario y de forma cifrada (nunca guardar la contraseña en claro)
        sharedPreferences.edit()
            .putString(KEY_USER, usuario)
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
    }

    fun obtenerUsuarioGuardado(): String {
        return sharedPreferences.getString(KEY_USER, "") ?: ""
    }

    fun cerrarSesion() {
        sharedPreferences.edit().clear().apply()
        Log.d(TAG, "Sesión cerrada y datos limpiados.")
    }
}

data class LoginResult(
    val success: Boolean,
    val message: String
)