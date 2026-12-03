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
import org.greenhouse.app.model.CompraFornecedor
import org.greenhouse.app.model.CompraFornecedorCreateRequest
import org.greenhouse.app.model.CompraFornecedorUpdateRequest
import org.greenhouse.app.model.CompraItemRequest
import org.greenhouse.app.repository.CompraFornecedorRepositorioRemoto
import org.greenhouse.app.repository.mensagemDeErro
import org.greenhouse.ui.navigation.CompraFornecedorRotas
import org.greenhouse.ui.screens.compraFornecedor.model.CompraFornecedorCadastroData
import org.greenhouse.ui.screens.compraFornecedor.model.CompraFornecedorCadastroForm
import org.greenhouse.ui.screens.compraFornecedor.model.CompraItemCadastroData
import org.greenhouse.ui.screens.compraFornecedor.model.CompraItemForm
import org.greenhouse.ui.screens.compraFornecedor.model.StatusCompraCadastro
import org.greenhouse.ui.screens.compraFornecedor.validation.calcularValorTotalCompra
import org.greenhouse.ui.screens.compraFornecedor.validation.toCompraFornecedorCadastroDataOrNull
import org.greenhouse.ui.screens.compraFornecedor.validation.validarCompraFornecedorCadastro

class CompraFornecedorViewModel(
    private val repositorio: CompraFornecedorRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<CompraFornecedor>>(emptyList())
    val lista = _lista.asStateFlow()
    val backStack = NavBackStack<CompraFornecedorRotas>(CompraFornecedorRotas.listagem)
    val exibindoFormulario: Boolean
        get() = backStack.last() is CompraFornecedorRotas.formulario

    var compraSelecionada by mutableStateOf<CompraFornecedor?>(null)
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
    var funcionarioId: MutableState<String> = mutableStateOf("")
    var fornecedorId: MutableState<String> = mutableStateOf("")
    var formaPagamentoId: MutableState<String> = mutableStateOf("")
    var dataCompra: MutableState<String> = mutableStateOf("")
    var dataEntregaPrevista: MutableState<String> = mutableStateOf("")
    var status: MutableState<StatusCompraCadastro> = mutableStateOf(StatusCompraCadastro.PEDIDA)
    var valorFrete: MutableState<String> = mutableStateOf("")
    var freteIncluso: MutableState<Boolean> = mutableStateOf(false)
    var observacao: MutableState<String> = mutableStateOf("")
    var itens: MutableState<List<CompraItemForm>> = mutableStateOf(listOf(CompraItemForm()))
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())

    private var carregamento: Job? = null

    fun pesquisar(observacao: String) {
        if (isSalvando) return
        busca = observacao
        carregar(aguardarDigitacao = true)
    }

    fun carregar() {
        carregar(aguardarDigitacao = false)
    }

    private fun carregar(aguardarDigitacao: Boolean) {
        carregamento?.cancel()
        isCarregando = true
        mensagemErro = null
        val observacao = busca.trim().ifEmpty { null }
        carregamento =
            viewModelScope.launch {
                try {
                    if (aguardarDigitacao) delay(300)
                    _lista.value = repositorio.listar(observacao)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    val mensagem = mensagemDeErro(exception, "Não foi possível carregar as compras")
                    if (isActive) mensagemErro = mensagem
                } finally {
                    if (isActive) isCarregando = false
                }
            }
    }

    fun novo() {
        if (isSalvando || backStack.last() != CompraFornecedorRotas.listagem) return
        compraSelecionada = null
        limparCampos()
        limparErro()
        backStack.add(CompraFornecedorRotas.formulario(null))
    }

    fun consultar(id: Long) {
        if (backStack.last() != CompraFornecedorRotas.listagem) return
        executar("Não foi possível consultar a compra") {
            val compra = repositorio.buscarPorId(id)
            compraSelecionada = compra
            backStack.add(CompraFornecedorRotas.detalhes(compra.id))
        }
    }

    fun editar() {
        if (isSalvando || backStack.last() !is CompraFornecedorRotas.detalhes) return
        compraSelecionada?.let(::abrirEdicao)
    }

    fun editar(id: Long) {
        if (backStack.last() != CompraFornecedorRotas.listagem) return
        executar("Não foi possível consultar a compra") {
            abrirEdicao(repositorio.buscarPorId(id))
        }
    }

    private fun abrirEdicao(compra: CompraFornecedor) {
        if (compra.status != StatusCompraCadastro.PEDIDA) {
            carregar()
            mensagemErro = "Somente compras pedidas podem ser editadas."
            return
        }
        compraSelecionada = compra
        id.value = compra.id.toString()
        funcionarioId.value = compra.funcionarioId.toString()
        fornecedorId.value = compra.fornecedorId.toString()
        formaPagamentoId.value = compra.formaPagamentoId.toString()
        dataCompra.value = isoParaDataBrasileira(compra.dataCompra)
        dataEntregaPrevista.value = isoParaDataBrasileira(compra.dataEntregaPrevista)
        status.value = compra.status
        valorFrete.value = compra.valorFrete?.let(::formatarPreco).orEmpty()
        freteIncluso.value = compra.freteIncluso
        observacao.value = compra.observacao.orEmpty()
        itens.value =
            compra.itens.map {
                CompraItemForm(it.produtoId.toString(), it.quantidade.toString(), formatarPreco(it.valorUnitario))
            }
        erros.value = emptyMap()
        limparErro()
        backStack.add(CompraFornecedorRotas.formulario(compra.id))
    }

    fun voltarDoFormulario() {
        if (isSalvando || !exibindoFormulario) return
        limparCampos()
        limparErro()
        backStack.removeAt(backStack.lastIndex)
        if (backStack.last() == CompraFornecedorRotas.listagem) compraSelecionada = null
    }

    fun voltarParaListagem() {
        if (isSalvando) return
        fecharCompra()
        carregar()
    }

    private fun fecharCompra() {
        compraSelecionada = null
        limparCampos()
        limparErro()
        backStack.clear()
        backStack.add(CompraFornecedorRotas.listagem)
    }

    fun limparErro() {
        mensagemErro = null
    }

    fun limparCampos() {
        id.value = ""
        funcionarioId.value = ""
        fornecedorId.value = ""
        formaPagamentoId.value = ""
        dataCompra.value = ""
        dataEntregaPrevista.value = ""
        status.value = StatusCompraCadastro.PEDIDA
        valorFrete.value = ""
        freteIncluso.value = false
        observacao.value = ""
        itens.value = listOf(CompraItemForm())
        erros.value = emptyMap()
    }

    fun formularioAlterado() {
        if (isSalvando) return
        limparErro()
        if (erros.value.isNotEmpty()) {
            erros.value = validarCompraFornecedorCadastro(formulario())
        }
    }

    fun validarFormulario(): CompraFornecedorCadastroData? {
        val form = formulario()
        erros.value = validarCompraFornecedorCadastro(form)
        return form.toCompraFornecedorCadastroDataOrNull()
    }

    private fun formulario() =
        CompraFornecedorCadastroForm(
            funcionarioId = funcionarioId.value,
            fornecedorId = fornecedorId.value,
            formaPagamentoId = formaPagamentoId.value,
            dataCompra = dataCompra.value,
            dataEntregaPrevista = dataEntregaPrevista.value,
            status = status.value,
            valorFrete = valorFrete.value,
            freteIncluso = freteIncluso.value,
            observacao = observacao.value,
            itens = itens.value,
        )

    fun valorTotal(): String? = calcularValorTotalCompra(formulario())

    fun atualizarItem(index: Int, item: CompraItemForm) {
        if (isSalvando) return
        itens.value = itens.value.mapIndexed { i, atual -> if (i == index) item else atual }
        formularioAlterado()
    }

    fun adicionarItem() {
        if (isSalvando) return
        itens.value = itens.value + CompraItemForm()
        formularioAlterado()
    }

    fun removerItem(index: Int) {
        if (isSalvando || itens.value.size <= 1) return
        itens.value = itens.value.filterIndexed { i, _ -> i != index }
        formularioAlterado()
    }

    fun gravar(
        onSuccess: (String, CompraFornecedorCadastroData) -> Unit,
    ) {
        val dados = validarFormulario() ?: return
        val atual = compraSelecionada
        if (atual?.dataEntregaPrevista != null && dados.dataEntregaPrevista == null) {
            mensagemErro = "Na edição, a data prevista pode ser substituída por outra data."
            return
        }
        if (atual?.valorFrete != null && dados.valorFrete == null) {
            mensagemErro = "Informe 0,00 para zerar o valor do frete."
            return
        }

        executar("Não foi possível gravar a compra") {
            if (atual == null) {
                repositorio.salvar(dados.toCreateRequest())
            } else {
                repositorio.atualizar(atual.id, dados.toUpdateRequest(atual))
            }
            fecharCompra()
            carregar()
            onSuccess(
                if (atual == null) {
                    "Compra cadastrada com sucesso."
                } else {
                    "Compra atualizada com sucesso."
                },
                dados,
            )
        }
    }

    fun excluir(
        id: Long,
        onSuccess: (String) -> Unit,
    ) {
        executar("Não foi possível excluir a compra") {
            repositorio.excluir(id)
            carregar()
            onSuccess("Compra excluída com sucesso.")
        }
    }

    fun atualizarStatus(
        status: StatusCompraCadastro,
        onSuccess: (StatusCompraCadastro) -> Unit,
    ) {
        val compra = compraSelecionada ?: return
        executar("Não foi possível atualizar o status da compra") {
            val atualizada = repositorio.atualizarStatus(compra.id, status)
            fecharCompra()
            carregar()
            onSuccess(atualizada.status)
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

internal fun CompraFornecedorCadastroData.toCreateRequest() =
    CompraFornecedorCreateRequest(
        funcionarioId = funcionarioId,
        fornecedorId = fornecedorId,
        formaPagamentoId = formaPagamentoId,
        dataCompra = dataCompra?.let { "${it}T00:00:00Z" },
        valorFrete = valorFrete?.toDouble(),
        freteIncluso = freteIncluso,
        dataEntregaPrevista = dataEntregaPrevista,
        observacao = observacao,
        itens = itens.map(CompraItemCadastroData::toRequest),
    )

internal fun CompraFornecedorCadastroData.toUpdateRequest(atual: CompraFornecedor): CompraFornecedorUpdateRequest {
    val request = toCreateRequest()
    val itensAtuais = atual.itens.map { CompraItemRequest(it.produtoId, it.quantidade, it.valorUnitario) }
    return CompraFornecedorUpdateRequest(
        funcionarioId = funcionarioId.takeUnless { it == atual.funcionarioId },
        fornecedorId = fornecedorId.takeUnless { it == atual.fornecedorId },
        formaPagamentoId = formaPagamentoId.takeUnless { it == atual.formaPagamentoId },
        dataCompra = request.dataCompra.takeUnless { dataCompra == atual.dataCompra.substringBefore('T') },
        valorFrete = request.valorFrete.takeUnless { it == atual.valorFrete },
        freteIncluso = freteIncluso,
        dataEntregaPrevista = dataEntregaPrevista.takeUnless { it == atual.dataEntregaPrevista },
        observacao = observacao.orEmpty().takeUnless { it == atual.observacao.orEmpty() },
        itens = request.itens.takeUnless { it == itensAtuais },
    )
}

private fun CompraItemCadastroData.toRequest() =
    CompraItemRequest(
        produtoId = produtoId,
        quantidade = quantidade,
        valorUnitario = valorUnitario.toDouble(),
    )
