package com.martinez.reportes.data.model

/** Modelo de dominio de un reporte geolocalizado. */
data class Report(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: String,
)
