package motocare.report;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import motocare.model.DetailServis;
import motocare.model.Pelanggan;
import motocare.model.Pengguna;
import motocare.model.Restok;
import motocare.model.Servis;
import motocare.model.SukuCadang;

public final class ReportPrinter {
    private static final DateTimeFormatter TGL_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String GARIS_STRUK = "=".repeat(60);
    private static final String GARIS_STRUK_TIPIS = "-".repeat(60);
    private static final String GARIS_LAPORAN = "=".repeat(80);
    private static final String GARIS_LAPORAN_TIPIS = "-".repeat(80);

    private ReportPrinter() {}

    public static String cetakStrukServis(Servis servis, Pelanggan pelanggan, Pengguna petugas,
                                          List<DetailServis> details,
                                          Map<Integer, SukuCadang> sukuCadangMap) {
        if (servis == null) {
            throw new IllegalArgumentException("Data servis tidak boleh null.");
        }

        List<DetailServis> items = (details == null) ? Collections.emptyList() : details;
        Map<Integer, SukuCadang> mapBarang = (sukuCadangMap == null) ? Collections.emptyMap() : sukuCadangMap;

        StringBuilder sb = new StringBuilder();
        sb.append(GARIS_STRUK).append('\n');
        sb.append("                    MOTOCARE BENGKEL MOTOR                  \n");
        sb.append("                       STRUK SERVIS                         \n");
        sb.append(GARIS_STRUK).append('\n');
        sb.append(String.format("No. Servis   : %s%n", safeText(servis.getNoServis())));
        sb.append(String.format("Tgl. Masuk   : %s%n", formatTanggal(servis.getTanggalMasuk())));
        sb.append(String.format("Petugas      : %s%n", formatPetugas(petugas, servis.getPenggunaId())));
        sb.append(GARIS_STRUK_TIPIS).append('\n');

        if (pelanggan != null) {
            sb.append(String.format("Pelanggan    : %s%n", safeText(pelanggan.getNama())));
            sb.append(String.format("No. Polisi   : %s%n", safeText(pelanggan.getNoPolisi())));
            sb.append(String.format("Tipe Motor   : %s%n", safeText(pelanggan.getTipeMotor())));
            sb.append(String.format("No. Telepon  : %s%n", safeText(pelanggan.getNoTelepon())));
        } else {
            sb.append(String.format("Pelanggan    : ID #%d%n", servis.getPelangganId()));
        }
        sb.append(String.format("Keluhan      : %s%n", safeText(servis.getKeluhan())));
        sb.append(GARIS_STRUK_TIPIS).append('\n');

        sb.append(String.format("%-24s %4s %14s %14s%n", "Suku Cadang", "Qty", "Harga", "Subtotal"));
        sb.append(GARIS_STRUK_TIPIS).append('\n');

        BigDecimal totalSparepart = BigDecimal.ZERO;
        if (items.isEmpty()) {
            sb.append("  (Tidak ada pemakaian suku cadang)\n");
        } else {
            for (DetailServis detail : items) {
                SukuCadang sc = mapBarang.get(detail.getSukuCadangId());
                String namaBarang = (sc != null) ? sc.getNamaBarang() : "ID #" + detail.getSukuCadangId();
                BigDecimal subtotal = (detail.getSubtotal() == null) ? BigDecimal.ZERO : detail.getSubtotal();
                totalSparepart = totalSparepart.add(subtotal);
                sb.append(String.format("%-24s %4d %14s %14s%n",
                    potong(namaBarang, 24),
                    detail.getJumlah(),
                    formatRupiah(detail.getHargaSatuan()),
                    formatRupiah(subtotal)
                ));
            }
        }

        sb.append(GARIS_STRUK_TIPIS).append('\n');
        sb.append(String.format("%-43s %16s%n", "Total Suku Cadang", formatRupiah(totalSparepart)));
        sb.append(String.format("%-43s %16s%n", "Biaya Jasa", formatRupiah(servis.getBiayaJasa())));
        sb.append(String.format("%-43s %16s%n", "TOTAL BIAYA", formatRupiah(servis.getTotalBiaya())));
        sb.append(GARIS_STRUK_TIPIS).append('\n');
        sb.append(String.format("Status Servis: %s%n", safeText(servis.getStatusServis())));
        sb.append(String.format("Status Bayar : %s%n", safeText(servis.getStatusBayar())));

        if ("LUNAS".equalsIgnoreCase(servis.getStatusBayar())) {
            sb.append(String.format("Jumlah Bayar : %s%n", formatRupiah(servis.getJumlahBayar())));
            sb.append(String.format("Kembalian    : %s%n", formatRupiah(servis.getKembalian())));
            sb.append(String.format("Tgl. Bayar   : %s%n", formatTanggal(servis.getTanggalBayar())));
        }

        sb.append(GARIS_STRUK).append('\n');
        sb.append("         Terima kasih atas kepercayaan Anda di MotoCare     \n");
        sb.append(GARIS_STRUK).append('\n');
        return sb.toString();
    }

