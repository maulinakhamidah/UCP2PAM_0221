package com.example.ucp2pam_0221.repositori

import com.example.ucp2pam_0221.apiservice.TernakApiService
import com.example.ucp2pam_0221.modeldata.ApiErrorParser
import com.example.ucp2pam_0221.modeldata.ApiFailure
import com.example.ucp2pam_0221.modeldata.Hewan
import com.example.ucp2pam_0221.modeldata.HewanRequest

interface HewanRepository {
    suspend fun getAllHewan(search: String? = null, status: String? = null): Result<List<Hewan>>
    suspend fun getHewanById(id: Int): Result<Hewan>
    suspend fun createHewan(request: HewanRequest): Result<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class NetworkHewanRepository(
    private val apiService: TernakApiService
) : HewanRepository {

    override suspend fun getAllHewan(search: String?, status: String?): Result<List<Hewan>> {
        return try {
            val querySearch = search?.trim()?.ifEmpty { null }
            val queryStatus = status?.trim()?.ifEmpty { null }
            val response = apiService.getAllHewan(search = querySearch, status = queryStatus)
            Result.success(response.data)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.data ?: return Result.failure(ApiFailure("Data hewan tidak ditemukan"))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val data = response.data ?: return Result.failure(ApiFailure("Gagal membaca data hewan baru"))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val data = response.data ?: return Result.failure(ApiFailure("Gagal membaca hasil pembaruan"))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            Result.success(response.message.ifBlank { "Data hewan berhasil dihapus" })
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }
}
