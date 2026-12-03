# 🎬 Reelog — Catat → Nilai → Ulas

**Reelog** adalah aplikasi Android native berbasis **Kotlin** dan **Jetpack Compose** untuk mencatat, memberi rating bintang, dan menulis ulasan film dalam bahasa Indonesia. Dibuat sebagai Proyek Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM-E).

---

## 👥 Anggota Kelompok 3 (PAM-E)
| Nama | NIM | Tanggung Jawab Fitur |
| :--- | :--- | :--- |
| **Cantika Zahna B. P.** | `245150407111001` | Autentikasi (Bersama) & **F4:** Watchlist (Room + Retrofit) |
| **A. Dany Faiz** | `245150400111009` | Autentikasi (Bersama) & **F3:** Catatan & Ulasan Saya |
| **Abdul Rahman Zain** | `245150400111013` | Autentikasi (Bersama) & **F1:** Jelajah & Cari Film (TMDB API) |
| **A. Rayhan Sofian** | `245150407111086` | Autentikasi (Bersama) & **F2:** Detail Film & Ulasan Komunitas |

---

## 🛠️ Tech Stack & Arsitektur
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3), Compose Navigation
- **Arsitektur:** MVVM (Model-View-ViewModel) + `StateFlow` + Kotlin Coroutines
- **Networking:** Retrofit2 + OkHttp + Gson
- **Local Cache (Offline):** Room Persistence Library + Jetpack DataStore
- **Image Loading:** Coil
- **Backend & API:** Node.js Express + MySQL & TMDB API

---

## ⚙️ Cara Menjalankan Proyek (Local Setup)

### 1. Clone Repositori Android
```bash
git clone https://github.com/ZoroZoestar/Reelog
cd Reelog
```

### 2. Konfigurasi `local.properties` (Android)
Buka atau buat file `local.properties` di root folder proyek Android, lalu isi konfigurasi berikut:
```properties
TMDB_API_KEY="isi_api_key_tmdb_kamu"
REELOG_BASE_URL="http://localhost:3000/"
```
> **Catatan:** Pastikan nilai properti diapit tanda kutip ganda (`"..."`) dan `REELOG_BASE_URL` diakhiri garis miring (`/`). Jika tidak menggunakan `adb reverse`, kamu juga bisa mencoba `"http://10.0.2.2:3000/"`.

### 3. Setup Database MySQL & Backend Express
1. Pastikan service **MySQL** sudah aktif di komputer lokal dan database `reelog_db` telah dibuat beserta tabel `users`, `reviews`, dan `watchlist`.
2. Masuk ke folder backend (disimpan terpisah dari proyek Android, misalnya `reelog-backend`), atur file `.env` sesuai konfigurasi MySQL dan `JWT_SECRET`, lalu jalankan:
   ```bash
   npm install
   npm start
   ```
3. Pastikan server Express mendengarkan di `0.0.0.0` pada port `3000` (`app.listen(3000, '0.0.0.0')`) dan verifikasi koneksi:
   ```bash
   curl http://127.0.0.1:3000/api/health
   ```
   Respons yang diharapkan:
   ```json
   {"status":"ok","message":"Reelog API & MySQL terhubung."}
   ```

### 4. Menjalankan Aplikasi di Android Emulator
1. Jalankan Android Emulator dari **Device Manager** di Android Studio.
2. Jika memakai `REELOG_BASE_URL="http://localhost:3000/"`, aktifkan *port forwarding* setiap kali emulator baru dinyalakan:
   ```bash
   adb reverse tcp:3000 tcp:3000
   ```
3. Klik **Sync Project with Gradle Files** di Android Studio, lalu tekan **Run (▶)** untuk memasang dan menjalankan aplikasi.

---

## 🔌 Ringkasan API Backend
- **Base URL Lokal:** `http://localhost:3000/api` (via `adb reverse`) atau `http://10.0.2.2:3000/api`
- **Header Autentikasi:** Untuk endpoint yang membutuhkan sesi pengguna, sertakan:
  ```http
  Authorization: Bearer <token>
  ```
- **Endpoint yang Sudah Aktif:**
  - `GET /api/health` — Mengecek status server Express & koneksi database MySQL
  - `POST /api/auth/register` — Mendaftarkan akun baru (`name`, `email`, `password`)
  - `POST /api/auth/login` — Masuk dengan akun terdaftar (`email`, `password`) → mengembalikan `token` & profil `user`

---

## 📋 Panduan Pengembangan Lanjutan (Fase / Part 3)
Fondasi **Autentikasi (Register & Login)** serta **F1 (Jelajah & Cari Film via TMDB)** sudah terhubung dan dapat digunakan sebagai acuan pola arsitektur (`DTO` → `ApiService` → `Repository` → `ViewModel` → `Compose Screen`).

- **F2 — Detail Film & Ulasan Komunitas:**
  - Mengambil detail lengkap film dari TMDB berdasarkan `movieId`.
  - Memuat daftar ulasan pengguna lain untuk film terkait dari backend Express (`reviews`).
- **F3 — Catatan & Ulasan Saya:**
  - Menampilkan daftar catatan dan ulasan film milik pengguna yang sedang login (tab **Diary**).
  - Mendukung tambah, ubah, dan hapus ulasan beserta rating bintang yang tersimpan ke tabel `reviews` di MySQL.
- **F4 — Watchlist:**
  - Menyimpan dan menghapus film dari daftar tontonan pengguna (tab **Watchlist**).
  - Menyinkronkan cache lokal menggunakan **Room** dengan data pada tabel `watchlist` di server Express.