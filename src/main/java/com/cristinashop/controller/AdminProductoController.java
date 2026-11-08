
package com.cristinashop.controller;

import com.cristinashop.model.Producto;
import com.cristinashop.repository.ProductoRepository;
import com.cristinashop.service.ProductoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/productos")
public class AdminProductoController {

    private final ProductoService productoService;
    private final ProductoRepository productoRepository;

    public AdminProductoController(
            ProductoService productoService,
            ProductoRepository productoRepository) {

        this.productoService = productoService;
        this.productoRepository = productoRepository;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "productos",
                productoRepository.findAll()
        );

        return "admin/productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("producto", new Producto());

        return "admin/formulario-producto";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Producto producto = productoRepository.findById(id)
                .orElse(null);

        if (producto == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Producto no encontrado"
            );

            return "redirect:/admin/productos";
        }

        model.addAttribute("producto", producto);

        return "admin/formulario-producto";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Producto producto,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            if (producto.getImagenUrl() != null
                    && !producto.getImagenUrl().isBlank()
                    && !producto.getImagenUrl().matches(
                    "^https?://[^\\s]+$")) {

                throw new IllegalArgumentException(
                        "La fotografía debe tener una URL válida que comience con http:// o https://"
                );
            }

            if (producto.getId() != null) {

                Producto existente = productoRepository
                        .findById(producto.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Producto no encontrado"
                                )
                        );

                existente.setNombre(producto.getNombre());
                existente.setDescripcion(producto.getDescripcion());
                existente.setPrecio(producto.getPrecio());
                existente.setStock(producto.getStock());
                existente.setCategoria(producto.getCategoria());
                existente.setImagenUrl(producto.getImagenUrl());
                existente.setActivo(producto.isActivo());

                productoService.guardarProducto(existente);

            } else {

                productoService.guardarProducto(producto);
            }

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Producto guardado correctamente"
            );

            return "redirect:/admin/productos";

        } catch (IllegalArgumentException e) {

            model.addAttribute("producto", producto);
            model.addAttribute("error", e.getMessage());

            return "admin/formulario-producto";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            productoService.eliminarProducto(id);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Producto eliminado correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/productos";
    }
}
