package org.greenhouse.app.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavBackStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.greenhouse.app.model.ModalidadePedido as ModalidadePedidoApi
import org.greenhouse.app.model.Pedido
import org.greenhouse.app.model.PedidoItemRequest
import org.greenhouse.app.model.PedidoRequest
import org.greenhouse.app.model.StatusPedido as StatusPedidoApi
import org.greenhouse.app.repository.ClienteRepositorioRemoto
import org.greenhouse.app.repository.DescontoRepositorioRemoto
import org.greenhouse.app.repository.FormaPagamentoRepositorioRemoto
import org.greenhouse.app.repository.FuncionarioRepositorioRemoto
import org.greenhouse.app.repository.PedidoRepositorioRemoto
import org.greenhouse.app.repository.ProdutoRepositorioRemoto
import org.greenhouse.ui.navigation.PedidoRotas
import org.greenhouse.ui.screens.pedido.model.ModalidadePedidoCadastro
import org.greenhouse.ui.screens.pedido.model.OpcaoSelecao
import org.greenhouse.ui.screens.pedido.model.PedidoCadastroForm
import org.greenhouse.ui.screens.pedido.model.PedidoItem
import org.greenhouse.ui.screens.pedido.model.PedidoItemForm
import org.greenhouse.ui.screens.pedido.model.StatusPedidoCadastro
import org.greenhouse.ui.screens.pedido.validation.toPedidoCadastroDataOrNull
import org.greenhouse.ui.screens.pedido.validation.validarPedidoCadastro
import kotlin.math.roundToLong

