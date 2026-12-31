package com.ihad.geminidroid.http

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface DreamboxApi {

    @Headers("Content-Type: application/json; charset=utf-8")
    @POST
    fun postJson(
        @Url dynamicURL: String,
        @Body body: RequestBody,
    ): Call<UploadResponse>

    @Headers("Content-Type: text/html; charset=utf-8")
    @GET
    fun getJson(
        @Url dynamicURL: String
    ): Call<DownloadResponse>

    @Multipart
    @POST
    fun uploadFileChunk(
        @Url dynamicURL: String,
        @Header("Content-Range") content_range: String,
        @Part chunk: MultipartBody.Part,
    ): Call<UploadResponse>

    companion object {
        operator fun invoke(): DreamboxApi {
            return Retrofit.Builder()
                .baseUrl("http://localhost/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DreamboxApi::class.java)
        }
    }
}