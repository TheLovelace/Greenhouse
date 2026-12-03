package org.greenhouse.app.repository

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import org.greenhouse.app.model.HomeMetricas

class HomeMetricasRepositorioRemoto(
    private val httpClient: HttpClient,
) {
    suspend fun carregar(incluirFuncionarios: Boolean): HomeMetricas =
        coroutineScope {
            val pedidos = async { contar("$API_URL/pedido") }
            val produtos = async { contar("$API_URL/produto") }
            val especies = async { contar("$API_URL/especies") }
            val clientes = async { contar("$API_URL/cliente") }
            val funcionarios = async {
                if (incluirFuncionarios) contar("$API_URL/funcionario") else null
            }

            HomeMetricas(
                quantidadePedidos = pedidos.await(),
                quantidadeProdutos = produtos.await(),
                quantidadeEspecies = especies.await(),
                quantidadeClientes = clientes.await(),
                quantidadeFuncionarios = funcionarios.await(),
            )
        }

    private suspend fun contar(endpoint: String): Int = httpClient.get(endpoint).body<List<RegistroComId>>().size
}

@Serializable
private data class RegistroComId(
    val id: Long,
)
