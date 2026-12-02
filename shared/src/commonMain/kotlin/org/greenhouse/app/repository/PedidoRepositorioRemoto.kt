package org.greenhouse.app.repository

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.greenhouse.app.model.AtualizarStatusPedidoRequest
import org.greenhouse.app.model.Pedido
import org.greenhouse.app.model.PedidoRequest
import org.greenhouse.app.model.StatusPedido

class PedidoRepositorioRemoto(
    private val httpClient: HttpClient,
) {
    private val endPoint = "$API_URL/pedido"

    suspend fun listar(): List<Pedido> = httpClient.get(endPoint).body()

    suspend fun buscarPorId(id: Long): Pedido = httpClient.get("$endPoint/$id").body()

    suspend fun salvar(pedido: PedidoRequest): Pedido =
        httpClient
            .post(endPoint) {
                contentType(ContentType.Application.Json)
                setBody(pedido)
            }.body()

    suspend fun atualizar(
        id: Long,
        pedido: PedidoRequest,
    ): Pedido =
        httpClient
            .put("$endPoint/$id") {
                contentType(ContentType.Application.Json)
                setBody(pedido)
            }.body()

    suspend fun atualizarStatus(
        id: Long,
        status: StatusPedido,
    ): Pedido =
        httpClient
            .patch("$endPoint/$id/status") {
                contentType(ContentType.Application.Json)
                setBody(AtualizarStatusPedidoRequest(status))
            }.body()

    suspend fun excluir(id: Long) {
        httpClient.delete("$endPoint/$id")
    }
}
