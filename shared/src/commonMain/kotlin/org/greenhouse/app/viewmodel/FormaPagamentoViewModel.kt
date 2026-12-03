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
import org.greenhouse.app.model.FormaPagamento
import org.greenhouse.app.model.FormaPagamentoRequest
import org.greenhouse.app.repository.FormaPagamentoRepositorioRemoto
import org.greenhouse.app.repository.mensagemDeErro
import org.greenhouse.ui.navigation.FormaPagamentoRotas
import org.greenhouse.ui.screens.formaPagamento.model.FormaPagamentoCadastroData
import org.greenhouse.ui.screens.formaPagamento.model.FormaPagamentoCadastroForm
import org.greenhouse.ui.screens.formaPagamento.validation.toFormaPagamentoCadastroDataOrNull
import org.greenhouse.ui.screens.formaPagamento.validation.validarFormaPagamentoCadastro

class FormaPagamentoViewModel(
    private val repositorio: FormaPagamentoRepositorioRemoto,
) : ViewModel() {
    private val _lista = MutableStateFlow<List<FormaPagamento>>(emptyList())
    val lista: StateFlow<List<FormaPagamento>> = _lista.asStateFlow()

    var formaPagamentoEmEdicao: MutableState<FormaPagamento?> = mutableStateOf(null)
    var isCarregando: MutableState<Boolean> = mutableStateOf(false)
    var isSalvando: MutableState<Boolean> = mutableStateOf(false)
    var mensagemErro: MutableState<String?> = mutableStateOf(null)
    var nome: MutableState<String> = mutableStateOf("")
    var ativo: MutableState<Boolean> = mutableStateOf(true)
    var descricao: MutableState<String> = mutableStateOf("")
    var limiteParcelas: MutableState<String> = mutableStateOf("1")
    var prazoEstornoDias: MutableState<String> = mutableStateOf("")
    var erros: MutableState<Map<String, String>> = mutableStateOf(emptyMap())
    val backStack = NavBackStack<FormaPagamentoRotas>(FormaPagamentoRotas.listagem)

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
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível carregar as formas de pagamento")
            } finally {
                isCarregando.value = false
            }
        }
    }

    fun novo() {
        formaPagamentoEmEdicao.value = null
        limparCampos()
        limparErro()
        irParaFormulario()
    }

    fun editar(formaPagamento: FormaPagamento) {
        formaPagamentoEmEdicao.value = formaPagamento
        nome.value = formaPagamento.nome
        ativo.value = formaPagamento.ativo
        descricao.value = formaPagamento.descricao.orEmpty()
        limiteParcelas.value = formaPagamento.limiteParcelas.toString()
        prazoEstornoDias.value = formaPagamento.prazoEstornoDias?.toString().orEmpty()
        erros.value = emptyMap()
        limparErro()
        irParaFormulario(formaPagamento.id)
    }

    fun voltarParaListagem() {
        if (isSalvando.value) return
        fecharFormulario()
    }

    private fun fecharFormulario() {
        formaPagamentoEmEdicao.value = null
        limparCampos()
        limparErro()
        irParaListagem()
    }

    fun limparErro() {
        mensagemErro.value = null
    }

    fun limparCampos() {
        nome.value = ""
        ativo.value = true
        descricao.value = ""
        limiteParcelas.value = "1"
        prazoEstornoDias.value = ""
        erros.value = emptyMap()
    }

    fun formularioAlterado() {
        if (isSalvando.value) return
        limparErro()
        if (erros.value.isNotEmpty()) erros.value = validarFormaPagamentoCadastro(formulario())
    }

    fun validarFormulario(): FormaPagamentoCadastroData? {
        val form = formulario()
        erros.value = validarFormaPagamentoCadastro(form)
        return form.toFormaPagamentoCadastroDataOrNull()
    }

    private fun formulario() =
        FormaPagamentoCadastroForm(
            nome = nome.value,
            ativo = ativo.value,
            descricao = descricao.value,
            limiteParcelas = limiteParcelas.value,
            prazoEstornoDias = prazoEstornoDias.value,
        )

    fun gravar(
        dados: FormaPagamentoCadastroData,
        onSuccess: (String) -> Unit,
    ) {
        if (isSalvando.value) return
        val atual = formaPagamentoEmEdicao.value
        val request =
            FormaPagamentoRequest(
                nome = dados.nome,
                ativo = dados.ativo,
                descricao = dados.descricao,
                limiteParcelas = dados.limiteParcelas,
                prazoEstornoDias = dados.prazoEstornoDias,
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
                onSuccess(
                    if (atual == null) {
                        "Forma de pagamento cadastrada com sucesso."
                    } else {
                        "Forma de pagamento atualizada com sucesso."
                    },
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível gravar a forma de pagamento")
            } finally {
                isSalvando.value = false
            }
        }
    }

    fun excluir(
        formaPagamento: FormaPagamento,
        onSuccess: (String) -> Unit,
    ) {
        if (isSalvando.value) return
        viewModelScope.launch {
            isSalvando.value = true
            mensagemErro.value = null
            try {
                repositorio.excluir(formaPagamento.id)
                recarregarDepoisDaAlteracao()
                onSuccess("Forma de pagamento inativada com sucesso.")
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mensagemErro.value = mensagemDeErro(exception, "Não foi possível inativar a forma de pagamento")
            } finally {
                isSalvando.value = false
            }
        }
    }

    fun irParaFormulario(formaPagamentoId: Long? = null) {
        backStack.clear()
        backStack.add(FormaPagamentoRotas.formulario(formaPagamentoId))
    }

    fun irParaListagem() {
        backStack.clear()
        backStack.add(FormaPagamentoRotas.listagem)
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
                mensagemDeErro(
                    exception,
                    "A operação foi concluída, mas não foi possível atualizar a lista de formas de pagamento",
                )
        } finally {
            isCarregando.value = false
        }
    }
}
