package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Boleta
import com.example.data.BoletaRepository
import com.example.data.BoletaValidator
import com.example.data.FREQUENT_THRESHOLD
import com.example.data.FrequentUserGroup
import com.example.data.GRADOS_ORDENADOS
import com.example.data.TipoBoleta
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoletaFormState(
    val tipo: TipoBoleta = TipoBoleta.PERMISO,
    val grado: String = "",
    val nombresApellidos: String = "",
    val cedula: String = "",
    val cargo: String = "",
    val fechaSalidaIso: String = BoletaValidator.todayIso(),
    val cantidadDiasText: String = "1",
    val fechaLlegadaIso: String = BoletaValidator.calculateFechaLlegada(BoletaValidator.todayIso(), 1),
    val direccion: String = "",
    val telefonoPersonal: String = "",
    val telefonoEmergencia: String = "",
    val hasAttemptedSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val lastSubmittedBoleta: Boleta? = null,
    val gradoError: String? = null,
    val nombresError: String? = null,
    val cedulaError: String? = null,
    val cargoError: String? = null,
    val fechaSalidaError: String? = null,
    val diasError: String? = null,
    val direccionError: String? = null,
    val telefonoPersonalError: String? = null,
    val telefonoEmergenciaError: String? = null,
)

class BoletaViewModel(
    private val repository: BoletaRepository,
    val currentUserId: String,
    val isAdmin: Boolean,
) : ViewModel() {

    val boletasState: StateFlow<UiState<List<Boleta>>> =
        repository.observeBoletas(currentUserId, isAdmin)
            .map<List<Boleta>, UiState<List<Boleta>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing boletas", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Error al cargar los registros."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _formState = MutableStateFlow(BoletaFormState())
    val formState: StateFlow<BoletaFormState> = _formState.asStateFlow()

    private val _deleteMessage = MutableStateFlow<String?>(null)
    val deleteMessage: StateFlow<String?> = _deleteMessage.asStateFlow()

    private val _isDeletingId = MutableStateFlow<String?>(null)
    val isDeletingId: StateFlow<String?> = _isDeletingId.asStateFlow()

    private val _isMarkingId = MutableStateFlow<String?>(null)
    val isMarkingId: StateFlow<String?> = _isMarkingId.asStateFlow()

    fun startNewForm(tipo: TipoBoleta) {
        val today = BoletaValidator.todayIso()
        _formState.value = BoletaFormState(
            tipo = tipo,
            fechaSalidaIso = today,
            cantidadDiasText = "1",
            fechaLlegadaIso = BoletaValidator.calculateFechaLlegada(today, 1),
        )
    }

    fun onGradoSelected(grado: String) {
        if (grado !in GRADOS_ORDENADOS) return
        _formState.update { state ->
            state.copy(
                grado = grado,
                gradoError = if (state.hasAttemptedSubmit) BoletaValidator.validateGrado(grado) else null,
                submitError = null,
            )
        }
    }

    fun onNombresChanged(raw: String) {
        val normalized = BoletaValidator.normalizeNameInput(raw).take(120)
        _formState.update { state ->
            state.copy(
                nombresApellidos = normalized,
                nombresError = if (state.hasAttemptedSubmit) BoletaValidator.validateNombres(normalized) else null,
                submitError = null,
            )
        }
    }

    fun onCedulaChanged(raw: String) {
        val normalized = BoletaValidator.normalizeDigitsOnly(raw, 10)
        _formState.update { state ->
            state.copy(
                cedula = normalized,
                cedulaError = if (state.hasAttemptedSubmit) BoletaValidator.validateCedula(normalized) else null,
                submitError = null,
            )
        }
    }

    fun onCargoChanged(raw: String) {
        val normalized = BoletaValidator.normalizeUpperText(raw, 100)
        _formState.update { state ->
            state.copy(
                cargo = normalized,
                cargoError = if (state.hasAttemptedSubmit) BoletaValidator.validateCargo(normalized) else null,
                submitError = null,
            )
        }
    }

    fun onFechaSalidaSelected(isoDate: String) {
        _formState.update { state ->
            val dias = state.cantidadDiasText.toIntOrNull()?.takeIf { it in 1..365 }
            val llegada = if (dias != null) BoletaValidator.calculateFechaLlegada(isoDate, dias) else ""
            state.copy(
                fechaSalidaIso = isoDate,
                fechaLlegadaIso = llegada,
                fechaSalidaError = if (state.hasAttemptedSubmit) BoletaValidator.validateFechaIso(isoDate) else null,
                submitError = null,
            )
        }
    }

    fun onCantidadDiasChanged(raw: String) {
        val normalized = BoletaValidator.normalizeDigitsOnly(raw, 3)
        val dias = normalized.toIntOrNull()?.takeIf { it in 1..365 }
        _formState.update { state ->
            val llegada = if (dias != null) {
                BoletaValidator.calculateFechaLlegada(state.fechaSalidaIso, dias)
            } else {
                ""
            }
            state.copy(
                cantidadDiasText = normalized,
                fechaLlegadaIso = llegada,
                diasError = if (state.hasAttemptedSubmit) BoletaValidator.validateDias(normalized) else null,
                submitError = null,
            )
        }
    }

    fun stepDias(delta: Int) {
        val current = _formState.value.cantidadDiasText.toIntOrNull() ?: 1
        val next = (current + delta).coerceIn(1, 365)
        onCantidadDiasChanged(next.toString())
    }

    fun onDireccionChanged(raw: String) {
        val normalized = BoletaValidator.normalizeUpperText(raw, 200)
        _formState.update { state ->
            state.copy(
                direccion = normalized,
                direccionError = if (state.hasAttemptedSubmit) BoletaValidator.validateDireccion(normalized) else null,
                submitError = null,
            )
        }
    }

    fun onTelefonoPersonalChanged(raw: String) {
        val normalized = BoletaValidator.normalizeDigitsOnly(raw, 15)
        _formState.update { state ->
            state.copy(
                telefonoPersonal = normalized,
                telefonoPersonalError = when {
                    normalized.isEmpty() -> if (state.hasAttemptedSubmit) BoletaValidator.validateTelefono(normalized) else null
                    else -> BoletaValidator.validateTelefono(normalized)
                },
                submitError = null,
            )
        }
    }

    fun onTelefonoEmergenciaChanged(raw: String) {
        val normalized = BoletaValidator.normalizeDigitsOnly(raw, 15)
        _formState.update { state ->
            state.copy(
                telefonoEmergencia = normalized,
                telefonoEmergenciaError = when {
                    normalized.isEmpty() -> if (state.hasAttemptedSubmit) BoletaValidator.validateTelefono(normalized) else null
                    else -> BoletaValidator.validateTelefono(normalized)
                },
                submitError = null,
            )
        }
    }

    fun submitForm() {
        val current = _formState.value
        if (current.isSubmitting) return

        val gradoErr = BoletaValidator.validateGrado(current.grado)
        val nombresErr = BoletaValidator.validateNombres(current.nombresApellidos)
        val cedulaErr = BoletaValidator.validateCedula(current.cedula)
        val cargoErr = BoletaValidator.validateCargo(current.cargo)
        val fechaErr = BoletaValidator.validateFechaIso(current.fechaSalidaIso)
        val diasErr = BoletaValidator.validateDias(current.cantidadDiasText)
        val direccionErr = BoletaValidator.validateDireccion(current.direccion)
        val telPersErr = BoletaValidator.validateTelefono(current.telefonoPersonal)
        val telEmergErr = BoletaValidator.validateTelefono(current.telefonoEmergencia)

        val hasErrors = listOf(
            gradoErr,
            nombresErr,
            cedulaErr,
            cargoErr,
            fechaErr,
            diasErr,
            direccionErr,
            telPersErr,
            telEmergErr,
        ).any { it != null }

        if (hasErrors) {
            _formState.update {
                it.copy(
                    hasAttemptedSubmit = true,
                    gradoError = gradoErr,
                    nombresError = nombresErr,
                    cedulaError = cedulaErr,
                    cargoError = cargoErr,
                    fechaSalidaError = fechaErr,
                    diasError = diasErr,
                    direccionError = direccionErr,
                    telefonoPersonalError = telPersErr,
                    telefonoEmergenciaError = telEmergErr,
                    submitError = "Revisa los campos marcados en rojo. Todos son estrictamente obligatorios.",
                )
            }
            return
        }

        val diasInt = current.cantidadDiasText.trim().toInt()
        val fechaLlegada = BoletaValidator.calculateFechaLlegada(current.fechaSalidaIso, diasInt)
        if (fechaLlegada.isBlank()) {
            _formState.update {
                it.copy(submitError = "No se pudo calcular la fecha de llegada. Verifica los datos.")
            }
            return
        }

        _formState.update { it.copy(isSubmitting = true, submitError = null) }

        viewModelScope.launch {
            val result = repository.createBoleta(
                tipo = current.tipo,
                grado = current.grado,
                nombresApellidos = current.nombresApellidos,
                cedula = current.cedula,
                cargo = current.cargo,
                fechaSalida = current.fechaSalidaIso,
                cantidadDias = diasInt,
                fechaLlegada = fechaLlegada,
                direccion = current.direccion,
                telefonoPersonal = current.telefonoPersonal,
                telefonoEmergencia = current.telefonoEmergencia,
            )

            result.fold(
                onSuccess = { docId ->
                    val saved = Boleta(
                        id = docId,
                        userId = currentUserId,
                        tipo = current.tipo.name,
                        grado = current.grado,
                        nombresApellidos = current.nombresApellidos.trim().replace(Regex("\\s+"), " "),
                        cedula = current.cedula.trim(),
                        cargo = current.cargo.trim(),
                        fechaSalida = current.fechaSalidaIso,
                        cantidadDias = diasInt.toLong(),
                        fechaLlegada = fechaLlegada,
                        direccion = current.direccion.trim(),
                        telefonoPersonal = current.telefonoPersonal.trim(),
                        telefonoEmergencia = current.telefonoEmergencia.trim(),
                    )
                    _formState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = null,
                            lastSubmittedBoleta = saved,
                        )
                    }
                },
                onFailure = { error ->
                    _formState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = error.localizedMessage ?: "No se pudo guardar la solicitud. Intenta de nuevo.",
                        )
                    }
                },
            )
        }
    }

    fun dismissSuccessDialog() {
        _formState.update { it.copy(lastSubmittedBoleta = null) }
    }

    fun toggleBoletaListo(boleta: Boleta) {
        if (!isAdmin || boleta.id.isBlank() || _isMarkingId.value != null) return
        val next = !boleta.procesada
        _isMarkingId.value = boleta.id
        viewModelScope.launch {
            val result = repository.markBoletaProcesada(boleta.id, next)
            _isMarkingId.value = null
            result.fold(
                onSuccess = {
                    _deleteMessage.value = if (next) {
                        "Boleta marcada como lista."
                    } else {
                        "Boleta desmarcada como pendiente."
                    }
                },
                onFailure = { error ->
                    _deleteMessage.value = "Error al actualizar estado: ${error.localizedMessage ?: "Intenta nuevamente."}"
                },
            )
        }
    }

    fun deleteBoleta(boleta: Boleta) {
        if (boleta.id.isBlank() || _isDeletingId.value != null) return
        _isDeletingId.value = boleta.id
        viewModelScope.launch {
            val result = repository.deleteBoleta(boleta.id)
            _isDeletingId.value = null
            result.fold(
                onSuccess = {
                    _deleteMessage.value = "Registro eliminado correctamente."
                },
                onFailure = { error ->
                    _deleteMessage.value = "Error al eliminar: ${error.localizedMessage ?: "Intenta nuevamente."}"
                },
            )
        }
    }

    fun clearDeleteMessage() {
        _deleteMessage.value = null
    }

    companion object {
        private const val TAG = "BoletaVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        /**
         * Agrupa automáticamente por cédula a toda persona con 3 o más registros.
         */
        fun buildFrequentGroups(boletas: List<Boleta>): List<FrequentUserGroup> =
            boletas
                .groupBy { it.cedula }
                .filter { (_, list) -> list.size >= FREQUENT_THRESHOLD }
                .map { (cedula, list) ->
                    val sorted = list.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    val latest = sorted.first()
                    FrequentUserGroup(
                        cedula = cedula,
                        gradoReciente = latest.grado,
                        nombresApellidos = latest.nombresApellidos,
                        totalRegistros = sorted.size,
                        boletas = sorted,
                    )
                }
                .sortedByDescending { it.totalRegistros }
    }
}
