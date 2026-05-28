package com.sigba.controller;

import com.sigba.model.Usuario;
import com.sigba.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private com.sigba.repository.UsuarioRepository usuarioRepository;
    
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    
    @Autowired
    private com.sigba.repository.RolRepository rolRepository;

    @GetMapping("/login")
    public String showLoginPage(jakarta.servlet.http.HttpServletRequest request, Model model) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session != null) {
            Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");
            if (exception instanceof org.springframework.security.authentication.DisabledException) {
                model.addAttribute("suspendedError", true);
            }
        }
        return "login";
    }

    @GetMapping("/login-admin")
    public String showAdminLoginPage(jakarta.servlet.http.HttpServletRequest request, Model model) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session != null) {
            Object exception = session.getAttribute("SPRING_SECURITY_LAST_EXCEPTION");
            if (exception instanceof org.springframework.security.authentication.DisabledException) {
                model.addAttribute("suspendedError", true);
            }
        }
        return "login-admin";
    }

    @GetMapping("/access-denied")
    public String showAccessDenied() {
        return "access-denied";
    }
    
    @GetMapping("/")
    public String home() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/libros";
    }

    @GetMapping("/setup-admin")
    @Deprecated(forRemoval = true)
    @org.springframework.web.bind.annotation.ResponseBody
    public String buildAdmin() {
        return "<html><body><h2>⚠️ Deprecated</h2><p>Este endpoint ha sido desactivado por seguridad. Configure el administrador inicial a través de variables de entorno.</p></body></html>";
    }

    @GetMapping("/registro")
    public String showRegistrationForm(@org.springframework.web.bind.annotation.RequestParam(value="role", defaultValue="USUARIO") String role, Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("preselectedRole", role);
        return "registro";
    }

    @PostMapping("/registro")
    public String registerUserAccount(@ModelAttribute("usuario") Usuario usuario, 
                                      @org.springframework.web.bind.annotation.RequestParam(value="roleName", defaultValue="USUARIO") String roleName,
                                      org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try {
            usuarioService.registerNewUserAccount(usuario, roleName);
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorDetail", e.getMessage());
            return "redirect:/registro?error";
        }
        return "redirect:/login?registrado";
    }

    @GetMapping("/olvide-password")
    public String showOlvidePasswordForm() {
        return "olvide-password";
    }

    @PostMapping("/olvide-password")
    public String requestResetPassword(@org.springframework.web.bind.annotation.RequestParam("correo") String correo, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try {
            usuarioService.requestPasswordReset(correo);
            redirectAttrs.addFlashAttribute("successMessage", "Enlace generado. Revisa tu correo o la consola de tu IDE.");
            return "redirect:/login";
        } catch(Exception e) {
            redirectAttrs.addFlashAttribute("errorDetail", e.getMessage());
            return "redirect:/olvide-password?error";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@org.springframework.web.bind.annotation.RequestParam("token") String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@org.springframework.web.bind.annotation.RequestParam("token") String token, 
                                @org.springframework.web.bind.annotation.RequestParam("newPassword") String newPassword, 
                                org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try {
            usuarioService.resetPassword(token, newPassword);
            redirectAttrs.addFlashAttribute("successMessage", "Tu contraseña ha sido restablecida exitosamente.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorDetail", "Token inválido o expirado");
            return "redirect:/reset-password?token=" + token + "&error";
        }
    }
}
