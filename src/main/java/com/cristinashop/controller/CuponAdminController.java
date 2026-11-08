
package com.cristinashop.controller;

import com.cristinashop.model.Cupon;
import com.cristinashop.repository.CuponRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin/cupones")
public class CuponAdminController {

    private final CuponRepository cuponRepository;

    public CuponAdminController(CuponRepository cuponRepository) {
        this.cuponRepository = cuponRepository;
    }

    @GetMapping
    public String listarCupones(Model model) {
        model.addAttribute("cupones", cuponRepository.findAll());
        return "admin/cupones";
    }

    @GetMapping("/nuevo")
    public String nuevoCupon(Model model) {
        Cupon cupon = new Cupon();
        cupon.setFechaInicio(LocalDate.now());
        cupon.setFechaVencimiento(LocalDate.now().plusMonths(1));
        cupon.setPorcentajeDescuento(new BigDecimal("10"));
        cupon.setUsosMaximos(100);
        cupon.setUsosActuales(0);
        cupon.setActivo(true);

        model.addAttribute("cupon", cupon);
        model.addAttribute("titulo", "Crear cupón");

        return "admin/cupon-formulario";
    }

    @GetMapping("/editar/{id}")
    public String editarCupon(
            @PathVariable Long id,
            Model model) {

        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cupón no encontrado."));

        model.addAttribute("cupon", cupon);
        model.addAttribute("titulo", "Editar cupón");

        return "admin/cupon-formulario";
    }

    @PostMapping("/guardar")
    public String guardarCupon(
            @ModelAttribute Cupon cupon,
            Model model) {

        try {
            if (cupon.getCodigo() == null
                    || cupon.getCodigo().isBlank()) {
                throw new IllegalArgumentException(
                        "Debes ingresar un código.");
            }

            if (cupon.getPorcentajeDescuento() == null
                    || cupon.getPorcentajeDescuento().compareTo(BigDecimal.ZERO) <= 0
                    || cupon.getPorcentajeDescuento().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException(
                        "El descuento debe estar entre 1% y 100%.");
            }

            if (cupon.getFechaInicio() == null
                    || cupon.getFechaVencimiento() == null
                    || cupon.getFechaVencimiento().isBefore(cupon.getFechaInicio())) {
                throw new IllegalArgumentException(
                        "Revisa las fechas del cupón.");
            }

            if (cupon.getUsosMaximos() == null
                    || cupon.getUsosMaximos() < 1) {
                throw new IllegalArgumentException(
                        "El límite de usos debe ser al menos 1.");
            }

            String codigo = cupon.getCodigo().trim().toUpperCase();

            boolean codigoDuplicado = cuponRepository
                    .findByCodigoIgnoreCase(codigo)
                    .filter(existente -> !existente.getId().equals(cupon.getId()))
                    .isPresent();

            if (codigoDuplicado) {
                throw new IllegalArgumentException(
                        "Ya existe un cupón con ese código.");
            }

            cupon.setCodigo(codigo);

            if (cupon.getUsosActuales() == null) {
                cupon.setUsosActuales(0);
            }

            cuponRepository.save(cupon);

            return "redirect:/admin/cupones?guardado";

        } catch (Exception e) {
            model.addAttribute("cupon", cupon);
            model.addAttribute("titulo",
                    cupon.getId() == null ? "Crear cupón" : "Editar cupón");
            model.addAttribute("error", e.getMessage());

            return "admin/cupon-formulario";
        }
    }

    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstado(@PathVariable Long id) {

        Cupon cupon = cuponRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cupón no encontrado."));

        cupon.setActivo(!cupon.isActivo());
        cuponRepository.save(cupon);

        return "redirect:/admin/cupones";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarCupon(@PathVariable Long id) {

        if (cuponRepository.existsById(id)) {
            cuponRepository.deleteById(id);
        }

        return "redirect:/admin/cupones";
    }
}
