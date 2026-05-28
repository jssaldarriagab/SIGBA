package com.sigba.service;

import com.sigba.model.Favorito;
import com.sigba.model.Libro;
import com.sigba.model.Usuario;
import com.sigba.repository.FavoritoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FavoritoService {

    @Autowired
    private FavoritoRepository favoritoRepository;

    public void toggleFavorito(Usuario usuario, Libro libro) {
        favoritoRepository.findByUsuarioIdAndLibroId(usuario.getId(), libro.getId())
                .ifPresentOrElse(
                        favoritoRepository::delete,
                        () -> {
                            Favorito f = new Favorito();
                            f.setUsuario(usuario);
                            f.setLibro(libro);
                            favoritoRepository.save(f);
                        }
                );
    }

    public List<Favorito> findByUsuario(String correo) {
        return favoritoRepository.findByUsuarioCorreo(correo);
    }
    
    public boolean esFavorito(Long usuarioId, Long libroId) {
        return favoritoRepository.existsByUsuarioIdAndLibroId(usuarioId, libroId);
    }
}
