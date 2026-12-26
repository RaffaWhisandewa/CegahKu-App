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
- Cek gejala dan asupan: orang tua menjawab 9 pertanyaan (gejala dan riwayat penyakit anak, lingkungan rumah, asupan makan) lalu mengirimnya ke tenaga kesehatan.
- Konsultasi: chat terkunci sampai tenaga kesehatan mengirim rekomendasi. Di prototipe ada tombol uji coba yang menyimulasikan nakes mengirim rekomendasi; di sistem asli rekomendasi datang dari website nakes.
- Rekomendasi dan riwayat: pasien hanya melihat teks saran, tidak ada vonis stunting, skor, atau kategori risiko.
- Profil: bagian ibu (fase hamil/nifas/menyusui, tinggi, LILA, Hb, penyakit, risiko) hanya bisa dilihat karena diisi nakes; bagian anak dibatasi pemantauannya sampai 5 tahun (60 bulan).
- SOS: pilih kondisi, hitung mundur 5 detik yang bisa dibatalkan, status penjemputan (simulasi), tombol telepon 112.

## Catatan
- Kalkulator WHO baru mencakup usia 0 sampai 24 bulan, sedangkan batas pemantauan aplikasi 60 bulan. Tabel LMS 24 sampai 60 bulan perlu ditambahkan.
- Asupan detail (protein, karbohidrat, serat) belum dibuat; sementara pertanyaan asupan masih umum.
- Semua data masih contoh fiktif di `data/DemoRepository.kt`.
- Nilai standar WHO di `domain/WhoGrowthCalculator.kt` masih perkiraan; ganti dengan tabel LMS WHO lengkap sebelum dipakai sungguhan.
- Tahap berikutnya: Firebase Authentication, Cloud Firestore (sinkron dengan website admin dan dokter), Room untuk offline, lokasi GPS asli untuk SOS.
