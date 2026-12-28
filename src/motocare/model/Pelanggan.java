package motocare.model;

import java.time.LocalDateTime;

public class Pelanggan {
    private int id;
    private String nama;
    private String noHp;
    private String platNomor;
    private String tipeMotor;
    private LocalDateTime dibuatPada;

    public Pelanggan() {
    }

    public Pelanggan(int id, String nama, String noHp, String platNomor,
                     String tipeMotor, LocalDateTime dibuatPada) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
        this.platNomor = platNomor;
        this.tipeMotor = tipeMotor;
        this.dibuatPada = dibuatPada;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    public String getTipeMotor() { return tipeMotor; }
    public void setTipeMotor(String tipeMotor) { this.tipeMotor = tipeMotor; }

    public LocalDateTime getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(LocalDateTime dibuatPada) { this.dibuatPada = dibuatPada; }
}