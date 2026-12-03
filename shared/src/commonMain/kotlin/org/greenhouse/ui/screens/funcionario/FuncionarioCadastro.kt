@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.funcionario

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
import greenhouse.shared.generated.resources.icon_voltar
import org.greenhouse.app.viewmodel.FuncionarioViewModel
import org.greenhouse.ui.screens.funcionario.model.FuncionarioCadastroData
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
fun FuncionarioCadastro(
    viewModel: FuncionarioViewModel,
    onBack: () -> Unit,
    onSave: (FuncionarioCadastroData) -> Unit,
    embedded: Boolean = false,
) {
    val typography = AppTypography()
    val errors = viewModel.erros.value
    val recordId = viewModel.funcionarioEmEdicao.value?.id
    val isSaving = viewModel.isSalvando.value
    val errorMessage = viewModel.mensagemErro.value

    fun updateForm(update: () -> Unit) {
        if (isSaving) return
        update()
        viewModel.formularioAlterado()
    }

    fun cancelOrClear() {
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
                    text = "Funcionários",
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
                text = if (recordId == null) "Cadastrar Funcionário" else "Editar Funcionário #$recordId",
                color = TextPrimary,
                style = typography.headlineLarge,
            )

            Spacer(Modifier.height(24.dp))

            errorMessage?.let {
                Text(text = it, color = RedPrimary, style = typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
            }

            FuncionarioTextField(
                label = "Nome",
                value = viewModel.nome.value,
                onValueChange = { value -> updateForm { viewModel.nome.value = value } },
                placeholder = "Digite o nome do funcionário",
                error = errors["nome"],
                required = true,
                enabled = !isSaving,
            )

            Spacer(Modifier.height(16.dp))

            FuncionarioTextField(
                label = "CPF",
                value = viewModel.cpf.value,
                onValueChange = { value ->
                    updateForm { viewModel.cpf.value = value.filter(Char::isDigit).take(11) }
                },
                placeholder = "Informe os 11 dígitos do CPF",
                error = errors["cpf"],
                keyboardType = KeyboardType.Number,
                required = true,
                enabled = !isSaving,
            )

            Spacer(Modifier.height(16.dp))

            FuncionarioTextField(
                label = "E-mail",
                value = viewModel.email.value,
                onValueChange = { value -> updateForm { viewModel.email.value = value } },
                placeholder = "Digite o e-mail",
                error = errors["email"],
                keyboardType = KeyboardType.Email,
                required = true,
                enabled = !isSaving,
            )

            if (recordId != null) {
                Text(
                    text = "O login será atualizado para a parte do e-mail antes de @.",
                    color = TextPrimary,
                    style = typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            FuncionarioTextField(
                label = "Telefone",
                value = viewModel.telefone.value,
                onValueChange = { value -> updateForm { viewModel.telefone.value = value } },
                placeholder = "Informe o telefone (opcional)",
                error = errors["telefone"],
                keyboardType = KeyboardType.Phone,
                enabled = !isSaving,
            )

            Spacer(Modifier.height(16.dp))

            FuncionarioTextField(
                label = "Cargo",
                value = viewModel.cargo.value,
                onValueChange = { value -> updateForm { viewModel.cargo.value = value } },
                placeholder = "Informe o cargo (opcional)",
                error = errors["cargo"],
                enabled = !isSaving,
            )

            Spacer(Modifier.height(16.dp))

            FuncionarioTextField(
                label = "Data de nascimento (AAAA-MM-DD)",
                value = viewModel.dataDeNascimento.value,
                onValueChange = { value -> updateForm { viewModel.dataDeNascimento.value = value } },
                placeholder = "Ex.: 1990-05-21",
                error = errors["dataDeNascimento"],
                keyboardType = KeyboardType.Number,
                enabled = !isSaving,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = viewModel.ativo.value,
                    onCheckedChange = { value -> updateForm { viewModel.ativo.value = value } },
                    enabled = !isSaving,
                    colors =
                        CheckboxDefaults.colors(
                            checkedColor = GreenPrimary,
                            uncheckedColor = GreenPrimary,
                        ),
                )
                Text(
                    text = "Deixar o funcionário ativo?",
                    color = TextPrimary,
                    style = typography.bodyMedium,
                )
            }

            Spacer(Modifier.height(24.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 320.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FuncionarioSaveButton(
                            modifier = Modifier.fillMaxWidth(),
                            typography = typography,
                            enabled = !isSaving,
                            text = if (recordId == null) "Gravar" else "Salvar alterações",
                            onClick = { viewModel.validarFormulario()?.let(onSave) },
                        )
                        FuncionarioClearButton(
                            modifier = Modifier.fillMaxWidth(),
                            typography = typography,
                            enabled = !isSaving,
                            text = if (recordId == null) "Limpar campos" else "Cancelar",
                            onClick = ::cancelOrClear,
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FuncionarioSaveButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            enabled = !isSaving,
                            text = if (recordId == null) "Gravar" else "Salvar alterações",
                            onClick = { viewModel.validarFormulario()?.let(onSave) },
                        )
                        FuncionarioClearButton(
                            modifier = Modifier.width(160.dp),
                            typography = typography,
                            enabled = !isSaving,
                            text = if (recordId == null) "Limpar campos" else "Cancelar",
                            onClick = ::cancelOrClear,
                        )
                    }
                }
            }

        }
    }
}

@Composable
private fun FuncionarioTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    val typography = AppTypography()
    Column {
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
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = placeholder, color = Gray, style = typography.bodyMedium) },
            isError = error != null,
            shape = RoundedCornerShape(12.dp),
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
            singleLine = true,
        )
        if (error != null) {
            Text(
                text = error,
                color = RedPrimary,
                style = typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun FuncionarioSaveButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    enabled: Boolean,
    text: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = White),
    ) {
        Text(text, style = typography.bodyMedium)
    }
}

@Composable
private fun FuncionarioClearButton(
    modifier: Modifier,
    typography: androidx.compose.material3.Typography,
    enabled: Boolean,
    text: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GreenPrimary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
    ) {
        Text(text, style = typography.bodyMedium)
    }
}
