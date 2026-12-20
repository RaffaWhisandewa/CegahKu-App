# CegahKu (aplikasi Android, peran Pasien)

Prototipe aplikasi pencegahan stunting untuk orang tua dan ibu hamil.
Kotlin + Jetpack Compose, tema biru dan putih, maskot ibu dan anak beranimasi.

## Cara membuka
1. Buka Android Studio, pilih **File > Open**, lalu pilih folder `CegahKu` ini.
2. Tunggu Gradle Sync selesai (pertama kali butuh internet untuk mengunduh Gradle dan library).
3. Jalankan di emulator atau HP (Android 8.0 / API 26 ke atas).

## Isi prototipe
- Beranda: sapaan, kartu utama dengan maskot beranimasi (anak masuk, ibu muncul, lalu pose sesuai status), fitur, tenaga kesehatan online, riwayat.
- Anak: kurva z-score tinggi menurut umur, catat pengukuran bulanan (maskot berganti ke pose mengukur).
- Konsultasi: daftar percakapan dan chat.
- Profil: data ibu dan anak, izin berbagi data saat konsultasi.
- SOS: pilih kondisi, hitung mundur 5 detik yang bisa dibatalkan, status penjemputan (simulasi), tombol telepon 112.

## Catatan
- Semua data masih contoh fiktif di `data/DemoRepository.kt`.
- Nilai standar WHO di `domain/WhoGrowthCalculator.kt` masih perkiraan; ganti dengan tabel LMS WHO lengkap sebelum dipakai sungguhan.
- Tahap berikutnya: Firebase Authentication, Cloud Firestore (sinkron dengan website admin dan dokter), Room untuk offline, lokasi GPS asli untuk SOS.
