package com.example.cuponerapapita.network

import com.example.cuponerapapita.model.AppVersionDto
import com.example.cuponerapapita.model.CanjeDto
import com.example.cuponerapapita.model.CuponDto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface CuponeraApi {
    @GET("api/cupones")
    suspend fun getCupones(): List<CuponDto>

    @POST("api/cupones")
    suspend fun crearCupon(@Body cupon: CuponDto): CuponDto

    @PUT("api/cupones/{id}")
    suspend fun actualizarCupon(
        @Path("id") id: Long,
        @Body cupon: CuponDto
    ): CuponDto

    @DELETE("api/cupones/{id}")
    suspend fun eliminarCupon(@Path("id") id: Long)

    @POST("api/cupones/{id}/canjear")
    suspend fun canjearCupon(
        @Path("id") id: Long,
        @Body body: Map<String, String>
    ): CuponDto

    @GET("api/canjes")
    suspend fun getCanjes(): List<CanjeDto>

    @Multipart
    @POST("api/canjes/{id}/foto")
    suspend fun subirFotoCanje(
        @Path("id") id: Long,
        @Part foto: MultipartBody.Part
    ): CanjeDto

    @GET("api/canjes/{id}/foto")
    suspend fun descargarFotoCanje(@Path("id") id: Long): ResponseBody

    @GET("api/app/version")
    suspend fun getAppVersion(): AppVersionDto
}