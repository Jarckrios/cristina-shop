
package com.cristinashop.controller;

import com.cristinashop.model.Usuario;
import com.cristinashop.service.ProductoService;
import com.cristinashop.service.NotificacionService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ProductoService productoService;
    private final NotificacionService notificacionService;

    public HomeController(
            ProductoService productoService,
            NotificacionService notificacionService) {

        this.productoService = productoService;
        this.notificacionService = notificacionService;
    }

    @GetMapping("/")
    public String inicio(
            @RequestParam(required = false) String buscar,
            Model model,
            Authentication authentication) {

        model.addAttribute(
                "productos",
                productoService.buscarProductos(buscar)
        );

        model.addAttribute("busqueda", buscar);

        // Contador de notificaciones no leídas
        long noLeidas = 0;

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Usuario usuario) {

            noLeidas = notificacionService.contarNoLeidas(usuario.getId());
        }

        model.addAttribute("notificacionesNoLeidas", noLeidas);

        return "index";
    }
}
