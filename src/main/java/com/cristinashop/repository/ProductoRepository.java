
package com.cristinashop.repository;

import com.cristinashop.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

    List<Producto> findByActivoTrue();

    List<Producto> findByActivoTrueAndNombreContainingIgnoreCase(
            String nombre
    );

    List<Producto> findByActivoTrueAndCategoriaIgnoreCase(
            String categoria
    );
}
