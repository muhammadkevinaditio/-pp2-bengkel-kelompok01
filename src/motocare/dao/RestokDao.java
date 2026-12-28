package motocare.dao;

import java.util.List;
import java.util.Optional;
import motocare.model.Restok;

public interface RestokDao {
    Optional<Restok> findById(int id);
    Optional<Restok> findByNoRestok(String noRestok);
    List<Restok> findAll();
    List<Restok> findBySukuCadangId(int sukuCadangId);
    Restok insert(Restok restok);
    boolean delete(int id);
}