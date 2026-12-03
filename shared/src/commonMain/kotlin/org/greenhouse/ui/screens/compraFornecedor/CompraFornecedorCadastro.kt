@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.compraFornecedor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_adicionar
import greenhouse.shared.generated.resources.icon_excluir
import greenhouse.shared.generated.resources.icon_voltar
import org.greenhouse.app.viewmodel.CompraFornecedorViewModel
import org.greenhouse.ui.screens.compraFornecedor.model.StatusCompraCadastro
import org.greenhouse.ui.screens.compraFornecedor.validation.formatarDataCompra
import org.greenhouse.ui.screens.compraFornecedor.validation.formatarDigitosCompra
import org.greenhouse.ui.screens.compraFornecedor.validation.formatarValorCompra
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.Background
import org.greenhouse.ui.theme.Gray
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.GreenSecondary
import org.greenhouse.ui.theme.RedPrimary
import org.greenhouse.ui.theme.Surface
import org.greenhouse.ui.theme.TextPrimary
import org.greenhouse.ui.theme.White
import org.jetbrains.compose.resources.painterResource

@Composable
fun CompraFornecedorCadastro(
    viewModel: CompraFornecedorViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit,
    embedded: Boolean = false,
) {
    val typography = AppTypography()
    val errors = viewModel.erros.value
    val recordId = viewModel.id.value.toLongOrNull()
    val isSaving = viewModel.isSalvando
    val errorMessage = viewModel.mensagemErro

    fun updateForm(update: () -> Unit) {
        if (isSaving) return
        update()
        viewModel.formularioAlterado()
    }

    fun cancelarOuLimpar() {
        if (isSaving) return
        if (recordId != null) {
            onBack()
        } else {
            viewModel.limparCampos()
            viewModel.limparErro()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        if (!embedded) {
            Box(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Compras",
                    color = TextPrimary,
                    style = typography.titleMedium,
                )
                IconButton(
                    onClick = onBack,
                    enabled = !isSaving,
                    modifier = Modifier.align(Alignment.CenterStart).size(48.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.icon_voltar),
                        contentDescription = "Voltar",
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp),
        ) {
            Text(
                text = if (recordId == null) "Cadastrar Compra de Fornecedor" else "Editar compra #$recordId",
                color = TextPrimary,
                style = typography.headlineLarge,
            )

            Spacer(Modifier.height(24.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 600.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CompraTextField(
                            label = "ID do funcionário",
                            required = true,
                            value = viewModel.funcionarioId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.funcionarioId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID do funcionário",
                            error = errors["funcionarioId"],
                            keyboardType = KeyboardType.Number,
                        )
                        CompraTextField(
                            label = "ID do fornecedor",
                            required = true,
                            value = viewModel.fornecedorId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.fornecedorId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID do fornecedor",
                            error = errors["fornecedorId"],
                            keyboardType = KeyboardType.Number,
                        )
                        CompraTextField(
                            label = "ID da forma de pagamento",
                            required = true,
                            value = viewModel.formaPagamentoId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.formaPagamentoId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID da forma de pagamento",
                            error = errors["formaPagamentoId"],
                            keyboardType = KeyboardType.Number,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CompraTextField(
                            label = "ID do funcionário",
                            required = true,
                            value = viewModel.funcionarioId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.funcionarioId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID do funcionário",
                            error = errors["funcionarioId"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                        CompraTextField(
                            label = "ID do fornecedor",
                            required = true,
                            value = viewModel.fornecedorId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.fornecedorId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID do fornecedor",
                            error = errors["fornecedorId"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                        CompraTextField(
                            label = "ID da forma de pagamento",
                            required = true,
                            value = viewModel.formaPagamentoId.value,
                            onValueChange = { value ->
                                updateForm { viewModel.formaPagamentoId.value = formatarDigitosCompra(value) }
                            },
                            placeholder = "Informe o ID da forma de pagamento",
                            error = errors["formaPagamentoId"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 600.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CompraTextField(
                            label = "Data da compra",
                            value = viewModel.dataCompra.value,
                            onValueChange = { value ->
                                updateForm { viewModel.dataCompra.value = formatarDataCompra(value) }
                            },
                            placeholder = "DD/MM/AAAA",
                            error = errors["dataCompra"],
                            keyboardType = KeyboardType.Number,
                        )
                        CompraTextField(
                            label = "Data prevista de entrega",
                            value = viewModel.dataEntregaPrevista.value,
                            onValueChange = { value ->
                                updateForm { viewModel.dataEntregaPrevista.value = formatarDataCompra(value) }
                            },
                            placeholder = "DD/MM/AAAA",
                            error = errors["dataEntregaPrevista"],
                            keyboardType = KeyboardType.Number,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CompraTextField(
                            label = "Data da compra",
                            value = viewModel.dataCompra.value,
                            onValueChange = { value ->
                                updateForm { viewModel.dataCompra.value = formatarDataCompra(value) }
                            },
                            placeholder = "DD/MM/AAAA",
                            error = errors["dataCompra"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                        CompraTextField(
                            label = "Data prevista de entrega",
                            value = viewModel.dataEntregaPrevista.value,
                            onValueChange = { value ->
                                updateForm { viewModel.dataEntregaPrevista.value = formatarDataCompra(value) }
                            },
                            placeholder = "DD/MM/AAAA",
                            error = errors["dataEntregaPrevista"],
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("Status: ${viewModel.status.value.label()}", color = TextPrimary, style = typography.bodyMedium)

            Spacer(Modifier.height(16.dp))

            RequiredLabel("Itens", required = true, typography = typography)
            FieldError(errors["itens"])
            Spacer(Modifier.height(6.dp))

            viewModel.itens.value.forEachIndexed { index, item ->
                if (index > 0) Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    CompraTextField(
                        label = "ID do produto",
                        value = item.produtoId,
                        onValueChange = { value ->
                            viewModel.atualizarItem(index, item.copy(produtoId = formatarDigitosCompra(value)))
                        },
                        placeholder = "Informe o ID do produto",
                        error = errors["itens[$index].produtoId"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    CompraTextField(
                        label = "Quantidade",
                        value = item.quantidade,
                        onValueChange = { value ->
                            viewModel.atualizarItem(index, item.copy(quantidade = formatarDigitosCompra(value)))
                        },
                        placeholder = "Ex.: 1",
                        error = errors["itens[$index].quantidade"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    CompraTextField(
                        label = "Valor unitário",
                        value = item.valorUnitario,
                        onValueChange = { value ->
                            viewModel.atualizarItem(index, item.copy(valorUnitario = formatarValorCompra(value)))
                        },
                        placeholder = "Ex.: 10,00",
                        error = errors["itens[$index].valorUnitario"],
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f),
                    )
                    if (viewModel.itens.value.size > 1) {
                        IconButton(
                            onClick = {
                                viewModel.removerItem(index)
                            },
                            modifier = Modifier.padding(top = 30.dp).size(48.dp),
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.icon_excluir),
                                contentDescription = "Remover item",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    viewModel.adicionarItem()
                },
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, GreenPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            ) {
                Image(
                    painter = painterResource(Res.drawable.icon_adicionar),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Adicionar item", style = typography.bodyMedium)
            }

            Spacer(Modifier.height(16.dp))

            CompraTextField(
                label = "Valor do frete",
                value = viewModel.valorFrete.value,
                onValueChange = { value ->
                    updateForm { viewModel.valorFrete.value = formatarValorCompra(value) }
                },
                placeholder = "Ex.: 15,00",
                error = errors["valorFrete"],
                keyboardType = KeyboardType.Decimal,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = viewModel.freteIncluso.value,
                    onCheckedChange = { updateForm { viewModel.freteIncluso.value = it } },
                    colors = CheckboxDefaults.colors(checkedColor = GreenPrimary, uncheckedColor = GreenPrimary),
                )
                Text(
                    "Frete incluso no valor dos itens",
                    color = TextPrimary,
                    style = typography.bodyMedium,
                )
            }

            val valorTotal = viewModel.valorTotal()
            if (valorTotal != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Valor total calculado: R$ ${valorTotal.replace('.', ',')}",
                    color = TextPrimary,
                    style = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Spacer(Modifier.height(16.dp))

            CompraTextField(
                label = "Observação",
                value = viewModel.observacao.value,
                onValueChange = { updateForm { viewModel.observacao.value = it } },
                placeholder = "Digite uma observação (opcional)",
                error = errors["observacao"],
                keyboardType = KeyboardType.Text,
                minLines = 3,
            )

            Spacer(Modifier.height(24.dp))

            errorMessage?.let {
                Text(it, color = RedPrimary, style = typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 340.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CompraSaveButton(
                            modifier = Modifier.fillMaxWidth(),
                            typography = typography,
                            isSaving = isSaving,
                            onClick = onSave,
                        )
                        CompraClearButton(
                            modifier = Modifier.fillMaxWidth(),
                            typography = typography,
                            isSaving = isSaving,
                            text = if (recordId == null) "Limpar campos" else "Cancelar",
                            onClick = ::cancelarOuLimpar,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CompraSaveButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            isSaving = isSaving,
                            onClick = onSave,
                        )
                        CompraClearButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            isSaving = isSaving,
                            text = if (recordId == null) "Limpar campos" else "Cancelar",
                            onClick = ::cancelarOuLimpar,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompraTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    minLines: Int = 1,
) {
    val typography = AppTypography()
    Column(modifier = modifier) {
        RequiredLabel(label, required, typography)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(text = placeholder, color = Gray, style = typography.bodyMedium)
            },
            isError = error != null,
            shape = RoundedCornerShape(12.dp),
            minLines = minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors =
                androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
                    focusedBorderColor = GreenSecondary,
                    unfocusedBorderColor = GreenPrimary,
                    errorBorderColor = RedPrimary,
                    cursorColor = GreenPrimary,
                ),
            textStyle = typography.bodyMedium,
            singleLine = minLines == 1,
        )
        FieldError(error)
    }
}

@Composable
private fun FieldError(error: String?) {
    if (error != null) {
        Text(
            text = error,
            color = RedPrimary,
            style = AppTypography().bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun RequiredLabel(
    label: String,
    required: Boolean,
    typography: androidx.compose.material3.Typography,
) {
    Row {
        Text(text = label, color = TextPrimary, style = typography.bodyMedium)
        if (required) {
            Text(
                text = " *",
                color = RedPrimary,
                style = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun CompraSaveButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    isSaving: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isSaving,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = White),
    ) {
        Text(if (isSaving) "Gravando..." else "Gravar", style = typography.bodyMedium)
    }
}

@Composable
private fun CompraClearButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    isSaving: Boolean,
    text: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !isSaving,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GreenPrimary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
    ) {
        Text(text, style = typography.bodyMedium)
    }
}

internal fun StatusCompraCadastro.label(): String =
    when (this) {
        StatusCompraCadastro.PEDIDA -> "Pedida"
        StatusCompraCadastro.RECEBIDA -> "Recebida"
        StatusCompraCadastro.CANCELADA -> "Cancelada"
    }
