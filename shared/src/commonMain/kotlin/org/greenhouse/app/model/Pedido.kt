package org.greenhouse.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class ModalidadePedido {
    IMEDIATA,
    AGENDADA,
}

@Serializable
enum class StatusPedido {
    ABERTO,
    CONFIRMADO,
    PRONTO_RETIRADA,
    CONCLUIDO,
    CANCELADO,
}

@Serializable
data class PedidoItem(
    val id: Long = 0,
    val produtoId: Long = 0,
    val quantidade: Int = 0,
    val precoUnitario: Double = 0.0,
)

@Serializable
data class Pedido(
    val id: Long = 0,
    val clienteId: Long? = null,
    val funcionarioId: Long = 0,
    val descontoId: Long? = null,
    val formaPagamentoId: Long = 0,
    val modalidade: ModalidadePedido = ModalidadePedido.IMEDIATA,
    val status: StatusPedido = StatusPedido.ABERTO,
    val dataPedido: String = "",
    val dataRetiradaPrevista: String? = null,
    val dataRetirada: String? = null,
    val valorDesconto: Double = 0.0,
    val valorTotal: Double = 0.0,
    val observacao: String? = null,
    val embalagemPresente: Boolean = false,
    val numeroVolumes: Int = 1,
    val itens: List<PedidoItem> = emptyList(),
)

@Serializable
data class PedidoItemRequest(
    val produtoId: Long,
    val quantidade: Int,
)

@Serializable
data class PedidoRequest(
    val clienteId: Long?,
    val funcionarioId: Long,
    val descontoId: Long?,
    val formaPagamentoId: Long,
    val modalidade: ModalidadePedido,
    val dataRetiradaPrevista: String?,
    val observacao: String?,
    val embalagemPresente: Boolean,
    val numeroVolumes: Int,
    val itens: List<PedidoItemRequest>,
)

@Serializable
data class AtualizarStatusPedidoRequest(
    val status: StatusPedido,
)
