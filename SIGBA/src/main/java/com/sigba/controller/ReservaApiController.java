package com.sigba.controller;

import com.sigba.model.Libro;
import com.sigba.service.LibroService;
import com.sigba.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaApiController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private LibroService libroService;

    @GetMapping("/{libroId}/fechas-bloqueadas")
    public List<String> getFechasBloqueadas(@PathVariable Long libroId) {
        Libro libro = libroService.findById(libroId);
        return reservaService.calcularFechasBloqueadas(libro);
    }
}
