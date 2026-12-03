@file:Suppress("ktlint:standard:function-naming")

package org.greenhouse.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import greenhouse.shared.generated.resources.Res
import greenhouse.shared.generated.resources.icon_ajuda
import greenhouse.shared.generated.resources.icon_avatar
import greenhouse.shared.generated.resources.icon_logout
import greenhouse.shared.generated.resources.icon_notificacao
import org.greenhouse.ui.theme.AppTypography
import org.greenhouse.ui.theme.GreenPrimary
import org.greenhouse.ui.theme.RedPrimary
import org.greenhouse.ui.theme.Surface
import org.greenhouse.ui.theme.TextPrimary
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeHeader(
    login: String,
    profile: String,
    onHelp: () -> Unit,
    onLogout: () -> Unit,
) {
    val typography = AppTypography()

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < 500.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MobileProfileMenu(login, profile)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HelpButton(onHelp, compact = true)
                    NotificationButton(compact = true)
                    LogoutButton(typography, onLogout, compact = true)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileSummary(login, profile, Modifier.weight(1f))
                HelpButton(onHelp)
                NotificationButton()
                LogoutButton(typography, onLogout)
            }
        }
    }
}

@Composable
private fun ProfileSummary(
    login: String,
    profile: String,
    modifier: Modifier = Modifier,
) {
    val typography = AppTypography()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(GreenPrimary),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.icon_avatar),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = login.ifBlank { "Usuário" },
                color = TextPrimary,
                style = typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = labelPerfilUsuario(profile),
                color = TextPrimary,
                style = typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MobileProfileMenu(
    login: String,
    profile: String,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Surface),
            contentPadding = PaddingValues(6.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.icon_avatar),
                contentDescription = "Perfil de ${login.ifBlank { "usuário" }}",
                modifier = Modifier.size(30.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            Row(
                modifier = Modifier.widthIn(min = 220.dp, max = 280.dp).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(GreenPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.icon_avatar),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column {
                    Text(
                        text = login.ifBlank { "Usuário" },
                        color = TextPrimary,
                        style = AppTypography().titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = labelPerfilUsuario(profile),
                        color = TextPrimary,
                        style = AppTypography().bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpButton(
    onHelp: () -> Unit,
    compact: Boolean = false,
) {
    HeaderIconButton(
        icon = Res.drawable.icon_ajuda,
        contentDescription = "Ajuda",
        onClick = onHelp,
        compact = compact,
    )
}

@Composable
private fun NotificationButton(compact: Boolean = false) {
    HeaderIconButton(
        icon = Res.drawable.icon_notificacao,
        contentDescription = "Notificações (em breve)",
        onClick = {},
        compact = compact,
    )
}

@Composable
private fun HeaderIconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    compact: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(if (compact) 40.dp else 48.dp),
        shape = RoundedCornerShape(if (compact) 12.dp else 14.dp),
        border = BorderStroke(1.dp, GreenPrimary),
        colors = ButtonDefaults.buttonColors(containerColor = Surface, contentColor = GreenPrimary),
        contentPadding = PaddingValues(if (compact) 8.dp else 10.dp),
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(if (compact) 22.dp else 26.dp),
        )
    }
}

@Composable
private fun LogoutButton(
    typography: androidx.compose.material3.Typography,
    onLogout: () -> Unit,
    compact: Boolean = false,
) {
    Button(
        onClick = onLogout,
        modifier = if (compact) Modifier.size(40.dp) else Modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
        border = BorderStroke(1.dp, RedPrimary.copy(alpha = 0.55f)),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFE5E5),
                contentColor = RedPrimary,
            ),
        contentPadding = if (compact) PaddingValues(8.dp) else PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.icon_logout),
                contentDescription = if (compact) "Sair" else null,
                modifier = Modifier.size(if (compact) 22.dp else 20.dp),
            )
            if (!compact) {
                Text("Sair", style = typography.titleMedium)
            }
        }
    }
}

internal fun labelPerfilUsuario(profile: String): String =
    when (profile.uppercase()) {
        "FUNCIONARIO" -> "Funcionário"
        "ADMIN" -> "Administrador"
        else -> profile
    }