    public static String cetakLaporanTransaksi(List<Servis> daftarServis,
                                               Map<Integer, Pelanggan> pelangganMap,
                                               String judulPeriode) {
        List<Servis> rows = (daftarServis == null) ? Collections.emptyList() : daftarServis;
        Map<Integer, Pelanggan> mapPelanggan = (pelangganMap == null) ? Collections.emptyMap() : pelangganMap;
        String periode = (judulPeriode == null || judulPeriode.trim().isEmpty()) ? "Semua Data" : judulPeriode.trim();

        StringBuilder sb = new StringBuilder();
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append("LAPORAN TRANSAKSI SERVIS - MOTOCARE\n");
        sb.append("Periode : ").append(periode).append('\n');
        sb.append("Dicetak : ").append(formatTanggal(LocalDateTime.now())).append('\n');
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append(String.format("%-20s %-12s %-16s %-12s %16s%n",
            "No. Servis", "No. Polisi", "Tgl. Masuk", "Pembayaran", "Total Biaya"));
        sb.append(GARIS_LAPORAN_TIPIS).append('\n');

        BigDecimal totalPendapatanLunas = BigDecimal.ZERO;
        int jumlahLunas = 0;
        int jumlahBelumLunas = 0;

        if (rows.isEmpty()) {
            sb.append("  (Belum ada data transaksi servis)\n");
        } else {
            for (Servis s : rows) {
                Pelanggan p = mapPelanggan.get(s.getPelangganId());
                String noPolisi = (p != null) ? p.getNoPolisi() : "ID #" + s.getPelangganId();
                BigDecimal total = (s.getTotalBiaya() == null) ? BigDecimal.ZERO : s.getTotalBiaya();
                if ("LUNAS".equalsIgnoreCase(s.getStatusBayar())) {
                    totalPendapatanLunas = totalPendapatanLunas.add(total);
                    jumlahLunas++;
                } else {
                    jumlahBelumLunas++;
                }
                sb.append(String.format("%-20s %-12s %-16s %-12s %16s%n",
                    potong(s.getNoServis(), 20),
                    potong(noPolisi, 12),
                    formatTanggal(s.getTanggalMasuk()),
                    potong(s.getStatusBayar(), 12),
                    formatRupiah(total)
                ));
            }
        }

        sb.append(GARIS_LAPORAN_TIPIS).append('\n');
        sb.append(String.format("Total Transaksi        : %d (LUNAS: %d | BELUM_LUNAS: %d)%n",
            rows.size(), jumlahLunas, jumlahBelumLunas));
        sb.append(String.format("Total Pendapatan Lunas : %s%n", formatRupiah(totalPendapatanLunas)));
        sb.append(GARIS_LAPORAN).append('\n');
        return sb.toString();
    }

    public static String cetakLaporanStokMenipis(List<SukuCadang> daftarStokMenipis) {
        List<SukuCadang> rows = (daftarStokMenipis == null) ? Collections.emptyList() : daftarStokMenipis;

        StringBuilder sb = new StringBuilder();
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append("LAPORAN STOK SUKU CADANG MENIPIS - MOTOCARE\n");
        sb.append("Dicetak : ").append(formatTanggal(LocalDateTime.now())).append('\n');
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append(String.format("%-12s %-30s %8s %10s %12s%n",
            "Kode", "Nama Barang", "Stok", "Minimum", "Status"));
        sb.append(GARIS_LAPORAN_TIPIS).append('\n');

        if (rows.isEmpty()) {
            sb.append("  (Semua stok suku cadang dalam kondisi aman)\n");
        } else {
            for (SukuCadang sc : rows) {
                String status = (sc.getStok() == 0) ? "HABIS" : "MENIPIS";
                sb.append(String.format("%-12s %-30s %8d %10d %12s%n",
                    potong(sc.getKodeBarang(), 12),
                    potong(sc.getNamaBarang(), 30),
                    sc.getStok(),
                    sc.getStokMinimum(),
                    status
                ));
            }
        }

        sb.append(GARIS_LAPORAN_TIPIS).append('\n');
        sb.append(String.format("Total Item Perlu Restok : %d%n", rows.size()));
        sb.append(GARIS_LAPORAN).append('\n');
        return sb.toString();
    }

