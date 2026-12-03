package br.edu.unasp.granaflow.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SelicDto(
    val data: String,
    val valor: String
)
