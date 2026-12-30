package motocare.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import motocare.dao.DetailServisDao;
import motocare.dao.PelangganDao;
import motocare.dao.PenggunaDao;
import motocare.dao.ServisDao;
import motocare.dao.SukuCadangDao;
import motocare.model.DetailServis;
import motocare.model.Servis;
import motocare.model.SukuCadang;
import motocare.util.ValidationUtil;

public class ServisService {
    public static final String STATUS_MENUNGGU = "MENUNGGU";
    public static final String STATUS_SELESAI = "SELESAI_DIKERJAKAN";
    public static final String BAYAR_BELUM_LUNAS = "BELUM_LUNAS";
    public static final String BAYAR_LUNAS = "LUNAS";

    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");

    private final ServisDao servisDao;
    private final DetailServisDao detailServisDao;
    private final PelangganDao pelangganDao;
    private final SukuCadangDao sukuCadangDao;
    private final PenggunaDao penggunaDao;

    public ServisService(ServisDao servisDao, DetailServisDao detailServisDao,
                         PelangganDao pelangganDao, SukuCadangDao sukuCadangDao,
                         PenggunaDao penggunaDao) {
        if (servisDao == null || detailServisDao == null || pelangganDao == null
                || sukuCadangDao == null || penggunaDao == null) {
            throw new IllegalArgumentException("Semua DAO pada ServisService tidak boleh null.");
        }
        this.servisDao = servisDao;
        this.detailServisDao = detailServisDao;
        this.pelangganDao = pelangganDao;
        this.sukuCadangDao = sukuCadangDao;
        this.penggunaDao = penggunaDao;
    }

    public List<Servis> getAll() {
        return servisDao.findAll();
    }

    public Servis getById(int id) {
        return servisDao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Transaksi servis dengan ID " + id + " tidak ditemukan."));
    }

    public Optional<Servis> findByNoServis(String noServis) {
        if (ValidationUtil.isBlank(noServis)) {
            return Optional.empty();
        }
        return servisDao.findByNoServis(noServis.trim().toUpperCase());
    }

    public List<Servis> getByStatusServis(String statusServis) {
        return servisDao.findByStatusServis(validateStatusServis(statusServis));
    }

    public List<Servis> getByStatusBayar(String statusBayar) {
        return servisDao.findByStatusBayar(validateStatusBayar(statusBayar));
    }

    public List<Servis> getByPelangganId(int pelangganId) {
        return servisDao.findByPelangganId(pelangganId);
    }

    public List<DetailServis> getDetailByServisId(int servisId) {
        getById(servisId);
        return detailServisDao.findByServisId(servisId);
    }

    public Servis daftarServis(String noServis, int pelangganId, int penggunaId,
                               String keluhan, BigDecimal biayaJasa) {
        String validNo = ValidationUtil.isBlank(noServis)
            ? generateNoServis()
            : noServis.trim().toUpperCase();
        if (validNo.length() > 20) {
            throw new IllegalArgumentException("Nomor servis maksimal 20 karakter.");
        }
        if (servisDao.findByNoServis(validNo).isPresent()) {
            throw new IllegalArgumentException("Nomor servis '" + validNo + "' sudah digunakan.");
        }

        if (pelangganDao.findById(pelangganId).isEmpty()) {
            throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
        }
        if (penggunaDao.findById(penggunaId).isEmpty()) {
            throw new IllegalArgumentException("Pengguna pencatat tidak ditemukan.");
        }
        if (ValidationUtil.isBlank(keluhan)) {
            throw new IllegalArgumentException("Keluhan servis wajib diisi.");
        }

        BigDecimal validBiayaJasa = (biayaJasa == null)
            ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
            : validateNonNegativeMoney(biayaJasa, "Biaya jasa");

        Servis servis = new Servis(
            0, validNo, pelangganId, penggunaId, LocalDateTime.now(),
            keluhan.trim(), validBiayaJasa, validBiayaJasa,
            STATUS_MENUNGGU, BAYAR_BELUM_LUNAS, null, null, null
        );
        return servisDao.insert(servis);
    }

