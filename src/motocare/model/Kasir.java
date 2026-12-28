package motocare.model;

public class Kasir extends Pengguna {
    public Kasir() {
        setRole("KASIR");
    }

    public Kasir(int id, String username, String passwordHash, String namaLengkap) {
        super(id, username, passwordHash, namaLengkap, "KASIR");
    }
}