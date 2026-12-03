@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_cliente
import greenhouse.shared.generated.resources.icon_especie
import greenhouse.shared.generated.resources.icon_funcionario
import greenhouse.shared.generated.resources.icon_pedido
import greenhouse.shared.generated.resources.icon_produto
import greenhouse.shared.generated.resources.plants_home
import org.greenhouse.app.model.HomeMetricas
import org.greenhouse.app.viewmodel.HomeMetricasUiState
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.BackgroundBannerHome
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.Surface as CardSurface
import org.greenhouse.ui.theme.TextPrimary
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeMetricasBanner(
    estado: HomeMetricasUiState,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= 900.dp) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BackgroundBannerHome),
            ) {
                Column(
                    modifier = Modifier.weight(1.7f).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    TituloMetricas()
                    SubtituloMetricas()
                    CartoesMetricas(estado.metricas, estado.carregando, desktop = true)
                    EstadoErroMetricas(estado, onTentarNovamente)
                }
                Box(
                    modifier = Modifier.weight(0.65f).fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.plants_home),
                        contentDescription = "Plantas em vasos",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterEnd,
                    )
                }
            }
        } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(BackgroundBannerHome)
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TituloMetricas()
                SubtituloMetricas()
                CartoesMetricas(estado.metricas, estado.carregando)
                EstadoErroMetricas(estado, onTentarNovamente)
                Image(
                    painter = painterResource(Res.drawable.plants_home),
                    contentDescription = "Plantas em vasos",
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@Composable
private fun TituloMetricas() {
    Text(
        text = "Métricas",
        color = TextPrimary,
        style = AppTypography().titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SubtituloMetricas() {
    Text(
        text = "Acompanhe os principais números da sua floricultura.",
        color = TextPrimary,
        style = AppTypography().bodyMedium,
    )
}

@Composable
private fun CartoesMetricas(
    metricas: HomeMetricas?,
    carregando: Boolean,
    desktop: Boolean = false,
) {
    val valorPedidos = metricas?.quantidadePedidos?.toString() ?: if (carregando) "…" else "—"
    val valorProdutos = metricas?.quantidadeProdutos?.toString() ?: if (carregando) "…" else "—"
    val valorEspecies = metricas?.quantidadeEspecies?.toString() ?: if (carregando) "…" else "—"
    val valorClientes = metricas?.quantidadeClientes?.toString() ?: if (carregando) "…" else "—"

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val itens =
            listOf(
                MetricaCardData("Pedidos", valorPedidos, Res.drawable.icon_pedido),
                MetricaCardData("Produtos", valorProdutos, Res.drawable.icon_produto),
                MetricaCardData("Espécies", valorEspecies, Res.drawable.icon_especie),
                MetricaCardData("Clientes", valorClientes, Res.drawable.icon_cliente),
                MetricaCardData(
                    "Funcionários",
                    metricas?.quantidadeFuncionarios?.toString() ?: if (carregando) "…" else "N/D",
                    Res.drawable.icon_funcionario,
                ),
            )

        if (desktop || maxWidth >= 420.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itens.forEach { item ->
                    MetricaCard(item, Modifier.weight(1f), desktop = desktop)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itens.forEach { item ->
                    MetricaCard(item, Modifier.fillMaxWidth(), compact = true, desktop = desktop)
                }
            }
        }
    }
}

private data class MetricaCardData(
    val titulo: String,
    val valor: String,
    val icone: DrawableResource,
)

@Composable
private fun MetricaCard(
    item: MetricaCardData,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    desktop: Boolean = false,
) {
    Surface(
        modifier = modifier.heightIn(min = if (compact) 62.dp else 112.dp),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface.copy(alpha = 0.88f),
    ) {
        if (desktop) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(item.icone),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                )
                Column(
                    modifier = Modifier.padding(start = 8.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = item.valor,
                        color = GreenPrimary,
                        style = AppTypography().headlineSmall.copy(fontSize = 28.sp),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = item.titulo,
                        color = TextPrimary,
                        style = AppTypography().bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else if (compact) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(item.icone),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = item.titulo,
                    modifier = Modifier.weight(1f),
                    color = TextPrimary,
                    style = AppTypography().bodyMedium,
                )
                Text(
                    text = item.valor,
                    color = GreenPrimary,
                    style = AppTypography().titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            ) {
                Image(
                    painter = painterResource(item.icone),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = item.valor,
                    color = GreenPrimary,
                    style = AppTypography().headlineMedium.copy(fontSize = 32.sp),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = item.titulo,
                    color = TextPrimary,
                    style = AppTypography().bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun EstadoErroMetricas(
    estado: HomeMetricasUiState,
    onTentarNovamente: () -> Unit,
) {
    estado.mensagemErro?.let { erro ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = erro,
                color = TextPrimary,
                style = AppTypography().bodySmall,
            )
            Button(
                onClick = onTentarNovamente,
                enabled = !estado.carregando,
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text("Tentar novamente", style = AppTypography().labelMedium)
            }
        }
    }
}
