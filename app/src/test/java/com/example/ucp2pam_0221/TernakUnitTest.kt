package com.example.ucp2pam_0221

import com.example.ucp2pam_0221.modeldata.ApiErrorParser
import com.example.ucp2pam_0221.modeldata.DetailHewanForm
import com.example.ucp2pam_0221.modeldata.StatusHewan
import com.example.ucp2pam_0221.view.FormatUtils
import com.example.ucp2pam_0221.viewmodel.HewanFormValidator
import com.example.ucp2pam_0221.viewmodel.RegisterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TernakUnitTest {

    @Test
    fun apiErrorParser_extractsMessageField() {
        val raw = """{"success":false,"message":"Token tidak valid atau kadaluarsa"}"""
        assertEquals("Token tidak valid atau kadaluarsa", ApiErrorParser.parseErrorJson(raw))
    }

    @Test
    fun apiErrorParser_extractsExpressValidatorErrors() {
        val raw = """{"success":false,"errors":[{"msg":"Username tidak boleh mengandung spasi","path":"username"}]}"""
        assertEquals("Username tidak boleh mengandung spasi", ApiErrorParser.parseErrorJson(raw))
    }

    @Test
    fun registerValidator_rejectsSpacesAndShortPassword() {
        assertNotNull(RegisterViewModel.validateRegisterInput("ab", "a@b.com", "12345678", "12345678"))
        assertNotNull(RegisterViewModel.validateRegisterInput("user name", "a@b.com", "12345678", "12345678"))
        assertNotNull(RegisterViewModel.validateRegisterInput("maulina", "a@b.com", "123", "123"))
        assertNotNull(RegisterViewModel.validateRegisterInput("maulina", "a@b.com", "12345678", "87654321"))
        assertNull(RegisterViewModel.validateRegisterInput("maulina", "maulina@test.com", "12345678", "12345678"))
    }

    @Test
    fun hewanFormValidator_checksRequiredAndDateFormat() {
        val invalidHarga = DetailHewanForm(nama = "Sapi", jenis = "Sapi", harga = "0")
        assertNotNull(HewanFormValidator.validate(invalidHarga))

        val invalidDate = DetailHewanForm(nama = "Sapi", jenis = "Sapi", harga = "1500000", tanggalLahir = "10-05-2024")
        assertNotNull(HewanFormValidator.validate(invalidDate))

        val valid = DetailHewanForm(nama = "Sapi Limosin", jenis = "Sapi", harga = "25000000", tanggalLahir = "2024-05-10")
        assertNull(HewanFormValidator.validate(valid))
    }

    @Test
    fun formatUtils_formatsDateAndCurrency() {
        assertEquals("10 Mei 2024", FormatUtils.formatTanggalIndonesia("2024-05-10"))
        assertEquals("Belum dicatat", FormatUtils.formatTanggalIndonesia(null))
        assertTrue(FormatUtils.formatRupiah(15000000).contains("15.000.000"))
    }

    @Test
    fun statusHewan_mapsApiValues() {
        assertEquals(StatusHewan.TERJUAL, StatusHewan.fromApi("terjual"))
        assertEquals(StatusHewan.TERSEDIA, StatusHewan.fromApi("tersedia"))
        assertEquals(StatusHewan.TERSEDIA, StatusHewan.fromApi("unknown"))
    }
}
