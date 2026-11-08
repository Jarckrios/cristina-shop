package com.cristinashop.repository;

import com.cristinashop.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificacionRepository
        extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuario_IdOrderByFechaDesc(Long usuarioId);

    long countByUsuario_IdAndLeidaFalse(Long usuarioId);

    Optional<Notificacion> findByIdAndUsuario_Id(
        Long id,
        Long usuarioId
    );
}
