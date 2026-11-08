
package com.cristinashop.controller;

import com.cristinashop.service.LocalService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/locales")
public class LocalController {

    private final LocalService localService;

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String zona,
            Model model) {

        if (zona != null &&
                !zona.isBlank() &&
                java.util.List.of("NORTE", "CENTRO", "SUR")
                        .contains(zona.trim().toUpperCase())) {

            model.addAttribute(
                    "locales",
                    localService.listarPorZona(zona.trim())
            );

            model.addAttribute("zonaSeleccionada", zona.toUpperCase());

        } else {
            model.addAttribute("locales", localService.listarActivos());
            model.addAttribute("zonaSeleccionada", "TODAS");
        }

        return "locales";
    }
}
