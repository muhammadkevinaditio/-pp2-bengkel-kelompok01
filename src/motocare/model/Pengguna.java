package motocare.model;

import java.time.LocalDateTime;

public abstract class Pengguna {
    private int id;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;
    private boolean aktif;
    private LocalDateTime dibuatPada;

    protected Pengguna() {
    }

    protected Pengguna(int id, String username, String passwordHash, String namaLengkap,
                       String role, boolean aktif, LocalDateTime dibuatPada) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public LocalDateTime getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(LocalDateTime dibuatPada) { this.dibuatPada = dibuatPada; }
}