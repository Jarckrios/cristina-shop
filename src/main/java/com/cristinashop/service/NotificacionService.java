
package com.cristinashop.service;

import com.cristinashop.model.Notificacion;
import com.cristinashop.model.Pedido;
import com.cristinashop.repository.NotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;

    public NotificacionService(
            NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    public void crear(
            Pedido pedido,
            String titulo,
            String mensaje,
            String tipo) {

        Notificacion notificacion = new Notificacion();

        notificacion.setUsuario(pedido.getUsuario());
        notificacion.setPedido(pedido);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        notificacion.setTipo(tipo);
        notificacion.setLeida(false);

        notificacionRepository.save(notificacion);
    }

    public List<Notificacion> listar(Long usuarioId) {
        return notificacionRepository
                .findByUsuario_IdOrderByFechaDesc(usuarioId);
    }

    public long contarNoLeidas(Long usuarioId) {
        return notificacionRepository
                .countByUsuario_IdAndLeidaFalse(usuarioId);
    }

    @Transactional
    public void marcarLeida(Long id, Long usuarioId) {
        notificacionRepository
                .findByIdAndUsuario_Id(id, usuarioId)
                .ifPresent(notificacion -> {
                    notificacion.setLeida(true);
                    notificacionRepository.save(notificacion);
                });
    }

    @Transactional
    public void marcarTodasLeidas(Long usuarioId) {
        List<Notificacion> notificaciones =
                notificacionRepository
                    .findByUsuario_IdOrderByFechaDesc(usuarioId);

        for (Notificacion notificacion : notificaciones) {
            notificacion.setLeida(true);
        }

        notificacionRepository.saveAll(notificaciones);
    }
}
