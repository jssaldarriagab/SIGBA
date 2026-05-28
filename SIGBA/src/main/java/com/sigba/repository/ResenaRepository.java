package com.sigba.repository;

import com.sigba.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByLibroId(Long libroId);
    List<Resena> findByUsuarioId(Long usuarioId);
    
    // Optimized query for calculating average rating
    @Query("SELECT AVG(r.calificacion) FROM Resena r WHERE r.libro.id = :libroId")
    Optional<Double> getAverageRating(@Param("libroId") Long libroId);
}
