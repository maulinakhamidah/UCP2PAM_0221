# TernakKU — UCP 2 PAM 2026 (`UCP2PAM_0221`)

Aplikasi mobile Android berbasis **Kotlin + Jetpack Compose (MVVM + Navigation Compose + Retrofit)** untuk manajemen katalog hewan peternakan **TernakKU**, terintegrasi dengan RESTful API **Node.js / Express + MySQL + JWT Authentication** (pada branch `backend`).

## Struktur Branch
- `main` — Source code Kotlin Mobile App (Android Studio / Jetpack Compose)
- `backend` — Source code RESTful API Node.js/Express + Sequelize + MySQL

## Fitur Utama
1. **Autentikasi & Keamanan 2 Layer (JWT + Auth Guard)**
   - Register & Login dengan validasi input dan parsing pesan error JSON backend.
   - Token JWT disimpan pada `SessionManager` dan disuntikkan otomatis melalui `AuthInterceptor` (`Authorization: Bearer <token>`).
   - Route guard di `PetaNavigasi` otomatis mengarahkan kembali ke layar Login jika sesi logout atau token kedaluwarsa (`401`/`403`).
2. **Manajemen Hewan Ternak (CRUDS)**
   - **Create**: Form tambah hewan ternak dengan chip pilihan jenis cepat, format harga Rupiah, DatePicker tanggal lahir (`YYYY-MM-DD`), dan status (`tersedia` / `terjual`).
   - **Read & Search**: Daftar katalog dengan ringkasan total/tersedia/terjual, pencarian real-time (`?search=`), dan filter status.
   - **Update**: Halaman edit dengan pratinjau data terkini dan sinkronisasi kembali ke daftar & detail.
   - **Delete**: Konfirmasi dialog hapus pada kartu maupun halaman detail.
3. **Pengaturan Server Fleksibel**
   - Default otomatis `http://10.0.2.2:3000/api/v1/` untuk Android Emulator dan `http://127.0.0.1:3000/api/v1/` untuk perangkat fisik (`adb reverse tcp:3000 tcp:3000`), atau dapat diubah langsung melalui dialog **Pengaturan Server API**.

## Cara Menjalankan
1. Nyalakan service **MySQL** (misalnya melalui XAMPP pada port `3306`) dan pastikan database `ternak` tersedia.
2. Jalankan backend pada branch `backend` (`npm start` pada port `3000`, pastikan port `3000` tidak digunakan aplikasi lain; verifikasi lewat `GET http://127.0.0.1:3000/health`).
3. Buka folder project `UCP2PAM_0221` (branch `main`) di Android Studio.
4. Sync Gradle dan jalankan pada Emulator (`10.0.2.2:3000`) atau perangkat Android (`127.0.0.1:3000` via `adb reverse`).
