# Currency Converter

Aplikasi Android (Java) untuk mengonversi 22 mata uang secara langsung memakai kurs dari ExchangeRate-API dan menyimpan riwayat konversi ke Firebase Realtime Database. Proyek ini dibuat untuk tugas mata kuliah Pemrograman Mobile.

## Fitur utama

- Konversi 22 mata uang (USD, IDR, EUR, JPY, GBP, SGD, MYR, dan lainnya) dengan pemisah ribuan otomatis pada kolom jumlah.
- Tombol tukar (swap) cepat untuk membalik mata uang asal dan tujuan.
- Pengambilan kurs terbaru lewat Volley ke ExchangeRate-API v6.
- Riwayat konversi tersimpan di Firebase Realtime Database dan ditampilkan di halaman terpisah (`HistoryActivity`).
- Hapus riwayat per item dengan gestur geser kanan lengkap dengan opsi batalkan (Undo) di Snackbar, hapus seluruh riwayat sekaligus, serta edit catatan pada tiap item riwayat.

## Struktur proyek

- `app/src/main/java/com/sk231/currencyconverter/MainActivity.java`: halaman utama input jumlah, pilihan mata uang, request kurs, dan penyimpanan riwayat.
- `app/src/main/java/com/sk231/currencyconverter/HistoryActivity.java`: halaman daftar riwayat, swipe hapus dengan Undo, hapus semua, dan edit catatan.
- `app/src/main/java/com/sk231/currencyconverter/adapter/`: `CurrencyAdapter.java` dan `HistoryAdapter.java`.
- `app/src/main/java/com/sk231/currencyconverter/model/`: `CurrencyItem.java` dan `History.java`.
- `app/src/main/res/`: layout XML, ikon vektor, tema, dan string bahasa Indonesia.

## Konfigurasi sebelum menjalankan

File secret tidak disertakan di repository ini, jadi siapkan dua konfigurasi berikut sebelum build:

1. Salin `local.properties.example` menjadi `local.properties`, lalu isi `EXCHANGE_RATE_API_KEY` (dari https://www.exchangerate-api.com/) dan `FIREBASE_DATABASE_URL` (URL Realtime Database proyek Firebase Anda).
2. Unduh file `google-services.json` dari Firebase Console untuk package `com.sk231.currencyconverter`, lalu letakkan di `app/google-services.json`.

## Cara menjalankan

1. Buka folder proyek ini di Android Studio (membutuhkan JDK 11, Android Gradle Plugin 8.13.2, `minSdk 23`, `targetSdk 34`, `compileSdk 36`).
2. Tunggu proses Gradle Sync selesai.
3. Jalankan aplikasi ke emulator atau perangkat Android yang terhubung ke internet.
