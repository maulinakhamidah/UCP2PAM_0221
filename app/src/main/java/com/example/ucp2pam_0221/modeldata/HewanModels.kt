package com.example.ucp2pam_0221.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@Serializable
data class HewanListResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: List<Hewan> = emptyList()
)

@Serializable
data class HewanSingleResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: Hewan? = null
)

@Serializable
data class MessageResponse(
    val success: Boolean = true,
    val message: String = ""
)

enum class StatusHewan(val apiValue: String, val label: String) {
    TERSEDIA("tersedia", "Tersedia"),
    TERJUAL("terjual", "Terjual");

    companion object {
        fun fromApi(value: String?): StatusHewan {
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: TERSEDIA
        }
    }
}

data class DetailHewanForm(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA.apiValue
)

fun DetailHewanForm.toHewanRequest(): HewanRequest {
    return HewanRequest(
        nama = nama.trim(),
        jenis = jenis.trim(),
        tanggalLahir = tanggalLahir.trim().ifEmpty { null },
        harga = harga.trim().toIntOrNull() ?: 0,
        status = status
    )
}

fun Hewan.toDetailHewanForm(): DetailHewanForm {
    return DetailHewanForm(
        id = id,
        nama = nama,
        jenis = jenis,
        tanggalLahir = tanggalLahir.orEmpty(),
        harga = harga.toString(),
        status = status
    )
}
