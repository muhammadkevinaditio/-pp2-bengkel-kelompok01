package motocare.dao;

import java.util.List;
import java.util.Optional;
import motocare.model.SukuCadang;

public interface SukuCadangDao {
    Optional<SukuCadang> findById(int id);
    Optional<SukuCadang> findByKodeBarang(String kodeBarang);
    List<SukuCadang> findAll();
    List<SukuCadang> findStokMenipis();
    List<SukuCadang> searchByNama(String keyword);
    SukuCadang insert(SukuCadang sukuCadang);
    boolean update(SukuCadang sukuCadang);
    boolean updateStok(int id, int stokBaru);
    boolean delete(int id);
}