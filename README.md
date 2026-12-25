# NOVALYRA — Android Native starter

Starter project untuk membangun APK Android native menggunakan Kotlin, Jetpack Compose, dan AndroidX Media3 (ExoPlayer).

## Build APK lewat GitHub

1. Buat repository GitHub baru bernama `NOVALYRA`.
2. Upload seluruh isi folder ZIP ini ke root repository (bukan folder ZIP-nya).
3. Pastikan branch utama bernama `main`.
4. Buka tab **Actions**.
5. Pilih workflow **Build NOVALYRA APK** lalu tekan **Run workflow**. Workflow juga berjalan otomatis setiap ada push ke `main`.
6. Setelah selesai, buka hasil run dan unduh artifact **NOVALYRA-debug-apk**.
7. Ekstrak ZIP artifact, lalu instal `app-debug.apk` di perangkat Android.

## Yang sudah ada

- Aplikasi Android native (bukan WebView).
- Tema gelap dengan aksen champagne/royal.
- Impor beberapa file audio dari penyimpanan perangkat.
- Daftar lagu lokal.
- Putar, jeda, lagu sebelumnya, dan berikutnya.
- Pemutaran audio menggunakan Media3/ExoPlayer.
- Build APK otomatis dari GitHub Actions.

## Yang belum dipindahkan dari versi web

Versi ini adalah fondasi native yang bisa dibuild, bukan port lengkap seluruh fitur web. Fitur seperti akun, sinkronisasi, chat, teman, playlist cloud, lirik LRC, equalizer, statistik, profil, role, event, dan fitur sosial perlu diimplementasikan ulang satu per satu dalam Kotlin serta membutuhkan backend untuk data lintas perangkat.

## Katalog lagu

Aplikasi ini memutar file audio yang pengguna pilih dari perangkat. Starter ini **tidak** menyediakan katalog streaming seluruh lagu. Untuk katalog online, integrasikan penyedia/API yang mengizinkan pemutaran di aplikasi pihak ketiga dan patuhi lisensi serta ketentuan layanannya. Jangan mengunggah lagu berhak cipta tanpa izin.

## Keamanan sebelum publikasi

Jangan masukkan password, token API, private key, atau akun owner bawaan ke source code publik. Versi web lama tampaknya memakai autentikasi lokal dan kredensial yang ditanam di JavaScript; jangan menyalinnya ke aplikasi native. Gunakan Firebase Authentication atau Supabase Auth dengan aturan keamanan server yang benar sebelum membuka pendaftaran publik.

## Versi

- Application ID: `com.novalyra.music`
- Version: `0.1.0-alpha`
- Minimum Android: API 23 (Android 6.0)
