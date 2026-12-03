@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.cliente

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
import greenhouse.shared.generated.resources.icon_cliente
import org.greenhouse.ui.screens.cliente.model.ClienteItem
import org.greenhouse.ui.screens.cliente.validation.formatarCpf
import org.greenhouse.ui.screens.cliente.validation.formatarTelefone
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.GreenSecondary
import org.greenhouse.ui.theme.RedPrimary
import org.greenhouse.ui.theme.TextPrimary
import org.greenhouse.ui.theme.TextSecondary
import org.greenhouse.ui.theme.White
import org.jetbrains.compose.resources.painterResource

@Composable
fun CardCliente(
    cliente: ClienteItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = AppTypography()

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
                            painter = painterResource(Res.drawable.icon_cliente),
                            contentDescription = "Cliente",
                            modifier = Modifier.padding(9.dp).size(26.dp),
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(50),
                    colors = CardDefaults.cardColors(containerColor = GreenSecondary),
                ) {
                    Text(
                        text = "#${cliente.id.toString().padStart(6, '0')}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = White,
                        style = typography.labelMedium,
                    )
                }
            }

            Text(
                text = cliente.nome,
                color = TextPrimary,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Telefone: ${formatarTelefone(cliente.telefone)}${if (cliente.whatsapp) "  •  WhatsApp" else ""}",
                color = TextPrimary,
                style = typography.bodyMedium,
            )
            cliente.cpf?.takeIf(String::isNotBlank)?.let {
                Text(text = "CPF: ${formatarCpf(it)}", color = TextPrimary, style = typography.bodyMedium)
            }
            cliente.email?.takeIf(String::isNotBlank)?.let {
                Text(text = "E-mail: $it", color = TextPrimary, style = typography.bodyMedium)
            }
            cliente.dataNascimento?.takeIf(String::isNotBlank)?.let {
                Text(
                    text = "Nascimento: ${it.toDisplayDate()}",
                    color = TextPrimary,
                    style = typography.bodyMedium,
                )
            }
            Text(
                text = if (cliente.ativo) "Ativo" else "Inativo",
                color = TextPrimary,
                style = typography.bodySmall,
            )

            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                    Text("Editar", modifier = Modifier.padding(start = 6.dp), color = GreenPrimary, style = typography.labelLarge)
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

private fun String.toDisplayDate(): String {
    val data = substringBefore('T')
    val partes = data.split('-')
    if (partes.size != 3) return data
    return "${partes[2]}/${partes[1]}/${partes[0]}"
}
