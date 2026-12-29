package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Boleta
import com.example.data.FrequentUserGroup
import com.example.data.TipoBoleta
import com.example.data.UiState
import com.example.ui.BoletaViewModel
import com.example.ui.components.BoletaCard
import com.example.ui.components.OghWatermarkBackground
import com.example.ui.theme.FrequentContainer
import com.example.ui.theme.FrequentCrimson
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyPrimary

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    boletasState: UiState<List<Boleta>>,
    isDeletingId: String?,
    isMarkingId: String? = null,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onToggleListo: (Boleta) -> Unit = {},
    onDeleteBoleta: (Boleta) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTipoFilter by remember { mutableStateOf<TipoBoleta?>(null) }
    var boletaPendingDelete by remember { mutableStateOf<Boleta?>(null) }

    OghWatermarkBackground(
        modifier = modifier,
        watermarkAlpha = 0.16f,
        logoWidthFraction = 0.96f,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        // Clean white Header Bar with Back button and discreet Sign Out
        Surface(
            color = Color.White.copy(alpha = 0.94f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = com.example.ui.theme.RoyalBlueDark,
                        )
                    }
                    Column {
                        Text(
                            text = if (isAdmin) "Panel Administrador" else "Mis Solicitudes",
                            style = MaterialTheme.typography.headlineSmall,
                            color = com.example.ui.theme.RoyalBlueDark,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = com.example.ui.theme.MintPillBg,
                        ) {
                            Text(
                                text = if (isAdmin) {
                                    "Frecuentes 3+ · Copiar · Eliminar"
                                } else {
                                    "Tus registros · Servidor"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.MintPillText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("admin_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        tint = com.example.ui.theme.RoyalBlueDark,
                    )
                }
            }
        }

        when (boletasState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando registros de la nube...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.widthIn(max = 460.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Error de conexión",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = boletasState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                val allBoletas = boletasState.data
                val countsByCedula = remember(allBoletas) {
                    allBoletas.groupingBy { it.cedula }.eachCount()
                }
                val frequentGroups = remember(allBoletas) {
                    BoletaViewModel.buildFrequentGroups(allBoletas)
                }

                val filteredBoletas = remember(allBoletas, searchQuery, selectedTipoFilter) {
                    val q = searchQuery.trim().uppercase()
                    allBoletas.filter { b ->
                        val matchesTipo = selectedTipoFilter == null ||
                            b.tipo.equals(selectedTipoFilter!!.name, ignoreCase = true)
                        val matchesQuery = q.isEmpty() ||
                            b.nombresApellidos.contains(q) ||
                            b.cedula.contains(q) ||
                            b.grado.contains(q) ||
                            b.cargo.contains(q)
                        matchesTipo && matchesQuery
                    }
                }

                val filteredFrequent = remember(frequentGroups, searchQuery) {
                    val q = searchQuery.trim().uppercase()
                    frequentGroups.filter { g ->
                        q.isEmpty() ||
                            g.nombresApellidos.contains(q) ||
                            g.cedula.contains(q) ||
                            g.gradoReciente.contains(q)
                    }
                }

                // Tabs: Todas vs Frecuentes (3+)
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "TODAS (${allBoletas.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        modifier = Modifier.testTag("tab_all_boletas"),
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "FRECUENTES 3+",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (frequentGroups.isNotEmpty()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = FrequentCrimson,
                                    ) {
                                        Text(
                                            text = frequentGroups.size.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("tab_frequent_boletas"),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                ) {
                    // Search + Filter Row
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar por nombre, cédula o grado...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Limpiar búsqueda")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("admin_search_input"),
                    )

                    if (selectedTab == 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedTipoFilter == null,
                                onClick = { selectedTipoFilter = null },
                                label = { Text("TODOS") },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            )
                            TipoBoleta.entries.forEach { tipo ->
                                FilterChip(
                                    selected = selectedTipoFilter == tipo,
                                    onClick = {
                                        selectedTipoFilter = if (selectedTipoFilter == tipo) null else tipo
                                    },
                                    label = { Text(tipo.displayName) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (filteredBoletas.isEmpty()) {
                            EmptyStateBox(
                                title = "Sin registros para mostrar",
                                subtitle = "Las nuevas boletas de permiso y vacaciones aparecerán aquí automáticamente.",
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(filteredBoletas, key = { it.id }) { boleta ->
                                    BoletaCard(
                                        boleta = boleta,
                                        isDeleting = isDeletingId == boleta.id,
                                        isMarking = isMarkingId == boleta.id,
                                        showFrequentCount = countsByCedula[boleta.cedula],
                                        onToggleListo = onToggleListo,
                                        onCopy = { selected ->
                                            copyTextToClipboard(context, selected)
                                            onShowMessage("Datos copiados al portapapeles")
                                        },
                                        onDeleteRequest = { selected ->
                                            boletaPendingDelete = selected
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        // FRECUENTES (3+ registros agrupados en una sola pestaña)
                        if (filteredFrequent.isEmpty()) {
                            EmptyStateBox(
                                title = "Sin usuarios frecuentes (3+)",
                                subtitle = "Cuando una misma cédula acumule 3 o más salidas, se agrupará automáticamente en esta pestaña para facilitar su revisión.",
                                icon = Icons.Rounded.Group,
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(filteredFrequent, key = { it.cedula }) { group ->
                                    FrequentGroupCard(
                                        group = group,
                                        isDeletingId = isDeletingId,
                                        isMarkingId = isMarkingId,
                                        onToggleListo = onToggleListo,
                                        onCopy = { selected ->
                                            copyTextToClipboard(context, selected)
                                            onShowMessage("Datos copiados al portapapeles")
                                        },
                                        onDeleteRequest = { selected ->
                                            boletaPendingDelete = selected
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    // Delete Confirmation Dialog (only deletion allowed)
    val toDelete = boletaPendingDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { boletaPendingDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = {
                Text(
                    text = "Eliminar registro",
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Text(
                    text = "¿Confirmas eliminar definitivamente la boleta de ${toDelete.tipo} de ${toDelete.grado} ${toDelete.nombresApellidos} (C.I.: ${toDelete.cedula})? Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBoleta(toDelete)
                        boletaPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_button"),
                ) {
                    Text("ELIMINAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { boletaPendingDelete = null }) {
                    Text("CANCELAR")
                }
            },
        )
    }
}

@Composable
private fun FrequentGroupCard(
    group: FrequentUserGroup,
    isDeletingId: String?,
    isMarkingId: String?,
    onToggleListo: (Boleta) -> Unit,
    onCopy: (Boleta) -> Unit,
    onDeleteRequest: (Boleta) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, FrequentCrimson.copy(alpha = 0.45f)),
        shadowElevation = 2.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FrequentContainer.copy(alpha = 0.4f))
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FrequentCrimson,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = group.totalRegistros.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = "SALIDAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${group.gradoReciente} ${group.nombresApellidos}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "C.I.: ${group.cedula}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Ocultar registros" else "Ver registros",
                    tint = FrequentCrimson,
                    modifier = Modifier.size(28.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    group.boletas.forEach { boleta ->
                        BoletaCard(
                            boleta = boleta,
                            isDeleting = isDeletingId == boleta.id,
                            isMarking = isMarkingId == boleta.id,
                            onToggleListo = onToggleListo,
                            onCopy = onCopy,
                            onDeleteRequest = onDeleteRequest,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateBox(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.Inbox,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
