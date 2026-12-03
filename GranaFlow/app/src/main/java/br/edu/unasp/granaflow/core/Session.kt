package br.edu.unasp.granaflow.core

import kotlinx.coroutines.flow.StateFlow

interface Session {
    val userId: StateFlow<Long?>
    val darkTheme: StateFlow<Boolean>
    fun login(id: Long)
    fun logout()
    fun setDarkTheme(enabled: Boolean)
}
