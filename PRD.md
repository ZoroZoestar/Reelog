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
- **Networking (API):** Retrofit2 + OkHttp + Gson/Kotlinx Serialization.
  - *External API:* TMDB API (Metadata film, poster, pencarian, daftar trending/populer).
  - *Internal Backend:* Custom REST API (Node.js Express + MySQL) untuk autentikasi user, ulasan (CRUD), dan sinkronisasi watchlist.
- **Local Database (Offline Cache):** Room Persistence Library.
- **Session Storage:** Jetpack DataStore (Preferences) untuk menyimpan JWT/Auth Token & `user_id`.

## 4. Desain & Sistem Visual (UI/UX Guidelines)
Berdasarkan *mockups* pada *screen flow*:
- **Tema Warna:** Warm Cream / Off-White background (`#FAF7F2`), Surface Card putih bersih (`#FFFFFF`), Primary Accent Peach/Terracotta lembut (`#F4A28C` / `#E88D72`), Teks utama Dark Charcoal (`#1E1E1E`), dan Star Rating Amber Gold (`#F5B041`).
- **Tipografi:** Sans-serif modern (Plus Jakarta Sans / Inter) dengan hierarki jelas antara judul film, metadata (tahun, durasi, rating usia), dan isi ulasan.
- **Navigasi Utama (Bottom Navigation Bar):** 3 Tab utama:
  1. **Jelajah** (Home / Explore)
  2. **Diary** (Diary Ulasan Saya)
  3. **Watchlist** (Daftar Tontonan)

## 5. Ruang Lingkup Fitur (Scope)
1. **Autentikasi (Login & Register)** - Dikerjakan bersama.
2. **F1: Jelajah & Cari Film** - Eksplorasi film berdasarkan kategori dan pencarian judul.
3. **F2: Detail Film & Ulasan Komunitas** - Informasi lengkap film dan daftar ulasan pengguna lain.
4. **F3: Sunting Ulasan Saya (CRUD)** - Membuat, membaca statistik/daftar diary, mengubah, dan menghapus ulasan.
5. **F4: Watchlist (Offline-First)** - Menyimpan film ke daftar tontonan, menandai sudah ditonton, dan sinkronisasi cache lokal via Room.

## 6. Spesifikasi API Endpoints
### A. Internal REST API (Node.js Express + MySQL)
- `POST /api/auth/login` → Autentikasi user (mengembalikan token & data user).
- `POST /api/auth/register` → Registrasi akun baru.
- `POST /api/reviews` → Membuat ulasan baru (*Create*).
- `GET /api/reviews?user_id={id}` → Mengambil semua ulasan milik user tertentu (*Read - Diary Saya*).
- `GET /api/reviews/movie/{tmdb_id}` → Mengambil semua ulasan komunitas untuk satu film (*Read - Detail Film*).
- `PUT /api/reviews/{id}` → Memperbarui ulasan yang sudah ada (*Update*).
- `DELETE /api/reviews/{id}` → Menghapus ulasan secara permanen (*Delete*).
- `GET /api/watchlist?user_id={id}`, `POST /api/watchlist`, `PATCH /api/watchlist/{id}`, `DELETE /api/watchlist/{id}` → Sinkronisasi watchlist ke server.

### B. External API (TMDB API)
- `GET /trending/movie/week` → Daftar film trending minggu ini.
- `GET /movie/popular` → Daftar film populer.
- `GET /movie/now_playing` → Daftar film terbaru.
- `GET /discover/movie?with_origin_country=ID` → Daftar film Indonesia.
- `GET /search/movie?query={keyword}` → Pencarian film berdasarkan judul.
- `GET /movie/{movie_id}` → Detail sinopsis, durasi, genre, poster, dan rating TMDB.