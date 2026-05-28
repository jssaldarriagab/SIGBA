package com.sigba.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        String loginType = request.getParameter("loginType");
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if ("ADMIN".equals(loginType) && !isAdmin) {
            // Intentó entrar por el portal de Admin, pero no es admin
            request.getSession().invalidate();
            response.sendRedirect("/login-admin?errorRole");
            return;
        }

        if ("USER".equals(loginType) && isAdmin) {
            // Intentó entrar por el portal de Estudiantes, pero es admin
            request.getSession().invalidate();
            response.sendRedirect("/login?errorRole");
            return;
        }

        if (isAdmin) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/libros");
        }
    }
}
