package motocare.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Restok {
    private int id;
    private String noRestok;
    private int sukuCadangId;
    private int penggunaId;
    private LocalDateTime tanggalRestok;
    private String supplier;
    private int jumlahMasuk;
    private BigDecimal hargaBeliSatuan;
    private BigDecimal totalBeli;

    public Restok() {
    }

    public Restok(int id, String noRestok, int sukuCadangId, int penggunaId,
                  LocalDateTime tanggalRestok, String supplier, int jumlahMasuk,
                  BigDecimal hargaBeliSatuan, BigDecimal totalBeli) {
        this.id = id;
        this.noRestok = noRestok;
        this.sukuCadangId = sukuCadangId;
        this.penggunaId = penggunaId;
        this.tanggalRestok = tanggalRestok;
        this.supplier = supplier;
        this.jumlahMasuk = jumlahMasuk;
        this.hargaBeliSatuan = hargaBeliSatuan;
        this.totalBeli = totalBeli;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNoRestok() { return noRestok; }
    public void setNoRestok(String noRestok) { this.noRestok = noRestok; }

    public int getSukuCadangId() { return sukuCadangId; }
    public void setSukuCadangId(int sukuCadangId) { this.sukuCadangId = sukuCadangId; }

    public int getPenggunaId() { return penggunaId; }
    public void setPenggunaId(int penggunaId) { this.penggunaId = penggunaId; }

    public LocalDateTime getTanggalRestok() { return tanggalRestok; }
    public void setTanggalRestok(LocalDateTime tanggalRestok) { this.tanggalRestok = tanggalRestok; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public int getJumlahMasuk() { return jumlahMasuk; }
    public void setJumlahMasuk(int jumlahMasuk) { this.jumlahMasuk = jumlahMasuk; }

    public BigDecimal getHargaBeliSatuan() { return hargaBeliSatuan; }
    public void setHargaBeliSatuan(BigDecimal hargaBeliSatuan) { this.hargaBeliSatuan = hargaBeliSatuan; }

    public BigDecimal getTotalBeli() { return totalBeli; }
    public void setTotalBeli(BigDecimal totalBeli) { this.totalBeli = totalBeli; }
}