package br.edu.unasp.granaflow.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionManager(context: Context) : Session {
    private val prefs = context.getSharedPreferences("granaflow_session", Context.MODE_PRIVATE)

    private val _userId = MutableStateFlow(prefs.getLong(KEY_USER, -1L).takeIf { it > 0 })
    override val userId: StateFlow<Long?> = _userId

    private val _darkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK, false))
    override val darkTheme: StateFlow<Boolean> = _darkTheme

    override fun login(id: Long) {
        prefs.edit().putLong(KEY_USER, id).apply()
        _userId.value = id
    }

    override fun logout() {
        prefs.edit().remove(KEY_USER).apply()
        _userId.value = null
    }

    override fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK, enabled).apply()
        _darkTheme.value = enabled
    }

    private companion object {
        const val KEY_USER = "user_id"
        const val KEY_DARK = "dark_theme"
    }
}
