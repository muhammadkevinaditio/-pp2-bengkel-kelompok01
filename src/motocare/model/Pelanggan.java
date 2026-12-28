package motocare.model;

public class Pelanggan {
    private int id;
    private String nama;
    private String noTelepon;
    private String noPolisi;
    private String tipeMotor;

    public Pelanggan() {
    }

    public Pelanggan(int id, String nama, String noTelepon, String noPolisi, String tipeMotor) {
        this.id = id;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.noPolisi = noPolisi;
        this.tipeMotor = tipeMotor;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public String getTipeMotor() { return tipeMotor; }
    public void setTipeMotor(String tipeMotor) { this.tipeMotor = tipeMotor; }
}