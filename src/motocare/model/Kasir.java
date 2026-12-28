package motocare.model;

import java.time.LocalDateTime;

public class Kasir extends Pengguna {
    public Kasir() {
        setRole("KASIR");
        setAktif(true);
    }

    public Kasir(int id, String username, String passwordHash, String namaLengkap,
                 boolean aktif, LocalDateTime dibuatPada) {
        super(id, username, passwordHash, namaLengkap, "KASIR", aktif, dibuatPada);
    }
}