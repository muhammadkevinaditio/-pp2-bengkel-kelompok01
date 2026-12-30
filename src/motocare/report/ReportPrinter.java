package motocare.report;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import motocare.model.Pengguna;

public final class ReportPrinter {
    private static final DateTimeFormatter TGL_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String GARIS_STRUK = "=".repeat(60);
    private static final String GARIS_STRUK_TIPIS = "-".repeat(60);
    private static final String GARIS_LAPORAN = "=".repeat(80);
    private static final String GARIS_LAPORAN_TIPIS = "-".repeat(80);

    private ReportPrinter() {}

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
