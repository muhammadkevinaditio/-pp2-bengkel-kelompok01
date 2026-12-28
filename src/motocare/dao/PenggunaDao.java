package motocare.dao;

import java.util.List;
import java.util.Optional;
import motocare.model.Pengguna;

public interface PenggunaDao {
    Optional<Pengguna> findById(int id);
    Optional<Pengguna> findByUsername(String username);
    List<Pengguna> findAll();
    Pengguna insert(Pengguna pengguna);
    boolean update(Pengguna pengguna);
    boolean updatePassword(int id, String passwordHash);
    boolean updateAktif(int id, boolean aktif);
}