class PedidoViewModel(
    private val repositorio: PedidoRepositorioRemoto,
    private val clienteRepositorio: ClienteRepositorioRemoto,
    private val funcionarioRepositorio: FuncionarioRepositorioRemoto,
    private val descontoRepositorio: DescontoRepositorioRemoto,
    private val formaPagamentoRepositorio: FormaPagamentoRepositorioRemoto,
    private val produtoRepositorio: ProdutoRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<PedidoItem>>(emptyList())
    val lista: StateFlow<List<PedidoItem>> = _lista.asStateFlow()

    private val _clientes = MutableStateFlow<List<OpcaoSelecao>>(emptyList())
    val clientes: StateFlow<List<OpcaoSelecao>> = _clientes.asStateFlow()

    private val _funcionarios = MutableStateFlow<List<OpcaoSelecao>>(emptyList())
    val funcionarios: StateFlow<List<OpcaoSelecao>> = _funcionarios.asStateFlow()

    private val _descontos = MutableStateFlow<List<OpcaoSelecao>>(emptyList())
    val descontos: StateFlow<List<OpcaoSelecao>> = _descontos.asStateFlow()

    private val _formasPagamento = MutableStateFlow<List<OpcaoSelecao>>(emptyList())
    val formasPagamento: StateFlow<List<OpcaoSelecao>> = _formasPagamento.asStateFlow()

    private val _produtos = MutableStateFlow<List<OpcaoSelecao>>(emptyList())
    val produtos: StateFlow<List<OpcaoSelecao>> = _produtos.asStateFlow()

    var id: MutableState<String> = mutableStateOf("")
    var clienteId: MutableState<String> = mutableStateOf("")
    var funcionarioId: MutableState<String> = mutableStateOf("")
    var descontoId: MutableState<String> = mutableStateOf("")
    var formaPagamentoId: MutableState<String> = mutableStateOf("")
    var modalidade: MutableState<ModalidadePedidoCadastro> = mutableStateOf(ModalidadePedidoCadastro.IMEDIATA)
    var dataRetiradaPrevista: MutableState<String> = mutableStateOf("")
    var observacao: MutableState<String> = mutableStateOf("")
    var embalagemPresente: MutableState<Boolean> = mutableStateOf(false)
    var numeroVolumes: MutableState<String> = mutableStateOf("1")
    var itens: MutableState<List<PedidoItemForm>> = mutableStateOf(listOf(PedidoItemForm()))
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())
    var mensagem: MutableState<String> = mutableStateOf("")

    val backStack = NavBackStack<PedidoRotas>(PedidoRotas.listagem)

    fun carregar() {
        executarRequisicao(mensagem, "Não foi possível carregar os pedidos") {
            atualizarLista()
            _clientes.value = clienteRepositorio.listar().filter { it.ativo }.map { OpcaoSelecao(it.id, it.nome) }
            _funcionarios.value = funcionarioRepositorio.listar().filter { it.ativo }.map { OpcaoSelecao(it.id, it.nome) }
            _descontos.value = descontoRepositorio.listar().filter { it.ativo }.map { OpcaoSelecao(it.id, it.titulo) }
            _formasPagamento.value = formaPagamentoRepositorio.listar().filter { it.ativo }.map { OpcaoSelecao(it.id, it.nome) }
            _produtos.value = produtoRepositorio.listar().filter { it.ativo }.map { OpcaoSelecao(it.id, it.nome) }
        }
    }

    fun gravar(onSuccess: (String) -> Unit = {}) {
        val form = formulario()
        erros.value = validarPedidoCadastro(form)
        val dados = form.toPedidoCadastroDataOrNull()
        if (dados == null) {
            mensagem.value = "Corrija os campos destacados"
            return
        }

        val idEdicao = id.value.toLongOrNull()
        val pedido =
            PedidoRequest(
                clienteId = dados.clienteId,
                funcionarioId = dados.funcionarioId,
                descontoId = dados.descontoId,
                formaPagamentoId = dados.formaPagamentoId,
                modalidade = ModalidadePedidoApi.valueOf(dados.modalidade.name),
                dataRetiradaPrevista = dados.dataRetiradaPrevista,
                observacao = dados.observacao,
                embalagemPresente = dados.embalagemPresente,
                numeroVolumes = dados.numeroVolumes,
                itens = dados.itens.map { PedidoItemRequest(produtoId = it.produtoId, quantidade = it.quantidade) },
            )

        executarRequisicao(mensagem, "Não foi possível gravar o pedido") {
            if (idEdicao == null) {
                repositorio.salvar(pedido)
            } else {
                repositorio.atualizar(idEdicao, pedido)
            }
            atualizarLista()
            val sucesso =
                if (idEdicao == null) {
                    "Pedido cadastrado com sucesso."
                } else {
                    "Pedido atualizado com sucesso."
                }
            limparCampos()
            irParaListagem()
            onSuccess(sucesso)
        }
    }

    fun excluir(
        pedido: PedidoItem,
        onSuccess: (String) -> Unit = {},
    ) {
        executarRequisicao(mensagem, "Não foi possível excluir o pedido") {
            repositorio.excluir(pedido.id)
            atualizarLista()
            onSuccess("Pedido excluído com sucesso.")
        }
    }

    fun cancelar(
        pedido: PedidoItem,
        onSuccess: (String) -> Unit = {},
    ) {
        executarRequisicao(mensagem, "Não foi possível cancelar o pedido") {
            repositorio.atualizarStatus(pedido.id, StatusPedidoApi.CANCELADO)
            atualizarLista()
            onSuccess("Pedido cancelado com sucesso.")
        }
    }

    fun editar(pedido: PedidoItem) {
        id.value = pedido.id.toString()
        clienteId.value = pedido.clienteId?.toString().orEmpty()
        funcionarioId.value = pedido.funcionarioId.toString()
        descontoId.value = pedido.descontoId?.toString().orEmpty()
        formaPagamentoId.value = pedido.formaPagamentoId.toString()
        modalidade.value = pedido.modalidade
        dataRetiradaPrevista.value = pedido.dataRetiradaPrevista.toDataBrasileira()
        observacao.value = pedido.observacao.orEmpty()
        embalagemPresente.value = pedido.embalagemPresente
        numeroVolumes.value = pedido.numeroVolumes.toString()
        itens.value = pedido.itens.ifEmpty { listOf(PedidoItemForm()) }
        erros.value = emptyMap()
        irParaFormulario(pedido.id)
    }

    fun atualizarFormulario(form: PedidoCadastroForm) {
        clienteId.value = form.clienteId
        funcionarioId.value = form.funcionarioId
        descontoId.value = form.descontoId
        formaPagamentoId.value = form.formaPagamentoId
        modalidade.value = form.modalidade
        dataRetiradaPrevista.value = form.dataRetiradaPrevista
        observacao.value = form.observacao
        embalagemPresente.value = form.embalagemPresente
        numeroVolumes.value = form.numeroVolumes
        itens.value = form.itens
        if (erros.value.isNotEmpty()) {
            erros.value = validarPedidoCadastro(form)
        }
    }

    fun limparCampos() {
        id.value = ""
        clienteId.value = ""
        funcionarioId.value = ""
        descontoId.value = ""
        formaPagamentoId.value = ""
        modalidade.value = ModalidadePedidoCadastro.IMEDIATA
        dataRetiradaPrevista.value = ""
        observacao.value = ""
        embalagemPresente.value = false
        numeroVolumes.value = "1"
        itens.value = listOf(PedidoItemForm())
        erros.value = emptyMap()
    }

    fun novo() {
        limparCampos()
        irParaFormulario()
    }

    fun irParaFormulario(pedidoId: Long? = null) {
        backStack.clear()
        backStack.add(PedidoRotas.formulario(pedidoId))
    }

    fun irParaListagem() {
        backStack.clear()
        backStack.add(PedidoRotas.listagem)
    }

    fun formulario(): PedidoCadastroForm =
        PedidoCadastroForm(
            clienteId = clienteId.value,
            funcionarioId = funcionarioId.value,
            descontoId = descontoId.value,
            formaPagamentoId = formaPagamentoId.value,
            modalidade = modalidade.value,
            dataRetiradaPrevista = dataRetiradaPrevista.value,
            observacao = observacao.value,
            embalagemPresente = embalagemPresente.value,
            numeroVolumes = numeroVolumes.value,
            itens = itens.value,
        )

    private suspend fun atualizarLista() {
        _lista.value = repositorio.listar().map(Pedido::toItem)
    }
}

private fun Pedido.toItem() =
    PedidoItem(
        id = id,
        clienteId = clienteId,
        funcionarioId = funcionarioId,
        descontoId = descontoId,
        formaPagamentoId = formaPagamentoId,
        modalidade = ModalidadePedidoCadastro.valueOf(modalidade.name),
        status = StatusPedidoCadastro.valueOf(status.name),
        dataPedido = dataPedido,
        dataRetiradaPrevista = dataRetiradaPrevista,
        valorTotal = valorTotal.formatarValor(),
        observacao = observacao,
        embalagemPresente = embalagemPresente,
        numeroVolumes = numeroVolumes,
        itens =
            itens.map { item ->
                PedidoItemForm(
                    produtoId = item.produtoId.toString(),
                    quantidade = item.quantidade.toString(),
                )
            },
    )

private fun Double.formatarValor(): String {
    val centavos = (this * 100).roundToLong()
    return "${centavos / 100},${(centavos % 100).toString().padStart(2, '0')}"
}

private fun String?.toDataBrasileira(): String {
    if (this == null) return ""
    val data = substringBefore('T')
    val partes = data.split('-')
    if (partes.size != 3) return ""
    return "${partes[2]}${partes[1]}${partes[0]}"
}
