package org.greenhouse.unit.viewmodel

import io.ktor.client.HttpClient
import org.greenhouse.app.repository.CompraFornecedorRepositorioRemoto
import org.greenhouse.app.repository.FornecedorRepositorioRemoto
import org.greenhouse.app.viewmodel.CompraFornecedorViewModel
import org.greenhouse.app.viewmodel.FornecedorViewModel
import org.greenhouse.ui.screens.compraFornecedor.model.CompraItemForm
import org.greenhouse.ui.screens.compraFornecedor.model.StatusCompraCadastro
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormulariosFornecedorViewModelTest {
    @Test
    fun `fornecedor valida e converte os estados individuais`() {
        HttpClient().use { client ->
            val viewModel = FornecedorViewModel(FornecedorRepositorioRemoto(client))
            viewModel.nome.value = "  Viveiro  "
            viewModel.cnpj.value = "12345678000195"
            viewModel.telefone.value = "(11) 99999-9999"
            viewModel.email.value = "contato@viveiro.com"
            viewModel.contato.value = "Maria"
            viewModel.prazoMedioEntregaDias.value = "7"
            viewModel.ativo.value = false

            val dados = assertNotNull(viewModel.validarFormulario())

            assertEquals("Viveiro", dados.nome)
            assertEquals("12345678000195", dados.cnpj)
            assertEquals("(11) 99999-9999", dados.telefone)
            assertEquals("contato@viveiro.com", dados.email)
            assertEquals("Maria", dados.contato)
            assertEquals(7, dados.prazoMedioEntregaDias)
            assertFalse(dados.ativo)
            assertTrue(viewModel.erros.value.isEmpty())
        }
    }

    @Test
    fun `fornecedor invalido nao salva e revalida apos alteracao`() {
        HttpClient().use { client ->
            val viewModel = FornecedorViewModel(FornecedorRepositorioRemoto(client))
            viewModel.gravar { _, _ -> error("Não deveria salvar campos inválidos") }
            assertTrue(viewModel.erros.value.containsKey("nome"))
            assertFalse(viewModel.isSalvando)

            viewModel.nome.value = "Viveiro"
            viewModel.formularioAlterado()
            assertTrue(viewModel.erros.value.isEmpty())
        }
    }

    @Test
    fun `novo fornecedor limpa campos e erros de uma sessao anterior`() {
        HttpClient().use { client ->
            val viewModel = FornecedorViewModel(FornecedorRepositorioRemoto(client))
            viewModel.id.value = "42"
            viewModel.nome.value = "Viveiro"
            viewModel.cnpj.value = "123"
            viewModel.telefone.value = "1234"
            viewModel.email.value = "invalido"
            viewModel.contato.value = "Maria"
            viewModel.prazoMedioEntregaDias.value = "7"
            viewModel.ativo.value = false
            assertNull(viewModel.validarFormulario())

            viewModel.novo()

            assertEquals("", viewModel.id.value)
            assertEquals("", viewModel.nome.value)
            assertEquals("", viewModel.cnpj.value)
            assertEquals("", viewModel.telefone.value)
            assertEquals("", viewModel.email.value)
            assertEquals("", viewModel.contato.value)
            assertEquals("", viewModel.prazoMedioEntregaDias.value)
            assertTrue(viewModel.ativo.value)
            assertTrue(viewModel.erros.value.isEmpty())
            assertTrue(viewModel.exibindoFormulario)
        }
    }

    @Test
    fun `compra calcula total e converte datas e itens dos estados individuais`() {
        HttpClient().use { client ->
            val viewModel = CompraFornecedorViewModel(CompraFornecedorRepositorioRemoto(client))
            viewModel.funcionarioId.value = "1"
            viewModel.fornecedorId.value = "2"
            viewModel.formaPagamentoId.value = "3"
            viewModel.dataCompra.value = "30/11/2026"
            viewModel.dataEntregaPrevista.value = "05/12/2026"
            viewModel.observacao.value = "  Plantas  "
            viewModel.valorFrete.value = "5,50"
            viewModel.atualizarItem(0, CompraItemForm("4", "2", "10,25"))
            viewModel.adicionarItem()
            viewModel.atualizarItem(1, CompraItemForm("5", "3", "2,00"))

            val dados = assertNotNull(viewModel.validarFormulario())

            assertEquals(1L, dados.funcionarioId)
            assertEquals(2L, dados.fornecedorId)
            assertEquals(3L, dados.formaPagamentoId)
            assertEquals("2026-11-30", dados.dataCompra)
            assertEquals("2026-12-05", dados.dataEntregaPrevista)
            assertEquals("Plantas", dados.observacao)
            assertEquals(StatusCompraCadastro.PEDIDA, dados.status)
            assertEquals("32.00", dados.valorTotal)
            assertEquals("5.50", dados.valorFrete)
            assertEquals(listOf(4L, 5L), dados.itens.map { it.produtoId })
            assertEquals(listOf(2, 3), dados.itens.map { it.quantidade })
            assertEquals(listOf("10.25", "2.00"), dados.itens.map { it.valorUnitario })

            viewModel.freteIncluso.value = true
            assertEquals("26.50", viewModel.valorTotal())
            viewModel.removerItem(0)
            assertEquals("6.00", viewModel.valorTotal())
            assertEquals("5", viewModel.itens.value.single().produtoId)
            viewModel.removerItem(0)
            assertEquals(1, viewModel.itens.value.size)
        }
    }

    @Test
    fun `compra revalida indices ao remover um produto duplicado`() {
        HttpClient().use { client ->
            val viewModel = CompraFornecedorViewModel(CompraFornecedorRepositorioRemoto(client))
            viewModel.atualizarItem(0, CompraItemForm("4", "1", "10,00"))
            viewModel.adicionarItem()
            viewModel.atualizarItem(1, CompraItemForm("4", "1", "10,00"))
            viewModel.gravar { _, _ -> error("Não deveria salvar campos inválidos") }
            assertTrue(viewModel.erros.value.containsKey("itens[1].produtoId"))
            assertFalse(viewModel.isSalvando)

            viewModel.removerItem(0)

            assertFalse(viewModel.erros.value.keys.any { it.startsWith("itens[") })
            assertTrue(viewModel.erros.value.containsKey("funcionarioId"))
        }
    }

    @Test
    fun `sair do formulario descarta a compra e novo restaura os valores iniciais`() {
        HttpClient().use { client ->
            val viewModel = CompraFornecedorViewModel(CompraFornecedorRepositorioRemoto(client))
            viewModel.novo()
            viewModel.id.value = "42"
            viewModel.funcionarioId.value = "1"
            viewModel.fornecedorId.value = "2"
            viewModel.formaPagamentoId.value = "3"
            viewModel.dataCompra.value = "30/11/2026"
            viewModel.dataEntregaPrevista.value = "05/12/2026"
            viewModel.status.value = StatusCompraCadastro.CANCELADA
            viewModel.valorFrete.value = "5,50"
            viewModel.freteIncluso.value = true
            viewModel.observacao.value = "Plantas"
            viewModel.adicionarItem()
            assertNull(viewModel.validarFormulario())

            viewModel.voltarDoFormulario()
            assertFalse(viewModel.exibindoFormulario)
            viewModel.novo()

            assertEquals("", viewModel.id.value)
            assertEquals("", viewModel.funcionarioId.value)
            assertEquals("", viewModel.fornecedorId.value)
            assertEquals("", viewModel.formaPagamentoId.value)
            assertEquals("", viewModel.dataCompra.value)
            assertEquals("", viewModel.dataEntregaPrevista.value)
            assertEquals("", viewModel.valorFrete.value)
            assertEquals("", viewModel.observacao.value)
            assertEquals(StatusCompraCadastro.PEDIDA, viewModel.status.value)
            assertFalse(viewModel.freteIncluso.value)
            assertEquals(listOf(CompraItemForm()), viewModel.itens.value)
            assertTrue(viewModel.erros.value.isEmpty())
            assertTrue(viewModel.exibindoFormulario)
        }
    }
}
