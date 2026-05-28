package com.sigba.controller;

import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import com.sigba.model.Usuario;
import com.sigba.repository.LibroRepository;
import com.sigba.repository.PrestamoRepository;
import com.sigba.repository.ReservaRepository;
import com.sigba.repository.UsuarioRepository;
import com.sigba.service.PrestamoService;
import com.sigba.service.ReportePdfService;
import com.sigba.service.ReporteExcelService;
import com.sigba.service.ReservaService;
import com.sigba.repository.RolRepository;
import com.sigba.service.UsuarioService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private ReportePdfService reportePdfService;

    @Autowired
    private ReporteExcelService reporteExcelService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalLibros", libroRepository.count());
        model.addAttribute("totalUsuarios", usuarioRepository.count());
        model.addAttribute("prestamosActivos", (long) prestamoRepository.findByEstado("ACTIVO").size());
        model.addAttribute("reservasPendientes", (long) reservaRepository.findByEstado("PENDIENTE").size());
        
        // Datos para tablas rápidas - con paginación
        model.addAttribute("ultimosPrestamos", prestamoRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 5)).getContent());
        return "admin/dashboard";
    }

    @GetMapping("/usuarios")
    public String listUsuarios(
            @RequestParam(value = "keyword", required = false) String keyword,
            org.springframework.data.domain.Pageable pageable, 
            Model model) {
        org.springframework.data.domain.Page<Usuario> page;
        if (keyword != null && !keyword.trim().isEmpty()) {
            page = usuarioRepository.searchByKeyword(keyword.trim(), pageable);
            model.addAttribute("keyword", keyword);
        } else {
            page = usuarioRepository.findAll(pageable);
        }
        model.addAttribute("usuarios", page);
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/estado/{id}")
    public String toggleUsuarioEstado(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
        
        String accion = usuario.isActivo() ? "activada" : "suspendida";
        redirectAttrs.addFlashAttribute("successMsg", "La cuenta de " + usuario.getNombre() + " ha sido " + accion + ".");
        
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/usuarios/historial/{id}")
    public String verHistorial(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        List<Prestamo> historial = prestamoRepository.findByUsuario(usuario);
        
        model.addAttribute("usuario", usuario);
        model.addAttribute("historial", historial);
        return "admin/historial_usuario";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolRepository.findAll());
        return "admin/usuarios_formulario";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.findById(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolRepository.findAll());
        return "admin/usuarios_formulario";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@ModelAttribute("usuario") Usuario usuario, RedirectAttributes redirectAttrs) {
        try {
            usuarioService.save(usuario);
            redirectAttrs.addFlashAttribute("successMsg", "Usuario guardado correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Error al guardar usuario: " + e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
        try {
            usuarioService.deleteById(id);
            redirectAttrs.addFlashAttribute("successMsg", "Usuario eliminado correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "No se puede eliminar el usuario (probablemente tiene préstamos asociados).");
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        model.addAttribute("populares", libroRepository.findTop10MostBorrowed(PageRequest.of(0, 10)));
        model.addAttribute("generos", prestamoRepository.findGenrePopularity());
        model.addAttribute("stockMuerto", libroRepository.findDeadStock().size());
        return "admin/reportes";
    }

    @PostMapping("/prestamos/manual")
    public String prestamoManual(@RequestParam("usuarioId") Long usuarioId, 
                                @RequestParam("libroId") Long libroId, 
                                @RequestParam(value="fechaInicio", required=false) @org.springframework.format.annotation.DateTimeFormat(pattern="yyyy-MM-dd") java.time.LocalDate fechaInicio,
                                RedirectAttributes redirectAttrs) {
        try {
            Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
            Libro libro = libroRepository.findById(libroId).orElseThrow();
            prestamoService.realizarPrestamo(usuario, libro, fechaInicio);
            redirectAttrs.addFlashAttribute("successMsg", "Préstamo registrado exitosamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/reservas/pendientes")
    public String listarReservasPendientes(Model model) {
        model.addAttribute("reservasPendientes", reservaRepository.findByEstado("PENDIENTE"));
        return "admin/reservas_pendientes";
    }

    @GetMapping("/reservas/autorizar/{id}")
    public String autorizarReserva(@PathVariable("id") Long reservaId, RedirectAttributes redirectAttrs) {
        try {
            prestamoService.autorizarReserva(reservaId);
            redirectAttrs.addFlashAttribute("successMsg", "Reserva autorizada y préstamo generado.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/reservas/pendientes";
    }

    @GetMapping("/reservas/rechazar/{id}")
    public String rechazarReserva(@PathVariable("id") Long reservaId, RedirectAttributes redirectAttrs) {
        try {
            reservaService.cancelarReserva(reservaId);
            redirectAttrs.addFlashAttribute("successMsg", "Reserva cancelada correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/reservas/pendientes";
    }

    @PostMapping("/reservas/reprogramar/{id}")
    public String reprogramarReserva(@PathVariable("id") Long reservaId,
                                     @RequestParam("nuevaFecha") @org.springframework.format.annotation.DateTimeFormat(pattern="yyyy-MM-dd") java.time.LocalDate nuevaFecha,
                                     RedirectAttributes redirectAttrs) {
        try {
            reservaService.reprogramarReserva(reservaId, nuevaFecha);
            redirectAttrs.addFlashAttribute("successMsg", "Reserva reprogramada correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }
        return "redirect:/admin/reservas/pendientes";
    }

    @GetMapping("/reportes/muerto/excel")
    public void exportarMuertoExcel(HttpServletResponse response) throws IOException {
        List<Libro> muerto = libroRepository.findDeadStock();
        reporteExcelService.exportarLibrosAExcel(muerto, response);
    }

    @GetMapping("/reportes/populares/pdf")
    public void exportarPopularesPdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        String currentDateTime = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss"));
        String headerValue = "attachment; filename=libros_populares_" + currentDateTime + ".pdf";
        response.setHeader("Content-Disposition", headerValue);
        
        List<Libro> populares = libroRepository.findTop10MostBorrowed(
            org.springframework.data.domain.PageRequest.of(0, 10)
        );
        reportePdfService.exportarLibrosPdf(populares, response);
    }
}
