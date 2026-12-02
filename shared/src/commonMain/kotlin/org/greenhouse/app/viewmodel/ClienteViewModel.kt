package org.greenhouse.app.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.greenhouse.app.model.Cliente
import org.greenhouse.app.model.ClienteRequest
import org.greenhouse.app.repository.ClienteRepositorioRemoto
import org.greenhouse.ui.navigation.ClienteRotas
import org.greenhouse.ui.screens.cliente.model.ClienteCadastroForm
import org.greenhouse.ui.screens.cliente.model.ClienteItem
import org.greenhouse.ui.screens.cliente.validation.toClienteCadastroDataOrNull
import org.greenhouse.ui.screens.cliente.validation.validarClienteCadastro

class ClienteViewModel(
    private val repositorio: ClienteRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<ClienteItem>>(emptyList())
    val lista: StateFlow<List<ClienteItem>> = _lista.asStateFlow()

    var id: MutableState<String> = mutableStateOf("")
    var nome: MutableState<String> = mutableStateOf("")
    var telefone: MutableState<String> = mutableStateOf("")
    var whatsapp: MutableState<Boolean> = mutableStateOf(false)
    var cpf: MutableState<String> = mutableStateOf("")
    var email: MutableState<String> = mutableStateOf("")
    var dataNascimento: MutableState<String> = mutableStateOf("")
    var ativo: MutableState<Boolean> = mutableStateOf(true)
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())
    var mensagem: MutableState<String> = mutableStateOf("")

    val backStack = NavBackStack<ClienteRotas>(ClienteRotas.listagem)

    fun carregar() {
        executarRequisicao(mensagem, "Não foi possível carregar os clientes") {
            atualizarLista()
        }
    }

    fun gravar(onSuccess: (String) -> Unit = {}) {
        val form = formulario()
        erros.value = validarClienteCadastro(form)
        val dados = form.toClienteCadastroDataOrNull()
        if (dados == null) {
            mensagem.value = "Corrija os campos destacados"
            return
        }

        val idEdicao = id.value.toLongOrNull()
        val cliente =
            ClienteRequest(
                nome = dados.nome,
                telefone = dados.telefone,
                whatsapp = dados.whatsapp,
                cpf = dados.cpf,
                email = dados.email,
                dataNascimento = dados.dataNascimento,
                ativo = dados.ativo,
            )

        executarRequisicao(mensagem, "Não foi possível gravar o cliente") {
            if (idEdicao == null) {
                repositorio.salvar(cliente)
            } else {
                repositorio.atualizar(idEdicao, cliente)
            }
            atualizarLista()
            val sucesso =
                if (idEdicao == null) {
                    "Cliente cadastrado com sucesso."
                } else {
                    "Cliente atualizado com sucesso."
                }
            limparCampos()
            irParaListagem()
            onSuccess(sucesso)
        }
    }

    fun excluir(
        cliente: ClienteItem,
        onSuccess: (String) -> Unit = {},
    ) {
        executarRequisicao(mensagem, "Não foi possível excluir o cliente") {
            repositorio.excluir(cliente.id)
            atualizarLista()
            onSuccess("Cliente excluído com sucesso.")
        }
    }

    fun editar(cliente: ClienteItem) {
        id.value = cliente.id.toString()
        nome.value = cliente.nome
        telefone.value = cliente.telefone.filter(Char::isDigit)
        whatsapp.value = cliente.whatsapp
        cpf.value = cliente.cpf?.filter(Char::isDigit).orEmpty()
        email.value = cliente.email.orEmpty()
        dataNascimento.value = cliente.dataNascimento.toDataBrasileira()
        ativo.value = cliente.ativo
        erros.value = emptyMap()
        irParaFormulario(cliente.id)
    }

    fun atualizarFormulario(form: ClienteCadastroForm) {
        nome.value = form.nome
        telefone.value = form.telefone
        whatsapp.value = form.whatsapp
        cpf.value = form.cpf
        email.value = form.email
        dataNascimento.value = form.dataNascimento
        ativo.value = form.ativo
        if (erros.value.isNotEmpty()) {
            erros.value = validarClienteCadastro(form)
        }
    }

    fun limparCampos() {
        id.value = ""
        nome.value = ""
        telefone.value = ""
        whatsapp.value = false
        cpf.value = ""
        email.value = ""
        dataNascimento.value = ""
        ativo.value = true
        erros.value = emptyMap()
    }

    fun novo() {
        limparCampos()
        irParaFormulario()
    }

    fun irParaFormulario(clienteId: Long? = null) {
        backStack.clear()
        backStack.add(ClienteRotas.formulario(clienteId))
    }

    fun irParaListagem() {
        backStack.clear()
        backStack.add(ClienteRotas.listagem)
    }

    fun formulario(): ClienteCadastroForm =
        ClienteCadastroForm(
            nome = nome.value,
            telefone = telefone.value,
            whatsapp = whatsapp.value,
            cpf = cpf.value,
            email = email.value,
            dataNascimento = dataNascimento.value,
            ativo = ativo.value,
        )

    private suspend fun atualizarLista() {
        _lista.value = repositorio.listar().map(Cliente::toItem)
    }
}

private fun Cliente.toItem() =
    ClienteItem(
        id = id,
        nome = nome,
        telefone = telefone,
        whatsapp = whatsapp,
        cpf = cpf,
        email = email,
        dataNascimento = dataNascimento,
        ativo = ativo,
    )

private fun String?.toDataBrasileira(): String {
    if (this == null) return ""
    val data = substringBefore('T')
    val partes = data.split('-')
    if (partes.size != 3) return ""
    return "${partes[2]}${partes[1]}${partes[0]}"
}
