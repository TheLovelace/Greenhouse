package org.greenhouse.ui.screens.pedido.model

enum class ModalidadePedidoCadastro {
    IMEDIATA,
    AGENDADA,
}

enum class StatusPedidoCadastro {
    ABERTO,
    CONFIRMADO,
    PRONTO_RETIRADA,
    CONCLUIDO,
    CANCELADO,
}

data class OpcaoSelecao(
    val id: Long,
    val rotulo: String,
)

data class PedidoItem(
    val id: Long,
    val clienteId: Long?,
    val funcionarioId: Long,
    val descontoId: Long?,
    val formaPagamentoId: Long,
    val modalidade: ModalidadePedidoCadastro,
    val status: StatusPedidoCadastro,
    val dataPedido: String,
    val dataRetiradaPrevista: String?,
    val valorTotal: String,
    val observacao: String?,
    val embalagemPresente: Boolean,
    val numeroVolumes: Int,
    val itens: List<PedidoItemForm>,
)

data class PedidoItemCadastroData(
    val produtoId: Long,
    val quantidade: Int,
)

data class PedidoCadastroData(
    val clienteId: Long?,
    val funcionarioId: Long,
    val descontoId: Long?,
    val formaPagamentoId: Long,
    val modalidade: ModalidadePedidoCadastro,
    val dataRetiradaPrevista: String?,
    val observacao: String?,
    val embalagemPresente: Boolean,
    val numeroVolumes: Int,
    val itens: List<PedidoItemCadastroData>,
)

data class PedidoItemForm(
    val produtoId: String = "",
    val quantidade: String = "",
)

data class PedidoCadastroForm(
    val clienteId: String = "",
    val funcionarioId: String = "",
    val descontoId: String = "",
    val formaPagamentoId: String = "",
    val modalidade: ModalidadePedidoCadastro = ModalidadePedidoCadastro.IMEDIATA,
    val dataRetiradaPrevista: String = "",
    val observacao: String = "",
    val embalagemPresente: Boolean = false,
    val numeroVolumes: String = "1",
    val itens: List<PedidoItemForm> = listOf(PedidoItemForm()),
)
