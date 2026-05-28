package com.sigba.service;

import com.sigba.model.Notificacion;
import com.sigba.model.Usuario;
import com.sigba.repository.NotificacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificacionService {

    @Autowired
    private NotificacionRepository notificacionRepository;

    public void enviarNotificacion(Usuario usuario, String mensaje, String tipo) {
        Notificacion n = new Notificacion();
        n.setUsuario(usuario);
        n.setMensaje(mensaje);
        n.setTipo(tipo);
        notificacionRepository.save(n);
    }

    public List<Notificacion> findByUsuario(Usuario usuario) {
        return notificacionRepository.findByUsuarioIdOrderByFechaEnvioDesc(usuario.getId());
    }

    public void marcarComoLeida(Long id) {
        notificacionRepository.findById(id).ifPresent(n -> {
            n.setLeida(true);
            notificacionRepository.save(n);
        });
    }
}
