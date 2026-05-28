package com.sigba.repository;

import com.sigba.model.Prestamo;
import com.sigba.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    List<Prestamo> findByUsuario(Usuario usuario);
    List<Prestamo> findByUsuario_Correo(String correo);
    List<Prestamo> findByEstado(String estado);
    List<Prestamo> findByEjemplar_LibroIdAndEstadoOrderByFechaDevolucionEsperadaAsc(Long libroId, String estado);
    List<Prestamo> findByEjemplar_LibroIdAndEstadoIn(Long libroId, java.util.Collection<String> estados);
    List<Prestamo> findByUsuarioAndEjemplar_LibroAndEstado(Usuario usuario, com.sigba.model.Libro libro, String estado);
    
    // Count methods for performance optimization
    long countByEstado(String estado);

    @Query("SELECT p.ejemplar.libro.categoria, COUNT(p) as total FROM Prestamo p GROUP BY p.ejemplar.libro.categoria ORDER BY total DESC")
    List<Object[]> findGenrePopularity();
}
