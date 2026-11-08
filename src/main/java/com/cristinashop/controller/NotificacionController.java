
package com.cristinashop.controller;

import com.cristinashop.model.Usuario;
import com.cristinashop.service.NotificacionService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(
            NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    // Mostrar notificaciones del cliente
    @GetMapping
    public String listar(
            Authentication authentication,
            Model model) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        model.addAttribute(
            "notificaciones",
            notificacionService.listar(usuario.getId())
        );

        model.addAttribute(
            "noLeidas",
            notificacionService.contarNoLeidas(usuario.getId())
        );

        return "notificaciones";
    }

    // Marcar una notificación como leída
    @PostMapping("/{id}/leer")
    public String marcarLeida(
            @PathVariable Long id,
            Authentication authentication) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        notificacionService.marcarLeida(id, usuario.getId());

        return "redirect:/notificaciones";
    }

    // Marcar todas como leídas
    @PostMapping("/leer-todas")
    public String marcarTodas(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        notificacionService.marcarTodasLeidas(usuario.getId());

        redirectAttributes.addFlashAttribute(
            "exito",
            "Todas tus notificaciones fueron marcadas como leídas."
        );

        return "redirect:/notificaciones";
    }
}
