
package com.cristinashop.repository;

import com.cristinashop.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByIdAndUsuario_Id(Long id, Long usuarioId);

    List<Pedido> findByUsuario_IdOrderByFechaPedidoDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"detalles"})
    List<Pedido> findAllByOrderByFechaPedidoDesc();
}
