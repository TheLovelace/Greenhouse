@file:Suppress("ktlint:standard:class-naming")

package org.greenhouse.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface ModulosRotas : NavKey {
    @Serializable
    object categorias : ModulosRotas

    @Serializable
    object produtos : ModulosRotas

    @Serializable
    object descontos : ModulosRotas

    @Serializable
    object estoque : ModulosRotas

    @Serializable
    object funcionarios : ModulosRotas

    @Serializable
    object fornecedores : ModulosRotas

    @Serializable
    object formasPagamento : ModulosRotas

    @Serializable
    object compras : ModulosRotas

    @Serializable
    object clientes : ModulosRotas

    @Serializable
    object pedidos : ModulosRotas

    @Serializable
    object especies : ModulosRotas

    @Serializable
    object alertas : ModulosRotas
}

sealed interface CategoriaRotas : NavKey {
    @Serializable
    object formulario : CategoriaRotas

    @Serializable
    object listagem : CategoriaRotas
}

sealed interface ProdutoRotas : NavKey {
    @Serializable
    object formulario : ProdutoRotas

    @Serializable
    object listagem : ProdutoRotas
}

sealed interface DescontoRotas : NavKey {
    @Serializable
    data class formulario(
        val descontoId: Long?,
    ) : DescontoRotas

    @Serializable
    object listagem : DescontoRotas
}

sealed interface EstoqueRotas : NavKey {
    @Serializable
    data class formulario(
        val produtoId: Long?,
    ) : EstoqueRotas

    @Serializable
    object listagem : EstoqueRotas
}

sealed interface ClienteRotas : NavKey {
    @Serializable
    data class formulario(
        val clienteId: Long?,
    ) : ClienteRotas

    @Serializable
    object listagem : ClienteRotas
}

sealed interface FornecedorRotas : NavKey {
    @Serializable
    data class formulario(
        val fornecedorId: Long?,
    ) : FornecedorRotas

    @Serializable
    object listagem : FornecedorRotas
}

sealed interface CompraFornecedorRotas : NavKey {
    @Serializable
    object listagem : CompraFornecedorRotas

    @Serializable
    data class formulario(
        val compraId: Long?,
    ) : CompraFornecedorRotas

    @Serializable
    data class detalhes(
        val compraId: Long,
    ) : CompraFornecedorRotas
}

sealed interface PedidoRotas : NavKey {
    @Serializable
    data class formulario(
        val pedidoId: Long?,
    ) : PedidoRotas

    @Serializable
    object listagem : PedidoRotas
}

sealed interface FuncionarioRotas : NavKey {
    @Serializable
    data class formulario(
        val funcionarioId: Long?,
    ) : FuncionarioRotas

    @Serializable
    object listagem : FuncionarioRotas
}

sealed interface FormaPagamentoRotas : NavKey {
    @Serializable
    data class formulario(
        val formaPagamentoId: Long?,
    ) : FormaPagamentoRotas

    @Serializable
    object listagem : FormaPagamentoRotas
}

sealed interface EspecieRotas : NavKey {
    @Serializable
    data class formulario(
        val especieId: Long?,
    ) : EspecieRotas

    @Serializable
    object listagem : EspecieRotas
}

sealed interface AlertaRotas : NavKey {
    @Serializable
    data class formulario(
        val alertaId: Long?,
    ) : AlertaRotas

    @Serializable
    object listagem : AlertaRotas
}
