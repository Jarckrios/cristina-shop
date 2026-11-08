
package com.cristinashop.controller;

import com.cristinashop.service.EstadisticaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/estadisticas")
public class AdminEstadisticaController {

    private final EstadisticaService estadisticaService;

    public AdminEstadisticaController(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @GetMapping
    public String mostrarEstadisticas(Model model) {

        model.addAllAttributes(
                estadisticaService.obtenerEstadisticas()
        );

        return "admin/estadisticas";
    }
}
