package com.sigba.service;

import com.sigba.model.Ejemplar;
import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import com.sigba.model.Reserva;
import com.sigba.model.Usuario;
import com.sigba.repository.EjemplarRepository;
import com.sigba.repository.LibroRepository;
import com.sigba.repository.PrestamoRepository;
import com.sigba.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class PrestamoService {

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private EjemplarRepository ejemplarRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private ReservaService reservaService;

    private static final double MULTA_POR_DIA = 1000.0;

    public Prestamo realizarPrestamo(Usuario usuario, Libro libro) {
        return realizarPrestamo(usuario, libro, null);
    }

    public Prestamo realizarPrestamo(Usuario usuario, Libro libro, LocalDate fechaInicio) {
        if (fechaInicio == null) fechaInicio = LocalDate.now();
        List<Prestamo> prestamosUsuario = prestamoRepository.findByUsuario_Correo(usuario.getCorreo());
        
        long activos = prestamosUsuario.stream()
                .filter(p -> "ACTIVO".equals(p.getEstado()))
                .count();
        if (activos >= 3) {
            throw new RuntimeException("Límite superado: No puedes tener más de 3 libros prestados simultáneamente.");
        }
        
        boolean tieneMultaPendiente = prestamosUsuario.stream().anyMatch(p -> {
            if ("VENCIDO".equals(p.getEstado()) && p.getMulta() > 0) return true;
            if ("ACTIVO".equals(p.getEstado()) && LocalDate.now().isAfter(p.getFechaDevolucionEsperada())) return true;
            return false;
        });
        
        if (tieneMultaPendiente) {
            throw new RuntimeException("Operación denegada: Tienes multas pendientes o libros atrasados por devolver.");
        }

        List<Ejemplar> disponibles = ejemplarRepository.findByLibroIdAndEstado(libro.getId(), "DISPONIBLE");
        Ejemplar ejemplarAsignar = null;
        
        List<Reserva> misReservas = reservaRepository.findByUsuarioCorreo(usuario.getCorreo());
        Reserva reservaLista = misReservas.stream()
            .filter(r -> r.getLibro().getId().equals(libro.getId()) && "PENDIENTE".equals(r.getEstado()) 
                    && !LocalDate.now().isBefore(r.getFechaInicio()) && !LocalDate.now().isAfter(r.getFechaFin()))
            .findFirst().orElse(null);
            
        if (reservaLista != null) {
            if (!disponibles.isEmpty()) {
                ejemplarAsignar = disponibles.get(0);
                reservaLista.setEstado("COMPLETADA");
                reservaRepository.save(reservaLista);
            }
        } else if (!disponibles.isEmpty()) {
            ejemplarAsignar = disponibles.get(0);
        } else {
            throw new RuntimeException("No hay ejemplares disponibles para préstamo inmediato. Debes realizar una reserva.");
        }
        
        if (ejemplarAsignar == null) {
             throw new RuntimeException("No pudimos asignar un ejemplar físico.");
        }

        ejemplarAsignar.setEstado("PRESTADO");
        ejemplarRepository.save(ejemplarAsignar);

        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setEjemplar(ejemplarAsignar);
        prestamo.setFechaPrestamo(fechaInicio);
        prestamo.setFechaDevolucionEsperada(fechaInicio.plusDays(15));
        prestamo.setEstado("ACTIVO");
        prestamo.setMulta(0.0);
        prestamo.setRenovaciones(0);

        Prestamo p = prestamoRepository.save(prestamo);
        return p;
    }

    public Prestamo autorizarReserva(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new RuntimeException("Solo se pueden autorizar reservas pendientes.");
        }

        Prestamo prestamo = realizarPrestamo(reserva.getUsuario(), reserva.getLibro(), reserva.getFechaInicio());
        reserva.setEstado("COMPLETADA");
        reservaRepository.save(reserva);
        return prestamo;
    }

    public Prestamo registrarDevolucion(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        if (!"ACTIVO".equals(prestamo.getEstado())) {
            throw new RuntimeException("El préstamo ya ha sido procesado.");
        }

        prestamo.setFechaDevolucionReal(LocalDate.now());
        prestamo.setEstado("DEVUELTO");

        long diasRetraso = ChronoUnit.DAYS.between(prestamo.getFechaDevolucionEsperada(), prestamo.getFechaDevolucionReal());
        if (diasRetraso > 0) {
            prestamo.setMulta(diasRetraso * MULTA_POR_DIA);
            prestamo.setEstado("VENCIDO");
        }

        Ejemplar ejemplar = prestamo.getEjemplar();
        Libro libro = ejemplar.getLibro();
        
        // En el nuevo modelo, los libros devueltos simplemente están DISPONIBLES de nuevo
        ejemplar.setEstado("DISPONIBLE");
        ejemplarRepository.save(ejemplar);
        
        return prestamoRepository.save(prestamo);
    }
    
    public Prestamo renovarPrestamo(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        if (!"ACTIVO".equals(prestamo.getEstado())) {
            throw new RuntimeException("Solo los préstamos ACTIVOS pueden ser renovados.");
        }
        
        Libro libro = prestamo.getEjemplar().getLibro();
        List<Reserva> reservas = reservaRepository.findByLibroIdAndEstadoIn(libro.getId(), java.util.List.of("PENDIENTE"));
        boolean conflictoFuturo = reservas.stream().anyMatch(r -> {
            LocalDate nuevaDevolucion = prestamo.getFechaDevolucionEsperada().plusDays(15);
            return (r.getFechaInicio() != null && !r.getFechaInicio().isAfter(nuevaDevolucion) && !r.getFechaFin().isBefore(LocalDate.now()));
        });
        
        if (conflictoFuturo) {
             throw new RuntimeException("No puedes extender el préstamo: hay reservas programadas que necesitan esta copia.");
        }
        
        if (prestamo.getRenovaciones() >= 1) {
            throw new RuntimeException("El préstamo ya alcanzó el límite máximo de 1 renovación.");
        }

        prestamo.setFechaDevolucionEsperada(prestamo.getFechaDevolucionEsperada().plusDays(15));
        prestamo.setRenovaciones(prestamo.getRenovaciones() + 1);
        
        return prestamoRepository.save(prestamo);
    }
    
    public Prestamo pagarMulta(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        if (!"VENCIDO".equals(prestamo.getEstado())) {
            throw new RuntimeException("Solo se pueden pagar multas de libros previamente devueltos (VENCIDOS).");
        }

        prestamo.setMulta(0.0);
        prestamo.setEstado("DEVUELTO"); 
        return prestamoRepository.save(prestamo);
    }
    
    private List<Prestamo> calcularMultasDinamicas(List<Prestamo> lista) {
        for (Prestamo p : lista) {
            if ("ACTIVO".equals(p.getEstado()) && LocalDate.now().isAfter(p.getFechaDevolucionEsperada())) {
                long dias = ChronoUnit.DAYS.between(p.getFechaDevolucionEsperada(), LocalDate.now());
                p.setMulta(dias * MULTA_POR_DIA);
            }
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public List<Prestamo> findAll() { 
        return calcularMultasDinamicas(prestamoRepository.findAll()); 
    }
    
    @Transactional(readOnly = true)
    public List<Prestamo> findByUsuarioCorreo(String correo) {
        return calcularMultasDinamicas(prestamoRepository.findByUsuario_Correo(correo));
    }
}
