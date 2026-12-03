@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.pedido

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_adicionar_light
import greenhouse.shared.generated.resources.icon_filtro
import greenhouse.shared.generated.resources.icon_pesquisa
import greenhouse.shared.generated.resources.icon_voltar
import org.greenhouse.ui.components.Footer
import org.greenhouse.ui.screens.pedido.model.PedidoItem
import org.greenhouse.ui.screens.pedido.model.StatusPedidoCadastro
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.Background
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.PinkSecondary
import org.greenhouse.ui.theme.TextPrimary
import org.greenhouse.ui.theme.TextSecondary
import org.jetbrains.compose.resources.painterResource

@Composable
fun PedidoLista(
    pedidos: List<PedidoItem>,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (PedidoItem) -> Unit,
    onDelete: (PedidoItem) -> Unit,
    onCancel: (PedidoItem) -> Unit,
    padding: PaddingValues = PaddingValues(),
    embedded: Boolean = false,
) {
    val typography = AppTypography()
    var busca by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf<StatusPedidoCadastro?>(null) }
    var filtroExpandido by remember { mutableStateOf(false) }
    var pedidoParaExcluir by remember { mutableStateOf<PedidoItem?>(null) }
    var pedidoParaCancelar by remember { mutableStateOf<PedidoItem?>(null) }

    val pedidosFiltrados =
        pedidos.filter { pedido ->
            val correspondeBusca = pedido.id.toString().contains(busca.trim(), ignoreCase = true)
            val correspondeFiltro = filtro == null || pedido.status == filtro
            correspondeBusca && correspondeFiltro
        }

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .padding(horizontal = 24.dp, vertical = 18.dp),
    ) {
        val compactLayout = maxWidth < 600.dp
        Column(modifier = Modifier.fillMaxSize()) {
            if (!embedded) {
                Box(modifier = Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
                    Text("Pedidos", color = TextPrimary, style = typography.titleMedium)
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).size(48.dp)) {
                        Image(
                            painter = painterResource(Res.drawable.icon_voltar),
                            contentDescription = "Voltar",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Buscar por ID", color = TextPrimary.copy(alpha = 0.65f)) },
                    leadingIcon = {
                        Image(
                            painter = painterResource(Res.drawable.icon_pesquisa),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors =
                        androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                            focusedBorderColor = PinkSecondary,
                            unfocusedBorderColor = GreenPrimary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = GreenPrimary,
                        ),
                )
                Box {
                    IconButton(
                        onClick = { filtroExpandido = true },
                        modifier =
                            Modifier
                                .size(52.dp)
                                .border(BorderStroke(1.dp, GreenPrimary), RoundedCornerShape(14.dp)),
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.icon_filtro),
                            contentDescription = "Filtrar pedidos",
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    DropdownMenu(expanded = filtroExpandido, onDismissRequest = { filtroExpandido = false }) {
                        DropdownMenuItem(
                            text = { Text("Todos", color = TextPrimary) },
                            onClick = {
                                filtro = null
                                filtroExpandido = false
                            },
                        )
                        StatusPedidoCadastro.entries.forEach { opcao ->
                            DropdownMenuItem(
                                text = { Text(opcao.label(), color = TextPrimary) },
                                onClick = {
                                    filtro = opcao
                                    filtroExpandido = false
                                },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            if (pedidosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopStart,
                ) {
                    Text(
                        text = if (pedidos.isEmpty()) "Nenhum pedido cadastrado." else "Nenhum pedido encontrado.",
                        color = TextPrimary,
                        style = typography.bodyLarge,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = if (embedded) 16.dp else 92.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(pedidosFiltrados, key = { it.id }) { pedido ->
                        CardPedido(
                            pedido = pedido,
                            onEdit = { onEdit(pedido) },
                            onDelete = { pedidoParaExcluir = pedido },
                            onCancel = { pedidoParaCancelar = pedido },
                        )
                    }
                }
            }
            if (!embedded) {
                Spacer(Modifier.height(12.dp))
                Footer()
            }
        }

        if (!embedded) {
            FloatingActionButton(
                onClick = onCreate,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 48.dp),
                shape = RoundedCornerShape(18.dp),
                containerColor = GreenPrimary,
                contentColor = androidx.compose.ui.graphics.Color.White,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (compactLayout) 0.dp else 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.icon_adicionar_light),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    if (!compactLayout) {
                        Text("Cadastrar pedido", color = TextSecondary, style = typography.labelLarge)
                    }
                }
            }
        }
    }

    pedidoParaExcluir?.let { pedido ->
        ModalConfirmacaoPedido(
            titulo = "Excluir pedido",
            mensagem = "Deseja realmente excluir o pedido #${pedido.id}?",
            textoConfirmacao = "Excluir",
            onDismiss = { pedidoParaExcluir = null },
            onConfirm = {
                onDelete(pedido)
                pedidoParaExcluir = null
            },
        )
    }

    pedidoParaCancelar?.let { pedido ->
        ModalConfirmacaoPedido(
            titulo = "Cancelar pedido",
            mensagem = "Deseja realmente cancelar o pedido #${pedido.id}? O status será alterado para Cancelado.",
            textoConfirmacao = "Cancelar pedido",
            onDismiss = { pedidoParaCancelar = null },
            onConfirm = {
                onCancel(pedido)
                pedidoParaCancelar = null
            },
        )
    }
}
