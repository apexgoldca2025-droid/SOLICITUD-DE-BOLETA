package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "belandrialfredo@gmail.com"
const val FREQUENT_THRESHOLD = 3

/**
 * Orden estricto por antigüedad militar + opción CIVIL al final.
 */
val GRADOS_ORDENADOS: List<String> = listOf(
    "CNEL",
    "TCNEL",
    "MY",
    "CAP",
    "PTTE",
    "TTE",
    "SS",
    "SA",
    "SM1",
    "SM2",
    "SM3",
    "S1",
    "S2",
    "CIVIL",
)

enum class TipoBoleta(val displayName: String) {
    VACACIONES("VACACIONES"),
    PERMISO("PERMISO"),
    ;

    companion object {
        fun fromRaw(raw: String): TipoBoleta =
            entries.firstOrNull { it.name == raw.uppercase() } ?: PERMISO
    }
}

@Keep
@IgnoreExtraProperties
data class Boleta(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tipo: String = "",
    val grado: String = "",
    val nombresApellidos: String = "",
    val cedula: String = "",
    val cargo: String = "",
    val fechaSalida: String = "",
    val cantidadDias: Long = 1L,
    val fechaLlegada: String = "",
    val direccion: String = "",
    val telefonoPersonal: String = "",
    val telefonoEmergencia: String = "",
    val registradoPorEmail: String = "",
    val procesada: Boolean = false,
    val procesadaAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class FrequentUserGroup(
    val cedula: String,
    val gradoReciente: String,
    val nombresApellidos: String,
    val totalRegistros: Int,
    val boletas: List<Boleta>,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
