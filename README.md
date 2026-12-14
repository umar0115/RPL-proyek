# Tokosembako - Modul Data Mining Persediaan Stok (K-Means Clustering)

Implementasi modul tambahan aplikasi Tokosembako (Java Swing + MySQL/MariaDB via JDBC) yang mengelompokkan
produk menjadi **Laris / Sedang / Kurang Laku** berdasarkan jumlah terjual dan sisa stok, sesuai dokumen SRS
"Implementasi Data Mining Persediaan Stok Barang Menggunakan Metode K-Means Clustering pada Toko Sembako Berkah Jaya".

## Struktur
```
src/tokosembako/
  App.java                 titik masuk (login -> modul)
  config/Koneksi.java      konfigurasi dan koneksi JDBC
  model/                   Admin, DataProduk, Klaster, HasilKlaster, Analisis, HasilAnalisis
  dao/                     antarmuka DAO + implementasi JDBC (UserDAO, PenjualanDAO, HasilKlasterDAO)
  service/KMeansService    preprocessing, normalisasi, K-Means (Java murni, tanpa pustaka ML)
  controller/              AuthController, AnalisisController, LaporanController
  view/                    FormLogin, FormUtama, FormAnalisis, FormHasilKlaster, FormLaporan, ScatterPlotPanel
  util/                    PasswordUtil (PBKDF2), PdfWriter (penulis PDF minimal)
  exception/               DataKosongException
test/                      uji otomatis (UjiSistem), DAO memori, pembuat tangkapan layar, data CSV
database/                  schema.sql dan seed_data.sql (data contoh sintetis)
docs/                      hasil_uji.txt, screenshots/, contoh_laporan_hasil_klaster.pdf
```

## Menjalankan
1. Impor `database/schema.sql` lalu `database/seed_data.sql` ke MySQL/MariaDB.
2. Letakkan `mysql-connector-j-8.x.jar` di folder `lib/`.
3. Sesuaikan `config.properties` (url, user, password basis data; `kmeans.k.bawaan`).
4. Jalankan `build.bat` (Windows) atau `./build.sh` (Linux/macOS), atau buka di NetBeans: proyek Java baru,
   salin folder `src`, tambahkan JAR connector ke Libraries, main class `tokosembako.App`.
5. Login contoh: `admin` / `admin123` (ganti segera: `java -cp out tokosembako.util.PasswordUtil <passwordBaru>`
   untuk membuat hash, lalu perbarui kolom `password_hash`).

## Pengujian
`./uji.sh` menjalankan 30 kasus uji otomatis tanpa MySQL. Layer JDBC (`*DAOImpl`) perlu dicoba pada MySQL Anda.

## Kolaborasi tim (GitHub)
Lihat [CONTRIBUTING.md](CONTRIBUTING.md) untuk alur branch, Pull Request, dan aturan tim. Salin `config.example.properties`
menjadi `config.properties` dan unduh JAR MySQL Connector ke `lib/` (keduanya tidak ikut di-commit).
