package motocare.model;

import java.time.LocalDateTime;

public class Admin extends Pengguna {
    public Admin() {
        setRole("ADMIN");
        setAktif(true);
    }

    public Admin(int id, String username, String passwordHash, String namaLengkap,
                 boolean aktif, LocalDateTime dibuatPada) {
        super(id, username, passwordHash, namaLengkap, "ADMIN", aktif, dibuatPada);
    }
}