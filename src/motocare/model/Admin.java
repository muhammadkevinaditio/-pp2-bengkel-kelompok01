package motocare.model;

public class Admin extends Pengguna {
    public Admin() {
        setRole("ADMIN");
    }

    public Admin(int id, String username, String passwordHash, String namaLengkap) {
        super(id, username, passwordHash, namaLengkap, "ADMIN");
    }
}