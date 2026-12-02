@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.pedido

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_adicionar
import greenhouse.shared.generated.resources.icon_excluir
import greenhouse.shared.generated.resources.icon_voltar
import org.greenhouse.app.viewmodel.PedidoViewModel
import org.greenhouse.ui.screens.pedido.model.ModalidadePedidoCadastro
import org.greenhouse.ui.screens.pedido.model.OpcaoSelecao
import org.greenhouse.ui.screens.pedido.model.PedidoCadastroForm
import org.greenhouse.ui.screens.pedido.model.PedidoItemForm
import org.greenhouse.ui.components.MascaraVisualTransformation
import org.greenhouse.ui.screens.pedido.validation.formatarDataBrasileira
import org.greenhouse.ui.screens.pedido.validation.formatarDigitos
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
fun PedidoCadastro(
    viewModel: PedidoViewModel,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    title: String = "Cadastrar Pedido",
    padding: PaddingValues = PaddingValues(),
    embedded: Boolean = false,
) {
    val typography = AppTypography()
    val form = viewModel.formulario()
    val errors = viewModel.erros.value
    val clientes by viewModel.clientes.collectAsState()
    val funcionarios by viewModel.funcionarios.collectAsState()
    val descontos by viewModel.descontos.collectAsState()
    val formasPagamento by viewModel.formasPagamento.collectAsState()
    val produtos by viewModel.produtos.collectAsState()

    fun updateForm(updatedForm: PedidoCadastroForm) {
        viewModel.atualizarFormulario(updatedForm)
    }

    fun updateItem(
        index: Int,
        itemAtualizado: PedidoItemForm,
    ) {
        val novosItens = form.itens.toMutableList()
        novosItens[index] = itemAtualizado
        updateForm(form.copy(itens = novosItens))
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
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
                    text = "Pedidos",
                    color = TextPrimary,
                    style = typography.titleMedium,
                )
                IconButton(
                    onClick = onBack,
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
                text = title,
                color = TextPrimary,
                style = typography.headlineLarge,
            )

            Spacer(Modifier.height(24.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 600.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SelecaoField(
                            label = "Funcionário",
                            required = true,
                            opcoes = funcionarios,
                            selecionadoId = form.funcionarioId,
                            onSelecionar = { updateForm(form.copy(funcionarioId = it)) },
                            placeholder = "Selecione o funcionário",
                            error = errors["funcionarioId"],
                        )
                        SelecaoField(
                            label = "Forma de pagamento",
                            required = true,
                            opcoes = formasPagamento,
                            selecionadoId = form.formaPagamentoId,
                            onSelecionar = { updateForm(form.copy(formaPagamentoId = it)) },
                            placeholder = "Selecione a forma de pagamento",
                            error = errors["formaPagamentoId"],
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SelecaoField(
                            label = "Funcionário",
                            required = true,
                            opcoes = funcionarios,
                            selecionadoId = form.funcionarioId,
                            onSelecionar = { updateForm(form.copy(funcionarioId = it)) },
                            placeholder = "Selecione o funcionário",
                            error = errors["funcionarioId"],
                            modifier = Modifier.weight(1f),
                        )
                        SelecaoField(
                            label = "Forma de pagamento",
                            required = true,
                            opcoes = formasPagamento,
                            selecionadoId = form.formaPagamentoId,
                            onSelecionar = { updateForm(form.copy(formaPagamentoId = it)) },
                            placeholder = "Selecione a forma de pagamento",
                            error = errors["formaPagamentoId"],
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 600.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SelecaoField(
                            label = "Cliente",
                            opcoes = clientes,
                            selecionadoId = form.clienteId,
                            onSelecionar = { updateForm(form.copy(clienteId = it)) },
                            placeholder = "Cliente (opcional)",
                            error = errors["clienteId"],
                            opcional = true,
                        )
                        SelecaoField(
                            label = "Desconto",
                            opcoes = descontos,
                            selecionadoId = form.descontoId,
                            onSelecionar = { updateForm(form.copy(descontoId = it)) },
                            placeholder = "Desconto (opcional)",
                            error = errors["descontoId"],
                            opcional = true,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SelecaoField(
                            label = "Cliente",
                            opcoes = clientes,
                            selecionadoId = form.clienteId,
                            onSelecionar = { updateForm(form.copy(clienteId = it)) },
                            placeholder = "Cliente (opcional)",
                            error = errors["clienteId"],
                            opcional = true,
                            modifier = Modifier.weight(1f),
                        )
                        SelecaoField(
                            label = "Desconto",
                            opcoes = descontos,
                            selecionadoId = form.descontoId,
                            onSelecionar = { updateForm(form.copy(descontoId = it)) },
                            placeholder = "Desconto (opcional)",
                            error = errors["descontoId"],
                            opcional = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            ModalidadeField(
                modalidade = form.modalidade,
                onModalidadeChange = { updateForm(form.copy(modalidade = it)) },
                typography = typography,
                enabled = viewModel.id.value.isEmpty(),
            )

            Spacer(Modifier.height(16.dp))

            DateInputField(
                label = "Data de retirada prevista",
                value = form.dataRetiradaPrevista,
                error = errors["dataRetiradaPrevista"],
                onValueChange = { value ->
                    updateForm(form.copy(dataRetiradaPrevista = value.filter(Char::isDigit).take(8)))
                },
            )

            Spacer(Modifier.height(16.dp))

            RequiredLabel("Itens", required = true, typography = typography)
            FieldError(errors["itens"])
            Spacer(Modifier.height(6.dp))

            form.itens.forEachIndexed { index, item ->
                if (index > 0) Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                        SelecaoField(
                            label = "Produto",
                            opcoes = produtos,
                            selecionadoId = item.produtoId,
                            onSelecionar = { updateItem(index, item.copy(produtoId = it)) },
                            placeholder = "Selecione o produto",
                            error = errors["itens[$index].produtoId"],
                            modifier = Modifier.weight(1f),
                        )
                    PedidoTextField(
                        label = "Quantidade",
                        value = item.quantidade,
                        onValueChange = { value ->
                            updateItem(index, item.copy(quantidade = formatarDigitos(value)))
                        },
                        placeholder = "Ex.: 1",
                        error = errors["itens[$index].quantidade"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    if (form.itens.size > 1) {
                        IconButton(
                            onClick = {
                                updateForm(form.copy(itens = form.itens.filterIndexed { i, _ -> i != index }))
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
                    updateForm(form.copy(itens = form.itens + PedidoItemForm()))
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

            PedidoTextField(
                label = "Número de volumes",
                value = form.numeroVolumes,
                onValueChange = { value ->
                    updateForm(form.copy(numeroVolumes = formatarDigitos(value)))
                },
                placeholder = "Informe o número de volumes",
                error = errors["numeroVolumes"],
                keyboardType = KeyboardType.Number,
            )

            Spacer(Modifier.height(16.dp))

            PedidoTextField(
                label = "Observação",
                value = form.observacao,
                onValueChange = { updateForm(form.copy(observacao = it)) },
                placeholder = "Digite uma observação (opcional)",
                error = errors["observacao"],
                keyboardType = KeyboardType.Text,
                minLines = 3,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = form.embalagemPresente,
                    onCheckedChange = { updateForm(form.copy(embalagemPresente = it)) },
                    colors = CheckboxDefaults.colors(checkedColor = GreenPrimary, uncheckedColor = GreenPrimary),
                )
                Text("Embalagem de presente", color = TextPrimary, style = typography.bodyMedium)
            }

            Spacer(Modifier.height(24.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 320.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SaveButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            onClick = { viewModel.gravar(onSuccess) },
                        )
                        ClearButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            onClick = viewModel::limparCampos,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SaveButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            onClick = { viewModel.gravar(onSuccess) },
                        )
                        ClearButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            onClick = viewModel::limparCampos,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PedidoTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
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
            visualTransformation = visualTransformation,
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
private fun DateInputField(
    label: String,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    PedidoTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        placeholder = "DD/MM/AAAA",
        error = error,
        keyboardType = KeyboardType.Number,
        modifier = modifier,
        visualTransformation = MascaraVisualTransformation(::formatarDataBrasileira),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelecaoField(
    label: String,
    opcoes: List<OpcaoSelecao>,
    selecionadoId: String,
    onSelecionar: (String) -> Unit,
    placeholder: String,
    error: String?,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    opcional: Boolean = false,
) {
    val typography = AppTypography()
    var expanded by remember { mutableStateOf(false) }
    val selecionado = opcoes.firstOrNull { it.id.toString() == selecionadoId }

    Column(modifier = modifier) {
        RequiredLabel(label, required = required, typography = typography)
        Spacer(Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selecionado?.rotulo ?: "",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                placeholder = {
                    Text(text = placeholder, color = Gray, style = typography.bodyMedium)
                },
                isError = error != null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(12.dp),
                colors =
                    androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Surface,
                        unfocusedContainerColor = Surface,
                        focusedBorderColor = GreenSecondary,
                        unfocusedBorderColor = GreenPrimary,
                        errorBorderColor = RedPrimary,
                    ),
                textStyle = typography.bodyMedium,
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                if (opcional) {
                    DropdownMenuItem(
                        text = { Text("Nenhum", color = TextPrimary, style = typography.bodyMedium) },
                        onClick = {
                            onSelecionar("")
                            expanded = false
                        },
                    )
                }
                opcoes.forEach { opcao ->
                    DropdownMenuItem(
                        text = { Text(opcao.rotulo, color = TextPrimary, style = typography.bodyMedium) },
                        onClick = {
                            onSelecionar(opcao.id.toString())
                            expanded = false
                        },
                    )
                }
            }
        }
        FieldError(error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModalidadeField(
    modalidade: ModalidadePedidoCadastro,
    onModalidadeChange: (ModalidadePedidoCadastro) -> Unit,
    typography: androidx.compose.material3.Typography,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        RequiredLabel("Modalidade", required = true, typography = typography)
        Spacer(Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded },
        ) {
            OutlinedTextField(
                value = modalidade.label(),
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(12.dp),
                colors =
                    androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Surface,
                        unfocusedContainerColor = Surface,
                        focusedBorderColor = GreenSecondary,
                        unfocusedBorderColor = GreenPrimary,
                    ),
                textStyle = typography.bodyMedium,
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                ModalidadePedidoCadastro.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label(), color = TextPrimary, style = typography.bodyMedium) },
                        onClick = {
                            onModalidadeChange(option)
                            expanded = false
                        },
                    )
                }
            }
        }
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
private fun SaveButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = White),
    ) {
        Text("Gravar", style = typography.bodyMedium)
    }
}

@Composable
private fun ClearButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GreenPrimary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
    ) {
        Text("Limpar campos", style = typography.bodyMedium)
    }
}

private fun ModalidadePedidoCadastro.label(): String =
    when (this) {
        ModalidadePedidoCadastro.IMEDIATA -> "Imediata"
        ModalidadePedidoCadastro.AGENDADA -> "Agendada"
    }
