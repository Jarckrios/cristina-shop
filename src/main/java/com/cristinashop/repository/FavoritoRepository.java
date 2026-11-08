
package com.cristinashop.repository;

import com.cristinashop.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    List<Favorito> findByUsuario_IdOrderByFechaAgregadoDesc(Long usuarioId);

    Optional<Favorito> findByUsuario_IdAndProducto_Id(
            Long usuarioId,
            Long productoId
    );

    boolean existsByUsuario_IdAndProducto_Id(
            Long usuarioId,
            Long productoId
    );

    void deleteByUsuario_IdAndProducto_Id(
            Long usuarioId,
            Long productoId
    );
}
