# LinkChoice

Aplikasi Android sederhana untuk menjadi pemilih browser. Saat ditetapkan sebagai browser default Android, tautan HTTP/HTTPS yang dibuka dari aplikasi lain akan diteruskan ke layar pemilihan browser LinkChoice.

## Kompilasi APK
Cara termudah tanpa memasang Android Studio:
1. Buat repository GitHub baru dan unggah seluruh isi folder proyek ini.
2. Buka tab **Actions**.
3. Jalankan workflow **Build LinkChoice APK**.
4. Unduh artifact `LinkChoice-debug-apk` dari hasil workflow yang berhasil.
5. Instal APK di Samsung A32. Jika diminta, izinkan instalasi dari sumber tersebut.

Atau buka folder ini dengan Android Studio, lalu pilih **Build > Build APK(s)**.

## Mengaktifkan
1. Buka LinkChoice.
2. Tekan **Jadikan LinkChoice pemilih tautan**.
3. Pilih LinkChoice pada dialog aplikasi browser default Android.
4. Mulai sekarang tautan HTTP/HTTPS akan meminta pilihan browser melalui LinkChoice.

Catatan: Android dapat tetap menampilkan pemilih sistem untuk jenis tautan tertentu (misalnya tautan aplikasi/deep link). LinkChoice menangani tautan web HTTP/HTTPS. Aplikasi tidak menyimpan riwayat browsing.
