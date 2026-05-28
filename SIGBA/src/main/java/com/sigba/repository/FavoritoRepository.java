package com.sigba.repository;

import com.sigba.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    List<Favorito> findByUsuarioCorreo(String correo);
    Optional<Favorito> findByUsuarioIdAndLibroId(Long usuarioId, Long libroId);
    boolean existsByUsuarioIdAndLibroId(Long usuarioId, Long libroId);
}
