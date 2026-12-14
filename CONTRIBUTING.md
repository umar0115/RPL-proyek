# Panduan Kolaborasi Tim

## Persiapan (sekali saja)
1. `git clone <url-repo>`
2. Salin `config.example.properties` menjadi `config.properties`, lalu isi sesuai MySQL/XAMPP lokal (port, user, password).
3. Unduh `mysql-connector-j-8.x.jar` ke folder `lib/` (file ini tidak di-commit).
4. Import `database/schema_db_existing.sql` ke database lokal.

## Alur kerja
1. `git checkout main && git pull`
2. Buat branch per tugas: `git checkout -b fitur/nama-singkat` (atau `perbaikan/...`, `docs/...`)
3. Commit kecil dan jelas, contoh: `Tambah validasi periode di FormAnalisis`
4. `git push -u origin <nama-branch>`
5. Buka Pull Request ke `main`, kaitkan dengan Issue (`Closes #nomor`), minta review minimal 1 anggota.
6. Setelah disetujui, merge, lalu `git checkout main && git pull`.

## Aturan
- Jangan push langsung ke `main`.
- Jangan commit `config.properties`, password, atau file `.jar`.
- Perubahan struktur database ditulis sebagai file SQL baru di `database/`, bukan hanya diubah di database lokal.
- Satu PR = satu tugas; jaga ukurannya kecil supaya mudah direview.
- Jalankan `./build.sh` (harus berhasil dikompilasi) dan `./uji.sh` sebelum membuka PR.
