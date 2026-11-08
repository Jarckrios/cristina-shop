
package com.cristinashop.controller;

import com.cristinashop.service.UsuarioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @RequestParam String nombres,
            @RequestParam String apellidos,
            @RequestParam String cedula,
            @RequestParam String email,
            @RequestParam String telefono,
            @RequestParam String password,
            @RequestParam String confirmarPassword,
            Model model) {

        try {
            if (!password.equals(confirmarPassword)) {
                throw new IllegalArgumentException(
                    "Las contraseñas no coinciden"
                );
            }

            usuarioService.registrar(
                nombres,
                apellidos,
                cedula,
                email,
                telefono,
                password
            );

            return "redirect:/login?registroExitoso";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }
}
