package motocare.report;

import java.math.BigDecimal;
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