    public Servis updateServis(int servisId, String keluhan, BigDecimal biayaJasa) {
        Servis servis = getById(servisId);
        ensureBelumLunas(servis, "mengubah data servis");

        if (ValidationUtil.isBlank(keluhan)) {
            throw new IllegalArgumentException("Keluhan servis wajib diisi.");
        }
        BigDecimal validBiayaJasa = validateNonNegativeMoney(biayaJasa, "Biaya jasa");
        BigDecimal totalBaru = hitungTotalSukuCadang(servisId).add(validBiayaJasa)
            .setScale(2, RoundingMode.HALF_UP);

        servis.setKeluhan(keluhan.trim());
        servis.setBiayaJasa(validBiayaJasa);
        servis.setTotalBiaya(totalBaru);
        if (!servisDao.update(servis)) {
            throw new IllegalStateException("Gagal memperbarui data servis.");
        }
        return servis;
    }

    public DetailServis tambahSukuCadang(int servisId, int sukuCadangId, int jumlah) {
        Servis servis = getById(servisId);
        ensureBelumLunas(servis, "menambah suku cadang");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pemakaian harus lebih dari 0.");
        }

        SukuCadang sukuCadang = sukuCadangDao.findById(sukuCadangId)
            .orElseThrow(() -> new IllegalArgumentException("Suku cadang tidak ditemukan."));
        int stokLama = sukuCadang.getStok();
        if (stokLama < jumlah) {
            throw new IllegalStateException("Stok suku cadang tidak mencukupi. Sisa stok: " + stokLama);
        }

        BigDecimal hargaSatuan = sukuCadang.getHargaJual().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = hargaSatuan.multiply(BigDecimal.valueOf(jumlah))
            .setScale(2, RoundingMode.HALF_UP);

        DetailServis detail = new DetailServis(0, servisId, sukuCadangId, jumlah, hargaSatuan, subtotal);
        DetailServis saved = detailServisDao.insert(detail);

