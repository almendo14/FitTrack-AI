[readme_md.md](https://github.com/user-attachments/files/35747825/readme_md.md)
# FitTrack AI

Aplikasi pelacakan kebugaran (*fitness tracker*) berbasis Android yang dikembangkan menggunakan **Kotlin**, **XML**, dan **ViewBinding**, serta terintegrasi dengan **Google Gemini AI** sebagai asisten pelatih kebugaran (*AI Fitness Coach*).

---

## Identitas Kelompok

**Kelompok 14 — Pemrograman Mobile A**

| Nama Lengkap | NRP |
| :--- | :--- |
| Almendo Jekson Darwin Naftali Kambu | 5027221073 |
| Geoge David Nebore | 5027221043 |

---

## Deskripsi Proyek

**FitTrack AI** dirancang untuk membantu pengguna memantau aktivitas fisik harian secara *real-time* maupun melalui catatan riwayat latihan, menetapkan target langkah harian, serta mendapatkan rekomendasi kebugaran yang dipersonalisasi melalui kecerdasan buatan (Gemini AI).

---

## Fitur Utama

1. **Navigasi 5 Tab (Jetpack Navigation)**
   - Memudahkan perpindahan antar halaman utama: **Home**, **Activity**, **History**, **AI Coach**, dan **Profile**.
2. **Pemantauan Aktivitas Berbasis Sensor (`SensorManager`)**
   - Menghitung langkah kaki, estimasi jarak tempuh, durasi latihan, dan kalori yang terbakar menggunakan sensor perangkat Android beserta penanganan izin (*runtime permission*).
   - Menampilkan ringkasan hasil latihan (*Activity Summary*) setelah sesi selesai.
3. **Riwayat Aktivitas (*Activity History*)**
   - Menampilkan ringkasan capaian langkah dan jarak berdasarkan filter periode **Daily**, **Weekly**, dan **Monthly**, lengkap dengan daftar sesi aktivitas sebelumnya.
4. **Profil & Pengaturan Target (*Profile & Goals*)**
   - Menampilkan informasi profil pengguna, *streak* harian, statistik capaian, serta pengaturan target langkah harian dan notifikasi.
5. **AI Fitness Coach (Integrasi Gemini API)**
   - Asisten percakapan berbasis AI yang menganalisis metrik aktivitas pengguna dan memberikan saran latihan atau strategi mencapai target harian secara kontekstual.

---

## Tangkapan Layar (*Screenshots*)

> *Catatan: Ganti path gambar di bawah ini dengan file screenshot aplikasi yang disimpan di folder repository (misalnya di dalam folder `screenshots/`).*

| Halaman Home | Halaman Activity & Summary |
| :---: | :---: |
| ![Home Screen](screenshots/home.png) | ![Activity Screen](screenshots/activity.png) |

| Halaman Activity History | Halaman AI Fitness Coach | Halaman Profile |
| :---: | :---: | :---: |
| ![History Screen](screenshots/history.png) | ![AI Coach Screen](screenshots/ai_coach.png) | ![Profile Screen](screenshots/profile.png) |

---

## Teknologi yang Digunakan (*Tech Stack*)

- **Bahasa Pemrograman:** Kotlin
- **Antarmuka Pengguna (UI):** XML Layout, Material Design Components, ViewBinding
- **Arsitektur & Navigasi:** Android Jetpack Navigation Component (`BottomNavigationView`, `NavHostFragment`)
- **Sensor & Hardware:** Android `SensorManager` (`TYPE_STEP_COUNTER` / `TYPE_STEP_DETECTOR`)
- **Integrasi AI:** Google AI SDK for Android (`com.google.ai.client.generativeai`) — Gemini API
- **Asynchronous Processing:** Kotlin Coroutines & Lifecycle Scope

---

## Cara Menjalankan Proyek (*Setup*)

1. **Clone repository ini:**
   ```bash
   git clone https://github.com/almendo14/FitTrack-AI.git
   ```
2. **Buka proyek di Android Studio:**
   - Pilih **File > Open** dan arahkan ke folder `FitTrack-AI`.
3. **Konfigurasi Gemini API Key:**
   - Buka atau buat file `local.properties` di direktori utama (*root*) proyek.
   - Tambahkan baris berikut (pastikan `local.properties` tetap diabaikan oleh `.gitignore`):
     ```properties
     GEMINI_API_KEY=MASUKKAN_API_KEY_GEMINI_ANDA
     ```
4. **Sync & Run:**
   - Lakukan **Sync Project with Gradle Files**, lalu jalankan aplikasi pada emulator atau perangkat Android fisik.

---

## Rencana Pengembangan Selanjutnya

- Penyimpanan riwayat sesi aktivitas secara permanen menggunakan **Room Database** dan **DataStore**.
- Grafik visualisasi tren langkah mingguan dan bulanan yang lebih interaktif.
- Sinkronisasi akun dan pencadangan data ke *cloud*.
