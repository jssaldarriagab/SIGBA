package com.sigba.controller;

import com.sigba.model.Libro;
import com.sigba.model.Reserva;
import com.sigba.model.Usuario;
import com.sigba.repository.UsuarioRepository;
import com.sigba.service.LibroService;
import com.sigba.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private LibroService libroService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping("/nuevo/{libroId}")
    public String realizarReserva(@PathVariable("libroId") Long libroId, 
                                 @RequestParam("fechaInicio") @org.springframework.format.annotation.DateTimeFormat(pattern="yyyy-MM-dd") java.time.LocalDate fechaInicio,
                                 RedirectAttributes redirectAttrs) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElseThrow();
        Libro libro = libroService.findById(libroId);

        try {
            Reserva reserva = reservaService.realizarReserva(usuario, libro, fechaInicio);
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            redirectAttrs.addFlashAttribute("successMsg", 
                "Reserva exitada (" + reserva.getFechaInicio().format(fmt) + "). Recuérdalo en tu calendario, tienes 15 días a partir de esa fecha.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Atención: " + e.getMessage());
        }

        return "redirect:/libros"; 
    }

    @GetMapping("/cancelar/{id}")
    public String cancelarReserva(@PathVariable("id") Long reservaId, RedirectAttributes redirectAttrs) {
        try {
            reservaService.cancelarReserva(reservaId);
            redirectAttrs.addFlashAttribute("successMsg", "Reserva cancelada correctamente. La fecha ha sido liberada para otros usuarios.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", "Atención: " + e.getMessage());
        }
        return "redirect:/prestamos"; 
    }
}
