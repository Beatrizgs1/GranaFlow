package br.edu.unasp.granaflow.core

object Validators {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isEmail(value: String): Boolean = emailRegex.matches(value.trim())

    fun isPassword(value: String): Boolean = value.length >= 6
}