        boolean stokUpdated = false;
        try {
            if (!sukuCadangDao.updateStok(sukuCadangId, stokLama - jumlah)) {
                throw new IllegalStateException("Gagal mengurangi stok suku cadang.");
            }
            stokUpdated = true;
            recalculateTotalBiaya(servisId, servis.getBiayaJasa());
        } catch (RuntimeException e) {
            if (stokUpdated) {
                try {
                    sukuCadangDao.updateStok(sukuCadangId, stokLama);
                } catch (RuntimeException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            try {
                detailServisDao.delete(saved.getId());
            } catch (RuntimeException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        }
        return saved;
    }

    public DetailServis ubahJumlahSukuCadang(int detailId, int jumlahBaru) {
        DetailServis detail = detailServisDao.findById(detailId)
            .orElseThrow(() -> new IllegalArgumentException("Detail servis dengan ID " + detailId + " tidak ditemukan."));
        Servis servis = getById(detail.getServisId());
        ensureBelumLunas(servis, "mengubah jumlah suku cadang");
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah pemakaian harus lebih dari 0.");
        }

        SukuCadang sukuCadang = sukuCadangDao.findById(detail.getSukuCadangId())
            .orElseThrow(() -> new IllegalStateException("Suku cadang terkait tidak ditemukan."));

        int jumlahLama = detail.getJumlah();
        BigDecimal subtotalLama = detail.getSubtotal();
        int selisih = jumlahBaru - jumlahLama;
        int stokLama = sukuCadang.getStok();
        if (selisih > 0 && stokLama < selisih) {
            throw new IllegalStateException("Stok suku cadang tidak mencukupi. Sisa stok: " + stokLama);
        }

        BigDecimal subtotalBaru = detail.getHargaSatuan()
            .multiply(BigDecimal.valueOf(jumlahBaru))
            .setScale(2, RoundingMode.HALF_UP);
        detail.setJumlah(jumlahBaru);
        detail.setSubtotal(subtotalBaru);

        if (!detailServisDao.update(detail)) {
            throw new IllegalStateException("Gagal memperbarui detail servis.");
        }

        boolean stokUpdated = false;
        try {
            if (!sukuCadangDao.updateStok(sukuCadang.getId(), stokLama - selisih)) {
                throw new IllegalStateException("Gagal memperbarui stok suku cadang.");
            }
            stokUpdated = true;
            recalculateTotalBiaya(servis.getId(), servis.getBiayaJasa());
        } catch (RuntimeException e) {
            if (stokUpdated) {
                try {
                    sukuCadangDao.updateStok(sukuCadang.getId(), stokLama);
                } catch (RuntimeException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            detail.setJumlah(jumlahLama);
            detail.setSubtotal(subtotalLama);
            try {
                detailServisDao.update(detail);
            } catch (RuntimeException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        }
        return detail;
    }

    public void hapusDetailSukuCadang(int detailId) {
        DetailServis detail = detailServisDao.findById(detailId)
            .orElseThrow(() -> new IllegalArgumentException("Detail servis dengan ID " + detailId + " tidak ditemukan."));
        Servis servis = getById(detail.getServisId());
        ensureBelumLunas(servis, "menghapus suku cadang");

        SukuCadang sukuCadang = sukuCadangDao.findById(detail.getSukuCadangId())
            .orElseThrow(() -> new IllegalStateException("Suku cadang terkait tidak ditemukan."));
        int stokLama = sukuCadang.getStok();

        if (!detailServisDao.delete(detailId)) {
            throw new IllegalStateException("Gagal menghapus detail servis.");
        }
        try {
            if (!sukuCadangDao.updateStok(sukuCadang.getId(), stokLama + detail.getJumlah())) {
                throw new IllegalStateException("Gagal mengembalikan stok suku cadang.");
            }
            recalculateTotalBiaya(servis.getId(), servis.getBiayaJasa());
        } catch (RuntimeException e) {
            try {
                sukuCadangDao.updateStok(sukuCadang.getId(), stokLama);
                detailServisDao.insert(new DetailServis(
                    0, detail.getServisId(), detail.getSukuCadangId(),
                    detail.getJumlah(), detail.getHargaSatuan(), detail.getSubtotal()
                ));
            } catch (RuntimeException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        }
    }

    public void tandaiSelesaiDikerjakan(int servisId) {
        ubahStatusServis(servisId, STATUS_SELESAI);
    }

    public void ubahStatusServis(int servisId, String statusBaru) {
        Servis servis = getById(servisId);
        String validStatus = validateStatusServis(statusBaru);
        if (BAYAR_LUNAS.equals(servis.getStatusBayar()) && STATUS_MENUNGGU.equals(validStatus)) {
            throw new IllegalStateException("Status servis yang sudah LUNAS tidak dapat dikembalikan ke MENUNGGU.");
        }
        if (!servisDao.updateStatusServis(servisId, validStatus)) {
            throw new IllegalStateException("Gagal memperbarui status servis.");
        }
    }

    public Servis prosesPembayaran(int servisId, BigDecimal jumlahBayar) {
        Servis servis = getById(servisId);
        ensureBelumLunas(servis, "memproses pembayaran");
        if (!STATUS_SELESAI.equals(servis.getStatusServis())) {
            throw new IllegalStateException("Pembayaran hanya dapat diproses setelah status servis SELESAI_DIKERJAKAN.");
        }

        BigDecimal totalBiaya = recalculateTotalBiaya(servisId, servis.getBiayaJasa());
        BigDecimal validBayar = validateNonNegativeMoney(jumlahBayar, "Jumlah bayar");
        if (validBayar.compareTo(totalBiaya) < 0) {
            throw new IllegalArgumentException(
                "Jumlah bayar kurang dari total biaya (Rp " + totalBiaya.toPlainString() + ")."
            );
        }

        BigDecimal kembalian = validBayar.subtract(totalBiaya).setScale(2, RoundingMode.HALF_UP);
        LocalDateTime waktuBayar = LocalDateTime.now();

        if (!servisDao.updatePembayaran(servisId, BAYAR_LUNAS, validBayar, kembalian, waktuBayar)) {
            throw new IllegalStateException("Gagal menyimpan data pembayaran.");
        }

        servis.setTotalBiaya(totalBiaya);
        servis.setStatusBayar(BAYAR_LUNAS);
        servis.setJumlahBayar(validBayar);
        servis.setKembalian(kembalian);
        servis.setTanggalBayar(waktuBayar);
        return servis;
    }

    public void hapusServis(int servisId) {
        Servis servis = getById(servisId);
        ensureBelumLunas(servis, "menghapus transaksi servis");

        List<DetailServis> details = detailServisDao.findByServisId(servisId);
        Map<Integer, Integer> jumlahPerBarang = new HashMap<>();
        for (DetailServis detail : details) {
            jumlahPerBarang.merge(detail.getSukuCadangId(), detail.getJumlah(), Integer::sum);
        }

        Map<Integer, Integer> stokLamaMap = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : jumlahPerBarang.entrySet()) {
            SukuCadang sc = sukuCadangDao.findById(entry.getKey())
                .orElseThrow(() -> new IllegalStateException("Suku cadang terkait tidak ditemukan."));
            stokLamaMap.put(sc.getId(), sc.getStok());
        }

        Map<Integer, Integer> updatedStock = new HashMap<>();
        try {
            for (Map.Entry<Integer, Integer> entry : jumlahPerBarang.entrySet()) {
                int idBarang = entry.getKey();
                int stokLama = stokLamaMap.get(idBarang);
                if (!sukuCadangDao.updateStok(idBarang, stokLama + entry.getValue())) {
                    throw new IllegalStateException("Gagal mengembalikan stok suku cadang ID " + idBarang);
                }
                updatedStock.put(idBarang, stokLama);
            }
            if (!servisDao.delete(servisId)) {
                throw new IllegalStateException("Gagal menghapus transaksi servis.");
            }
        } catch (RuntimeException e) {
            for (Map.Entry<Integer, Integer> revert : updatedStock.entrySet()) {
                try {
                    sukuCadangDao.updateStok(revert.getKey(), revert.getValue());
                } catch (RuntimeException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        }
    }

    public BigDecimal hitungTotalSukuCadang(int servisId) {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailServis detail : detailServisDao.findByServisId(servisId)) {
            if (detail.getSubtotal() != null) {
                total = total.add(detail.getSubtotal());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public String generateNoServis() {
        return "SRV-" + LocalDateTime.now().format(NO_FORMAT);
    }

    private BigDecimal recalculateTotalBiaya(int servisId, BigDecimal biayaJasa) {
        BigDecimal jasa = (biayaJasa == null) ? BigDecimal.ZERO : biayaJasa;
        BigDecimal total = hitungTotalSukuCadang(servisId).add(jasa).setScale(2, RoundingMode.HALF_UP);
        if (!servisDao.updateTotalBiaya(servisId, total)) {
            throw new IllegalStateException("Gagal memperbarui total biaya servis.");
        }
        return total;
    }

    private void ensureBelumLunas(Servis servis, String aksi) {
        if (BAYAR_LUNAS.equals(servis.getStatusBayar())) {
            throw new IllegalStateException("Tidak dapat " + aksi + " karena servis sudah LUNAS.");
        }
    }

    private BigDecimal validateNonNegativeMoney(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " tidak boleh negatif.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String validateStatusServis(String status) {
        if (ValidationUtil.isBlank(status)) {
            throw new IllegalArgumentException("Status servis wajib diisi.");
        }
        String normalized = status.trim().toUpperCase();
        if (!STATUS_MENUNGGU.equals(normalized) && !STATUS_SELESAI.equals(normalized)) {
            throw new IllegalArgumentException("Status servis harus MENUNGGU atau SELESAI_DIKERJAKAN.");
        }
        return normalized;
    }

    private String validateStatusBayar(String status) {
        if (ValidationUtil.isBlank(status)) {
            throw new IllegalArgumentException("Status bayar wajib diisi.");
        }
        String normalized = status.trim().toUpperCase();
        if (!BAYAR_BELUM_LUNAS.equals(normalized) && !BAYAR_LUNAS.equals(normalized)) {
            throw new IllegalArgumentException("Status bayar harus BELUM_LUNAS atau LUNAS.");
        }
        return normalized;
    }
}