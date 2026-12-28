package motocare.dao;

import java.util.List;
import java.util.Optional;
import motocare.model.Pelanggan;

public interface PelangganDao {
    Optional<Pelanggan> findById(int id);
    Optional<Pelanggan> findByNoPolisi(String noPolisi);
    List<Pelanggan> findAll();
    List<Pelanggan> searchByKeyword(String keyword);
    Pelanggan insert(Pelanggan pelanggan);
    boolean update(Pelanggan pelanggan);
    boolean delete(int id);
}