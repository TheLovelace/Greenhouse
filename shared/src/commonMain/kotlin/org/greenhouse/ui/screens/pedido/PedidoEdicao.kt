@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.pedido

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import org.greenhouse.app.viewmodel.PedidoViewModel

@Composable
fun PedidoEdicao(
    viewModel: PedidoViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    padding: PaddingValues = PaddingValues(),
    embedded: Boolean = false,
) {
    val pedidoId = viewModel.id.value
    PedidoCadastro(
        viewModel = viewModel,
        onBack = onBack,
        onSuccess = onSuccess,
        title = if (pedidoId.isEmpty()) "Cadastrar Pedido" else "Editar Pedido #$pedidoId",
        padding = padding,
        embedded = embedded,
    )
}
