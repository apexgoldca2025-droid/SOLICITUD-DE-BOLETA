package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Boleta
import com.example.data.BoletaValidator
import com.example.data.TipoBoleta
import com.example.ui.theme.BorderCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.FrequentContainer
import com.example.ui.theme.FrequentCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PermissionAmber
import com.example.ui.theme.PermissionContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VacationContainer
import com.example.ui.theme.VacationTeal

@Composable
fun BoletaCard(
    boleta: Boleta,
    isDeleting: Boolean,
    isMarking: Boolean = false,
    showFrequentCount: Int? = null,
    onToggleListo: (Boleta) -> Unit = {},
    onCopy: (Boleta) -> Unit,
    onDeleteRequest: (Boleta) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDone = boleta.procesada
    val tipo = TipoBoleta.fromRaw(boleta.tipo)

    // Muted gray palette when admin has already marked the boleta as LISTO
    val grayBg = Color(0xFFE2E8F0)
    val grayStripBg = Color(0xFFCBD5E1).copy(alpha = 0.55f)
    val grayText = Color(0xFF64748B)
    val graySubText = Color(0xFF94A3B8)

    val cardBg = if (isDone) Color(0xFFF1F5F9).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.88f)
    val cardBorder = if (isDone) Color(0xFFCBD5E1) else BorderCard
    val primaryTextColor = if (isDone) grayText else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDone) graySubText else MaterialTheme.colorScheme.onSurfaceVariant
    val badgeBg = if (isDone) grayBg else if (tipo == TipoBoleta.VACACIONES) VacationContainer else PermissionContainer
    val badgeFg = if (isDone) grayText else if (tipo == TipoBoleta.VACACIONES) VacationTeal else PermissionAmber
    val rankBg = if (isDone) Color(0xFF94A3B8) else RoyalBlueDark
    val stripBg = if (isDone) grayStripBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val daysBg = if (isDone) grayBg else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    val daysFg = if (isDone) grayText else MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        tonalElevation = 0.dp,
        shadowElevation = if (isDone) 0.dp else 2.dp,
        border = BorderStroke(1.dp, cardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row: Type badge + Rank + Done / Frequent badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                    ) {
                        Text(
                            text = tipo.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = rankBg,
                    ) {
                        Text(
                            text = boleta.grado,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    if (isDone) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFCBD5E1),
                        ) {
                            Text(
                                text = "LISTO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                if (showFrequentCount != null && showFrequentCount >= 3) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDone) grayBg else FrequentContainer,
                    ) {
                        Text(
                            text = "$showFrequentCount REG.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDone) grayText else FrequentCrimson,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Name & Cédula
            Text(
                text = boleta.nombresApellidos,
                style = MaterialTheme.typography.titleMedium,
                color = primaryTextColor,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "C.I.: ${boleta.cedula}",
                style = MaterialTheme.typography.labelSmall,
                color = secondaryTextColor,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dates Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(stripBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_salida_short),
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryTextColor,
                    )
                    Text(
                        text = BoletaValidator.formatIsoForDisplay(boleta.fechaSalida),
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryTextColor,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = daysBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = daysFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${boleta.cantidadDias} DÍAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = daysFg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = stringResource(R.string.label_llegada_short),
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryTextColor,
                    )
                    Text(
                        text = BoletaValidator.formatIsoForDisplay(boleta.fechaLlegada),
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryTextColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Detailed metadata rows
            DetailInfoRow(
                icon = Icons.Rounded.WorkOutline,
                label = "CARGO",
                value = boleta.cargo,
                valueColor = primaryTextColor,
                labelColor = secondaryTextColor,
            )
            Spacer(modifier = Modifier.height(6.dp))
            DetailInfoRow(
                icon = Icons.Rounded.LocationOn,
                label = "DIRECCIÓN",
                value = boleta.direccion,
                valueColor = primaryTextColor,
                labelColor = secondaryTextColor,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    DetailInfoRow(
                        icon = Icons.Rounded.Phone,
                        label = "TEL. PERSONAL",
                        value = boleta.telefonoPersonal,
                        isMono = true,
                        valueColor = primaryTextColor,
                        labelColor = secondaryTextColor,
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    DetailInfoRow(
                        icon = Icons.Rounded.PhoneInTalk,
                        label = "EMERGENCIA",
                        value = boleta.telefonoEmergencia,
                        isMono = true,
                        valueColor = primaryTextColor,
                        labelColor = secondaryTextColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = if (isDone) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Server Registration Timestamp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = secondaryTextColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "REGISTRO: ${BoletaValidator.formatServerTimestamp(boleta.createdAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Green LISTO Button (turns all data gray once clicked)
            if (isDone) {
                OutlinedButton(
                    onClick = { onToggleListo(boleta) },
                    enabled = !isMarking,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(0xFF94A3B8)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFE2E8F0),
                        contentColor = Color(0xFF475569),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("listo_boleta_${boleta.id}"),
                ) {
                    if (isMarking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFF475569),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Boleta procesada",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LISTO (YA USADA)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Button(
                    onClick = { onToggleListo(boleta) },
                    enabled = !isMarking,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("listo_boleta_${boleta.id}"),
                ) {
                    if (isMarking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Marcar boleta como lista",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LISTO",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary Actions: Copy & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onCopy(boleta) },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (isDone) Color(0xFFCBD5E1) else BorderHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isDone) Color(0xFFF8FAFC) else Color.White,
                        contentColor = if (isDone) grayText else RoyalBlueDark,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_boleta_${boleta.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_boleta),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_copy),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                OutlinedButton(
                    onClick = { onDeleteRequest(boleta) },
                    enabled = !isDeleting,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (isDone) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isDone) Color(0xFFF8FAFC) else Color.White,
                        contentColor = if (isDone) grayText else MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("delete_boleta_${boleta.id}"),
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = if (isDone) grayText else MaterialTheme.colorScheme.error,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_boleta),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_delete),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    isMono: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = labelColor,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
            )
            Text(
                text = value,
                style = if (isMono) {
                    MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily)
                } else {
                    MaterialTheme.typography.bodySmall
                },
                color = valueColor,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
