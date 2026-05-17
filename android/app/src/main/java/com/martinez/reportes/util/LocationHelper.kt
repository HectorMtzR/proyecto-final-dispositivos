package com.martinez.reportes.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Envoltura de [com.google.android.gms.location.FusedLocationProviderClient] para
 * obtener la ubicación actual del dispositivo. Quien llame debe haber concedido
 * antes el permiso de ubicación.
 */
class LocationHelper(context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    /**
     * Devuelve la ubicación actual con alta precisión, o `null` si no se pudo
     * obtener dentro de [timeoutMs] (GPS apagado, sin señal, etc.).
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(timeoutMs: Long = 10_000): Location? =
        withTimeoutOrNull(timeoutMs) {
            client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token,
            ).await()
        }
}
