package com.sigba.service;

import com.sigba.model.Rol;
import com.sigba.model.Usuario;
import com.sigba.repository.RolRepository;
import com.sigba.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Collections;
import java.util.List;

@Service
public class UsuarioService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    public Usuario registerNewUserAccount(Usuario userDto, String roleName) {
        if (usuarioRepository.findByCorreo(userDto.getCorreo()).isPresent()) {
            throw new RuntimeException("Ya existe una cuenta con ese correo: " + userDto.getCorreo());
        }
        
        Rol rol = rolRepository.findByNombre(roleName)
                .orElseGet(() -> rolRepository.save(new Rol(roleName)));
                
        Usuario user = new Usuario();
        user.setNombre(userDto.getNombre());
        user.setIdentificacion(userDto.getIdentificacion());
        user.setCorreo(userDto.getCorreo());
        user.setTelefono(userDto.getTelefono());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRol(rol);
        
        return usuarioRepository.save(user);
    }
    
    public String requestPasswordReset(String correo) {
        Usuario user = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        String token = java.util.UUID.randomUUID().toString();
        user.setResetToken(token);
        usuarioRepository.save(user);
        
        String resetLink = "http://localhost:8081/reset-password?token=" + token;
        
        // Enviar el correo real
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(correo);
            mensaje.setSubject("SIGBA - Recuperación de Contraseña");
            mensaje.setText("Hola,\n\nHas solicitado restablecer tu contraseña en SIGBA.\n"
                    + "Por favor haz clic en el siguiente enlace para crear una nueva contraseña:\n\n"
                    + resetLink + "\n\n"
                    + "Si no solicitaste esto, puedes ignorar este correo.");
            
            mailSender.send(mensaje);
            System.out.println("Correo de recuperación enviado exitosamente a: " + correo);
        } catch (Exception e) {
            System.err.println("Error al enviar el correo. Verifica las credenciales en application.properties. Detalle: " + e.getMessage());
            // Opcional: Para desarrollo, si falla el correo, igual imprimimos el enlace
            System.out.println("Enlace generado (en caso de fallo de correo): " + resetLink);
        }
        
        return token;
    }

    public void resetPassword(String token, String newPassword) {
        // En un caso real tendrías un findByResetToken en el repositorio.
        // Aquí iteramos para no alterar las consultas, o mejor usamos un stream si es pequeño.
        // Lo correcto es añadir el método findByResetToken a UsuarioRepository.
        Usuario user = usuarioRepository.findAll().stream()
                .filter(u -> token.equals(u.getResetToken()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Token inválido o expirado"));
                
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        usuarioRepository.save(user);
    }

    public List<Usuario> findAll() { return usuarioRepository.findAll(); }

    public Usuario findById(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    public Usuario save(Usuario usuario) {
        // Si es nuevo, codificar password. Si es edición y el password cambió, codificarlo.
        // Por simplicidad en CRUD, si viene password plano, lo codificamos.
        // Nota: En una app real, el password se manejaría con un DTO.
        if (usuario.getId() == null || (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$"))) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    public void deleteById(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre());

        return new org.springframework.security.core.userdetails.User(
                usuario.getCorreo(),
                usuario.getPassword(),
                usuario.isActivo(), // enabled
                true, // accountNonExpired
                true, // credentialsNonExpired
                true, // accountNonLocked
                Collections.singletonList(authority));
    }
}
