package com.example.ucp2pam_0221.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@Serializable
data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

@Serializable
data class ApiErrorBody(
    val success: Boolean? = null,
    val message: String? = null,
    val error: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

class ApiFailure(
    override val message: String,
    val isUnauthorized: Boolean = false
) : Exception(message)

object ApiErrorParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseErrorJson(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        return try {
            val parsed = json.decodeFromString<ApiErrorBody>(rawBody)
            when {
                !parsed.message.isNullOrBlank() -> parsed.message
                !parsed.errors.isNullOrEmpty() -> parsed.errors.firstNotNullOfOrNull { it.msg }
                !parsed.error.isNullOrBlank() -> parsed.error
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun toApiFailure(throwable: Throwable): ApiFailure {
        if (throwable is ApiFailure) return throwable

        if (throwable is HttpException) {
            val code = throwable.code()
            val raw = try {
                throwable.response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            val serverMessage = parseErrorJson(raw)
            val unauthorized = code == 401 || code == 403
            val fallback = when (code) {
                400 -> "Data yang dikirim belum valid"
                401 -> "Sesi login diperlukan atau belum terautentikasi"
                403 -> "Sesi Anda telah berakhir atau token tidak valid"
                404 -> "Data tidak ditemukan"
                409 -> "Data sudah terdaftar"
                in 500..599 -> "Server sedang mengalami gangguan ($code)"
                else -> "Terjadi kesalahan HTTP $code"
            }
            return ApiFailure(
                message = serverMessage ?: fallback,
                isUnauthorized = unauthorized
            )
        }

        val networkMessage = when (throwable) {
            is SocketTimeoutException -> "Koneksi timeout ke server. Pastikan backend menyala."
            is ConnectException, is UnknownHostException ->
                "Tidak dapat terhubung ke server backend. Periksa alamat server dan koneksi."
            is IOException -> "Gangguan jaringan saat menghubungi server."
            else -> throwable.message ?: "Terjadi kesalahan tidak terduga"
        }
        return ApiFailure(message = networkMessage, isUnauthorized = false)
    }
}