    public static String cetakLaporanRestok(List<Restok> daftarRestok,
                                            Map<Integer, SukuCadang> sukuCadangMap,
                                            Map<Integer, Pengguna> penggunaMap) {
        List<Restok> rows = (daftarRestok == null) ? Collections.emptyList() : daftarRestok;
        Map<Integer, SukuCadang> mapBarang = (sukuCadangMap == null) ? Collections.emptyMap() : sukuCadangMap;
        Map<Integer, Pengguna> mapPengguna = (penggunaMap == null) ? Collections.emptyMap() : penggunaMap;

        StringBuilder sb = new StringBuilder();
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append("LAPORAN RIWAYAT RESTOK SUKU CADANG - MOTOCARE\n");
        sb.append("Dicetak : ").append(formatTanggal(LocalDateTime.now())).append('\n');
        sb.append(GARIS_LAPORAN).append('\n');
        sb.append(String.format("%-20s %-16s %-18s %6s %16s%n",
            "No. Restok", "Tgl. Restok", "Suku Cadang", "Masuk", "Total Beli"));
        sb.append(GARIS_LAPORAN_TIPIS).append('\n');

        BigDecimal totalPengeluaran = BigDecimal.ZERO;
        if (rows.isEmpty()) {
            sb.append("  (Belum ada riwayat restok suku cadang)\n");
        } else {
            for (Restok r : rows) {
                SukuCadang sc = mapBarang.get(r.getSukuCadangId());
                String namaBarang = (sc != null) ? sc.getNamaBarang() : "ID #" + r.getSukuCadangId();
                Pengguna petugas = mapPengguna.get(r.getPenggunaId());
                BigDecimal totalBeli = (r.getTotalBeli() == null) ? BigDecimal.ZERO : r.getTotalBeli();
                totalPengeluaran = totalPengeluaran.add(totalBeli);

                sb.append(String.format("%-20s %-16s %-18s %6d %16s%n",
                    potong(r.getNoRestok(), 20),
                    formatTanggal(r.getTanggalRestok()),
                    potong(namaBarang, 18),
                    r.getJumlahMasuk(),
                    formatRupiah(totalBeli)
                ));
                sb.append(String.format("   Supplier: %s | Petugas: %s%n",
                    potong(r.getSupplier(), 30),
                    potong(formatPetugas(petugas, r.getPenggunaId()), 25)
                ));
            }
        }

        sb.append(GARIS_LAPORAN_TIPIS).append('\n');
        sb.append(String.format("Total Transaksi Restok : %d%n", rows.size()));
        sb.append(String.format("Total Pembelian Restok : %s%n", formatRupiah(totalPengeluaran)));
        sb.append(GARIS_LAPORAN).append('\n');
        return sb.toString();
    }

    public static Path simpanKeFile(String konten, Path pathTujuan) throws IOException {
        if (pathTujuan == null) {
            throw new IllegalArgumentException("Path tujuan file tidak boleh null.");
        }
        Path parent = pathTujuan.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(pathTujuan, (konten == null) ? "" : konten, StandardCharsets.UTF_8);
        return pathTujuan;
    }

    public static String formatRupiah(BigDecimal amount) {
        BigDecimal safe = (amount == null) ? BigDecimal.ZERO : amount;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        return "Rp " + df.format(safe);
    }

    private static String formatTanggal(LocalDateTime dt) {
        return (dt == null) ? "-" : dt.format(TGL_FORMAT);
    }

    private static String formatPetugas(Pengguna petugas, int penggunaId) {
        if (petugas == null) {
            return "ID #" + penggunaId;
        }
        return safeText(petugas.getNamaLengkap()) + " (" + safeText(petugas.getRole()) + ")";
    }

    private static String safeText(String text) {
        return (text == null || text.isBlank()) ? "-" : text.trim();
    }

    private static String potong(String text, int maxLen) {
        String safe = safeText(text);
        if (safe.length() <= maxLen) {
            return safe;
        }
        if (maxLen <= 3) {
            return safe.substring(0, maxLen);
        }
        return safe.substring(0, maxLen - 3) + "...";
    }
}
