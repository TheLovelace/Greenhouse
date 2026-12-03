package org.greenhouse.app.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavBackStack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.greenhouse.app.model.Funcionario
import org.greenhouse.app.model.FuncionarioRequest
import org.greenhouse.app.repository.FuncionarioRepositorioRemoto
import org.greenhouse.app.repository.mensagemDeErro
import org.greenhouse.ui.navigation.FuncionarioRotas
import org.greenhouse.ui.screens.funcionario.model.FuncionarioCadastroData
import org.greenhouse.ui.screens.funcionario.model.FuncionarioCadastroForm
import org.greenhouse.ui.screens.funcionario.validation.toFuncionarioCadastroDataOrNull
import org.greenhouse.ui.screens.funcionario.validation.validarFuncionarioCadastro

class FuncionarioViewModel(
    private val repositorio: FuncionarioRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<Funcionario>>(emptyList())
    val lista: StateFlow<List<Funcionario>> = _lista.asStateFlow()

    var funcionarioEmEdicao: MutableState<Funcionario?> = mutableStateOf(null)
    var isCarregando: MutableState<Boolean> = mutableStateOf(false)
    var isSalvando: MutableState<Boolean> = mutableStateOf(false)
    var mensagemErro: MutableState<String?> = mutableStateOf(null)
    var nome: MutableState<String> = mutableStateOf("")
    var cpf: MutableState<String> = mutableStateOf("")
    var telefone: MutableState<String> = mutableStateOf("")
    var email: MutableState<String> = mutableStateOf("")
    var cargo: MutableState<String> = mutableStateOf("")
    var ativo: MutableState<Boolean> = mutableStateOf(true)
    var dataDeNascimento: MutableState<String> = mutableStateOf("")
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())
    val backStack = NavBackStack<FuncionarioRotas>(FuncionarioRotas.listagem)

    fun carregar() {
        if (isCarregando.value) return
        viewModelScope.launch {
            isCarregando.value = true
            mensagemErro.value = null
            try {
                _lista.value = repositorio.listar()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível carregar os funcionários")
            } finally {
                isCarregando.value = false
            }
        }
    }

    fun novo() {
        funcionarioEmEdicao.value = null
        limparCampos()
        limparErro()
        irParaFormulario()
    }

    fun editar(funcionario: Funcionario) {
        funcionarioEmEdicao.value = funcionario
        nome.value = funcionario.nome
        cpf.value = funcionario.cpf
        telefone.value = funcionario.telefone.orEmpty()
        email.value = funcionario.email.orEmpty()
        cargo.value = funcionario.cargo.orEmpty()
        ativo.value = funcionario.ativo
        dataDeNascimento.value = funcionario.dataDeNascimento.orEmpty().substringBefore('T')
        erros.value = emptyMap()
        limparErro()
        irParaFormulario(funcionario.id)
    }

    fun voltarParaListagem() {
        if (isSalvando.value) return
        fecharFormulario()
    }

    private fun fecharFormulario() {
        funcionarioEmEdicao.value = null
        limparCampos()
        limparErro()
        irParaListagem()
    }

    fun limparErro() {
        mensagemErro.value = null
    }

    fun limparCampos() {
        nome.value = ""
        cpf.value = ""
        telefone.value = ""
        email.value = ""
        cargo.value = ""
        ativo.value = true
        dataDeNascimento.value = ""
        erros.value = emptyMap()
    }

    fun formularioAlterado() {
        if (isSalvando.value) return
        limparErro()
        if (erros.value.isNotEmpty()) erros.value = validarFuncionarioCadastro(formulario())
    }

    fun validarFormulario(): FuncionarioCadastroData? {
        val form = formulario()
        erros.value = validarFuncionarioCadastro(form)
        return form.toFuncionarioCadastroDataOrNull()
    }

    private fun formulario() =
        FuncionarioCadastroForm(
            nome = nome.value,
            cpf = cpf.value,
            telefone = telefone.value,
            email = email.value,
            cargo = cargo.value,
            ativo = ativo.value,
            dataDeNascimento = dataDeNascimento.value,
        )

    fun gravar(
        dados: FuncionarioCadastroData,
        onSuccess: (String) -> Unit,
    ) {
        if (isSalvando.value) return
        val atual = funcionarioEmEdicao.value
        val request =
            FuncionarioRequest(
                nome = dados.nome,
                cpf = dados.cpf,
                telefone = dados.telefone,
                email = dados.email,
                cargo = dados.cargo,
                ativo = dados.ativo,
                dataDeNascimento = dados.dataDeNascimento,
            )

        viewModelScope.launch {
            isSalvando.value = true
            mensagemErro.value = null
            try {
                if (atual == null) {
                    repositorio.salvar(request)
                } else {
                    repositorio.atualizar(atual.id, request)
                }
                fecharFormulario()
                recarregarDepoisDaAlteracao()
                onSuccess(if (atual == null) "Funcionário cadastrado com sucesso." else "Funcionário atualizado com sucesso.")
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível gravar o funcionário")
            } finally {
                isSalvando.value = false
            }
        }
    }

    fun desativar(
        funcionario: Funcionario,
        onSuccess: (String) -> Unit,
    ) {
        if (isSalvando.value) return
        viewModelScope.launch {
            isSalvando.value = true
            mensagemErro.value = null
            try {
                repositorio.desativar(funcionario.id)
                recarregarDepoisDaAlteracao()
                onSuccess("Funcionário inativado; o acesso ao sistema foi bloqueado.")
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível inativar o funcionário")
            } finally {
                isSalvando.value = false
            }
        }
    }

    fun irParaFormulario(funcionarioId: Long? = null) {
        backStack.clear()
        backStack.add(FuncionarioRotas.formulario(funcionarioId))
    }

    fun irParaListagem() {
        backStack.clear()
        backStack.add(FuncionarioRotas.listagem)
    }

    private suspend fun recarregarDepoisDaAlteracao() {
        isCarregando.value = true
        try {
            _lista.value = repositorio.listar()
            mensagemErro.value = null
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            mensagemErro.value =
                mensagemDeErro(exception, "A operação foi concluída, mas não foi possível atualizar a lista de funcionários")
        } finally {
            isCarregando.value = false
        }
    }
}
