# TernakKU RESTful Backend API (Branch: backend)

Backend RESTful API berbasis Node.js, Express, Sequelize ORM, MySQL, dan JWT Authentication untuk sistem manajemen peternakan **TernakKU** (UCP 2 PAM 2026).

## Cara Menjalankan

1. Nyalakan MySQL (XAMPP / MySQL Server) pada port `3306` dan pastikan database `ternak` sudah dibuat:
   ```sql
   CREATE DATABASE IF NOT EXISTS ternak;
   ```
2. Salin `.env.example` menjadi `.env` (atau sesuaikan kredensial MySQL dan `JWT_SECRET`).
3. Install dependencies:
   ```bash
   npm install
   ```
4. Jalankan server:
   ```bash
   npm start
   ```
   Tabel `Accounts` dan `Hewans` akan otomatis dibuat/disinkronkan oleh Sequelize (`sequelize.sync()`).

## Endpoint Utama

- `GET /health` — Cek status server & koneksi MySQL
- `POST /api/v1/auth/register` — Registrasi akun (`username`, `email`, `password`)
- `POST /api/v1/auth/login` — Login & dapatkan JWT Token (`email`, `password`)
- `GET /api/v1/hewan?search=&status=` — Ambil/cari katalog hewan *(Bearer Token)*
- `GET /api/v1/hewan/:id` — Detail hewan *(Bearer Token)*
- `POST /api/v1/hewan` — Tambah data hewan *(Bearer Token)*
- `PUT /api/v1/hewan/:id` — Perbarui data hewan *(Bearer Token)*
- `DELETE /api/v1/hewan/:id` — Hapus data hewan *(Bearer Token)*
