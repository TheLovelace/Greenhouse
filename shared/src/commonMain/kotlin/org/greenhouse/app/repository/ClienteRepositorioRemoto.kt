package org.greenhouse.app.repository

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.greenhouse.app.model.Cliente
import org.greenhouse.app.model.ClienteRequest

class ClienteRepositorioRemoto(
    private val httpClient: HttpClient,
) {
    private val endPoint = "$API_URL/cliente"

    suspend fun listar(): List<Cliente> = httpClient.get(endPoint).body()

    suspend fun buscarPorId(id: Long): Cliente = httpClient.get("$endPoint/$id").body()

    suspend fun salvar(cliente: ClienteRequest): Cliente =
        httpClient
            .post(endPoint) {
                contentType(ContentType.Application.Json)
                setBody(cliente)
            }.body()

    suspend fun atualizar(
        id: Long,
        cliente: ClienteRequest,
    ): Cliente =
        httpClient
            .put("$endPoint/$id") {
                contentType(ContentType.Application.Json)
                setBody(cliente)
            }.body()

    suspend fun excluir(id: Long) {
        httpClient.delete("$endPoint/$id")
    }
}
