# 🎬 Reelog — Catat → Nilai → Ulas

**Reelog** adalah aplikasi Android native berbasis **Kotlin** dan **Jetpack Compose** untuk mencatat, memberi rating bintang, dan menulis ulasan film dalam bahasa Indonesia. Dibuat sebagai Proyek Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM-E).

---

## 👥 Anggota Kelompok 3 (PAM-E)
| Nama | NIM | Tanggung Jawab Fitur |
| :--- | :--- | :--- |
| **Cantika Zahna B. P.** | `245150407111001` | Autentikasi (Bersama) & **F4:** Watchlist (Room + Retrofit) |
| **A. Dany Faiz** | `245150400111009` | Autentikasi (Bersama) & **F3:** Kelola Ulasan Saya (CRUD) |
| **Abdul Rahman Zain** | `245150400111013` | Autentikasi (Bersama) & **F1:** Jelajah & Cari Film (TMDB API) |
| **A. Rayhan Sofian** | `245150407111086` | Autentikasi (Bersama) & **F2:** Detail Film & Ulasan Komunitas |[cite: 1]

---

## 🛠️ Tech Stack & Arsitektur
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3), Compose Navigation[cite: 1]
- **Arsitektur:** MVVM (Model-View-ViewModel) + `StateFlow` + Kotlin Coroutines[cite: 1]
- **Networking:** Retrofit2 + OkHttp + Gson[cite: 1]
- **Local Cache (Offline):** Room Persistence Library + Jetpack DataStore[cite: 1]
- **Image Loading:** Coil[cite: 1]
- **Backend & API:** Node.js Express + MySQL & TMDB API[cite: 1]

---

## ⚙️ Cara Menjalankan Proyek (Local Setup)

1. **Clone repositori ini:**
   ```bash
   git clone https://github.com/ZoroZoestar/Reelog
   cd Reelog
