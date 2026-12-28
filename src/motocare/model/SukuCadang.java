package motocare.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SukuCadang {
    private int id;
    private String kodePart;
    private String namaPart;
    private String kategori;
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private int stok;
    private int stokMinimum;
    private LocalDateTime diperbaruiPada;

    public SukuCadang() {
    }

    public SukuCadang(int id, String kodePart, String namaPart, String kategori,
                      BigDecimal hargaBeli, BigDecimal hargaJual, int stok,
                      int stokMinimum, LocalDateTime diperbaruiPada) {
        this.id = id;
        this.kodePart = kodePart;
        this.namaPart = namaPart;
        this.kategori = kategori;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.diperbaruiPada = diperbaruiPada;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodePart() { return kodePart; }
    public void setKodePart(String kodePart) { this.kodePart = kodePart; }

    public String getNamaPart() { return namaPart; }
    public void setNamaPart(String namaPart) { this.namaPart = namaPart; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public BigDecimal getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(BigDecimal hargaBeli) { this.hargaBeli = hargaBeli; }

    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }

    public LocalDateTime getDiperbaruiPada() { return diperbaruiPada; }
    public void setDiperbaruiPada(LocalDateTime diperbaruiPada) { this.diperbaruiPada = diperbaruiPada; }
}