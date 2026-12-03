package org.greenhouse.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.greenhouse.app.model.HomeMetricas
import org.greenhouse.app.repository.HomeMetricasRepositorioRemoto
import org.greenhouse.app.repository.mensagemDeErro

data class HomeMetricasUiState(
    val metricas: HomeMetricas? = null,
    val carregando: Boolean = false,
    val mensagemErro: String? = null,
)

class HomeMetricasViewModel(
    private val repositorio: HomeMetricasRepositorioRemoto,
) : ViewModel() {
    var estado by mutableStateOf(HomeMetricasUiState())
        private set

    fun carregar(perfil: String) {
        if (estado.carregando) return

        viewModelScope.launch {
            estado = estado.copy(carregando = true, mensagemErro = null)
            try {
                estado =
                    estado.copy(
                        metricas = repositorio.carregar(incluirFuncionarios = perfil.equals("ADMIN", ignoreCase = true)),
                    )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                estado =
                    estado.copy(
                        mensagemErro = mensagemDeErro(exception, "Não foi possível carregar as métricas da Home."),
                    )
            } finally {
                estado = estado.copy(carregando = false)
            }
        }
    }
}
