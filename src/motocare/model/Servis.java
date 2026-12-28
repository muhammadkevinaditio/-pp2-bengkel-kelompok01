package motocare.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Servis {
    private int id;
    private String kodeInvoice;
    private int pelangganId;
    private int penggunaId;
    private LocalDateTime tanggalServis;
    private String keluhan;
    private BigDecimal biayaJasa;
    private BigDecimal totalBayar;
    private String statusPembayaran;

    public Servis() {
    }

    public Servis(int id, String kodeInvoice, int pelangganId, int penggunaId,
                  LocalDateTime tanggalServis, String keluhan, BigDecimal biayaJasa,
                  BigDecimal totalBayar, String statusPembayaran) {
        this.id = id;
        this.kodeInvoice = kodeInvoice;
        this.pelangganId = pelangganId;
        this.penggunaId = penggunaId;
        this.tanggalServis = tanggalServis;
        this.keluhan = keluhan;
        this.biayaJasa = biayaJasa;
        this.totalBayar = totalBayar;
        this.statusPembayaran = statusPembayaran;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeInvoice() { return kodeInvoice; }
    public void setKodeInvoice(String kodeInvoice) { this.kodeInvoice = kodeInvoice; }

    public int getPelangganId() { return pelangganId; }
    public void setPelangganId(int pelangganId) { this.pelangganId = pelangganId; }

    public int getPenggunaId() { return penggunaId; }
    public void setPenggunaId(int penggunaId) { this.penggunaId = penggunaId; }

    public LocalDateTime getTanggalServis() { return tanggalServis; }
    public void setTanggalServis(LocalDateTime tanggalServis) { this.tanggalServis = tanggalServis; }

    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }

    public BigDecimal getBiayaJasa() { return biayaJasa; }
    public void setBiayaJasa(BigDecimal biayaJasa) { this.biayaJasa = biayaJasa; }

    public BigDecimal getTotalBayar() { return totalBayar; }
    public void setTotalBayar(BigDecimal totalBayar) { this.totalBayar = totalBayar; }

    public String getStatusPembayaran() { return statusPembayaran; }
    public void setStatusPembayaran(String statusPembayaran) { this.statusPembayaran = statusPembayaran; }
}