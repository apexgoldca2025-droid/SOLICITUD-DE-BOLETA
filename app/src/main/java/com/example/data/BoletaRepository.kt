package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BoletaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para acceder a los registros.")

    /**
     * Admin verificado consulta toda la colección /boletas.
     * Usuario regular filtra estrictamente por userId == currentUserId (alineado 1:1 con firestore.rules).
     */
    fun observeBoletas(userId: String, isAdmin: Boolean): Flow<List<Boleta>> = flow {
        val activeUid = requireUserId()
        check(activeUid == userId) { "La sesión cambió; reinicia la pantalla." }

        val query = if (isAdmin) {
            db.collection(COLLECTION_BOLETAS)
        } else {
            db.collection(COLLECTION_BOLETAS).whereEqualTo("userId", activeUid)
        }

        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Boleta::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == activeUid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_BOLETAS)
                    }
                    throw error
                }
        )
    }

    /**
     * Guarda una nueva solicitud de boleta usando FieldValue.serverTimestamp().
     * No incluye clave "id" (reservada para @DocumentId).
     */
    suspend fun createBoleta(
        tipo: TipoBoleta,
        grado: String,
        nombresApellidos: String,
        cedula: String,
        cargo: String,
        fechaSalida: String,
        cantidadDias: Int,
        fechaLlegada: String,
        direccion: String,
        telefonoPersonal: String,
        telefonoEmergencia: String,
    ): Result<String> {
        var docPath = COLLECTION_BOLETAS
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email?.take(120)
            val docRef = db.collection(COLLECTION_BOLETAS).document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "tipo" to tipo.name,
                "grado" to grado,
                "nombresApellidos" to nombresApellidos.trim().replace(Regex("\\s+"), " "),
                "cedula" to cedula.trim(),
                "cargo" to cargo.trim(),
                "fechaSalida" to fechaSalida.trim(),
                "cantidadDias" to cantidadDias.toLong(),
                "fechaLlegada" to fechaLlegada.trim(),
                "direccion" to direccion.trim(),
                "telefonoPersonal" to telefonoPersonal.trim(),
                "telefonoEmergencia" to telefonoEmergencia.trim(),
                "registradoPorEmail" to email,
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markBoletaProcesada(boletaId: String, procesada: Boolean): Result<Unit> {
        var docPath = "$COLLECTION_BOLETAS/$boletaId"
        return try {
            requireUserId()
            require(boletaId.isNotBlank()) { "ID de boleta inválido" }
            val docRef = db.collection(COLLECTION_BOLETAS).document(boletaId)
            docPath = docRef.path
            val updates = if (procesada) {
                mapOf<String, Any>(
                    "procesada" to true,
                    "procesadaAt" to FieldValue.serverTimestamp(),
                )
            } else {
                mapOf<String, Any>("procesada" to false)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBoleta(boletaId: String): Result<Unit> {
        var docPath = "$COLLECTION_BOLETAS/$boletaId"
        return try {
            requireUserId()
            require(boletaId.isNotBlank()) { "ID de boleta inválido" }
            val docRef = db.collection(COLLECTION_BOLETAS).document(boletaId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        const val COLLECTION_BOLETAS = "boletas"
    }
}
