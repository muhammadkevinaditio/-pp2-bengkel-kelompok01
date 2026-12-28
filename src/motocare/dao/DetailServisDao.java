package motocare.dao;

import java.util.List;
import java.util.Optional;
import motocare.model.DetailServis;

public interface DetailServisDao {
    Optional<DetailServis> findById(int id);
    List<DetailServis> findByServisId(int servisId);
    DetailServis insert(DetailServis detailServis);
    boolean update(DetailServis detailServis);
    boolean delete(int id);
    boolean deleteByServisId(int servisId);
}