@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.pedido

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_pedido
import org.greenhouse.ui.screens.pedido.model.ModalidadePedidoCadastro
import org.greenhouse.ui.screens.pedido.model.PedidoItem
import org.greenhouse.ui.screens.pedido.model.StatusPedidoCadastro
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.Gray
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.GreenSecondary
import org.greenhouse.ui.theme.RedPrimary
import org.greenhouse.ui.theme.TextPrimary
import org.greenhouse.ui.theme.TextSecondary
import org.greenhouse.ui.theme.White
import org.jetbrains.compose.resources.painterResource

@Composable
fun CardPedido(
    pedido: PedidoItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = AppTypography()
    val cancelavel =
        pedido.status == StatusPedidoCadastro.ABERTO ||
            pedido.status == StatusPedidoCadastro.CONFIRMADO ||
            pedido.status == StatusPedidoCadastro.PRONTO_RETIRADA

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GreenPrimary),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Card(
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GreenPrimary),
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.icon_pedido),
                            contentDescription = "Pedido",
                            modifier = Modifier.padding(9.dp).size(26.dp),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(
                        shape = RoundedCornerShape(50),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    if (pedido.status == StatusPedidoCadastro.CANCELADO) Gray else GreenSecondary,
                            ),
                    ) {
                        Text(
                            text = pedido.status.label(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = White,
                            style = typography.labelMedium,
                        )
                    }
                    Card(
                        shape = RoundedCornerShape(50),
                        colors = CardDefaults.cardColors(containerColor = GreenSecondary),
                    ) {
                        Text(
                            text = "#${pedido.id.toString().padStart(6, '0')}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = White,
                            style = typography.labelMedium,
                        )
                    }
                }
            }

            Text(
                text = "${pedido.modalidade.label()}  •  ${pedido.itens.size} item(ns)",
                color = TextPrimary,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Total: R$ ${pedido.valorTotal}  •  ${pedido.numeroVolumes} volume(ns)",
                color = TextPrimary,
                style = typography.bodyMedium,
            )
            Text(
                text =
                    "Pedido em ${pedido.dataPedido.toDisplayDate()}" +
                        (
                            pedido.dataRetiradaPrevista?.let { "  •  Retirada prevista: ${it.toDisplayDate()}" }
                                ?: ""
                        ) +
                        if (pedido.embalagemPresente) "  •  Embalagem de presente" else "",
                color = TextPrimary,
                style = typography.bodyMedium,
            )
            pedido.observacao?.takeIf(String::isNotBlank)?.let {
                Text(text = "Obs.: $it", color = TextPrimary, style = typography.bodySmall)
            }

            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (cancelavel) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, RedPrimary),
                    ) {
                        Text("Cancelar", color = RedPrimary, style = typography.labelLarge)
                    }
                }
                if (pedido.status == StatusPedidoCadastro.ABERTO) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GreenPrimary),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = GreenPrimary,
                        )
                        Text(
                            "Editar",
                            modifier = Modifier.padding(start = 6.dp),
                            color = GreenPrimary,
                            style = typography.labelLarge,
                        )
                    }
                }
                Button(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary, contentColor = White),
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("Excluir", modifier = Modifier.padding(start = 6.dp), color = TextSecondary, style = typography.labelLarge)
                }
            }
        }
    }
}

fun StatusPedidoCadastro.label(): String =
    when (this) {
        StatusPedidoCadastro.ABERTO -> "Aberto"
        StatusPedidoCadastro.CONFIRMADO -> "Confirmado"
        StatusPedidoCadastro.PRONTO_RETIRADA -> "Pronto p/ retirada"
        StatusPedidoCadastro.CONCLUIDO -> "Concluído"
        StatusPedidoCadastro.CANCELADO -> "Cancelado"
    }

private fun ModalidadePedidoCadastro.label(): String =
    when (this) {
        ModalidadePedidoCadastro.IMEDIATA -> "Imediata"
        ModalidadePedidoCadastro.AGENDADA -> "Agendada"
    }

private fun String?.toDisplayDate(): String {
    if (this == null) return "sem data"
    val data = substringBefore('T')
    val partes = data.split('-')
    if (partes.size != 3) return data
    return "${partes[2]}/${partes[1]}/${partes[0]}"
}
