package com.sigba.repository;

import com.sigba.model.Ejemplar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {
    List<Ejemplar> findByLibroId(Long libroId);
    List<Ejemplar> findByLibroIdAndEstado(Long libroId, String estado);
}
