
package com.cristinashop.controller;

import com.cristinashop.model.Usuario;
import com.cristinashop.service.UsuarioService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mi-cuenta")
public class CuentaController {

    private final UsuarioService usuarioService;

    public CuentaController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Mostrar perfil
    @GetMapping
    public String mostrarPerfil(
            @AuthenticationPrincipal Usuario usuario,
            Model model) {

        model.addAttribute("usuario", usuario);
        return "mi-cuenta";
    }

    // Actualizar información personal
    @PostMapping("/actualizar")
    public String actualizarPerfil(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam String nombres,
            @RequestParam String apellidos,
            @RequestParam String telefono,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.actualizarPerfil(
                usuario.getId(),
                nombres,
                apellidos,
                telefono
            );

            redirectAttributes.addFlashAttribute(
                "exito",
                "Tus datos se actualizaron correctamente"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mi-cuenta";
    }

    // Cambiar contraseña
    @PostMapping("/cambiar-password")
    public String cambiarPassword(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam String passwordActual,
            @RequestParam String passwordNueva,
            @RequestParam String confirmarPassword,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.cambiarPassword(
                usuario.getId(),
                passwordActual,
                passwordNueva,
                confirmarPassword
            );

            redirectAttributes.addFlashAttribute(
                "exitoPassword",
                "Tu contraseña se cambió correctamente"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                "errorPassword",
                e.getMessage()
            );
        }

        return "redirect:/mi-cuenta";
    }
}
