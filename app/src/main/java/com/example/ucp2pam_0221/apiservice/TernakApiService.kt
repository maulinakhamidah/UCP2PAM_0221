package com.example.ucp2pam_0221.apiservice

import com.example.ucp2pam_0221.modeldata.HewanListResponse
import com.example.ucp2pam_0221.modeldata.HewanRequest
import com.example.ucp2pam_0221.modeldata.HewanSingleResponse
import com.example.ucp2pam_0221.modeldata.LoginRequest
import com.example.ucp2pam_0221.modeldata.LoginResponse
import com.example.ucp2pam_0221.modeldata.MessageResponse
import com.example.ucp2pam_0221.modeldata.RegisterRequest
import com.example.ucp2pam_0221.modeldata.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TernakApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanSingleResponse

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): HewanSingleResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanSingleResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
