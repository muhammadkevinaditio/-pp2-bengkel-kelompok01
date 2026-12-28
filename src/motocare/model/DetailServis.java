package motocare.model;

import java.math.BigDecimal;

public class DetailServis {
    private int id;
    private int servisId;
    private int sukuCadangId;
    private int jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailServis() {
    }

    public DetailServis(int id, int servisId, int sukuCadangId, int jumlah,
                        BigDecimal hargaSatuan, BigDecimal subtotal) {
        this.id = id;
        this.servisId = servisId;
        this.sukuCadangId = sukuCadangId;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getServisId() { return servisId; }
    public void setServisId(int servisId) { this.servisId = servisId; }

    public int getSukuCadangId() { return sukuCadangId; }
    public void setSukuCadangId(int sukuCadangId) { this.sukuCadangId = sukuCadangId; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}