@'
# MotoCare - Sistem Manajemen Bengkel Motor

Aplikasi desktop berbasis Java Swing dan MySQL untuk mengelola data pelanggan, stok suku cadang, restok, transaksi servis, pembayaran, serta cetak/ekspor laporan bengkel motor.

## Fitur Utama
- Autentikasi pengguna dengan pembagian hak akses `ADMIN` dan `KASIR` (password di-hash dengan SHA-256 + salt).
- Manajemen data **Pelanggan** (CRUD & pencarian nama/no. polisi).
- Manajemen **Suku Cadang** (CRUD khusus Admin, lihat data & filter stok menipis/habis untuk Kasir).
- Pencatatan **Restok** suku cadang otomatis menambah stok (khusus Admin).
- **Transaksi Servis**: pendaftaran servis, kelola detail suku cadang, status pengerjaan (`MENUNGGU` / `SELESAI_DIKERJAKAN`), pembayaran (`BELUM_LUNAS` / `LUNAS`) beserta kembalian, dan cetak struk.
- **Laporan & Ekspor**: laporan transaksi servis, stok menipis, dan riwayat restok (preview, simpan ke `.txt`, dan cetak).
- **Manajemen Pengguna** (daftar akun & update profil khusus Admin) serta fitur ubah password sendiri.

## Struktur Folder
```text
src/
  motocare/
    Main.java
    model/       # Entity & model (Admin, Kasir, Pengguna, Pelanggan, SukuCadang, Servis, DetailServis, Restok)
    dao/         # Interface DAO & DaoException
    dao/impl/    # Implementasi JDBC MySQL
    service/     # Logika bisnis & validasi
    report/      # Format struk, laporan, dan simpan ke file .txt
    util/        # Koneksi DB, PasswordUtil, ValidationUtil, DataSeeder
    view/        # Antarmuka Java Swing (LoginFrame, MainFrame, dan panel per modul)
sql/
  schema.sql     # Skema database db_motocare (6 tabel)
lib/
  mysql-connector-j-9.5.0.jar
config/
  db.properties  # Konfigurasi koneksi MySQL lokal