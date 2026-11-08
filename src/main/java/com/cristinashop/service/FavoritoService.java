
package com.cristinashop.service;

import com.cristinashop.model.Favorito;
import com.cristinashop.model.Producto;
import com.cristinashop.model.Usuario;
import com.cristinashop.repository.FavoritoRepository;
import com.cristinashop.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final ProductoRepository productoRepository;

    public FavoritoService(
            FavoritoRepository favoritoRepository,
            ProductoRepository productoRepository) {
        this.favoritoRepository = favoritoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<Favorito> listarFavoritos(Long usuarioId) {
        return favoritoRepository
                .findByUsuario_IdOrderByFechaAgregadoDesc(usuarioId);
    }

    @Transactional
    public void agregar(Usuario usuario, Long productoId) {

        if (favoritoRepository.existsByUsuario_IdAndProducto_Id(
                usuario.getId(), productoId)) {
            return;
        }

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Producto no encontrado."));

        if (!producto.isActivo()) {
            throw new IllegalArgumentException(
                    "Este producto ya no está disponible.");
        }

        Favorito favorito = new Favorito();
        favorito.setUsuario(usuario);
        favorito.setProducto(producto);

        favoritoRepository.save(favorito);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long productoId) {
        favoritoRepository.deleteByUsuario_IdAndProducto_Id(
                usuarioId, productoId);
    }
}
