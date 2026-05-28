package com.sigba.service;

import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import com.sigba.repository.LibroRepository;
import com.sigba.repository.PrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LibroService {

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    public List<Libro> findAll() {
        return libroRepository.findAll();
    }

    public Libro save(Libro libro) {
        if (libro.getId() == null && libroRepository.existsByIsbn(libro.getIsbn())) {
            throw new RuntimeException("Ya existe un libro con ese ISBN.");
        }
        return libroRepository.save(libro);
    }

    public Libro findById(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro no encontrado"));
    }

    public void delete(Long id) {
        Libro libro = findById(id);
        List<Prestamo> prestamosActivos = prestamoRepository.findByEjemplar_LibroIdAndEstadoIn(id, java.util.List.of("ACTIVO", "VENCIDO"));
        if (!prestamosActivos.isEmpty()) {
            throw new RuntimeException("No se puede eliminar el libro porque tiene préstamos activos o vencidos.");
        }
        libroRepository.delete(libro);
    }

    public List<Libro> search(String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            return libroRepository.searchByKeyword(keyword);
        }
        return libroRepository.findAll();
    }

    public List<Libro> searchAndFilter(String keyword, String categoria, String idioma) {
        // Usar query directo en la base de datos en lugar de filtrar en Java
        return libroRepository.searchAndFilter(keyword, categoria, idioma);
    }
}
