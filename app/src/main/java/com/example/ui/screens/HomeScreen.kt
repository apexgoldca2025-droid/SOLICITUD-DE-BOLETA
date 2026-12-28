package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TipoBoleta
import com.example.ui.components.OghTitleLogo
import com.example.ui.components.OghWatermarkBackground
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.theme.VacationTeal

@Composable
fun HomeScreen(
    isAdmin: Boolean,
    onSelectTipo: (TipoBoleta) -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OghWatermarkBackground(
        modifier = modifier,
        watermarkAlpha = 0.20f,
        logoWidthFraction = 0.98f,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            // Único acceso al Panel Administrador: ícono pequeño de llave en la esquina superior derecha
            IconButton(
                onClick = onOpenAdminPanel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag("open_admin_key_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = if (isAdmin) {
                        stringResource(R.string.nav_admin_panel)
                    } else {
                        stringResource(R.string.nav_my_boletas)
                    },
                    tint = RoyalBlueDark.copy(alpha = 0.78f),
                    modifier = Modifier.size(22.dp),
                )
            }

            // Inicio limpio: SOLO logo OGH y dos botones (VACACIONES y PERMISO)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                OghTitleLogo(
                    contentDescription = stringResource(R.string.cd_app_emblem),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .testTag("home_title_logo"),
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { onSelectTipo(TipoBoleta.VACACIONES) },
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VacationTeal,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("select_vacaciones_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BeachAccess,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_vacaciones),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSelectTipo(TipoBoleta.PERMISO) },
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBluePrimary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("select_permiso_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AssignmentTurnedIn,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_permiso),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
