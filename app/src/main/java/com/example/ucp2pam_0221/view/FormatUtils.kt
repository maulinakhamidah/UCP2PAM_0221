package com.example.ucp2pam_0221.view

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val rupiahFormatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Int): String {
        return rupiahFormatter.format(amount)
    }

    fun formatTanggalIndonesia(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Belum dicatat"
        val clean = isoDate.take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return clean
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val monthIdx = parts[1].toIntOrNull()?.minus(1)
        val monthName = if (monthIdx != null && monthIdx in months.indices) months[monthIdx] else parts[1]
        return "${parts[2]} $monthName ${parts[0]}"
    }
}
