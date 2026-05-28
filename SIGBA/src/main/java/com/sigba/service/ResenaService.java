package com.sigba.service;

import com.sigba.model.Libro;
import com.sigba.model.Resena;
import com.sigba.repository.LibroRepository;
import com.sigba.repository.ResenaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResenaService {

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private LibroRepository libroRepository;

    public Resena guardarResena(Resena resena) {
        Resena guardada = resenaRepository.save(resena);
        actualizarPromedioLibro(resena.getLibro().getId());
        return guardada;
    }

    public List<Resena> findByLibro(Long libroId) {
        return resenaRepository.findByLibroId(libroId);
    }

    private void actualizarPromedioLibro(Long libroId) {
        // Use database query for better performance
        double promedio = resenaRepository.getAverageRating(libroId).orElse(0.0);
        
        Libro libro = libroRepository.findById(libroId).orElseThrow();
        libro.setCalificacionPromedio(promedio);
        libroRepository.save(libro);
    }
}
