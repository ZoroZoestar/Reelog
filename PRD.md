# Product Requirements Document (PRD) - Reelog

## 1. Informasi Proyek
- **Nama Aplikasi:** Reelog ("Catat → Nilai → Ulas")
- **Platform:** Android Native
- **Bahasa Pemrograman:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Arsitektur:** MVVM (Model-View-ViewModel) + Unidirectional Data Flow (`StateFlow`)
- **Target Pengguna:** Mahasiswa dan pecinta film yang menginginkan aplikasi *diary* serta *review* film yang simpel, ringan, dan berbahasa Indonesia (sebagai alternatif ringan dari Letterboxd).

## 2. Latar Belakang & Masalah
Banyak penikmat film sering lupa daftar film yang sudah ditonton dan kesulitan menyimpan catatan ulasan pribadi. Aplikasi sejenis yang ada di pasaran (seperti Letterboxd) memiliki antarmuka yang kompleks dan didominasi bahasa Inggris. Reelog hadir untuk menyederhanakan alur pencatatan film: mencari film, memberi rating bintang, menulis ulasan pribadi, membaca ulasan komunitas, serta mengelola *watchlist* secara *online* maupun *offline*.

## 3. Tech Stack & Dependensi Utama
- **UI & Navigasi:** Jetpack Compose, Compose Navigation (`NavHost`), Coil (Asynchronous Image Loading).
- **Concurrency & State:** Kotlin Coroutines (`viewModelScope`, `Dispatchers.IO`), Kotlin `StateFlow`.
- **Networking (API):** Retrofit2 + OkHttp + Gson.
  - *External API:* TMDB API (Metadata film, poster, pencarian, daftar trending/populer).
  - *Internal Backend:* Custom REST API (Node.js Express + MySQL `reelog_db`) untuk autentikasi user, catatan & ulasan pribadi, ulasan komunitas, serta sinkronisasi watchlist.
- **Local Database (Offline Cache):** Room Persistence Library.
- **Session Storage:** Jetpack DataStore (Preferences) untuk menyimpan JWT/Auth Token & profil/ID pengguna.

## 4. Desain & Sistem Visual (UI/UX Guidelines)
Berdasarkan *mockups* pada *screen flow*:
- **Tema Warna:** Warm Cream / Off-White background (`#FAF7F2`), Surface Card putih bersih (`#FFFFFF`), Primary Accent Peach/Terracotta lembut (`#F4A28C` / `#E88D72`), Teks utama Dark Charcoal (`#1E1E1E`), dan Star Rating Amber Gold (`#F5B041`).
- **Tipografi:** Sans-serif modern (Plus Jakarta Sans / Inter) dengan hierarki jelas antara judul film, metadata (tahun, durasi, rating usia), dan isi ulasan.
- **Navigasi Utama (Bottom Navigation Bar):** 3 Tab utama:
  1. **Jelajah** (Home / Explore)
  2. **Diary** (Catatan & Ulasan Saya)
  3. **Watchlist** (Daftar Tontonan)

## 5. Ruang Lingkup Fitur (Scope)
1. **Autentikasi (Login & Register)** — Dikerjakan bersama (registrasi akun, masuk dengan JWT, penyimpanan sesi lokal).
2. **F1: Jelajah & Cari Film** — Eksplorasi film berdasarkan kategori (*Trending*, *Populer*, *Terbaru*, *Indonesia*) dan pencarian judul film via TMDB API.
3. **F2: Detail Film & Ulasan Komunitas** — Menampilkan sinopsis serta metadata lengkap film dan daftar ulasan pengguna lain.
4. **F3: Catatan & Ulasan Saya** — Menulis catatan/ulasan baru beserta rating bintang, melihat daftar riwayat ulasan pribadi pada tab *Diary*, serta menyunting atau menghapus ulasan yang sudah dibuat.
5. **F4: Watchlist (Offline-First)** — Menyimpan film ke daftar tontonan, menandai status sudah ditonton, dan menyinkronkan cache lokal via Room dengan server MySQL.

## 6. Spesifikasi API Endpoints
### A. Internal REST API (Node.js Express + MySQL)
- **Utilitas & Autentikasi:**
  - `GET /api/health` → Cek status server Express dan koneksi database `reelog_db`.
  - `POST /api/auth/register` → Registrasi akun baru (`name`, `email`, `password`).
  - `POST /api/auth/login` → Autentikasi user (`email`, `password`) → mengembalikan JWT `token` & data `user`.
- **Catatan & Ulasan (`reviews` — header `Authorization: Bearer <token>`):**
  - `POST /api/reviews` → Membuat catatan/ulasan baru.
  - `GET /api/reviews?user_id={id}` → Mengambil semua catatan & ulasan milik user tertentu (*Diary / Catatan & Ulasan Saya*).
  - `GET /api/reviews/movie/{tmdb_id}` → Mengambil semua ulasan komunitas untuk satu film (*Detail Film*).
  - `PUT /api/reviews/{id}` → Memperbarui catatan/ulasan yang sudah ada.
  - `DELETE /api/reviews/{id}` → Menghapus catatan/ulasan secara permanen.
- **Watchlist (`watchlist` — header `Authorization: Bearer <token>`):**
  - `GET /api/watchlist?user_id={id}` → Mengambil daftar watchlist user.
  - `POST /api/watchlist` → Menambahkan film ke watchlist.
  - `PATCH /api/watchlist/{id}` → Memperbarui status tontonan pada watchlist.
  - `DELETE /api/watchlist/{id}` → Menghapus film dari watchlist.

### B. External API (TMDB API)
- `GET /trending/movie/week` → Daftar film trending minggu ini.
- `GET /movie/popular` → Daftar film populer.
- `GET /movie/now_playing` → Daftar film terbaru.
- `GET /discover/movie?with_origin_country=ID` → Daftar film Indonesia.
- `GET /search/movie?query={keyword}` → Pencarian film berdasarkan judul.
- `GET /movie/{movie_id}` → Detail sinopsis, durasi, genre, poster, dan rating TMDB.