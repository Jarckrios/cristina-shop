
package com.cristinashop.controller;

import com.cristinashop.model.Local;
import com.cristinashop.service.LocalService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/locales")
public class AdminLocalController {

    private final LocalService localService;

    public AdminLocalController(LocalService localService) {
        this.localService = localService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("locales", localService.listarTodos());
        return "admin/locales";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("local", new Local());
        model.addAttribute("titulo", "Registrar nuevo local");
        return "admin/local-formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Local local = localService.buscarPorId(id).orElse(null);

        if (local == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "El local no existe."
            );
            return "redirect:/admin/locales";
        }

        model.addAttribute("local", local);
        model.addAttribute("titulo", "Editar local");
        return "admin/local-formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Local local,
            RedirectAttributes redirectAttributes) {

        try {
            localService.guardar(local);
            redirectAttributes.addFlashAttribute(
                    "exito", "El local se guardó correctamente."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/locales";
        }

        return "redirect:/admin/locales";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            localService.eliminar(id);
            redirectAttributes.addFlashAttribute(
                    "exito", "El local fue eliminado de la lista activa."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/locales";
    }
}
