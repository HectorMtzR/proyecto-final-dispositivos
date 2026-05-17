package com.martinez.reportes.data.remote.dto

import com.martinez.reportes.data.model.Report

/** Reporte tal como lo devuelve el backend (incluye imageUrl absoluta). */
data class ReportDto(
    val id: Int,
    val title: String,
    val description: String,
    val imagePath: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: String,
    val userId: Int,
) {
    fun toDomain() = Report(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        latitude = latitude,
        longitude = longitude,
        createdAt = createdAt,
    )
}
