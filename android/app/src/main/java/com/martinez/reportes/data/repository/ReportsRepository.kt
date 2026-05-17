package com.martinez.reportes.data.repository

import com.martinez.reportes.data.model.Report
import com.martinez.reportes.data.remote.ApiService
import com.martinez.reportes.data.remote.toAppError
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/** Repositorio de reportes: listado, detalle y creación con imagen + GPS. */
class ReportsRepository(
    private val api: ApiService,
) {

    suspend fun getReports(): Result<List<Report>> = try {
        Result.success(api.getReports().map { it.toDomain() })
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }

    suspend fun getReport(id: Int): Result<Report> = try {
        Result.success(api.getReport(id).toDomain())
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }

    /** Crea un reporte enviando los campos y la foto como multipart/form-data. */
    suspend fun createReport(
        title: String,
        description: String,
        latitude: Double,
        longitude: Double,
        imageFile: File,
    ): Result<Report> = try {
        val textType = "text/plain".toMediaType()
        val imagePart = MultipartBody.Part.createFormData(
            name = "image",
            filename = imageFile.name,
            body = imageFile.asRequestBody("image/*".toMediaType()),
        )

        val report = api.createReport(
            title = title.toRequestBody(textType),
            description = description.toRequestBody(textType),
            latitude = latitude.toString().toRequestBody(textType),
            longitude = longitude.toString().toRequestBody(textType),
            image = imagePart,
        )
        Result.success(report.toDomain())
    } catch (e: Exception) {
        Result.failure(e.toAppError())
    }
}
