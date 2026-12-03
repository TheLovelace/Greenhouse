@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.alerta

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.greenhouse.ui.screens.alerta.model.AlertaItem
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.RedPrimary
import org.greenhouse.ui.theme.TextPrimary
import org.greenhouse.ui.theme.White

@Composable
fun ModalConfirmacaoAlerta(
    alerta: AlertaItem,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Excluir alerta",
                color = TextPrimary,
                style = AppTypography().titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Text(
                text = "Deseja realmente excluir o alerta \"${alerta.titulo}\"?",
                color = TextPrimary,
                style = AppTypography().bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary, contentColor = White),
            ) {
                Text("Excluir", style = AppTypography().bodyMedium)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar", color = GreenPrimary, style = AppTypography().bodyMedium)
            }
        },
        containerColor = Color(0xFFFFFAE0),
    )
}
