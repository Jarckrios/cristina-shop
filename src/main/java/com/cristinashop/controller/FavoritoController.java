
package com.cristinashop.controller;

import com.cristinashop.model.Usuario;
import com.cristinashop.service.FavoritoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;

    public FavoritoController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    @GetMapping
    public String listar(
            @AuthenticationPrincipal Usuario usuario,
            Model model) {

        model.addAttribute(
                "favoritos",
                favoritoService.listarFavoritos(usuario.getId())
        );

        return "favoritos";
    }

    @PostMapping("/agregar/{productoId}")
    public String agregar(
            @PathVariable Long productoId,
            @AuthenticationPrincipal Usuario usuario,
            RedirectAttributes redirectAttributes) {

        try {
            favoritoService.agregar(usuario, productoId);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Producto agregado a tus favoritos."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage()
            );
        }

        return "redirect:/favoritos";
    }

    @PostMapping("/eliminar/{productoId}")
    public String eliminar(
            @PathVariable Long productoId,
            @AuthenticationPrincipal Usuario usuario,
            RedirectAttributes redirectAttributes) {

        favoritoService.eliminar(usuario.getId(), productoId);

        redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "Producto eliminado de tus favoritos."
        );

        return "redirect:/favoritos";
    }
}
