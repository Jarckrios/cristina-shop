
package com.cristinashop.service;

import com.cristinashop.model.Producto;
import com.cristinashop.repository.ProductoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // Mostrar todos los productos activos
    public List<Producto> listarProductos() {
        return productoRepository.findByActivoTrue();
    }

    // Buscar productos por nombre
    public List<Producto> buscarProductos(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            return listarProductos();
        }

        return productoRepository
                .findByActivoTrueAndNombreContainingIgnoreCase(
                        nombre.trim()
                );
    }

    // Filtrar productos por categoría
    public List<Producto> buscarPorCategoria(String categoria) {

        if (categoria == null || categoria.isBlank()) {
            return listarProductos();
        }

        return productoRepository
                .findByActivoTrueAndCategoriaIgnoreCase(
                        categoria.trim()
                );
    }

    // Consultar un producto por su ID
    public Producto buscarPorId(Long id) {

        return productoRepository.findById(id)
                .filter(Producto::isActivo)
                .orElse(null);
    }

    // Guardar un producto
    public Producto guardarProducto(Producto producto) {

        validarProducto(producto);

        return productoRepository.save(producto);
    }

    // Eliminar un producto
    public void eliminarProducto(Long id) {

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Producto no encontrado"
                        )
                );

        producto.setActivo(false);

        productoRepository.save(producto);
    }

    // Validar información del producto
    private void validarProducto(Producto producto) {

        if (producto.getNombre() == null
                || producto.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio"
            );
        }

        if (producto.getPrecio() == null
                || producto.getPrecio().signum() <= 0) {

            throw new IllegalArgumentException(
                    "El precio debe ser mayor que cero"
            );
        }

        if (producto.getStock() == null
                || producto.getStock() < 0) {

            throw new IllegalArgumentException(
                    "El stock no puede ser negativo"
            );
        }

        if (producto.getCategoria() == null
                || producto.getCategoria().isBlank()) {

            throw new IllegalArgumentException(
                    "Selecciona una categoría"
            );
        }

        producto.setNombre(producto.getNombre().trim());
        producto.setCategoria(producto.getCategoria().trim());
    }
}
