package motocare.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Servis {
    private int id;
    private String noServis;
    private int pelangganId;
    private int penggunaId;
    private LocalDateTime tanggalMasuk;
    private String keluhan;
    private BigDecimal biayaJasa;
    private BigDecimal totalBiaya;
    private String statusServis;
    private String statusBayar;
    private BigDecimal jumlahBayar;
    private BigDecimal kembalian;
    private LocalDateTime tanggalBayar;

    public Servis() {
    }

    public Servis(int id, String noServis, int pelangganId, int penggunaId,
                  LocalDateTime tanggalMasuk, String keluhan, BigDecimal biayaJasa,
                  BigDecimal totalBiaya, String statusServis, String statusBayar,
                  BigDecimal jumlahBayar, BigDecimal kembalian, LocalDateTime tanggalBayar) {
        this.id = id;
        this.noServis = noServis;
        this.pelangganId = pelangganId;
        this.penggunaId = penggunaId;
        this.tanggalMasuk = tanggalMasuk;
        this.keluhan = keluhan;
        this.biayaJasa = biayaJasa;
        this.totalBiaya = totalBiaya;
        this.statusServis = statusServis;
        this.statusBayar = statusBayar;
        this.jumlahBayar = jumlahBayar;
        this.kembalian = kembalian;
        this.tanggalBayar = tanggalBayar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNoServis() { return noServis; }
    public void setNoServis(String noServis) { this.noServis = noServis; }

    public int getPelangganId() { return pelangganId; }
    public void setPelangganId(int pelangganId) { this.pelangganId = pelangganId; }

    public int getPenggunaId() { return penggunaId; }
    public void setPenggunaId(int penggunaId) { this.penggunaId = penggunaId; }

    public LocalDateTime getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDateTime tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }

    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }

    public BigDecimal getBiayaJasa() { return biayaJasa; }
    public void setBiayaJasa(BigDecimal biayaJasa) { this.biayaJasa = biayaJasa; }

    public BigDecimal getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(BigDecimal totalBiaya) { this.totalBiaya = totalBiaya; }

    public String getStatusServis() { return statusServis; }
    public void setStatusServis(String statusServis) { this.statusServis = statusServis; }

    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }

    public BigDecimal getJumlahBayar() { return jumlahBayar; }
    public void setJumlahBayar(BigDecimal jumlahBayar) { this.jumlahBayar = jumlahBayar; }

    public BigDecimal getKembalian() { return kembalian; }
    public void setKembalian(BigDecimal kembalian) { this.kembalian = kembalian; }

    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime tanggalBayar) { this.tanggalBayar = tanggalBayar; }
}