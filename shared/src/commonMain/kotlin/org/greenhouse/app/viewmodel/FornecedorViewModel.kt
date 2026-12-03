package org.greenhouse.app.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavBackStack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.greenhouse.app.model.Fornecedor
import org.greenhouse.app.model.FornecedorRequest
import org.greenhouse.app.repository.FornecedorRepositorioRemoto
import org.greenhouse.app.repository.mensagemDeErro
import org.greenhouse.ui.navigation.FornecedorRotas
import org.greenhouse.ui.screens.fornecedor.model.FornecedorCadastroData
import org.greenhouse.ui.screens.fornecedor.model.FornecedorCadastroForm
import org.greenhouse.ui.screens.fornecedor.validation.formatarCnpj
import org.greenhouse.ui.screens.fornecedor.validation.toFornecedorCadastroDataOrNull
import org.greenhouse.ui.screens.fornecedor.validation.validarFornecedorCadastro

class FornecedorViewModel(
    private val repositorio: FornecedorRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<Fornecedor>>(emptyList())
    val lista = _lista.asStateFlow()
    val backStack = NavBackStack<FornecedorRotas>(FornecedorRotas.listagem)
    val exibindoFormulario: Boolean
        get() = backStack.last() is FornecedorRotas.formulario

    var fornecedorEmEdicao by mutableStateOf<Fornecedor?>(null)
        private set
    var isCarregando by mutableStateOf(false)
        private set
    var isSalvando by mutableStateOf(false)
        private set
    var mensagemErro by mutableStateOf<String?>(null)
        private set
    var busca by mutableStateOf("")
        private set

    var id: MutableState<String> = mutableStateOf("")
    var nome: MutableState<String> = mutableStateOf("")
    var cnpj: MutableState<String> = mutableStateOf("")
    var telefone: MutableState<String> = mutableStateOf("")
    var email: MutableState<String> = mutableStateOf("")
    var contato: MutableState<String> = mutableStateOf("")
    var prazoMedioEntregaDias: MutableState<String> = mutableStateOf("")
    var ativo: MutableState<Boolean> = mutableStateOf(true)
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())

    private var carregamento: Job? = null

    fun pesquisar(nome: String) {
        if (isSalvando) return
        busca = nome
        carregar(aguardarDigitacao = true)
    }

    fun carregar() {
        carregar(aguardarDigitacao = false)
    }

    private fun carregar(aguardarDigitacao: Boolean) {
        carregamento?.cancel()
        isCarregando = true
        mensagemErro = null
        val nome = busca.trim().ifEmpty { null }
        carregamento =
            viewModelScope.launch {
                try {
                    if (aguardarDigitacao) delay(300)
                    _lista.value = repositorio.listar(nome)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    val mensagem = mensagemDeErro(exception, "Não foi possível carregar os fornecedores")
                    if (isActive) mensagemErro = mensagem
                } finally {
                    if (isActive) isCarregando = false
                }
            }
    }

    fun novo() {
        fornecedorEmEdicao = null
        limparCampos()
        limparErro()
        irParaFormulario()
    }

    fun editar(id: Long) {
        executar("Não foi possível consultar o fornecedor") {
            val fornecedor = repositorio.buscarPorId(id)
            fornecedorEmEdicao = fornecedor
            this.id.value = fornecedor.id.toString()
            nome.value = fornecedor.nome
            cnpj.value = fornecedor.cnpj?.let(::formatarCnpj).orEmpty()
            telefone.value = fornecedor.telefone.orEmpty()
            email.value = fornecedor.email.orEmpty()
            contato.value = fornecedor.contato.orEmpty()
            prazoMedioEntregaDias.value = fornecedor.prazoMedioEntregaDias?.toString().orEmpty()
            ativo.value = fornecedor.ativo
            erros.value = emptyMap()
            irParaFormulario(fornecedor.id)
        }
    }

    private fun irParaFormulario(fornecedorId: Long? = null) {
        backStack.clear()
        backStack.add(FornecedorRotas.formulario(fornecedorId))
    }

    fun voltarParaListagem() {
        if (isSalvando) return
        fecharFormulario()
    }

    private fun fecharFormulario() {
        fornecedorEmEdicao = null
        limparCampos()
        limparErro()
        backStack.clear()
        backStack.add(FornecedorRotas.listagem)
    }

    fun limparErro() {
        mensagemErro = null
    }

    fun limparCampos() {
        id.value = ""
        nome.value = ""
        cnpj.value = ""
        telefone.value = ""
        email.value = ""
        contato.value = ""
        prazoMedioEntregaDias.value = ""
        ativo.value = true
        erros.value = emptyMap()
    }

    fun formularioAlterado() {
        if (isSalvando) return
        limparErro()
        if (erros.value.isNotEmpty()) {
            erros.value = validarFornecedorCadastro(formulario())
        }
    }

    fun validarFormulario(): FornecedorCadastroData? {
        val form = formulario()
        erros.value = validarFornecedorCadastro(form)
        return form.toFornecedorCadastroDataOrNull()
    }

    private fun formulario() =
        FornecedorCadastroForm(
            nome = nome.value,
            cnpj = cnpj.value,
            telefone = telefone.value,
            email = email.value,
            contato = contato.value,
            prazoMedioEntregaDias = prazoMedioEntregaDias.value,
            ativo = ativo.value,
        )

    fun gravar(
        onSuccess: (String, FornecedorCadastroData) -> Unit,
    ) {
        val dados = validarFormulario() ?: return
        val atual = fornecedorEmEdicao
        val request =
            FornecedorRequest(
                nome = dados.nome,
                cnpj = dados.cnpj,
                telefone = dados.telefone,
                email = dados.email,
                contato = dados.contato,
                ativo = dados.ativo,
                prazoMedioEntregaDias = dados.prazoMedioEntregaDias,
            )
        executar("Não foi possível gravar o fornecedor") {
            if (atual == null) {
                repositorio.salvar(request)
            } else {
                repositorio.atualizar(atual.id, request)
            }
            fecharFormulario()
            carregar()
            onSuccess(
                if (atual == null) {
                    "Fornecedor cadastrado com sucesso."
                } else {
                    "Fornecedor atualizado com sucesso."
                },
                dados,
            )
        }
    }

    fun excluir(
        id: Long,
        onSuccess: (String) -> Unit,
    ) {
        executar("Não foi possível excluir o fornecedor") {
            repositorio.excluir(id)
            carregar()
            onSuccess("Fornecedor excluído com sucesso.")
        }
    }

    private fun executar(
        erroPadrao: String,
        acao: suspend () -> Unit,
    ) {
        if (isSalvando || isCarregando) return
        isSalvando = true
        limparErro()
        viewModelScope.launch {
            try {
                acao()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro = mensagemDeErro(exception, erroPadrao)
            } finally {
                isSalvando = false
            }
        }
    }
}
