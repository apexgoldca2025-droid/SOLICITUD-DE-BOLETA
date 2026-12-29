package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Boleta
import com.example.data.BoletaValidator
import com.example.data.GRADOS_ORDENADOS
import com.example.data.TipoBoleta
import com.example.ui.BoletaFormState
import com.example.ui.components.OghWatermarkBackground
import com.example.ui.theme.BorderCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.MintPillBg
import com.example.ui.theme.MintPillText
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.theme.RoyalBlueSoft
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VacationTeal
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoletaFormScreen(
    state: BoletaFormState,
    onBack: () -> Unit,
    onGradoSelected: (String) -> Unit,
    onNombresChanged: (String) -> Unit,
    onCedulaChanged: (String) -> Unit,
    onCargoChanged: (String) -> Unit,
    onFechaSalidaSelected: (String) -> Unit,
    onCantidadDiasChanged: (String) -> Unit,
    onStepDias: (Int) -> Unit,
    onDireccionChanged: (String) -> Unit,
    onTelefonoPersonalChanged: (String) -> Unit,
    onTelefonoEmergenciaChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSuccessDismissAndHome: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val primaryActionColor = if (state.tipo == TipoBoleta.VACACIONES) VacationTeal else RoyalBluePrimary
    val fieldShape = RoundedCornerShape(12.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = primaryActionColor,
        unfocusedBorderColor = BorderHairline,
        focusedLabelColor = primaryActionColor,
        focusedContainerColor = Color.White.copy(alpha = 0.68f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.44f),
    )

    var showDatePicker by remember { mutableStateOf(false) }
    var gradoMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.White,
        topBar = {
            // Clean white top header matching reference screenshot
            Surface(
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.tipo == TipoBoleta.VACACIONES) "Vacaciones" else "Permiso",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold,
                    )

                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BorderHairline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.85f),
                            contentColor = RoyalBlueDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("form_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Volver",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        OghWatermarkBackground(
            modifier = Modifier.padding(innerPadding),
            watermarkAlpha = 0.28f,
            logoWidthFraction = 0.96f,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    // UN SOLO CUADRO UNIFICADO semitransparente para que se vea el logo de fondo
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.54f),
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, BorderCard.copy(alpha = 0.9f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Title only (no mint pill badge)
                            Text(
                                text = "Solicitud de ${if (state.tipo == TipoBoleta.VACACIONES) "Vacaciones" else "Permiso"}",
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )

                            // 1. GRADO (solo barra desplegable, sin chips ni etiqueta extra)
                            ExposedDropdownMenuBox(
                                expanded = gradoMenuExpanded,
                                onExpandedChange = { gradoMenuExpanded = !gradoMenuExpanded },
                            ) {
                                OutlinedTextField(
                                    value = state.grado,
                                    onValueChange = {},
                                    readOnly = true,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    label = { Text(stringResource(R.string.field_grado)) },
                                    placeholder = { Text("SELECCIONE GRADO") },
                                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradoMenuExpanded)
                                    },
                                    isError = state.gradoError != null,
                                    supportingText = state.gradoError?.let { err -> { Text(err) } },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .testTag("grado_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = gradoMenuExpanded,
                                    onDismissRequest = { gradoMenuExpanded = false },
                                ) {
                                    GRADOS_ORDENADOS.forEach { grado ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (grado == "CIVIL") "CIVIL (PERSONAL CIVIL)" else grado,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            },
                                            onClick = {
                                                onGradoSelected(grado)
                                                gradoMenuExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            // 2. NOMBRES Y APELLIDOS
                            OutlinedTextField(
                                value = state.nombresApellidos,
                                onValueChange = onNombresChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_nombres)) },
                                placeholder = { Text("EJ: CARLOS EDUARDO MENDOZA RUIZ") },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    keyboardType = KeyboardType.Text,
                                ),
                                isError = state.nombresError != null,
                                supportingText = state.nombresError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_nombres"),
                            )

                            // 3. CÉDULA
                            OutlinedTextField(
                                value = state.cedula,
                                onValueChange = onCedulaChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_cedula)) },
                                placeholder = { Text("EJ: 18456789") },
                                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = state.cedulaError != null,
                                supportingText = state.cedulaError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_cedula"),
                            )

                            // 4. CARGO QUE DESEMPEÑA
                            OutlinedTextField(
                                value = state.cargo,
                                onValueChange = onCargoChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_cargo)) },
                                placeholder = { Text("EJ: JEFE DE LOGÍSTICA") },
                                leadingIcon = { Icon(Icons.Rounded.WorkOutline, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    keyboardType = KeyboardType.Text,
                                ),
                                isError = state.cargoError != null,
                                supportingText = state.cargoError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_cargo"),
                            )

                            // 5. FECHA DE SALIDA (D) centrada en su cuadro
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(fieldShape)
                                    .clickable { showDatePicker = true }
                                    .testTag("btn_fecha_salida"),
                                shape = fieldShape,
                                border = BorderStroke(
                                    1.dp,
                                    if (state.fechaSalidaError != null) MaterialTheme.colorScheme.error
                                    else BorderHairline,
                                ),
                                color = Color.White.copy(alpha = 0.46f),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = primaryActionColor,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.field_fecha_salida),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    Text(
                                        text = BoletaValidator.formatIsoForDisplay(state.fechaSalidaIso),
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            // 6. CANTIDAD DE DÍAS stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IconButton(
                                    onClick = { onStepDias(-1) },
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .testTag("dias_minus_button"),
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Restar día", tint = TextPrimary)
                                }

                                OutlinedTextField(
                                    value = state.cantidadDiasText,
                                    onValueChange = onCantidadDiasChanged,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    label = { Text(stringResource(R.string.field_dias)) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    isError = state.diasError != null,
                                    supportingText = state.diasError?.let { err -> { Text(err) } },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_dias"),
                                )

                                IconButton(
                                    onClick = { onStepDias(1) },
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .testTag("dias_plus_button"),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Sumar día", tint = TextPrimary)
                                }
                            }

                            // 7. FECHA DE LLEGADA (H) centrada en su cuadro
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MintPillBg.copy(alpha = 0.72f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "FECHA DE LLEGADA (H)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintPillText,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = if (state.fechaLlegadaIso.isNotBlank()) {
                                            BoletaValidator.formatIsoForDisplay(state.fechaLlegadaIso)
                                        } else {
                                            "--/--/----"
                                        },
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                        color = MintPillText,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            // 8. DIRECCIÓN
                            OutlinedTextField(
                                value = state.direccion,
                                onValueChange = onDireccionChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_direccion)) },
                                placeholder = { Text("EJ: AV. BOLÍVAR EDIF. 4 APTO. 12B") },
                                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                                minLines = 2,
                                maxLines = 3,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    keyboardType = KeyboardType.Text,
                                ),
                                isError = state.direccionError != null,
                                supportingText = state.direccionError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_direccion"),
                            )

                            // 9. TELÉFONO PERSONAL
                            OutlinedTextField(
                                value = state.telefonoPersonal,
                                onValueChange = onTelefonoPersonalChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_tel_personal)) },
                                placeholder = { Text("EJ: 04141234567") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = state.telefonoPersonalError != null,
                                supportingText = state.telefonoPersonalError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_tel_personal"),
                            )

                            // 10. TELÉFONO DE EMERGENCIA
                            OutlinedTextField(
                                value = state.telefonoEmergencia,
                                onValueChange = onTelefonoEmergenciaChanged,
                                shape = fieldShape,
                                colors = fieldColors,
                                label = { Text(stringResource(R.string.field_tel_emergencia)) },
                                placeholder = { Text("EJ: 04247654321") },
                                leadingIcon = { Icon(Icons.Rounded.PhoneInTalk, contentDescription = null) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = state.telefonoEmergenciaError != null,
                                supportingText = state.telefonoEmergenciaError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_tel_emergencia"),
                            )

                            if (state.submitError != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = state.submitError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // PRIMARY SUBMIT BUTTON (matching reference screenshot's solid royal-blue "Guardar")
                            Button(
                                onClick = onSubmit,
                                enabled = !state.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryActionColor,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("submit_boleta_button"),
                            ) {
                                if (state.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Enviando...",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                } else {
                                    Text(
                                        text = "Enviar Solicitud",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = BoletaValidator.isoToMillisUtc(state.fechaSalidaIso)
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onFechaSalidaSelected(BoletaValidator.millisToIsoUtc(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Success Confirmation Dialog
    val submitted = state.lastSubmittedBoleta
    if (submitted != null) {
        AlertDialog(
            onDismissRequest = onSuccessDismissAndHome,
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SuccessContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(38.dp),
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.success_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = TextPrimary,
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.success_dialog_message),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceSubtle,
                        border = BorderStroke(1.dp, BorderCard),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${submitted.grado} ${submitted.nombresApellidos}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "C.I.: ${submitted.cedula} · ${submitted.tipo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "DEL ${BoletaValidator.formatIsoForDisplay(submitted.fechaSalida)} AL ${BoletaValidator.formatIsoForDisplay(submitted.fechaLlegada)} (${submitted.cantidadDias} DÍAS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintPillText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onSuccessDismissAndHome,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    modifier = Modifier.testTag("success_done_button"),
                ) {
                    Text("Entendido")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        copyTextToClipboard(context, submitted)
                        scope.launch {
                            snackbarHostState.showSnackbar("Comprobante copiado al portapapeles")
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BorderHairline),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copiar")
                }
            },
        )
    }
}

internal fun copyTextToClipboard(context: Context, boleta: Boleta) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val text = BoletaValidator.formatForClipboard(boleta)
    val clip = ClipData.newPlainText("Boleta ${boleta.cedula}", text)
    clipboard.setPrimaryClip(clip)
}
