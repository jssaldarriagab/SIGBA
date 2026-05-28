package com.sigba.service;

import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Service
public class ReporteCsvService {

    public void exportarLibrosACsv(List<Libro> libros, HttpServletResponse response) throws IOException {
        PrintWriter writer = response.getWriter();
        writer.println("ID,Titulo,Autor,ISBN,Categoria,Disponible,Total,Calificacion");

        for (Libro l : libros) {
            writer.println(String.format("%d,\"%s\",\"%s\",%s,\"%s\",%d,%d,%.1f",
                l.getId(),
                l.getTitulo().replace("\"", "\"\""),
                l.getAutor().getNombre().replace("\"", "\"\""),
                l.getIsbn(),
                l.getCategoria().getNombre(),
                l.getCantidadDisponible(),
                l.getCantidadTotal(),
                l.getCalificacionPromedio()
            ));
        }
    }

    public void exportarPrestamosACsv(List<Prestamo> prestamos, HttpServletResponse response) throws IOException {
        PrintWriter writer = response.getWriter();
        writer.println("ID,Libro,Usuario,FechaPrestamo,Vencimiento,Estado,Multa");

        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Prestamo p : prestamos) {
            writer.println(String.format("%d,\"%s\",\"%s\",%s,%s,%s,%.2f",
                p.getId(),
                p.getEjemplar().getLibro().getTitulo().replace("\"", "\"\""),
                p.getUsuario().getNombre().replace("\"", "\"\""),
                p.getFechaPrestamo().format(fmt),
                p.getFechaDevolucionEsperada().format(fmt),
                p.getEstado(),
                p.getMulta()
            ));
        }
    }
}
