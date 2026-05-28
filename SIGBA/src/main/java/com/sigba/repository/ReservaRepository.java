package com.sigba.repository;

import com.sigba.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByLibroIdAndEstadoIn(Long libroId, java.util.Collection<String> estados);
    List<Reserva> findByUsuarioCorreo(String correo);

    @org.springframework.data.jpa.repository.Query("SELECT r FROM Reserva r JOIN FETCH r.libro JOIN FETCH r.usuario WHERE r.estado = :estado")
    List<Reserva> findByEstado(String estado);
    
    // Count method for performance
    long countByEstado(String estado);
}
