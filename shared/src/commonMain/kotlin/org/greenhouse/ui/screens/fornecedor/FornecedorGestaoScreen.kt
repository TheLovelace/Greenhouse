@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.fornecedor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.greenhouse.app.viewmodel.FornecedorViewModel
import org.greenhouse.ui.components.CadastroConfirmacao
import org.greenhouse.ui.components.CadastroListagem
import org.greenhouse.ui.components.CadastroListagemItem
import org.greenhouse.ui.components.ToastNotificationType
import org.greenhouse.ui.navigation.FornecedorRotas
import org.greenhouse.ui.screens.fornecedor.model.FornecedorCadastroData
import org.greenhouse.ui.screens.fornecedor.validation.formatarCnpj

@Composable
fun FornecedorGestaoScreen(
    viewModel: FornecedorViewModel,
    onBack: () -> Unit,
    onAfterSave: (FornecedorCadastroData) -> Unit,
    onShowToast: (String, ToastNotificationType) -> Unit,
    embedded: Boolean = false,
) {
    val fornecedores by viewModel.lista.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.carregar()
    }

    NavDisplay(
        backStack = viewModel.backStack,
        entryProvider =
            entryProvider<NavKey> {
                entry<FornecedorRotas.formulario> {
                    val fornecedor = viewModel.fornecedorEmEdicao
                    var dadosParaInativar by remember { mutableStateOf<FornecedorCadastroData?>(null) }

                    fun gravar() {
                        viewModel.gravar { mensagem, dados ->
                            onShowToast(mensagem, ToastNotificationType.SUCCESS)
                            onAfterSave(dados)
                        }
                    }

                    FornecedorCadastro(
                        viewModel = viewModel,
                        onBack = viewModel::voltarParaListagem,
                        onSave = {
                            val dados = viewModel.validarFormulario()
                            if (dados != null) {
                                if (fornecedor?.ativo == true && !dados.ativo) {
                                    dadosParaInativar = dados
                                } else {
                                    gravar()
                                }
                            }
                        },
                        embedded = embedded,
                    )
                    dadosParaInativar?.let { dados ->
                        CadastroConfirmacao(
                            titulo = "Inativar fornecedor?",
                            mensagem = "Deseja inativar ${dados.nome}? Ele ficará indisponível para novas compras.",
                            rotuloConfirmar = "Inativar",
                            onConfirm = {
                                dadosParaInativar = null
                                gravar()
                            },
                            onDismiss = { dadosParaInativar = null },
                        )
                    }
                }
                entry<FornecedorRotas.listagem> {
                    CadastroListagem(
                        titulo = "Fornecedores cadastrados",
                        registros =
                            fornecedores.map { fornecedor ->
                                CadastroListagemItem(
                                    id = fornecedor.id,
                                    titulo = fornecedor.nome,
                                    detalhes =
                                        listOfNotNull(
                                            fornecedor.cnpj?.let { "CNPJ: ${formatarCnpj(it)}" },
                                            fornecedor.telefone?.let { "Telefone: $it" },
                                            fornecedor.email?.let { "E-mail: $it" },
                                            fornecedor.contato?.let { "Contato: $it" },
                                            fornecedor.prazoMedioEntregaDias?.let { "Prazo médio de entrega: $it dias" },
                                        ),
                                    ativo = fornecedor.ativo,
                                )
                            },
                        placeholderBusca = "Buscar por nome",
                        mensagemListaVazia = "Nenhum fornecedor encontrado.",
                        mensagemInativacao = { "Deseja excluir ${it.titulo}?" },
                        isCarregando = viewModel.isCarregando,
                        isProcessando = viewModel.isSalvando || viewModel.isCarregando,
                        mensagemErro = viewModel.mensagemErro,
                        onRetry = viewModel::carregar,
                        onBack = { if (!viewModel.isSalvando) onBack() },
                        onCreate = viewModel::novo,
                        onEdit = viewModel::editar,
                        onDeactivate = { id ->
                            viewModel.excluir(id) { mensagem ->
                                onShowToast(mensagem, ToastNotificationType.DESTRUCTIVE)
                            }
                        },
                        buscaRemota = viewModel.busca,
                        onBuscaRemota = viewModel::pesquisar,
                        rotuloAcaoDestrutiva = "Excluir",
                        mostrarAcaoDestrutiva = { true },
                        embedded = embedded,
                    )
                }
            },
    )
}
