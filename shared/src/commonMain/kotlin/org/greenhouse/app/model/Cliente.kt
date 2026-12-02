package org.greenhouse.app.model

import kotlinx.serialization.Serializable

@Serializable
data class Cliente(
    val id: Long = 0,
    val nome: String = "",
    val telefone: String = "",
    val whatsapp: Boolean = false,
    val cpf: String? = null,
    val email: String? = null,
    val dataNascimento: String? = null,
    val ativo: Boolean = true,
)

@Serializable
data class ClienteRequest(
    val nome: String,
    val telefone: String,
    val whatsapp: Boolean,
    val cpf: String?,
    val email: String?,
    val dataNascimento: String?,
    val ativo: Boolean,
)
