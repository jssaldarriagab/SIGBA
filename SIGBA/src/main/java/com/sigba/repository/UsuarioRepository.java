package com.sigba.repository;

import com.sigba.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    Optional<Usuario> findByIdentificacion(String identificacion);
    Optional<Usuario> findByResetToken(String resetToken);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM Usuario u WHERE " +
            "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(u.correo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(u.identificacion) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    org.springframework.data.domain.Page<Usuario> searchByKeyword(
            @org.springframework.data.repository.query.Param("keyword") String keyword, 
            org.springframework.data.domain.Pageable pageable);
}
