package com.example.ucp2pam_0221.uicontroller

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk TernakKU"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = "Katalog TernakKU"
}

object DestinasiEntry : DestinasiNavigasi {
    override val route = "entry"
    override val titleRes = "Tambah Ternak"
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = "Detail Ternak"
    const val hewanIdArg = "hewanId"
    val routeWithArgs = "$route/{$hewanIdArg}"
}

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = "Edit Data Ternak"
    const val hewanIdArg = "hewanId"
    val routeWithArgs = "$route/{$hewanIdArg}"
}
