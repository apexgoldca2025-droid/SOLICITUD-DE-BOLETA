package com.example.ui.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.Boleta

object BoletaNotificationHelper {
    const val CHANNEL_ID = "boletas_admin_alerts"
    const val EXTRA_OPEN_ADMIN = "open_admin"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Solicitudes pendientes",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Alertas de nuevas boletas de permiso y vacaciones para el administrador."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun showNewBoletaNotification(context: Context, boleta: Boleta) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ADMIN, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            boleta.id.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Solicitud pendiente de ${boleta.tipo}")
            .setContentText("${boleta.grado} ${boleta.nombresApellidos} · C.I.: ${boleta.cedula}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "${boleta.grado} ${boleta.nombresApellidos}\nC.I.: ${boleta.cedula} · ${boleta.cantidadDias} días (${boleta.tipo})"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(boleta.id.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify
        }
    }
}
