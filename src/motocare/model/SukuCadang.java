package motocare.model;

import java.math.BigDecimal;

public class SukuCadang {
    private int id;
    private String kodeBarang;
    private String namaBarang;
    private BigDecimal hargaJual;
    private int stok;
    private int stokMinimum;

    public SukuCadang() {
    }

    public SukuCadang(int id, String kodeBarang, String namaBarang,
                      BigDecimal hargaJual, int stok, int stokMinimum) {
        this.id = id;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kodeBarang) { this.kodeBarang = kodeBarang; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }
}