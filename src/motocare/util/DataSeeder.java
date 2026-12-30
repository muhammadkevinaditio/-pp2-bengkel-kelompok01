package motocare.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import motocare.dao.DetailServisDao;
import motocare.dao.PelangganDao;
import motocare.dao.PenggunaDao;
import motocare.dao.RestokDao;
import motocare.dao.ServisDao;
import motocare.dao.SukuCadangDao;
import motocare.dao.impl.JdbcDetailServisDao;
import motocare.dao.impl.JdbcPelangganDao;
import motocare.dao.impl.JdbcPenggunaDao;
import motocare.dao.impl.JdbcRestokDao;
import motocare.dao.impl.JdbcServisDao;
import motocare.dao.impl.JdbcSukuCadangDao;
import motocare.model.DetailServis;
import motocare.model.Pelanggan;
import motocare.model.Pengguna;
import motocare.model.Restok;
import motocare.model.Servis;
import motocare.model.SukuCadang;
import motocare.report.ReportPrinter;
import motocare.service.AuthService;
import motocare.service.PelangganService;
import motocare.service.RestokService;
import motocare.service.ServisService;
import motocare.service.SukuCadangService;

public final class DataSeeder {
    private DataSeeder() {}

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL Connector/J tidak ditemukan di classpath.");
            return;
        }

        try {
            // 1. Seed akun awal langsung lewat PreparedStatement agar hash PasswordUtil pasti sesuai
            int adminId = ensurePengguna("admin", "admin123", "Administrator MotoCare", "ADMIN");
            int kasirId = ensurePengguna("kasir", "kasir123", "Kasir Front Desk", "KASIR");

            // 2. Wiring DAO & Service
            PenggunaDao penggunaDao = new JdbcPenggunaDao();
            PelangganDao pelangganDao = new JdbcPelangganDao();
            SukuCadangDao sukuCadangDao = new JdbcSukuCadangDao();
            ServisDao servisDao = new JdbcServisDao();
            DetailServisDao detailServisDao = new JdbcDetailServisDao();
            RestokDao restokDao = new JdbcRestokDao();

            AuthService authService = new AuthService(penggunaDao);
            PelangganService pelangganService = new PelangganService(pelangganDao);
            SukuCadangService sukuCadangService = new SukuCadangService(sukuCadangDao);
            RestokService restokService = new RestokService(restokDao, sukuCadangDao, penggunaDao);
            ServisService servisService = new ServisService(
                servisDao, detailServisDao, pelangganDao, sukuCadangDao, penggunaDao
            );

            // 3. Verifikasi login akun seed
            Pengguna loggedAdmin = authService.login("admin", "admin123");
            authService.logout();
            Pengguna kasirUser = authService.login("kasir", "kasir123");
            System.out.println("Tes login OK -> " + loggedAdmin.getUsername() + " & " + kasirUser.getUsername());

            // 4. Seed master pelanggan
            Pelanggan budi = ensurePelanggan(pelangganService,
                "Budi Santoso", "081234567890", "B 1234 ABC", "Honda Beat");
            Pelanggan siti = ensurePelanggan(pelangganService,
                "Siti Aminah", "081298765432", "D 5678 DEF", "Yamaha NMAX");
            ensurePelanggan(pelangganService,
                "Andi Wijaya", "085611223344", "B 9012 GHI", "Honda Vario 160");
            ensurePelanggan(pelangganService,
                "Dewi Lestari", "081355667788", "F 3456 JKL", "Yamaha Aerox");

            // 5. Seed master suku cadang (KAM-01, FIL-01 = MENIPIS; VBL-01 = HABIS)
            SukuCadang oli = ensureSukuCadang(sukuCadangService,
                "OLI-01", "Oli Mesin Matic 800ml", new BigDecimal("55000.00"), 10, 5);
            SukuCadang busi = ensureSukuCadang(sukuCadangService,
                "BUS-01", "Busi NGK Standar", new BigDecimal("25000.00"), 15, 5);
            ensureSukuCadang(sukuCadangService,
                "KAM-01", "Kampas Rem Depan", new BigDecimal("45000.00"), 4, 5);
            SukuCadang filter = ensureSukuCadang(sukuCadangService,
                "FIL-01", "Filter Udara Matic", new BigDecimal("40000.00"), 3, 5);
            ensureSukuCadang(sukuCadangService,
                "VBL-01", "V-Belt Matic Set", new BigDecimal("135000.00"), 0, 3);
            SukuCadang aki = ensureSukuCadang(sukuCadangService,
                "AKI-01", "Aki Kering 12V", new BigDecimal("210000.00"), 2, 3);

            // 6. Seed riwayat restok (hanya dieksekusi jika no_restok belum ada)
            ensureRestok(restokService, "RST-SEED-001", oli.getId(), adminId,
                "PT Sumber Jaya Part", 10, new BigDecimal("42000.00"));
            ensureRestok(restokService, "RST-SEED-002", aki.getId(), adminId,
                "CV Mitra Motor", 4, new BigDecimal("165000.00"));

            // 7. Seed transaksi servis selesai & lunas (SRV-SEED-001)
            Servis srv1 = seedServisLunas(servisService, budi.getId(), kasirId, oli.getId(), busi.getId());

            // 8. Seed transaksi servis masih menunggu & belum lunas (SRV-SEED-002)
            seedServisMenunggu(servisService, siti.getId(), kasirId, filter.getId());

            // 9. Uji cetak struk SRV-SEED-001 menggunakan ReportPrinter
            Map<Integer, SukuCadang> mapBarang = new HashMap<>();
            for (SukuCadang sc : sukuCadangService.getAll()) {
                mapBarang.put(sc.getId(), sc);
            }
            List<DetailServis> detailSrv1 = servisService.getDetailByServisId(srv1.getId());
            System.out.println("\nSeeding selesai! Contoh output struk SRV-SEED-001:\n");
            System.out.println(ReportPrinter.cetakStrukServis(srv1, budi, kasirUser, detailSrv1, mapBarang));
            System.out.println("Jumlah item stok menipis/habis: " + sukuCadangService.getStokMenipis().size());
        } catch (Exception e) {
            System.err.println("Seeding GAGAL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int ensurePengguna(String username, String plainPassword,
                                      String namaLengkap, String role) throws SQLException {
        String findSql = "SELECT id_pengguna FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[SKIP] Pengguna sudah ada: " + username);
                        return rs.getInt("id_pengguna");
                    }
                }
            }

            String insertSql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, role) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, username);
                ps.setString(2, PasswordUtil.hashPassword(plainPassword));
                ps.setString(3, namaLengkap);
                ps.setString(4, role);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[OK] Pengguna dibuat: " + username + " (" + role + ")");
                        return rs.getInt("id_pengguna");
                    }
                }
            }
            throw new SQLException("Gagal membaca id pengguna setelah insert: " + username);
        }
    }

    private static Pelanggan ensurePelanggan(PelangganService service, String nama,
                                             String noTelepon, String noPolisi, String tipeMotor) {
        Optional<Pelanggan> existing = service.findByNoPolisi(noPolisi);
        if (existing.isPresent()) {
            System.out.println("[SKIP] Pelanggan sudah ada: " + noPolisi);
            return existing.get();
        }
        Pelanggan saved = service.tambah(nama, noTelepon, noPolisi, tipeMotor);
        System.out.println("[OK] Pelanggan dibuat: " + nama + " (" + noPolisi + ")");
        return saved;
    }

    private static SukuCadang ensureSukuCadang(SukuCadangService service, String kode, String nama,
                                               BigDecimal hargaJual, int stok, int stokMinimum) {
        Optional<SukuCadang> existing = service.findByKodeBarang(kode);
        if (existing.isPresent()) {
            System.out.println("[SKIP] Suku cadang sudah ada: " + kode);
            return existing.get();
        }
        SukuCadang saved = service.tambah(kode, nama, hargaJual, stok, stokMinimum);
        System.out.println("[OK] Suku cadang dibuat: " + kode + " - " + nama);
        return saved;
    }

    private static Restok ensureRestok(RestokService service, String noRestok, int sukuCadangId,
                                       int penggunaId, String supplier, int jumlahMasuk,
                                       BigDecimal hargaBeliSatuan) {
        Optional<Restok> existing = service.findByNoRestok(noRestok);
        if (existing.isPresent()) {
            System.out.println("[SKIP] Restok sudah ada: " + noRestok);
            return existing.get();
        }
        Restok saved = service.catatRestok(noRestok, sukuCadangId, penggunaId,
            supplier, jumlahMasuk, hargaBeliSatuan);
        System.out.println("[OK] Restok dicatat: " + noRestok);
        return saved;
    }

    private static Servis seedServisLunas(ServisService service, int pelangganId, int kasirId,
                                          int oliId, int busiId) {
        String noServis = "SRV-SEED-001";
        Optional<Servis> existing = service.findByNoServis(noServis);
        if (existing.isPresent()) {
            System.out.println("[SKIP] Servis sudah ada: " + noServis);
            return existing.get();
        }
        Servis srv = service.daftarServis(noServis, pelangganId, kasirId,
            "Ganti oli rutin dan cek rem depan", new BigDecimal("35000.00"));
        service.tambahSukuCadang(srv.getId(), oliId, 1);
        service.tambahSukuCadang(srv.getId(), busiId, 1);
        service.tandaiSelesaiDikerjakan(srv.getId());
        Servis lunas = service.prosesPembayaran(srv.getId(), new BigDecimal("150000.00"));
        System.out.println("[OK] Servis selesai & lunas: " + noServis);
        return lunas;
    }

    private static Servis seedServisMenunggu(ServisService service, int pelangganId, int kasirId,
                                             int filterId) {
        String noServis = "SRV-SEED-002";
        Optional<Servis> existing = service.findByNoServis(noServis);
        if (existing.isPresent()) {
            System.out.println("[SKIP] Servis sudah ada: " + noServis);
            return existing.get();
        }
        Servis srv = service.daftarServis(noServis, pelangganId, kasirId,
            "Tarikan berat dan filter udara kotor", new BigDecimal("40000.00"));
        service.tambahSukuCadang(srv.getId(), filterId, 1);
        System.out.println("[OK] Servis menunggu dibuat: " + noServis);
        return service.getById(srv.getId());
    }
}
