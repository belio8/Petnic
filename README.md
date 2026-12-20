# Petnic - Sistem Informasi Klinik Hewan

Aplikasi desktop (Java Swing + MySQL) untuk klinik hewan. Struktur package mengikuti class diagram:

```
src/
  model/   class data + aturan bisnis (User, Owner, Dokter, Admin, Hewan, Pemeriksaan, dst.)
  dao/     class yang bicara ke database (SQL ada di sini saja)
  ui/      jendela utama (Main) + Tema (warna & alat bantu tampilan)
    umum/    HalamanLogin, HalamanRegistrasi
    owner/   daftar pemeriksaan, pembayaran, riwayat
    dokter/  antrean, pemeriksaan
    admin/   kelola data (owner, dokter, hewan, obat, perawatan), pantau antrean, laporan
```

## Cara menjalankan
1. Jalankan MySQL, lalu import `klinik_hewan.sql` (membuat database `klinik_hewan` + data contoh).
2. Kalau user/password MySQL bukan `root` / kosong, ubah di `src/dao/DatabaseHelper.java`.
3. Kompilasi dan jalankan:

```
javac -encoding UTF-8 -cp lib/mysql-connector-j-26.10.0.jar -d out (semua file .java di src)
java -cp "out;lib/mysql-connector-j-26.10.0.jar" ui.Main        (Windows)
java -cp "out:lib/mysql-connector-j-26.10.0.jar" ui.Main        (Linux/Mac)
```
Di NetBeans/IntelliJ/Eclipse: buka folder ini, tambahkan jar di `lib/` sebagai library, jalankan `ui.Main`.

## Akun contoh
| Role   | Username | Password  |
|--------|----------|-----------|
| Admin  | admin    | admin123  |
| Dokter | dokter1  | dokter123 |
| Owner  | owner1   | owner123  |

## Alur singkat
Owner daftar pemeriksaan -> langsung dapat nomor antrean (tanpa check-in) -> Dokter memanggil pasien
(urut darurat, sedang, biasa) -> Dokter isi rekam medis + obat, lalu selesaikan layanan -> tagihan
terbit -> Owner membayar -> pemasukan muncul di laporan Admin.

## Tips membaca kode
Mulai dari `model/` (paling mudah), lalu `dao/ObatDAO.java` (contoh DAO paling sederhana),
lalu `ui/umum/HalamanLogin.java`. Class `ui/admin/HalamanKelolaData.java` adalah contoh class abstract.
