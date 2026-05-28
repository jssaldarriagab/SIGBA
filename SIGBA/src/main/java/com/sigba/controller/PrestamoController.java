package com.sigba.controller;

import com.sigba.model.Libro;
import com.sigba.model.Prestamo;
import com.sigba.model.Usuario;
import com.sigba.repository.UsuarioRepository;
import com.sigba.service.LibroService;
import com.sigba.service.PrestamoService;
import com.sigba.service.ReportePdfService;
import com.sigba.service.ReservaService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private LibroService libroService;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ReportePdfService reportePdfService;

    @Autowired
    private ReservaService reservaService;

    @GetMapping
    public String listPrestamos(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        List<Prestamo> prestamos;
        List<com.sigba.model.Reserva> reservas;
        
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            prestamos = prestamoService.findAll(); // Administradores ven todos
            reservas = reservaService.findAll(); // Administradores ven todas las reservas
        } else {
            prestamos = prestamoService.findByUsuarioCorreo(auth.getName()); // Usuarios ven los suyos
            reservas = reservaService.findByUsuario(auth.getName());
        }
        
        model.addAttribute("prestamos", prestamos);
        model.addAttribute("reservas", reservas);
        return "prestamos/lista";
    }

    @GetMapping("/nuevo/{libroId}")
    public String prepararPrestamo(@PathVariable("libroId") Long libroId, RedirectAttributes redirectAttrs) {
        Libro libro = libroService.findById(libroId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElseThrow();
        
        try {
            reservaService.solicitarPrestamo(usuario, libro);
            redirectAttrs.addFlashAttribute("successMsg", "Solicitud de préstamo registrada exitosamente. Estará en revisión por el administrador.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/prestamos";
    }

    @GetMapping("/devolver/{id}")
    public String devolverPrestamo(@PathVariable("id") Long prestamoId, RedirectAttributes redirectAttrs) {
        try {
            prestamoService.registrarDevolucion(prestamoId);
            redirectAttrs.addFlashAttribute("successMsg", "Libro devuelto exitosamente.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/prestamos";
    }

    @GetMapping("/renovar/{id}")
    public String renovarPrestamo(@PathVariable("id") Long prestamoId, RedirectAttributes redirectAttrs) {
        try {
            prestamoService.renovarPrestamo(prestamoId);
            redirectAttrs.addFlashAttribute("successMsg", "Plazo extendido por 15 días.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/prestamos";
    }

    @GetMapping("/pagar/{id}")
    public String pagarMulta(@PathVariable("id") Long prestamoId, RedirectAttributes redirectAttrs) {
        try {
            prestamoService.pagarMulta(prestamoId);
            redirectAttrs.addFlashAttribute("successMsg", "Multa pagada exitosamente. El usuario ya no tiene deudas por este libro.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/prestamos";
    }

    @GetMapping("/reporte-pdf")
    public void exportarPdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        String currentDateTime = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss"));
         
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=prestamos_" + currentDateTime + ".pdf";
        response.setHeader(headerKey, headerValue);
         
        List<Prestamo> prestamos = prestamoService.findAll();
        reportePdfService.exportarPrestamosAPdf(prestamos, response);
    }
}
