@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.cliente

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import org.greenhouse.app.viewmodel.ClienteViewModel

@Composable
fun ClienteEdicao(
    viewModel: ClienteViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    padding: PaddingValues = PaddingValues(),
    embedded: Boolean = false,
) {
    val clienteId = viewModel.id.value
    ClienteCadastro(
        viewModel = viewModel,
        onBack = onBack,
        onSuccess = onSuccess,
        title = if (clienteId.isEmpty()) "Cadastrar Cliente" else "Editar Cliente #$clienteId",
        padding = padding,
        embedded = embedded,
    )
}
