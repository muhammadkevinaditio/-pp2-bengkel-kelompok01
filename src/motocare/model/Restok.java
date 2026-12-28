package motocare.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Restok {
    private int id;
    private int sukuCadangId;
    private int penggunaId;
    private int jumlahTambah;
    private BigDecimal hargaBeliSatuan;
    private String catatan;
    private LocalDateTime tanggalRestok;

    public Restok() {
    }

    public Restok(int id, int sukuCadangId, int penggunaId, int jumlahTambah,
                  BigDecimal hargaBeliSatuan, String catatan, LocalDateTime tanggalRestok) {
        this.id = id;
        this.sukuCadangId = sukuCadangId;
        this.penggunaId = penggunaId;
        this.jumlahTambah = jumlahTambah;
        this.hargaBeliSatuan = hargaBeliSatuan;
        this.catatan = catatan;
        this.tanggalRestok = tanggalRestok;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSukuCadangId() { return sukuCadangId; }
    public void setSukuCadangId(int sukuCadangId) { this.sukuCadangId = sukuCadangId; }

    public int getPenggunaId() { return penggunaId; }
    public void setPenggunaId(int penggunaId) { this.penggunaId = penggunaId; }

    public int getJumlahTambah() { return jumlahTambah; }
    public void setJumlahTambah(int jumlahTambah) { this.jumlahTambah = jumlahTambah; }

    public BigDecimal getHargaBeliSatuan() { return hargaBeliSatuan; }
    public void setHargaBeliSatuan(BigDecimal hargaBeliSatuan) { this.hargaBeliSatuan = hargaBeliSatuan; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public LocalDateTime getTanggalRestok() { return tanggalRestok; }
    public void setTanggalRestok(LocalDateTime tanggalRestok) { this.tanggalRestok = tanggalRestok; }
}