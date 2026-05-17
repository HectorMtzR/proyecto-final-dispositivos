package com.martinez.reportes.data.remote

import com.martinez.reportes.data.remote.dto.AuthResponse
import com.martinez.reportes.data.remote.dto.LoginRequest
import com.martinez.reportes.data.remote.dto.MeResponse
import com.martinez.reportes.data.remote.dto.RegisterRequest
import com.martinez.reportes.data.remote.dto.ReportDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Definición de los endpoints del backend de reportes. */
interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun me(): MeResponse

    @GET("api/reports")
    suspend fun getReports(): List<ReportDto>

    @GET("api/reports/{id}")
    suspend fun getReport(@Path("id") id: Int): ReportDto

    @Multipart
    @POST("api/reports")
    suspend fun createReport(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part image: MultipartBody.Part,
    ): ReportDto
}
