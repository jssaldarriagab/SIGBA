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
import java.time.LocalDateTime;
import java.util.List;
import java.util.PriorityQueue;

@Service
@Transactional
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private EjemplarRepository ejemplarRepository;

    @Autowired
    private LibroRepository libroRepository;

    public Reserva realizarReserva(Usuario usuario, Libro libro, LocalDate fechaInicio) {
        int totalCopias = libro.getEjemplares() != null ? libro.getEjemplares().size() : 0;
        if (totalCopias == 0) throw new RuntimeException("El libro no tiene ejemplares registrados en el sistema.");
        
        if (fechaInicio == null) {
            throw new RuntimeException("Debes seleccionar una fecha de inicio.");
        }
        
        if (fechaInicio.isBefore(LocalDate.now())) {
            throw new RuntimeException("No puedes reservar en una fecha pasada o el mismo día.");
        }

        // Límite de 3 total
        List<Prestamo> prestados = prestamoRepository.findByUsuario_Correo(usuario.getCorreo());
        long activos = prestados.stream().filter(p -> "ACTIVO".equals(p.getEstado()) || "VENCIDO".equals(p.getEstado())).count();
        List<Reserva> misReservas = reservaRepository.findByUsuarioCorreo(usuario.getCorreo());
        long reservasActivas = misReservas.stream().filter(r -> "PENDIENTE".equals(r.getEstado())).count();
        
        if (activos + reservasActivas >= 3) {
            throw new RuntimeException("Límite superado: Máximo 3 ejemplares (activos o en reserva).");
        }

        // Ya tiene el libro?
        if (prestados.stream().anyMatch(p -> p.getEjemplar().getLibro().getId().equals(libro.getId()) && ("ACTIVO".equals(p.getEstado()) || "VENCIDO".equals(p.getEstado())))) {
            throw new RuntimeException("Ya tienes un ejemplar de este libro.");
        }
        
        // Validar si la fecha está libre
        List<String> bloqueadas = calcularFechasBloqueadas(libro);
        if (bloqueadas.contains(fechaInicio.toString())) {
             throw new RuntimeException("La fecha seleccionada cruzaría con otros préstamos. Por favor escoge otra.");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setLibro(libro);
        reserva.setEstado("PENDIENTE");
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setFechaInicio(fechaInicio);
        reserva.setFechaFin(fechaInicio.plusDays(15));
        
        return reservaRepository.save(reserva);
    }

    public Reserva solicitarPrestamo(Usuario usuario, Libro libro) {
        int totalCopias = libro.getEjemplares() != null ? libro.getEjemplares().size() : 0;
        if (totalCopias == 0) throw new RuntimeException("El libro no tiene ejemplares registrados en el sistema.");

        LocalDate fechaInicio = LocalDate.now();

        List<Prestamo> prestados = prestamoRepository.findByUsuario_Correo(usuario.getCorreo());
        long activos = prestados.stream().filter(p -> "ACTIVO".equals(p.getEstado()) || "VENCIDO".equals(p.getEstado())).count();
        List<Reserva> misReservas = reservaRepository.findByUsuarioCorreo(usuario.getCorreo());
        long reservasActivas = misReservas.stream().filter(r -> "PENDIENTE".equals(r.getEstado())).count();

        if (activos + reservasActivas >= 3) {
            throw new RuntimeException("Límite superado: Máximo 3 ejemplares (activos o en reserva). Aún no puedes solicitar otro libro.");
        }

        if (prestados.stream().anyMatch(p -> p.getEjemplar().getLibro().getId().equals(libro.getId()) && ("ACTIVO".equals(p.getEstado()) || "VENCIDO".equals(p.getEstado())))) {
            throw new RuntimeException("Ya tienes un ejemplar de este libro.");
        }

        if (misReservas.stream().anyMatch(r -> r.getLibro().getId().equals(libro.getId()) && "PENDIENTE".equals(r.getEstado()))) {
            throw new RuntimeException("Ya tienes una solicitud pendiente para este libro.");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setLibro(libro);
        reserva.setEstado("PENDIENTE");
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setFechaInicio(fechaInicio);
        reserva.setFechaFin(fechaInicio.plusDays(15));

        return reservaRepository.save(reserva);
    }

    public List<String> calcularFechasBloqueadas(Libro libro) {
        int totalCopias = libro.getEjemplares() != null ? libro.getEjemplares().size() : 0;
        if (totalCopias == 0) return java.util.Collections.emptyList();
        
        java.util.List<String> bloqueadasPorDia = new java.util.ArrayList<>();
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(90);
        
        List<Prestamo> prestamosActivos = prestamoRepository.findByEjemplar_LibroIdAndEstadoIn(libro.getId(), java.util.List.of("ACTIVO", "VENCIDO"));
        List<Reserva> reservasActivas = reservaRepository.findByLibroIdAndEstadoIn(libro.getId(), java.util.List.of("PENDIENTE"));
        
        for (LocalDate d = hoy; !d.isAfter(limite); d = d.plusDays(1)) {
            int ocupadas = 0;
            
            for (Prestamo p : prestamosActivos) {
                if (!d.isBefore(p.getFechaPrestamo())) {
                    if ("VENCIDO".equals(p.getEstado()) || !d.isAfter(p.getFechaDevolucionEsperada())) {
                        ocupadas++;
                    }
                }
            }
            
            for (Reserva r : reservasActivas) {
                if (r.getFechaInicio() != null && r.getFechaFin() != null) {
                    if (!d.isBefore(r.getFechaInicio()) && !d.isAfter(r.getFechaFin())) {
                        ocupadas++;
                    }
                }
            }
            
            if (ocupadas >= totalCopias) {
                bloqueadasPorDia.add(d.toString());
            }
        }
        
        java.util.List<String> iniciosBloqueados = new java.util.ArrayList<>();
        for (LocalDate d = hoy; !d.isAfter(limite); d = d.plusDays(1)) {
            boolean puedeAgendar = true;
            for (int i = 0; i < 15; i++) { // Se asume préstamo de 15 días
                if (bloqueadasPorDia.contains(d.plusDays(i).toString())) {
                    puedeAgendar = false;
                    break;
                }
            }
            if (!puedeAgendar) {
                iniciosBloqueados.add(d.toString());
            }
        }
        
        return iniciosBloqueados;
    }
    
    public void cancelarReserva(Long reservaId) {
        Reserva r = reservaRepository.findById(reservaId).orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        r.setEstado("CANCELADA");
        reservaRepository.save(r);
    }

    public void reprogramarReserva(Long reservaId, LocalDate nuevaFecha) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new RuntimeException("Solo se pueden reprogramar reservas pendientes.");
        }

        if (nuevaFecha == null) {
            throw new RuntimeException("Debes seleccionar una nueva fecha de inicio.");
        }

        if (nuevaFecha.isBefore(LocalDate.now())) {
            throw new RuntimeException("La nueva fecha debe ser hoy o posterior.");
        }

        if (nuevaFecha.equals(reserva.getFechaInicio())) {
            return; // Sin cambios
        }

        List<String> bloqueadas = calcularFechasBloqueadasExcludingReserva(reserva.getLibro(), reserva);
        if (bloqueadas.contains(nuevaFecha.toString())) {
            throw new RuntimeException("La fecha seleccionada no está disponible para reprogramar este préstamo.");
        }

        reserva.setFechaInicio(nuevaFecha);
        reserva.setFechaFin(nuevaFecha.plusDays(15));
        reservaRepository.save(reserva);
    }

    private List<String> calcularFechasBloqueadasExcludingReserva(Libro libro, Reserva reservaExcluida) {
        int totalCopias = libro.getEjemplares() != null ? libro.getEjemplares().size() : 0;
        if (totalCopias == 0) return java.util.Collections.emptyList();

        java.util.List<String> bloqueadasPorDia = new java.util.ArrayList<>();
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(90);

        List<Prestamo> prestamosActivos = prestamoRepository.findByEjemplar_LibroIdAndEstadoIn(libro.getId(), java.util.List.of("ACTIVO", "VENCIDO"));
        List<Reserva> reservasActivas = reservaRepository.findByLibroIdAndEstadoIn(libro.getId(), java.util.List.of("PENDIENTE"));
        reservasActivas = reservasActivas.stream()
                .filter(r -> !r.getId().equals(reservaExcluida.getId()))
                .collect(java.util.stream.Collectors.toList());

        for (LocalDate d = hoy; !d.isAfter(limite); d = d.plusDays(1)) {
            int ocupadas = 0;

            for (Prestamo p : prestamosActivos) {
                if (!d.isBefore(p.getFechaPrestamo())) {
                    if ("VENCIDO".equals(p.getEstado()) || !d.isAfter(p.getFechaDevolucionEsperada())) {
                        ocupadas++;
                    }
                }
            }

            for (Reserva r : reservasActivas) {
                if (r.getFechaInicio() != null && r.getFechaFin() != null) {
                    if (!d.isBefore(r.getFechaInicio()) && !d.isAfter(r.getFechaFin())) {
                        ocupadas++;
                    }
                }
            }

            if (ocupadas >= totalCopias) {
                bloqueadasPorDia.add(d.toString());
            }
        }

        java.util.List<String> iniciosBloqueados = new java.util.ArrayList<>();
        for (LocalDate d = hoy; !d.isAfter(limite); d = d.plusDays(1)) {
            boolean puedeAgendar = true;
            for (int i = 0; i < 15; i++) {
                if (bloqueadasPorDia.contains(d.plusDays(i).toString())) {
                    puedeAgendar = false;
                    break;
                }
            }
            if (!puedeAgendar) {
                iniciosBloqueados.add(d.toString());
            }
        }

        return iniciosBloqueados;
    }

    public List<Reserva> findByUsuario(String correo) {
        return reservaRepository.findByUsuarioCorreo(correo);
    }

    public List<Reserva> findAll() {
        return reservaRepository.findAll();
    }
}
