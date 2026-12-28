package com.example.data

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Validación, normalización a MAYÚSCULAS, cálculo de fechas (API 24+) y formateo para portapapeles.
 */
object BoletaValidator {
    private val NOMBRE_REGEX = Regex("^[A-ZÁÉÍÓÚÜÑ]+( [A-ZÁÉÍÓÚÜÑ]+){2,}$")
    private val SOLO_DIGITOS_REGEX = Regex("^[0-9]+$")
    private val ISO_DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    private val NOMBRE_ALLOWED_CHAR_REGEX = Regex("[A-ZÁÉÍÓÚÜÑ ]")

    private val SPANISH_LOCALE = Locale("es", "VE")

    fun normalizeNameInput(raw: String): String {
        val upper = raw.uppercase(SPANISH_LOCALE)
        val filtered = buildString {
            for (ch in upper) {
                if (NOMBRE_ALLOWED_CHAR_REGEX.matches(ch.toString())) {
                    append(ch)
                }
            }
        }
        return filtered.replace(Regex(" {2,}"), " ")
    }

    fun normalizeDigitsOnly(raw: String, maxLength: Int): String =
        raw.filter { it.isDigit() }.take(maxLength)

    fun normalizeUpperText(raw: String, maxLength: Int): String =
        raw.uppercase(SPANISH_LOCALE).take(maxLength)

    fun validateGrado(grado: String): String? =
        if (grado in GRADOS_ORDENADOS) null
        else "Selecciona un grado o condición válida"

    fun validateNombres(raw: String): String? {
        val clean = raw.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return "Campo obligatorio"
        if (clean.length < 5) return "Ingresa los nombres y apellidos completos"
        if (clean.length > 120) return "Máximo 120 caracteres"
        val words = clean.split(" ").filter { it.isNotBlank() }
        if (words.size < 3) {
            return "Indica al menos 1 nombre y 2 apellidos, o 2 nombres y 1 apellido"
        }
        if (!NOMBRE_REGEX.matches(clean)) {
            return "Solo letras y espacios (sin números, puntos ni comas)"
        }
        return null
    }

    fun validateCedula(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Campo obligatorio"
        if (!SOLO_DIGITOS_REGEX.matches(clean)) return "Solo números, sin puntos ni letras"
        if (clean.length < 6 || clean.length > 10) return "Debe tener entre 6 y 10 dígitos"
        return null
    }

    fun validateCargo(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Campo obligatorio"
        if (clean.length < 2) return "Ingresa el cargo completo"
        if (clean.length > 100) return "Máximo 100 caracteres"
        return null
    }

    fun validateFechaIso(fecha: String): String? =
        if (ISO_DATE_REGEX.matches(fecha)) null
        else "Selecciona una fecha válida"

    fun validateDias(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Campo obligatorio"
        val num = clean.toIntOrNull() ?: return "Ingresa solo números enteros"
        if (num < 1 || num > 365) return "Debe estar entre 1 y 365 días"
        return null
    }

    fun validateDireccion(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Campo obligatorio"
        if (clean.length < 5) return "Ingresa una dirección completa"
        if (clean.length > 200) return "Máximo 200 caracteres"
        return null
    }

    const val REQUIRED_PHONE_LENGTH = 11

    fun validateTelefono(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Campo obligatorio"
        if (!SOLO_DIGITOS_REGEX.matches(clean)) return "Solo números, sin guiones ni espacios"
        if (clean.length < REQUIRED_PHONE_LENGTH) {
            val missing = REQUIRED_PHONE_LENGTH - clean.length
            return if (missing == 1) "Falta 1 dígito (debe tener 11 números)"
            else "Faltan $missing dígitos (debe tener 11 números)"
        }
        if (clean.length > REQUIRED_PHONE_LENGTH) {
            val extra = clean.length - REQUIRED_PHONE_LENGTH
            return if (extra == 1) "Sobra 1 dígito (debe tener 11 números)"
            else "Sobran $extra dígitos (debe tener 11 números)"
        }
        return null
    }

    fun todayIso(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun millisToIsoUtc(millis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun isoToMillisUtc(iso: String): Long? {
        if (!ISO_DATE_REGEX.matches(iso)) return null
        val parts = iso.split("-").map { it.toIntOrNull() ?: return null }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(parts[0], parts[1] - 1, parts[2], 12, 0, 0)
        return cal.timeInMillis
    }

    /**
     * Calcula automáticamente la Fecha de Llegada sumando cantidadDias a fechaSalida (UTC para evitar desfases DST).
     */
    fun calculateFechaLlegada(fechaSalidaIso: String, cantidadDias: Int): String {
        if (!ISO_DATE_REGEX.matches(fechaSalidaIso) || cantidadDias < 1) return ""
        val parts = fechaSalidaIso.split("-").map { it.toIntOrNull() ?: return "" }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(parts[0], parts[1] - 1, parts[2], 12, 0, 0)
        cal.add(Calendar.DAY_OF_MONTH, cantidadDias)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun formatIsoForDisplay(iso: String): String {
        if (!ISO_DATE_REGEX.matches(iso)) return iso
        val parts = iso.split("-")
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    fun formatServerTimestamp(timestamp: Timestamp?): String {
        val date: Date = timestamp?.toDate() ?: return "SINCRONIZANDO..."
        val sdf = SimpleDateFormat("dd/MM/yyyy hh:mm:ss a", SPANISH_LOCALE)
        return sdf.format(date).uppercase(SPANISH_LOCALE)
    }

    fun formatForClipboard(boleta: Boleta): String = buildString {
        appendLine("SOLICITUD DE ${boleta.tipo.uppercase(SPANISH_LOCALE)}")
        appendLine("GRADO: ${boleta.grado}")
        appendLine("NOMBRES Y APELLIDOS: ${boleta.nombresApellidos}")
        appendLine("CÉDULA: ${boleta.cedula}")
        appendLine("CARGO: ${boleta.cargo}")
        appendLine("FECHA DE SALIDA (D): ${formatIsoForDisplay(boleta.fechaSalida)}")
        appendLine("CANTIDAD DE DÍAS: ${boleta.cantidadDias}")
        appendLine("FECHA DE LLEGADA (H): ${formatIsoForDisplay(boleta.fechaLlegada)}")
        appendLine("DIRECCIÓN: ${boleta.direccion}")
        appendLine("TELÉFONO PERSONAL: ${boleta.telefonoPersonal}")
        appendLine("TELÉFONO DE EMERGENCIA: ${boleta.telefonoEmergencia}")
        append("REGISTRO: ${formatServerTimestamp(boleta.createdAt)}")
    }
}
