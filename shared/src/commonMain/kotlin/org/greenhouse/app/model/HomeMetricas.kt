package org.greenhouse.app.model

data class HomeMetricas(
    val quantidadePedidos: Int,
    val quantidadeProdutos: Int,
    val quantidadeEspecies: Int,
    val quantidadeClientes: Int,
    val quantidadeFuncionarios: Int?,
)
